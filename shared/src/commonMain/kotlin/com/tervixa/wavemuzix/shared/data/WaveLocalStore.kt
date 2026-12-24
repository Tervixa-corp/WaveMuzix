package com.tervixa.wavemuzix.shared.data

import com.tervixa.wavemuzix.shared.model.LocalLibrarySnapshot
import com.tervixa.wavemuzix.shared.model.PlaylistItem
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.platform.PlatformStorage
import com.tervixa.wavemuzix.shared.platform.createPlatformStorage
import com.tervixa.wavemuzix.shared.platform.currentEpochMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Pure-Kotlin multiplatform local library store with atomic JSON persistence.
 * Mirrors WaveMuzix's favorites, downloads, playlists, listening history, and custom lyrics
 * across Android, iOS, macOS, Windows, and Linux with zero Android Room coupling.
 */
class WaveLocalStore(
    private val storage: PlatformStorage = createPlatformStorage()
) {
    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _snapshot = MutableStateFlow(loadOrSeed())
    val snapshot: StateFlow<LocalLibrarySnapshot> = _snapshot.asStateFlow()

    private fun loadOrSeed(): LocalLibrarySnapshot {
        val raw = storage.readTextFile(LIBRARY_FILE)
        if (!raw.isNullOrBlank()) {
            runCatching { return json.decodeFromString<LocalLibrarySnapshot>(raw) }
        }
        return LocalLibrarySnapshot(
            favorites = defaultShowcaseTracks().take(3),
            playlists = listOf(
                PlaylistItem(
                    id = "wave_essentials",
                    title = "WaveMuzix Essentials",
                    description = "Curated cross-platform lossless demos",
                    songIds = defaultShowcaseTracks().map { it.videoId },
                    isPinned = true,
                    updatedAtEpochMs = currentEpochMillis()
                )
            ),
            exportedAtEpochMs = currentEpochMillis()
        )
    }

    private fun persist(snapshot: LocalLibrarySnapshot) {
        val stamped = snapshot.copy(exportedAtEpochMs = currentEpochMillis())
        runCatching {
            storage.writeTextFileAtomic(LIBRARY_FILE, json.encodeToString(stamped))
        }
    }

    fun toggleFavorite(song: Song): Boolean {
        var isNowFavorite = false
        _snapshot.update { current ->
            val exists = current.favorites.any { it.videoId == song.videoId }
            val next = if (exists) {
                isNowFavorite = false
                current.favorites.filterNot { it.videoId == song.videoId }
            } else {
                isNowFavorite = true
                listOf(song.copy(addedAtEpochMs = currentEpochMillis())) + current.favorites
            }
            current.copy(favorites = next).also(::persist)
        }
        return isNowFavorite
    }

    fun recordPlay(song: Song) {
        _snapshot.update { current ->
            val existing = current.history.firstOrNull { it.videoId == song.videoId }
            val updatedSong = song.copy(
                playCount = (existing?.playCount ?: song.playCount) + 1,
                addedAtEpochMs = currentEpochMillis()
            )
            val nextHistory = (listOf(updatedSong) + current.history.filterNot { it.videoId == song.videoId }).take(200)
            current.copy(history = nextHistory).also(::persist)
        }
    }

    fun createPlaylist(title: String, description: String = ""): PlaylistItem {
        val item = PlaylistItem(
            id = "pl_${currentEpochMillis()}",
            title = title.trim().ifBlank { "Untitled Playlist" },
            description = description.trim(),
            updatedAtEpochMs = currentEpochMillis()
        )
        _snapshot.update { current ->
            current.copy(playlists = listOf(item) + current.playlists).also(::persist)
        }
        return item
    }

    fun addSongToPlaylist(playlistId: String, videoId: String) {
        _snapshot.update { current ->
            val nextPlaylists = current.playlists.map { pl ->
                if (pl.id == playlistId && videoId !in pl.songIds) {
                    pl.copy(songIds = pl.songIds + videoId, updatedAtEpochMs = currentEpochMillis())
                } else pl
            }
            current.copy(playlists = nextPlaylists).also(::persist)
        }
    }

    fun saveCustomLyrics(videoId: String, lrcText: String) {
        _snapshot.update { current ->
            val next = current.customLyrics + (videoId to lrcText)
            current.copy(customLyrics = next).also(::persist)
        }
    }

    fun exportBackupJson(): String = json.encodeToString(_snapshot.value.copy(exportedAtEpochMs = currentEpochMillis()))

    fun importBackupJson(payload: String): Result<Unit> = runCatching {
        val parsed = json.decodeFromString<LocalLibrarySnapshot>(payload)
        _snapshot.value = parsed
        persist(parsed)
    }

    companion object {
        private const val LIBRARY_FILE = "wavemuzix_library_v2.json"

        fun defaultShowcaseTracks(): List<Song> = listOf(
            Song(
                videoId = "wm_midnight_horizon",
                title = "Midnight Horizon",
                artist = "Aether & Echo",
                album = "Spatial Sessions",
                durationMs = 214_000L
            ),
            Song(
                videoId = "wm_velvet_drift",
                title = "Velvet Drift",
                artist = "Nora Solis",
                album = "Minimalist Tones",
                durationMs = 198_000L
            ),
            Song(
                videoId = "wm_glass_avenue",
                title = "Glass Avenue",
                artist = "Kairo Pulse",
                album = "Nocturne 2.0",
                durationMs = 242_000L
            ),
            Song(
                videoId = "wm_still_water",
                title = "Still Water (Acoustic)",
                artist = "Lina Park",
                album = "Studio Live",
                durationMs = 229_000L
            ),
            Song(
                videoId = "wm_nordic_rain",
                title = "Nordic Rain",
                artist = "Fjord Collective",
                album = "Quiet Hours",
                durationMs = 261_000L
            )
        )
    }
}
