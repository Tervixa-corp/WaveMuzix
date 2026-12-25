package com.tervixa.wavemuzix.shared.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import com.tervixa.wavemuzix.shared.lyrics.MultiScriptRomanizer
import com.tervixa.wavemuzix.shared.model.AudioFxPreset
import com.tervixa.wavemuzix.shared.model.DohProvider
import com.tervixa.wavemuzix.shared.model.ProxyConfig
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.model.UserProfile
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import platform.AVFAudio.*
import platform.AVFoundation.*
import platform.AVFoundation.addPeriodicTimeObserverForInterval
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.rate
import platform.AVFoundation.seekToTime
import platform.AVFoundation.removeTimeObserver
import platform.AVFoundation.playbackLikelyToKeepUp
import platform.AVFoundation.playbackBufferEmpty
import platform.AVFoundation.status
import platform.AVFoundation.audioTimePitchAlgorithm
import platform.CoreMedia.*
import platform.Foundation.NSDate
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSLog
import platform.Foundation.NSProcessInfo
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDefaults
import platform.Foundation.NSUserDomainMask
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.writeToFile
import platform.UIKit.UIApplication

actual fun currentPlatformTarget(): PlatformTarget = PlatformTarget.IOS

actual fun currentPlatformCapabilities(): PlatformCapabilities = PlatformCapabilities(
    target = PlatformTarget.IOS,
    supportsDynamicColor = false,
    supportsNativeGlassBlur = true,
    supportsAdminPortal = false,
    supportsPushNotifications = false,
    supportsDiscordRpc = false,
    supportsHardwareEq = true,
    supportsDesktopShortcuts = false
)

actual fun currentMotionProfile(): MotionProfile = MotionProfile.IOS_INTERACTIVE_BACK

actual fun currentPerformanceTier(): PlatformPerformanceTier {
    val memGb = NSProcessInfo.processInfo.physicalMemory / (1024UL * 1024UL * 1024UL)
    return when {
        memGb >= 6UL -> PlatformPerformanceTier.HIGH
        memGb >= 3UL -> PlatformPerformanceTier.MID
        else -> PlatformPerformanceTier.LOW
    }
}

actual fun currentEpochMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()

@OptIn(ExperimentalForeignApi::class)
internal var currentAudioTapState: IosAudioTapState? = null

@OptIn(ExperimentalForeignApi::class)
actual fun createPlatformAudioEngine(): PlatformAudioEngine = object : PlatformAudioEngine {
    private val player = AVPlayer()
    private val _state = MutableStateFlow(PlaybackStateSnapshot())
    override val playbackState: StateFlow<PlaybackStateSnapshot> = _state.asStateFlow()

    private val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default)
    private val tapState = IosAudioTapState(scope, MutableStateFlow(1f), MutableStateFlow(false))
    private var timeObserver: Any? = null
    private var currentSpeed: Float = 1f

    init {
        currentAudioTapState = tapState
        runCatching {
            val session = AVAudioSession.sharedInstance()
            session.setCategory(AVAudioSessionCategoryPlayback, error = null)
            session.setActive(true, error = null)
        }
        installTimeObserver()
    }

    private fun installTimeObserver() {
        val interval = CMTimeMakeWithSeconds(0.25, 600)
        timeObserver = player.addPeriodicTimeObserverForInterval(interval, queue = null) { time ->
            runCatching {
                val posMs = (CMTimeGetSeconds(time) * 1000.0).toLong().coerceAtLeast(0L)
                val item = player.currentItem
                val durSec = item?.duration?.let { CMTimeGetSeconds(it) } ?: 0.0
                val durMs = if (durSec.isFinite() && durSec > 0.0) (durSec * 1000.0).toLong() else null
                val isBuffering = item?.let { !it.playbackLikelyToKeepUp && it.playbackBufferEmpty } ?: false
                _state.update { snap ->
                    snap.copy(
                        positionMs = posMs,
                        durationMs = durMs ?: snap.durationMs,
                        isBuffering = isBuffering,
                        isPlaying = player.rate != 0f
                    )
                }
            }
        }
    }

    override fun prepareAndPlay(song: Song, startPositionMs: Long) {
        if (song.streamUrl.isNotBlank()) {
            NSURL.URLWithString(song.streamUrl)?.let { url ->
                val item = AVPlayerItem(uRL = url)
                tapState.pitchAvailable.value = false
                val asset = NSURL.URLWithString(song.streamUrl)?.let { AVURLAsset(uRL = it, options = null) }
                val finish: () -> Unit = {
                    player.replaceCurrentItemWithPlayerItem(item)
                    if (startPositionMs > 0L) {
                        player.seekToTime(CMTimeMakeWithSeconds(startPositionMs / 1000.0, 600))
                    }
                    player.rate = currentSpeed
                    player.play()
                }
                if (asset != null) {
                    installIosAudioProcessingTap(scope, asset, item, tapState) { ready ->
                        tapState.pitchAvailable.value = ready
                        finish()
                    }
                } else {
                    finish()
                }
            }
        }
        _state.update {
            it.copy(
                currentSong = song,
                isPlaying = true,
                isBuffering = true,
                positionMs = startPositionMs,
                durationMs = song.durationMs.coerceAtLeast(1L),
                speed = currentSpeed,
                pitch = tapState.pitch.value,
                errorMessage = null
            )
        }
    }

    override fun play() {
        player.rate = currentSpeed
        player.play()
        _state.update { it.copy(isPlaying = true) }
    }

    override fun pause() {
        player.pause()
        _state.update { it.copy(isPlaying = false) }
    }

    override fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceAtLeast(0L)
        player.seekToTime(CMTimeMakeWithSeconds(clamped / 1000.0, 600))
        _state.update { it.copy(positionMs = clamped) }
    }

    override fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        player.volume = clamped
        _state.update { it.copy(volume = clamped) }
    }

    override fun setPlaybackParameters(speed: Float, pitch: Float) {
        val s = speed.coerceIn(0.25f, 4f)
        val p = pitch.coerceIn(0.25f, 4f)
        currentSpeed = s
        tapState.pitch.value = p
        if (player.rate != 0f) player.rate = s
        _state.update { it.copy(speed = s, pitch = p) }
    }

    override fun stop() {
        player.pause()
        player.seekToTime(CMTimeMakeWithSeconds(0.0, 600))
        _state.update { it.copy(isPlaying = false, positionMs = 0L) }
    }

    override fun release() {
        timeObserver?.let { player.removeTimeObserver(it) }
        timeObserver = null
        stop()
    }
}

