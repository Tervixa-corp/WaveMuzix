package com.tervixa.wavemuzix.shared.model

import kotlinx.serialization.Serializable

@Serializable
data class Song(
    val videoId: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val thumbnailUrl: String = "",
    val durationMs: Long = 0L,
    val streamUrl: String = "",
    val isVideo: Boolean = false,
    val isLocal: Boolean = false,
    val localPath: String? = null,
    val playCount: Int = 0,
    val addedAtEpochMs: Long = 0L
)

@Serializable
data class PlaylistItem(
    val id: String,
    val title: String,
    val description: String = "",
    val thumbnailUrl: String = "",
    val songIds: List<String> = emptyList(),
    val isPinned: Boolean = false,
    val updatedAtEpochMs: Long = 0L
)

@Serializable
data class ArtistItem(
    val id: String,
    val name: String,
    val thumbnailUrl: String = "",
    val subscriberCount: String = ""
)

@Serializable
data class LyricsLine(
    val timestampMs: Long,
    val text: String,
    val romanized: String? = null,
    val translated: String? = null
)

@Serializable
data class EqualizerBand(
    val frequencyHz: Int,
    val label: String,
    val gainDb: Float = 0f
)

@Serializable
data class AudioFxPreset(
    val id: String,
    val name: String,
    val bandsDb: List<Float>,
    val bassBoostStrength: Float = 0f,
    val reverbPreset: Int = 0,
    val spatial8DEnabled: Boolean = false,
    val spatial8DSpeedHz: Float = 0.15f
)

@Serializable
enum class CrossfadeCurve {
    EQUAL_POWER,
    S_CURVE,
    LINEAR
}

@Serializable
enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

@Serializable
enum class AiProvider(val displayName: String, val defaultModel: String, val defaultBaseUrl: String) {
    GEMINI("Gemini", "gemini-2.5-flash", "https://generativelanguage.googleapis.com/v1beta"),
    OPENAI("OpenAI", "gpt-4o-mini", "https://api.openai.com/v1"),
    OPENROUTER("OpenRouter", "google/gemini-2.5-flash", "https://openrouter.ai/api/v1"),
    GROQ("Groq", "llama-3.3-70b-versatile", "https://api.groq.com/openai/v1"),
    CUSTOM("Custom OpenAI-Compatible", "custom-model", "https://api.example.com/v1")
}

@Serializable
data class AiProviderConfig(
    val provider: AiProvider = AiProvider.GEMINI,
    val model: String = provider.defaultModel,
    val baseUrl: String = provider.defaultBaseUrl,
    val enabled: Boolean = false
)

@Serializable
data class ProxyConfig(
    val enabled: Boolean = false,
    val host: String = "",
    val port: Int = 8080,
    val protocol: ProxyProtocol = ProxyProtocol.HTTP
)

@Serializable
enum class ProxyProtocol {
    HTTP,
    SOCKS5
}

@Serializable
enum class DohProvider(val displayName: String, val endpoint: String) {
    DISABLED("System DNS", ""),
    CLOUDFLARE("Cloudflare DoH", "https://cloudflare-dns.com/dns-query"),
    GOOGLE("Google DoH", "https://dns.google/resolve"),
    QUAD9("Quad9 DoH", "https://dns.quad9.net:5053/dns-query")
}

@Serializable
data class UserProfile(
    val uid: String = "",
    val displayName: String = "Guest Listener",
    val email: String = "",
    val photoUrl: String = "",
    val isSignedIn: Boolean = false,
    val lastSyncedEpochMs: Long = 0L
)

@Serializable
data class UpdateReleaseInfo(
    val versionName: String,
    val versionCode: Int,
    val changelog: String,
    val downloadUrl: String,
    val isMandatory: Boolean = false
)

@Serializable
data class LocalLibrarySnapshot(
    val schemaVersion: Int = 2,
    val favorites: List<Song> = emptyList(),
    val downloads: List<Song> = emptyList(),
    val history: List<Song> = emptyList(),
    val playlists: List<PlaylistItem> = emptyList(),
    val customLyrics: Map<String, String> = emptyMap(),
    val exportedAtEpochMs: Long = 0L
)
