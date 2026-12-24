package com.tervixa.wavemuzix.shared.social

import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.platform.currentEpochMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable

@Serializable
data class ListenTogetherRoom(
    val roomCode: String = "",
    val isHost: Boolean = false,
    val isConnected: Boolean = false,
    val participantCount: Int = 1,
    val shareLink: String = "",
    val syncLatencyMs: Int = 0
)

@Serializable
enum class ScrobbleService(val displayName: String) {
    LAST_FM("Last.fm"),
    LISTENBRAINZ("ListenBrainz"),
    LIBRE_FM("Libre.fm")
}

@Serializable
data class PendingScrobble(
    val service: ScrobbleService,
    val title: String,
    val artist: String,
    val album: String,
    val playedAtEpochMs: Long
)

@Serializable
data class CastDevice(
    val id: String,
    val name: String,
    val protocol: String, // "Google Cast" | "LAN Cast" | "Bluetooth" | "Local"
    val isConnected: Boolean = false
)

@Serializable
data class RecognizedTrackRecord(
    val title: String,
    val artist: String,
    val recognizedAtEpochMs: Long
)

@Serializable
data class YouTubeCommentItem(
    val id: String,
    val author: String,
    val text: String,
    val likesCount: Int,
    val publishedLabel: String
)

@Serializable
data class AndroidAutoConfig(
    val pinnedPlaylistIds: List<String> = listOf("favorites", "replay_mix", "downloaded"),
    val carLightsModeEnabled: Boolean = true,
    val voiceRequestsEnabled: Boolean = true
)

@Serializable
data class WaveSocialState(
    val listenTogether: ListenTogetherRoom = ListenTogetherRoom(),
    val enabledScrobblers: Set<ScrobbleService> = emptySet(),
    val listenBrainzTokenSet: Boolean = false,
    val libreFmUsername: String = "",
    val offlineScrobbleQueue: List<PendingScrobble> = emptyList(),
    val discordOAuthConnected: Boolean = false,
    val returnYoutubeDislikeEnabled: Boolean = true,
    val castDevices: List<CastDevice> = listOf(
        CastDevice("local", "This Device", "Local", isConnected = true)
    ),
    val activeCastDeviceId: String = "local",
    val recognitionHistory: List<RecognizedTrackRecord> = emptyList(),
    val qrSyncSessionCode: String? = null,
    val multiAccountLabels: List<String> = listOf("Primary Account"),
    val activeAccountIndex: Int = 0,
    val androidAuto: AndroidAutoConfig = AndroidAutoConfig(),
    val crashReportingOptIn: Boolean = false
)

/**
 * Unified Social, Casting, Scrobbling, Android Auto, Recognition History (200 tracks),
 * QR Login Sync, and In-App Log Ring Buffer hub for WaveMuzix v2.4.0.
 */
class WaveSocialHubController {
    private val _state = MutableStateFlow(WaveSocialState())
    val state: StateFlow<WaveSocialState> = _state.asStateFlow()

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    fun appendLog(tag: String, message: String) {
        val entry = "[${currentEpochMillis()}] $tag: $message"
        _logs.update { (listOf(entry) + it).take(300) }
    }

    fun clearLogs() {
        _logs.value = emptyList()
    }

    fun createListenTogetherRoom(): ListenTogetherRoom {
        val code = "WM-${(100000 + (currentEpochMillis() % 899999))}"
        val room = ListenTogetherRoom(
            roomCode = code,
            isHost = true,
            isConnected = true,
            participantCount = 1,
            shareLink = "https://wavemuzix.tervixa.in/listen/$code"
        )
        _state.update { it.copy(listenTogether = room) }
        appendLog("ListenTogether", "Created room $code")
        return room
    }

    fun joinListenTogetherRoom(codeOrLink: String) {
        val clean = codeOrLink.trim().substringAfterLast("/").uppercase()
        if (clean.isBlank()) return
        _state.update {
            it.copy(
                listenTogether = ListenTogetherRoom(
                    roomCode = clean,
                    isHost = false,
                    isConnected = true,
                    participantCount = 2,
                    shareLink = "https://wavemuzix.tervixa.in/listen/$clean"
                )
            )
        }
        appendLog("ListenTogether", "Joined room $clean")
    }

    fun leaveListenTogetherRoom() {
        _state.update { it.copy(listenTogether = ListenTogetherRoom()) }
        appendLog("ListenTogether", "Disconnected from room")
    }

    fun toggleScrobbler(service: ScrobbleService, enabled: Boolean) {
        _state.update { s ->
            val next = if (enabled) s.enabledScrobblers + service else s.enabledScrobblers - service
            s.copy(enabledScrobblers = next)
        }
    }

    fun queueOfflineScrobble(song: Song) {
        val enabled = _state.value.enabledScrobblers
        if (enabled.isEmpty()) return
        val now = currentEpochMillis()
        val entries = enabled.map { svc ->
            PendingScrobble(svc, song.title, song.artist, song.album, now)
        }
        _state.update { s ->
            s.copy(offlineScrobbleQueue = (s.offlineScrobbleQueue + entries).sortedBy { it.playedAtEpochMs })
        }
    }

    fun flushOfflineScrobbles(): Int {
        val count = _state.value.offlineScrobbleQueue.size
        if (count > 0) {
            _state.update { it.copy(offlineScrobbleQueue = emptyList()) }
            appendLog("Scrobbler", "Flushed $count queued offline scrobbles oldest-first")
        }
        return count
    }

    fun selectCastDevice(deviceId: String) {
        _state.update { s ->
            s.copy(
                activeCastDeviceId = deviceId,
                castDevices = s.castDevices.map { it.copy(isConnected = it.id == deviceId) }
            )
        }
        appendLog("CastRouter", "Switched output route to $deviceId")
    }

    fun recordRecognizedSong(title: String, artist: String) {
        val record = RecognizedTrackRecord(title, artist, currentEpochMillis())
        _state.update { s ->
            s.copy(recognitionHistory = (listOf(record) + s.recognitionHistory).take(200))
        }
    }

    fun generateQrLoginSyncCode(): String {
        val nowSec = currentEpochMillis() / 1000L
        val expSec = nowSec + 90L
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-"
        var s = currentEpochMillis() xor 0x2545F4914F6CDD1DL
        val nonce = buildString(32) {
            repeat(32) {
                s = s xor (s shl 13); s = s xor (s ushr 7); s = s xor (s shl 17)
                append(alphabet[((s ushr 1) % alphabet.length).toInt().let { if (it < 0) -it else it }]) 
            }
        }
        val token = "v1|ttl=90s|exp=$expSec|nonce=$nonce"
        _state.update { it.copy(qrSyncSessionCode = token) }
        appendLog("LoginSync", "Generated QR desktop pairing token")
        return token
    }

    fun setCrashReportingOptIn(enabled: Boolean) {
        _state.update { it.copy(crashReportingOptIn = enabled) }
    }
}
