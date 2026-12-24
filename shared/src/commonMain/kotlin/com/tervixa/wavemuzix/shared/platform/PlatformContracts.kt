package com.tervixa.wavemuzix.shared.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import com.tervixa.wavemuzix.shared.model.AudioFxPreset
import com.tervixa.wavemuzix.shared.model.DohProvider
import com.tervixa.wavemuzix.shared.model.ProxyConfig
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.model.UserProfile
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.StateFlow

enum class PlatformTarget {
    ANDROID,
    IOS,
    MACOS,
    WINDOWS,
    LINUX
}

enum class PlatformPerformanceTier {
    LOW,
    MID,
    HIGH
}

enum class MotionProfile {
    /** Android: full M3 Expressive peer-tab fade+scale & drill-in slide */
    EXPRESSIVE,
    /** iOS: interactive swipe-back friendly transitions */
    IOS_INTERACTIVE_BACK,
    /** Desktop (macOS/Windows/Linux): fast pointer/keyboard transitions */
    DESKTOP_FAST
}

data class PlatformCapabilities(
    val target: PlatformTarget,
    val supportsDynamicColor: Boolean,
    val supportsNativeGlassBlur: Boolean,
    val supportsAdminPortal: Boolean,
    val supportsPushNotifications: Boolean,
    val supportsDiscordRpc: Boolean,
    val supportsHardwareEq: Boolean,
    val supportsDesktopShortcuts: Boolean,
    val appVersionName: String = "2.4.0",
    val appVersionCode: Int = 29
)

data class PlaybackStateSnapshot(
    val currentSong: Song? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 1f,
    val speed: Float = 1f,
    val pitch: Float = 1f,
    val errorMessage: String? = null
)

interface PlatformAudioEngine {
    val playbackState: StateFlow<PlaybackStateSnapshot>
    fun prepareAndPlay(song: Song, startPositionMs: Long = 0L)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun setVolume(volume: Float)
    fun setPlaybackParameters(speed: Float, pitch: Float)
    fun stop()
    fun release()
}

interface PlatformAudioEffects {
    val isSupported: Boolean
    fun applyPreset(preset: AudioFxPreset)
    fun setBandGain(bandIndex: Int, gainDb: Float)
    fun setBassBoost(strength: Float)
    fun setSpatial8D(enabled: Boolean, speedHz: Float)
    fun release()
}

interface PlatformPreferences {
    fun getString(key: String, defaultValue: String = ""): String
    fun putString(key: String, value: String)
    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean
    fun putBoolean(key: String, value: Boolean)
    fun getInt(key: String, defaultValue: Int = 0): Int
    fun putInt(key: String, value: Int)
    fun getFloat(key: String, defaultValue: Float = 0f): Float
    fun putFloat(key: String, value: Float)
    fun remove(key: String)
    fun clear()
}

interface PlatformSecureStorage {
    val isHardwareBacked: Boolean
    fun getSecret(key: String): String?
    fun putSecret(key: String, value: String)
    fun deleteSecret(key: String)
}

interface PlatformStorage {
    fun appDataDir(): String
    fun cacheDir(): String
    fun downloadsDir(): String
    fun readTextFile(relativePath: String): String?
    fun writeTextFileAtomic(relativePath: String, content: String): Boolean
    fun deleteFile(relativePath: String): Boolean
}

interface PlatformAuthBridge {
    val currentUser: StateFlow<UserProfile>
    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile>
    suspend fun signOut(): Result<Unit>
}

interface PlatformCloudSync {
    suspend fun uploadBackupJson(uid: String, payloadJson: String): Result<Long>
    suspend fun downloadBackupJson(uid: String): Result<String?>
}

interface PlatformActions {
    fun showToast(message: String)
    fun shareText(title: String, text: String)
    fun openExternalUrl(url: String)
    fun romanize(text: String): String
    fun logDebug(tag: String, message: String)
    fun logError(tag: String, message: String, throwable: Throwable? = null)
}

expect fun currentPlatformTarget(): PlatformTarget
expect fun currentPlatformCapabilities(): PlatformCapabilities
expect fun currentMotionProfile(): MotionProfile
expect fun currentPerformanceTier(): PlatformPerformanceTier
expect fun currentEpochMillis(): Long

expect fun createPlatformAudioEngine(): PlatformAudioEngine
expect fun createPlatformAudioEffects(): PlatformAudioEffects
expect fun createPlatformPreferences(): PlatformPreferences
expect fun createPlatformSecureStorage(): PlatformSecureStorage
expect fun createPlatformStorage(): PlatformStorage
expect fun createPlatformAuthBridge(): PlatformAuthBridge
expect fun createPlatformCloudSync(): PlatformCloudSync
expect fun createPlatformActions(): PlatformActions
expect fun createPlatformHttpClient(proxyConfig: ProxyConfig, dohProvider: DohProvider): HttpClient

@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

@Composable
expect fun ApplyPlatformSystemBars(isDarkTheme: Boolean)

@Composable
expect fun platformDynamicColorScheme(isDarkTheme: Boolean): ColorScheme?