actual fun createPlatformAudioEffects(): PlatformAudioEffects = object : PlatformAudioEffects {
    override val isSupported: Boolean = true

    override fun applyPreset(preset: AudioFxPreset) {
        val st = currentAudioTapState ?: return
        val bands = preset.bandsDb
        for (i in 0 until 10) {
            val srcIdx = if (bands.isNotEmpty()) (i * (bands.size - 1)) / 9 else 0
            st.bandGains[i] = bands.getOrElse(srcIdx) { 0f }
        }
        st.bassBoost = preset.bassBoostStrength
        st.spatialEnabled = preset.spatial8DEnabled
        st.spatialSpeedHz = preset.spatial8DSpeedHz
    }

    override fun setBandGain(bandIndex: Int, gainDb: Float) {
        val st = currentAudioTapState ?: return
        if (bandIndex !in st.bandGains.indices) return
        st.bandGains[bandIndex] = gainDb.coerceIn(-12f, 12f)
    }

    override fun setBassBoost(strength: Float) {
        val st = currentAudioTapState ?: return
        st.bassBoost = strength.coerceIn(0f, 1f)
    }

    override fun setSpatial8D(enabled: Boolean, speedHz: Float) {
        val st = currentAudioTapState ?: return
        st.spatialEnabled = enabled
        st.spatialSpeedHz = speedHz.coerceIn(0.05f, 1f)
    }

    override fun release() {
        val st = currentAudioTapState ?: return
        for (i in st.bandGains.indices) st.bandGains[i] = 0f
        st.bassBoost = 0f
        st.spatialEnabled = false
    }
}

private const val IOS_APP_GROUP_ID = "group.com.tervixa.wavemuzix"

actual fun createPlatformPreferences(): PlatformPreferences {
    val defaults = NSUserDefaults(suiteName = IOS_APP_GROUP_ID) ?: NSUserDefaults.standardUserDefaults
    return object : PlatformPreferences {
        override fun getString(key: String, defaultValue: String): String =
            defaults.stringForKey(key) ?: defaultValue
        override fun putString(key: String, value: String) = defaults.setObject(value, forKey = key)
        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            if (defaults.objectForKey(key) != null) defaults.boolForKey(key) else defaultValue
        override fun putBoolean(key: String, value: Boolean) = defaults.setBool(value, forKey = key)
        override fun getInt(key: String, defaultValue: Int): Int =
            if (defaults.objectForKey(key) != null) defaults.integerForKey(key).toInt() else defaultValue
        override fun putInt(key: String, value: Int) = defaults.setInteger(value.toLong(), forKey = key)
        override fun getFloat(key: String, defaultValue: Float): Float =
            if (defaults.objectForKey(key) != null) defaults.floatForKey(key) else defaultValue
        override fun putFloat(key: String, value: Float) = defaults.setFloat(value, forKey = key)
        override fun remove(key: String) = defaults.removeObjectForKey(key)
        override fun clear() {}
    }
}

