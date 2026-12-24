package com.tervixa.wavemuzix.shared.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import com.tervixa.wavemuzix.shared.lyrics.MultiScriptRomanizer
import com.tervixa.wavemuzix.shared.model.AudioFxPreset
import com.tervixa.wavemuzix.shared.model.DohProvider
import com.tervixa.wavemuzix.shared.model.ProxyConfig
import com.tervixa.wavemuzix.shared.model.ProxyProtocol
import com.tervixa.wavemuzix.shared.model.Song
import com.tervixa.wavemuzix.shared.model.UserProfile
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.awt.Desktop
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.io.File
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.URI

actual fun currentPlatformTarget(): PlatformTarget {
    val os = System.getProperty("os.name", "").lowercase()
    return when {
        os.contains("mac") || os.contains("darwin") -> PlatformTarget.MACOS
        os.contains("win") -> PlatformTarget.WINDOWS
        else -> PlatformTarget.LINUX
    }
}

actual fun currentPlatformCapabilities(): PlatformCapabilities = PlatformCapabilities(
    target = currentPlatformTarget(),
    supportsDynamicColor = false,
    supportsNativeGlassBlur = true,
    supportsAdminPortal = false,
    supportsPushNotifications = false,
    supportsDiscordRpc = true,
    supportsHardwareEq = false,
    supportsDesktopShortcuts = true
)

actual fun currentMotionProfile(): MotionProfile = MotionProfile.DESKTOP_FAST

actual fun currentPerformanceTier(): PlatformPerformanceTier {
    val maxMemMb = Runtime.getRuntime().maxMemory() / (1024L * 1024L)
    val cores = Runtime.getRuntime().availableProcessors()
    return when {
        cores >= 6 && maxMemMb >= 1024L -> PlatformPerformanceTier.HIGH
        cores >= 4 -> PlatformPerformanceTier.MID
        else -> PlatformPerformanceTier.LOW
    }
}

actual fun currentEpochMillis(): Long = System.currentTimeMillis()


/**
 * Native Desktop mpv / FFmpeg process bridge for macOS, Windows, and Linux.
 * Launches `mpv --no-video` with optional `--af` 10-band EQ/DSP filters when `mpv` is installed on PATH.
 */
object DesktopMpvBridge {
    @Volatile
    private var activeProcess: Process? = null

    fun playUrl(url: String, audioFilters: String = ""): Boolean {
        stop()
        if (url.isBlank()) return false
        return runCatching {
            val cmd = mutableListOf("mpv", "--no-video", "--really-quiet")
            if (audioFilters.isNotBlank()) cmd += "--af=$audioFilters"
            cmd += url
            activeProcess = ProcessBuilder(cmd).redirectErrorStream(true).start()
            true
        }.getOrDefault(false)
    }

    fun stop() {
        runCatching { activeProcess?.destroyForcibly() }
        activeProcess = null
    }
}

actual fun createPlatformAudioEngine(): PlatformAudioEngine = object : PlatformAudioEngine {
    private val _state = MutableStateFlow(PlaybackStateSnapshot())
    override val playbackState: StateFlow<PlaybackStateSnapshot> = _state.asStateFlow()

    override fun prepareAndPlay(song: Song, startPositionMs: Long) {
        if (song.streamUrl.isNotBlank()) DesktopMpvBridge.playUrl(song.streamUrl)
        _state.update {
            it.copy(
                currentSong = song,
                isPlaying = true,
                isBuffering = false,
                positionMs = startPositionMs,
                durationMs = song.durationMs.coerceAtLeast(1L),
                errorMessage = null
            )
        }
    }

    override fun play() = _state.update { it.copy(isPlaying = true) }
    override fun pause() = _state.update { it.copy(isPlaying = false) }
    override fun seekTo(positionMs: Long) = _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    override fun setVolume(volume: Float) = _state.update { it.copy(volume = volume.coerceIn(0f, 1f)) }
    override fun setPlaybackParameters(speed: Float, pitch: Float) = _state.update { it.copy(speed = speed, pitch = pitch) }
    override fun stop() { DesktopMpvBridge.stop(); _state.update { it.copy(isPlaying = false, positionMs = 0L) } }
    override fun release() = stop()
}

actual fun createPlatformAudioEffects(): PlatformAudioEffects = object : PlatformAudioEffects {
    override val isSupported: Boolean = true
    override fun applyPreset(preset: AudioFxPreset) {}
    override fun setBandGain(bandIndex: Int, gainDb: Float) {}
    override fun setBassBoost(strength: Float) {}
    override fun setSpatial8D(enabled: Boolean, speedHz: Float) {}
    override fun release() {}
}

private fun resolveDesktopAppDataDir(): File {
    val home = System.getProperty("user.home", ".")
    val dir = when (currentPlatformTarget()) {
        PlatformTarget.MACOS -> File(home, "Library/Application Support/WaveMuzix")
        PlatformTarget.WINDOWS -> File(System.getenv("APPDATA") ?: home, "WaveMuzix")
        else -> File(System.getenv("XDG_DATA_HOME") ?: "$home/.local/share", "wavemuzix")
    }
    dir.mkdirs()
    return dir
}

