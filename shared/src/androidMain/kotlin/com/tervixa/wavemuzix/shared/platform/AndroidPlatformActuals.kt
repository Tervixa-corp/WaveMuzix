package com.tervixa.wavemuzix.shared.platform

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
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
import kotlinx.serialization.json.Json
import java.io.File
import java.net.InetSocketAddress
import java.net.Proxy

object AndroidPlatformContext {
    @Volatile
    var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }
}

actual fun currentPlatformTarget(): PlatformTarget = PlatformTarget.ANDROID

actual fun currentPlatformCapabilities(): PlatformCapabilities = PlatformCapabilities(
    target = PlatformTarget.ANDROID,
    supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    supportsNativeGlassBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    supportsAdminPortal = true,
    supportsPushNotifications = true,
    supportsDiscordRpc = false,
    supportsHardwareEq = true,
    supportsDesktopShortcuts = false
)

actual fun currentMotionProfile(): MotionProfile = MotionProfile.EXPRESSIVE

actual fun currentPerformanceTier(): PlatformPerformanceTier {
    val ctx = AndroidPlatformContext.appContext ?: return PlatformPerformanceTier.MID
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    if (am?.isLowRamDevice == true) return PlatformPerformanceTier.LOW
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)
    val totalGb = memInfo.totalMem / (1024L * 1024L * 1024L)
    return when {
        totalGb >= 8L -> PlatformPerformanceTier.HIGH
        totalGb >= 4L -> PlatformPerformanceTier.MID
        else -> PlatformPerformanceTier.LOW
    }
}

actual fun currentEpochMillis(): Long = System.currentTimeMillis()