actual fun createPlatformSecureStorage(): PlatformSecureStorage = object : PlatformSecureStorage {

    private val memoryVault = LinkedHashMap<String, String>()
    override val isHardwareBacked: Boolean = false
    override fun getSecret(key: String): String? = memoryVault[key]
    override fun putSecret(key: String, value: String) { memoryVault[key] = value }
    override fun deleteSecret(key: String) { memoryVault.remove(key) }
}

@OptIn(ExperimentalForeignApi::class)
actual fun createPlatformStorage(): PlatformStorage = object : PlatformStorage {
    private val docsDir: String
        get() = (NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).firstOrNull() as? String) ?: "/tmp"

    override fun appDataDir(): String = docsDir
    override fun cacheDir(): String = "$docsDir/cache"
    override fun downloadsDir(): String = "$docsDir/downloads"

    override fun readTextFile(relativePath: String): String? {
        val fullPath = "$docsDir/$relativePath"
        return runCatching {
            NSString.stringWithContentsOfFile(fullPath, encoding = NSUTF8StringEncoding, error = null)
        }.getOrNull()
    }

    override fun writeTextFileAtomic(relativePath: String, content: String): Boolean = runCatching {
        val fullPath = "$docsDir/$relativePath"
        @Suppress("CAST_NEVER_SUCCEEDS")
        (content as NSString).writeToFile(fullPath, atomically = true, encoding = NSUTF8StringEncoding, error = null)
    }.getOrDefault(false)

    override fun deleteFile(relativePath: String): Boolean = runCatching {
        NSFileManager.defaultManager.removeItemAtPath("$docsDir/$relativePath", error = null)
    }.getOrDefault(false)
}

actual fun createPlatformAuthBridge(): PlatformAuthBridge = object : PlatformAuthBridge {
    private val _user = MutableStateFlow(UserProfile())
    override val currentUser: StateFlow<UserProfile> = _user.asStateFlow()
    override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        val profile = UserProfile(uid = "ios_${email.hashCode()}", displayName = email.substringBefore("@"), email = email, isSignedIn = true, lastSyncedEpochMs = currentEpochMillis())
        _user.value = profile
        profile
    }
    override suspend fun signOut(): Result<Unit> = runCatching { _user.value = UserProfile() }
}

actual fun createPlatformCloudSync(): PlatformCloudSync = object : PlatformCloudSync {
    private val localMirror = createPlatformStorage()
    override suspend fun uploadBackupJson(uid: String, payloadJson: String): Result<Long> = runCatching {
        localMirror.writeTextFileAtomic("cloud_backup_$uid.json", payloadJson)
        currentEpochMillis()
    }
    override suspend fun downloadBackupJson(uid: String): Result<String?> = runCatching {
        localMirror.readTextFile("cloud_backup_$uid.json")
    }
}

actual fun createPlatformActions(): PlatformActions = object : PlatformActions {
    override fun showToast(message: String) { NSLog("WaveMuzix: %@", message) }
    override fun shareText(title: String, text: String) { NSLog("WaveMuzix Share [%@]: %@", title, text) }
    override fun openExternalUrl(url: String) {
        NSURL.URLWithString(url)?.let { UIApplication.sharedApplication.openURL(it) }
    }
    override fun romanize(text: String): String = MultiScriptRomanizer.romanize(text)
    override fun logDebug(tag: String, message: String) { NSLog("[%@] %@", tag, message) }
    override fun logError(tag: String, message: String, throwable: Throwable?) {
        NSLog("[%@] ERROR: %@ (%@)", tag, message, throwable?.message ?: "")
    }
}

actual fun createPlatformHttpClient(proxyConfig: ProxyConfig, dohProvider: DohProvider): HttpClient =
    HttpClient(Darwin) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {

}

@Composable
actual fun ApplyPlatformSystemBars(isDarkTheme: Boolean) {

}

@Composable
actual fun platformDynamicColorScheme(isDarkTheme: Boolean): ColorScheme? = null