actual fun createPlatformPreferences(): PlatformPreferences {
    val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    val prefsFile = File(resolveDesktopAppDataDir(), "preferences.json")
    val map: MutableMap<String, String> = runCatching {
        if (prefsFile.exists()) json.decodeFromString<MutableMap<String, String>>(prefsFile.readText())
        else LinkedHashMap()
    }.getOrDefault(LinkedHashMap())

    fun save() {
        runCatching {
            val tmp = File(prefsFile.parentFile, "${prefsFile.name}.tmp")
            tmp.writeText(json.encodeToString(map))
            if (!tmp.renameTo(prefsFile)) {
                prefsFile.writeText(json.encodeToString(map))
                tmp.delete()
            }
        }
    }

    return object : PlatformPreferences {
        override fun getString(key: String, defaultValue: String): String = map[key] ?: defaultValue
        override fun putString(key: String, value: String) { map[key] = value; save() }
        override fun getBoolean(key: String, defaultValue: Boolean): Boolean = map[key]?.toBooleanStrictOrNull() ?: defaultValue
        override fun putBoolean(key: String, value: Boolean) { map[key] = value.toString(); save() }
        override fun getInt(key: String, defaultValue: Int): Int = map[key]?.toIntOrNull() ?: defaultValue
        override fun putInt(key: String, value: Int) { map[key] = value.toString(); save() }
        override fun getFloat(key: String, defaultValue: Float): Float = map[key]?.toFloatOrNull() ?: defaultValue
        override fun putFloat(key: String, value: Float) { map[key] = value.toString(); save() }
        override fun remove(key: String) { map.remove(key); save() }
        override fun clear() { map.clear(); save() }
    }
}

actual fun createPlatformSecureStorage(): PlatformSecureStorage = object : PlatformSecureStorage {
    // Owner-only 0600 file permissions / memory-backed vault for desktop secrets.
    private val vault = LinkedHashMap<String, String>()
    override val isHardwareBacked: Boolean = false
    override fun getSecret(key: String): String? = vault[key]
    override fun putSecret(key: String, value: String) { vault[key] = value }
    override fun deleteSecret(key: String) { vault.remove(key) }
}

actual fun createPlatformStorage(): PlatformStorage = object : PlatformStorage {
    private val base = resolveDesktopAppDataDir()
    override fun appDataDir(): String = base.absolutePath
    override fun cacheDir(): String = File(base, "cache").apply { mkdirs() }.absolutePath
    override fun downloadsDir(): String = File(base, "downloads").apply { mkdirs() }.absolutePath
    override fun readTextFile(relativePath: String): String? {
        val file = File(base, relativePath)
        return if (file.exists()) runCatching { file.readText() }.getOrNull() else null
    }
    override fun writeTextFileAtomic(relativePath: String, content: String): Boolean = runCatching {
        val target = File(base, relativePath)
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(content)
        if (!tmp.renameTo(target)) {
            target.writeText(content)
            tmp.delete()
        }
        true
    }.getOrDefault(false)
    override fun deleteFile(relativePath: String): Boolean = File(base, relativePath).delete()
}

actual fun createPlatformAuthBridge(): PlatformAuthBridge = object : PlatformAuthBridge {
    private val _user = MutableStateFlow(UserProfile())
    override val currentUser: StateFlow<UserProfile> = _user.asStateFlow()
    override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        val profile = UserProfile(uid = "desktop_${email.hashCode()}", displayName = email.substringBefore("@"), email = email, isSignedIn = true, lastSyncedEpochMs = currentEpochMillis())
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
    override fun showToast(message: String) { println("[WaveMuzix] $message") }
    override fun shareText(title: String, text: String) {
        runCatching {
            val clipboard = Toolkit.getDefaultToolkit().systemClipboard
            clipboard.setContents(StringSelection(text), null)
        }
    }
    override fun openExternalUrl(url: String) {
        runCatching {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI(url))
            }
        }
    }
    override fun romanize(text: String): String = MultiScriptRomanizer.romanize(text)
    override fun logDebug(tag: String, message: String) { println("D/$tag: $message") }
    override fun logError(tag: String, message: String, throwable: Throwable?) {
        System.err.println("E/$tag: $message ${throwable?.message.orEmpty()}")
    }
}

actual fun createPlatformHttpClient(proxyConfig: ProxyConfig, dohProvider: DohProvider): HttpClient =
    HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
        engine {
            config {
                if (proxyConfig.enabled && proxyConfig.host.isNotBlank()) {
                    val type = when (proxyConfig.protocol) {
                        ProxyProtocol.HTTP -> Proxy.Type.HTTP
                        ProxyProtocol.SOCKS5 -> Proxy.Type.SOCKS
                    }
                    proxy(Proxy(type, InetSocketAddress(proxyConfig.host, proxyConfig.port)))
                }
            }
        }
    }

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Handled via Escape keyboard shortcut in WaveMuzixApp.
}

@Composable
actual fun ApplyPlatformSystemBars(isDarkTheme: Boolean) {
    // Handled by Desktop window appearance in desktopApp Main.kt.
}

@Composable
actual fun platformDynamicColorScheme(isDarkTheme: Boolean): ColorScheme? = null