actual fun createPlatformAudioEngine(): PlatformAudioEngine = object : PlatformAudioEngine {
    private val _state = MutableStateFlow(PlaybackStateSnapshot())
    override val playbackState: StateFlow<PlaybackStateSnapshot> = _state.asStateFlow()

    override fun prepareAndPlay(song: Song, startPositionMs: Long) {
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
    override fun stop() = _state.update { it.copy(isPlaying = false, positionMs = 0L) }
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

actual fun createPlatformPreferences(): PlatformPreferences {
    val ctx = AndroidPlatformContext.appContext
    val prefs = ctx?.getSharedPreferences("wavemuzix_shared_prefs", Context.MODE_PRIVATE)
    val memory = LinkedHashMap<String, Any>()
    return object : PlatformPreferences {
        override fun getString(key: String, defaultValue: String): String =
            prefs?.getString(key, defaultValue) ?: (memory[key] as? String ?: defaultValue)
        override fun putString(key: String, value: String) {
            prefs?.edit()?.putString(key, value)?.apply() ?: run { memory[key] = value }
        }
        override fun getBoolean(key: String, defaultValue: Boolean): Boolean =
            prefs?.getBoolean(key, defaultValue) ?: (memory[key] as? Boolean ?: defaultValue)
        override fun putBoolean(key: String, value: Boolean) {
            prefs?.edit()?.putBoolean(key, value)?.apply() ?: run { memory[key] = value }
        }
        override fun getInt(key: String, defaultValue: Int): Int =
            prefs?.getInt(key, defaultValue) ?: (memory[key] as? Int ?: defaultValue)
        override fun putInt(key: String, value: Int) {
            prefs?.edit()?.putInt(key, value)?.apply() ?: run { memory[key] = value }
        }
        override fun getFloat(key: String, defaultValue: Float): Float =
            prefs?.getFloat(key, defaultValue) ?: (memory[key] as? Float ?: defaultValue)
        override fun putFloat(key: String, value: Float) {
            prefs?.edit()?.putFloat(key, value)?.apply() ?: run { memory[key] = value }
        }
        override fun remove(key: String) {
            prefs?.edit()?.remove(key)?.apply()
            memory.remove(key)
        }
        override fun clear() {
            prefs?.edit()?.clear()?.apply()
            memory.clear()
        }
    }
}

actual fun createPlatformSecureStorage(): PlatformSecureStorage {
    val ctx = AndroidPlatformContext.appContext
    val encryptedPrefs = ctx?.let {
        runCatching {
            val masterKey = MasterKey.Builder(it)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                it,
                "wavemuzix_secure_vault",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrNull()
    }
    // Fail-closed MEMORY_ONLY fallback if Android Keystore is unavailable (never write plaintext XML).
    val memoryFallback = java.util.concurrent.ConcurrentHashMap<String, String>()
    return object : PlatformSecureStorage {
        override val isHardwareBacked: Boolean = encryptedPrefs != null
        override fun getSecret(key: String): String? =
            encryptedPrefs?.getString(key, null) ?: memoryFallback[key]
        override fun putSecret(key: String, value: String) {
            if (encryptedPrefs != null) encryptedPrefs.edit().putString(key, value).apply()
            else memoryFallback[key] = value
        }
        override fun deleteSecret(key: String) {
            encryptedPrefs?.edit()?.remove(key)?.apply()
            memoryFallback.remove(key)
        }
    }
}

actual fun createPlatformStorage(): PlatformStorage = object : PlatformStorage {
    private fun baseDir(): File {
        val ctx = AndroidPlatformContext.appContext
        return (ctx?.filesDir ?: File(System.getProperty("java.io.tmpdir", "/tmp"), "wavemuzix")).apply { mkdirs() }
    }
    override fun appDataDir(): String = baseDir().absolutePath
    override fun cacheDir(): String = (AndroidPlatformContext.appContext?.cacheDir ?: File(baseDir(), "cache")).apply { mkdirs() }.absolutePath
    override fun downloadsDir(): String = File(baseDir(), "downloads").apply { mkdirs() }.absolutePath
    override fun readTextFile(relativePath: String): String? {
        val file = File(baseDir(), relativePath)
        return if (file.exists()) runCatching { file.readText() }.getOrNull() else null
    }
    override fun writeTextFileAtomic(relativePath: String, content: String): Boolean = runCatching {
        val target = File(baseDir(), relativePath)
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(content)
        if (!tmp.renameTo(target)) {
            target.writeText(content)
            tmp.delete()
        }
        true
    }.getOrDefault(false)
    override fun deleteFile(relativePath: String): Boolean = File(baseDir(), relativePath).delete()
}

actual fun createPlatformAuthBridge(): PlatformAuthBridge = object : PlatformAuthBridge {
    private val _user = MutableStateFlow(UserProfile())
    override val currentUser: StateFlow<UserProfile> = _user.asStateFlow()
    override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> = runCatching {
        val profile = UserProfile(uid = "android_${email.hashCode()}", displayName = email.substringBefore("@"), email = email, isSignedIn = true, lastSyncedEpochMs = currentEpochMillis())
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
    override fun showToast(message: String) {
        AndroidPlatformContext.appContext?.let { Toast.makeText(it, message, Toast.LENGTH_SHORT).show() }
    }
    override fun shareText(title: String, text: String) {
        val ctx = AndroidPlatformContext.appContext ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { ctx.startActivity(Intent.createChooser(intent, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
    override fun openExternalUrl(url: String) {
        val ctx = AndroidPlatformContext.appContext ?: return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { ctx.startActivity(intent) }
    }
    override fun romanize(text: String): String = MultiScriptRomanizer.romanize(text)
    override fun logDebug(tag: String, message: String) { Log.d(tag, message) }
    override fun logError(tag: String, message: String, throwable: Throwable?) { Log.e(tag, message, throwable) }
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
    BackHandler(enabled = enabled, onBack = onBack)
}

@Composable
actual fun ApplyPlatformSystemBars(isDarkTheme: Boolean) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDarkTheme
                isAppearanceLightNavigationBars = !isDarkTheme
            }
        }
    }
}

@Composable
actual fun platformDynamicColorScheme(isDarkTheme: Boolean): ColorScheme? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    return if (isDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}
