package com.tervixa.wavemuzix.shared.data

import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.playback.DownloadTaskStatus
import com.tervixa.wavemuzix.shared.platform.PlatformStorage
import com.tervixa.wavemuzix.shared.platform.currentEpochMillis
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class DownloadQueueEntry(
    val songId: String,
    val title: String,
    val artist: String,
    val status: DownloadTaskStatus = DownloadTaskStatus.QUEUED,
    val progress: Float = 0f,
    val isSmartDownload: Boolean = false,
    val addedAtEpochMs: Long = currentEpochMillis()
)

@Serializable
data class WaveLibraryControlState(
    val smartDownloadsEnabled: Boolean = false,
    val smartDownloadLimit: Int = 25,
    val lastSmartDownloadRunEpochMs: Long = 0L,
    val downloadedOnlyMode: Boolean = false,
    val autoDownloadNewPlaylistTracks: Boolean = false,
    val autoDownloadedPlaylistIds: Set<String> = emptySet(),
    val downloadsPaused: Boolean = false,
    val downloadQueue: List<DownloadQueueEntry> = emptyList(),
    val blockedSongIds: Set<String> = emptySet(),
    val blockedArtists: Set<String> = emptySet(),
    val skipAiArtistsEnabled: Boolean = false
)

/**
 * Platform hook that executes actual media downloads on Android/iOS/Desktop.
 */
interface WaveDownloadExecutor {
    fun enqueueDownload(song: Song)
    fun pauseAllDownloads()
    fun resumeAllDownloads()
    fun retryFailedDownloads(songIds: List<String>)
    fun deleteDownloadedSong(songId: String)
}

/**
 * Offline-cached AiSList repository (daily refresh) for filtering known AI-generated artists
 * out of Home, Radio, and Endless queues while keeping user-selected Albums/Playlists exempt.
 */
class AiSListRepository(
    private val storage: PlatformStorage,
    private val httpClient: HttpClient? = null
) {
    companion object {
        private const val CACHE_FILE = "aislist_artists_v1.json"
        private const val REFRESH_INTERVAL_MS = 24L * 60L * 60L * 1000L
        private const val REMOTE_LIST_URL = "https://raw.githubusercontent.com/tervixa/aislist/main/artists.txt"
    }

    @Serializable
    private data class CachedAiList(
        val updatedAtEpochMs: Long = 0L,
        val normalizedNames: Set<String> = emptySet()
    )

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var cached: CachedAiList = loadCache()

    private fun loadCache(): CachedAiList {
        val raw = storage.readTextFile(CACHE_FILE) ?: return CachedAiList()
        return runCatching { json.decodeFromString<CachedAiList>(raw) }.getOrDefault(CachedAiList())
    }

    suspend fun refreshIfStale(): Int {
        val now = currentEpochMillis()
        if (now - cached.updatedAtEpochMs < REFRESH_INTERVAL_MS && cached.normalizedNames.isNotEmpty()) {
            return cached.normalizedNames.size
        }
        val client = httpClient ?: return cached.normalizedNames.size
        val fetched = runCatching {
            val resp = client.get(REMOTE_LIST_URL)
            if (!resp.status.isSuccess()) return@runCatching null
            resp.bodyAsText().take(2_000_000)
                .lineSequence()
                .map { it.trim().lowercase() }
                .filter { it.isNotBlank() && !it.startsWith("#") }
                .take(50_000).toSet()
        }.getOrNull() ?: return cached.normalizedNames.size

        cached = CachedAiList(updatedAtEpochMs = now, normalizedNames = fetched)
        runCatching { storage.writeTextFileAtomic(CACHE_FILE, json.encodeToString(cached)) }
        return cached.normalizedNames.size
    }

    fun isAiArtist(artistName: String): Boolean {
        val norm = artistName.trim().lowercase()
        if (norm.isBlank()) return false
        return norm in cached.normalizedNames
    }
}

/**
 * Persistent Library, Smart Downloads, Download Queue Controls, Blocklist, and AiSList controller.
 */
class WaveLibraryControlRepository(
    private val storage: PlatformStorage,
    private val aiSListRepository: AiSListRepository,
    private val downloadExecutor: WaveDownloadExecutor? = null
) {
    companion object {
        private const val STATE_FILE = "library_controls_v1.json"
        private const val SMART_DOWNLOAD_INTERVAL_MS = 24L * 60L * 60L * 1000L
    }

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val _state = MutableStateFlow(loadPersisted())
    val state: StateFlow<WaveLibraryControlState> = _state.asStateFlow()

    private fun loadPersisted(): WaveLibraryControlState {
        val raw = storage.readTextFile(STATE_FILE) ?: return WaveLibraryControlState()
        return runCatching { json.decodeFromString<WaveLibraryControlState>(raw) }.getOrDefault(WaveLibraryControlState())
    }

    private fun updateAndPersist(transform: (WaveLibraryControlState) -> WaveLibraryControlState) {
        _state.update(transform)
        runCatching {
            storage.writeTextFileAtomic(STATE_FILE, json.encodeToString(_state.value))
        }
    }

    fun setSmartDownloads(enabled: Boolean, limit: Int = _state.value.smartDownloadLimit) {
        updateAndPersist {
            it.copy(smartDownloadsEnabled = enabled, smartDownloadLimit = limit.coerceIn(5, 200))
        }
    }

    fun setDownloadedOnlyMode(enabled: Boolean) {
        updateAndPersist { it.copy(downloadedOnlyMode = enabled) }
    }

    fun setAutoDownloadPlaylist(playlistId: String, enabled: Boolean) {
        updateAndPersist { s ->
            val updated = if (enabled) s.autoDownloadedPlaylistIds + playlistId else s.autoDownloadedPlaylistIds - playlistId
            s.copy(
                autoDownloadNewPlaylistTracks = updated.isNotEmpty(),
                autoDownloadedPlaylistIds = updated
            )
        }
    }

    /**
     * Evaluates top-N most-played songs every 24h for Smart Downloads and evicts stale auto-downloads.
     */
    fun runSmartDownloadSync(librarySongs: List<Song>, force: Boolean = false): List<Song> {
        val current = _state.value
        if (!current.smartDownloadsEnabled) return emptyList()
        val now = currentEpochMillis()
        if (!force && now - current.lastSmartDownloadRunEpochMs < SMART_DOWNLOAD_INTERVAL_MS) return emptyList()

        val targetSongs = librarySongs
            .filter { it.playCount > 0 && !isBlocked(it, allowAiArtist = true) }
            .sortedByDescending { it.playCount }
            .take(current.smartDownloadLimit)
        val targetIds = targetSongs.map { it.videoId }.toSet()

        val staleSmartIds = current.downloadQueue
            .filter { it.isSmartDownload && it.songId !in targetIds }
            .map { it.songId }
        staleSmartIds.forEach { downloadExecutor?.deleteDownloadedSong(it) }

        val existingIds = current.downloadQueue.map { it.songId }.toSet()
        val newlyQueued = targetSongs.filter { it.videoId !in existingIds }
        if (!current.downloadsPaused) {
            newlyQueued.forEach { downloadExecutor?.enqueueDownload(it) }
        }

        updateAndPersist { s ->
            val kept = s.downloadQueue.filterNot { it.songId in staleSmartIds }
            val additions = newlyQueued.map {
                DownloadQueueEntry(
                    songId = it.videoId,
                    title = it.title,
                    artist = it.artist,
                    status = if (s.downloadsPaused) DownloadTaskStatus.PAUSED else DownloadTaskStatus.QUEUED,
                    isSmartDownload = true
                )
            }
            s.copy(
                lastSmartDownloadRunEpochMs = now,
                downloadQueue = kept + additions
            )
        }
        return newlyQueued
    }

    fun onPlaylistTracksAdded(playlistId: String, newTracks: List<Song>) {
        if (playlistId !in _state.value.autoDownloadedPlaylistIds) return
        val existingIds = _state.value.downloadQueue.map { it.songId }.toSet()
        val toAdd = newTracks.filter { it.videoId !in existingIds }
        if (!_state.value.downloadsPaused) {
            toAdd.forEach { downloadExecutor?.enqueueDownload(it) }
        }
        updateAndPersist { s ->
            s.copy(
                downloadQueue = s.downloadQueue + toAdd.map {
                    DownloadQueueEntry(it.videoId, it.title, it.artist, if (s.downloadsPaused) DownloadTaskStatus.PAUSED else DownloadTaskStatus.QUEUED)
                }
            )
        }
    }

    fun pauseAllDownloads() {
        downloadExecutor?.pauseAllDownloads()
        updateAndPersist { s ->
            s.copy(
                downloadsPaused = true,
                downloadQueue = s.downloadQueue.map {
                    if (it.status == DownloadTaskStatus.QUEUED || it.status == DownloadTaskStatus.DOWNLOADING) {
                        it.copy(status = DownloadTaskStatus.PAUSED)
                    } else it
                }
            )
        }
    }

    fun resumeAllDownloads() {
        downloadExecutor?.resumeAllDownloads()
        updateAndPersist { s ->
            s.copy(
                downloadsPaused = false,
                downloadQueue = s.downloadQueue.map {
                    if (it.status == DownloadTaskStatus.PAUSED) it.copy(status = DownloadTaskStatus.QUEUED) else it
                }
            )
        }
    }

    fun retryFailedDownloads() {
        val failedIds = _state.value.downloadQueue.filter { it.status == DownloadTaskStatus.FAILED }.map { it.songId }
        if (failedIds.isEmpty()) return
        downloadExecutor?.retryFailedDownloads(failedIds)
        updateAndPersist { s ->
            s.copy(
                downloadsPaused = false,
                downloadQueue = s.downloadQueue.map {
                    if (it.status == DownloadTaskStatus.FAILED) it.copy(status = DownloadTaskStatus.QUEUED, progress = 0f) else it
                }
            )
        }
    }

    fun blockSong(songId: String) {
        updateAndPersist { it.copy(blockedSongIds = it.blockedSongIds + songId) }
    }

    fun unblockSong(songId: String) {
        updateAndPersist { it.copy(blockedSongIds = it.blockedSongIds - songId) }
    }

    fun blockArtist(artistName: String) {
        val norm = artistName.trim().lowercase()
        if (norm.isBlank()) return
        updateAndPersist { it.copy(blockedArtists = it.blockedArtists + norm) }
    }

    fun unblockArtist(artistName: String) {
        updateAndPersist { it.copy(blockedArtists = it.blockedArtists - artistName.trim().lowercase()) }
    }

    fun setSkipAiArtists(enabled: Boolean) {
        updateAndPersist { it.copy(skipAiArtistsEnabled = enabled) }
    }

    /**
     * Checks whether [song] should be filtered out.
     * Substring artist matching aligns with Android collaboration credits;
     * [allowAiArtist] is true for explicit user Albums/Playlists (exempt from AiSList).
     */
    fun isBlocked(song: Song, allowAiArtist: Boolean = false): Boolean {
        val s = _state.value
        if (song.videoId in s.blockedSongIds) return true
        val artistLower = song.artist.lowercase()
        if (s.blockedArtists.any { blocked -> blocked.isNotBlank() && artistLower.contains(blocked.lowercase()) }) {
            return true
        }
        if (!allowAiArtist && s.skipAiArtistsEnabled && aiSListRepository.isAiArtist(song.artist)) {
            return true
        }
        return false
    }

    fun filterForPlayback(songs: List<Song>, downloadedSongIds: Set<String> = emptySet(), isUserPlaylistOrAlbum: Boolean = false): List<Song> {
        val s = _state.value
        return songs.filter { song ->
            val isOffline = song.isLocal || !song.localPath.isNullOrBlank() || song.videoId in downloadedSongIds
            val downloadOk = !s.downloadedOnlyMode || isOffline
            downloadOk && !isBlocked(song, allowAiArtist = isUserPlaylistOrAlbum)
        }
    }
}
