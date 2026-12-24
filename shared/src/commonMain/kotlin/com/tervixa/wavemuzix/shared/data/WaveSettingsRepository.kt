package com.tervixa.wavemuzix.shared.data

import com.tervixa.wavemuzix.shared.model.AiProvider
import com.tervixa.wavemuzix.shared.model.AiProviderConfig
import com.tervixa.wavemuzix.shared.model.CrossfadeCurve
import com.tervixa.wavemuzix.shared.model.DohProvider
import com.tervixa.wavemuzix.shared.model.ProxyConfig
import com.tervixa.wavemuzix.shared.model.ProxyProtocol
import com.tervixa.wavemuzix.shared.platform.PlatformPreferences
import com.tervixa.wavemuzix.shared.platform.PlatformSecureStorage
import com.tervixa.wavemuzix.shared.platform.createPlatformPreferences
import com.tervixa.wavemuzix.shared.platform.createPlatformSecureStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    AMOLED
}

enum class TextSizeScale(val label: String, val multiplier: Float) {
    SMALL("Small", 0.9f),
    DEFAULT("Default", 1.0f),
    LARGE("Large", 1.15f)
}

enum class PlayerVisualStyle(val label: String) {
    CLASSIC("Classic"),
    MATERIAL_3_EXPRESSIVE("M3 Expressive"),
    APPLE_MUSIC("Apple Music")
}

enum class AudioQualityPreset(val label: String, val targetBitrateKbps: Int) {
    DATA_SAVER("Data Saver (96 kbps)", 96),
    STANDARD("Balanced (160 kbps)", 160),
    HIGH("Hi-Res OPUS (256 kbps)", 256),
    LOSSLESS("Lossless / Max", 320)
}

data class WaveSettingsState(
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val useDynamicColor: Boolean = true,
    val enableGlassEffects: Boolean = true,
    val disableHeavyAnimations: Boolean = false,
    val useWaveformSeekbar: Boolean = true,
    val textSizeScale: TextSizeScale = TextSizeScale.DEFAULT,
    val scrollLongTitles: Boolean = true,
    val playerVisualStyle: PlayerVisualStyle = PlayerVisualStyle.MATERIAL_3_EXPRESSIVE,
    val animatedAlbumArt: Boolean = true,
    val audioQuality: AudioQualityPreset = AudioQualityPreset.HIGH,
    val crossfadeEnabled: Boolean = false,
    val crossfadeDurationSec: Int = 5,
    val crossfadeCurve: CrossfadeCurve = CrossfadeCurve.EQUAL_POWER,
    val autoMixEnabled: Boolean = false,
    val gaplessPlayback: Boolean = true,
    val normalizeAudio: Boolean = true,
    val skipSilence: Boolean = false,
    val lyricsFontScale: Float = 1.0f,
    val showRomanizedLyrics: Boolean = false,
    val aiConfig: AiProviderConfig = AiProviderConfig(),
    val proxyConfig: ProxyConfig = ProxyConfig(),
    val dohProvider: DohProvider = DohProvider.DISABLED,
    val discordRpcEnabled: Boolean = false,
    val lastFmScrobbleEnabled: Boolean = false
)

/**
 * Single-source-of-truth reactive settings store across Android, iOS, macOS, Windows, and Linux.
 * Eliminates the legacy Android-only `reactive*` mutableState desync by emitting every mutation
 * atomically via [StateFlow] while persisting to [PlatformPreferences] and [PlatformSecureStorage].
 */
class WaveSettingsRepository(
    private val prefs: PlatformPreferences = createPlatformPreferences(),
    private val secureStorage: PlatformSecureStorage = createPlatformSecureStorage()
) {
    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<WaveSettingsState> = _state.asStateFlow()

    private fun loadInitialState(): WaveSettingsState {
        val theme = AppThemeMode.entries.getOrElse(prefs.getInt(KEY_THEME_MODE, 0)) { AppThemeMode.SYSTEM }
        val quality = AudioQualityPreset.entries.getOrElse(prefs.getInt(KEY_AUDIO_QUALITY, 2)) { AudioQualityPreset.HIGH }
        val curve = CrossfadeCurve.entries.getOrElse(prefs.getInt(KEY_CROSSFADE_CURVE, 0)) { CrossfadeCurve.EQUAL_POWER }
        val aiProvider = AiProvider.entries.getOrElse(prefs.getInt(KEY_AI_PROVIDER, 0)) { AiProvider.GEMINI }
        val doh = DohProvider.entries.getOrElse(prefs.getInt(KEY_DOH_PROVIDER, 0)) { DohProvider.DISABLED }
        val proxyProto = ProxyProtocol.entries.getOrElse(prefs.getInt(KEY_PROXY_PROTOCOL, 0)) { ProxyProtocol.HTTP }

        return WaveSettingsState(
            themeMode = theme,
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
            enableGlassEffects = prefs.getBoolean(KEY_GLASS_EFFECTS, true),
            disableHeavyAnimations = prefs.getBoolean(KEY_DISABLE_HEAVY_ANIM, false),
            useWaveformSeekbar = prefs.getBoolean(KEY_WAVEFORM_SEEKBAR, true),
            audioQuality = quality,
            crossfadeEnabled = prefs.getBoolean(KEY_CROSSFADE_ENABLED, false),
            crossfadeDurationSec = prefs.getInt(KEY_CROSSFADE_DURATION, 5).coerceIn(1, 12),
            crossfadeCurve = curve,
            autoMixEnabled = prefs.getBoolean(KEY_AUTOMIX_ENABLED, false),
            gaplessPlayback = prefs.getBoolean(KEY_GAPLESS, true),
            normalizeAudio = prefs.getBoolean(KEY_NORMALIZE_AUDIO, true),
            skipSilence = prefs.getBoolean(KEY_SKIP_SILENCE, false),
            lyricsFontScale = prefs.getFloat(KEY_LYRICS_FONT_SCALE, 1.0f).coerceIn(0.8f, 1.6f),
            showRomanizedLyrics = prefs.getBoolean(KEY_ROMANIZED_LYRICS, false),
            aiConfig = AiProviderConfig(
                provider = aiProvider,
                model = prefs.getString(KEY_AI_MODEL, aiProvider.defaultModel).ifBlank { aiProvider.defaultModel },
                baseUrl = prefs.getString(KEY_AI_BASE_URL, aiProvider.defaultBaseUrl).ifBlank { aiProvider.defaultBaseUrl },
                enabled = prefs.getBoolean(KEY_AI_ENABLED, false)
            ),
            proxyConfig = ProxyConfig(
                enabled = prefs.getBoolean(KEY_PROXY_ENABLED, false),
                host = prefs.getString(KEY_PROXY_HOST, ""),
                port = prefs.getInt(KEY_PROXY_PORT, 8080).coerceIn(1, 65535),
                protocol = proxyProto
            ),
            dohProvider = doh,
            discordRpcEnabled = prefs.getBoolean(KEY_DISCORD_RPC, false),
            lastFmScrobbleEnabled = prefs.getBoolean(KEY_LASTFM_SCROBBLE, false)
        )
    }

    fun updateThemeMode(mode: AppThemeMode) {
        prefs.putInt(KEY_THEME_MODE, mode.ordinal)
        _state.update { it.copy(themeMode = mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.putBoolean(KEY_DYNAMIC_COLOR, enabled)
        _state.update { it.copy(useDynamicColor = enabled) }
    }

    fun setGlassEffects(enabled: Boolean) {
        prefs.putBoolean(KEY_GLASS_EFFECTS, enabled)
        _state.update { it.copy(enableGlassEffects = enabled) }
    }

    fun setDisableHeavyAnimations(disabled: Boolean) {
        prefs.putBoolean(KEY_DISABLE_HEAVY_ANIM, disabled)
        _state.update { it.copy(disableHeavyAnimations = disabled) }
    }

    fun setUseWaveformSeekbar(enabled: Boolean) {
        prefs.putBoolean(KEY_WAVEFORM_SEEKBAR, enabled)
        _state.update { it.copy(useWaveformSeekbar = enabled) }
    }

    fun setAudioQuality(preset: AudioQualityPreset) {
        prefs.putInt(KEY_AUDIO_QUALITY, preset.ordinal)
        _state.update { it.copy(audioQuality = preset) }
    }

    fun setCrossfade(enabled: Boolean, durationSec: Int = _state.value.crossfadeDurationSec, curve: CrossfadeCurve = _state.value.crossfadeCurve) {
        val clamped = durationSec.coerceIn(1, 12)
        prefs.putBoolean(KEY_CROSSFADE_ENABLED, enabled)
        prefs.putInt(KEY_CROSSFADE_DURATION, clamped)
        prefs.putInt(KEY_CROSSFADE_CURVE, curve.ordinal)
        _state.update {
            it.copy(crossfadeEnabled = enabled, crossfadeDurationSec = clamped, crossfadeCurve = curve)
        }
    }

    fun setAutoMix(enabled: Boolean) {
        prefs.putBoolean(KEY_AUTOMIX_ENABLED, enabled)
        _state.update { it.copy(autoMixEnabled = enabled) }
    }

    fun setDohProvider(provider: DohProvider) {
        prefs.putInt(KEY_DOH_PROVIDER, provider.ordinal)
        _state.update { it.copy(dohProvider = provider) }
    }

    fun setProxyConfig(config: ProxyConfig) {
        val clampedPort = config.port.coerceIn(1, 65535)
        prefs.putBoolean(KEY_PROXY_ENABLED, config.enabled)
        prefs.putString(KEY_PROXY_HOST, config.host.trim())
        prefs.putInt(KEY_PROXY_PORT, clampedPort)
        prefs.putInt(KEY_PROXY_PROTOCOL, config.protocol.ordinal)
        _state.update { it.copy(proxyConfig = config.copy(host = config.host.trim(), port = clampedPort)) }
    }

    fun setAiConfig(config: AiProviderConfig, apiKey: String? = null) {
        prefs.putInt(KEY_AI_PROVIDER, config.provider.ordinal)
        prefs.putString(KEY_AI_MODEL, config.model.trim())
        prefs.putString(KEY_AI_BASE_URL, config.baseUrl.trim())
        prefs.putBoolean(KEY_AI_ENABLED, config.enabled)
        if (apiKey != null) {
            if (apiKey.isBlank()) secureStorage.deleteSecret(SECRET_AI_API_KEY)
            else secureStorage.putSecret(SECRET_AI_API_KEY, apiKey.trim())
        }
        _state.update { it.copy(aiConfig = config) }
    }

    fun getAiApiKey(): String? = secureStorage.getSecret(SECRET_AI_API_KEY)

    fun setTextSizeScale(scale: TextSizeScale) {
        prefs.putInt("wave_text_size_scale", scale.ordinal)
        _state.update { it.copy(textSizeScale = scale) }
    }

    fun setScrollLongTitles(enabled: Boolean) {
        prefs.putBoolean("wave_scroll_long_titles", enabled)
        _state.update { it.copy(scrollLongTitles = enabled) }
    }

    fun setPlayerVisualStyle(style: PlayerVisualStyle) {
        prefs.putInt("wave_player_visual_style", style.ordinal)
        _state.update { it.copy(playerVisualStyle = style) }
    }

    fun setAnimatedAlbumArt(enabled: Boolean) {
        prefs.putBoolean("wave_animated_album_art", enabled)
        _state.update { it.copy(animatedAlbumArt = enabled) }
    }

    fun setDiscordRpcEnabled(enabled: Boolean) {
        prefs.putBoolean(KEY_DISCORD_RPC, enabled)
        _state.update { it.copy(discordRpcEnabled = enabled) }
    }

    companion object {
        private const val KEY_THEME_MODE = "wave_theme_mode"
        private const val KEY_DYNAMIC_COLOR = "wave_dynamic_color"
        private const val KEY_GLASS_EFFECTS = "wave_glass_effects"
        private const val KEY_DISABLE_HEAVY_ANIM = "wave_disable_heavy_anim"
        private const val KEY_WAVEFORM_SEEKBAR = "wave_waveform_seekbar"
        private const val KEY_AUDIO_QUALITY = "wave_audio_quality"
        private const val KEY_CROSSFADE_ENABLED = "wave_crossfade_enabled"
        private const val KEY_CROSSFADE_DURATION = "wave_crossfade_duration"
        private const val KEY_CROSSFADE_CURVE = "wave_crossfade_curve"
        private const val KEY_AUTOMIX_ENABLED = "wave_automix_enabled"
        private const val KEY_GAPLESS = "wave_gapless"
        private const val KEY_NORMALIZE_AUDIO = "wave_normalize_audio"
        private const val KEY_SKIP_SILENCE = "wave_skip_silence"
        private const val KEY_LYRICS_FONT_SCALE = "wave_lyrics_font_scale"
        private const val KEY_ROMANIZED_LYRICS = "wave_romanized_lyrics"
        private const val KEY_AI_PROVIDER = "wave_ai_provider"
        private const val KEY_AI_MODEL = "wave_ai_model"
        private const val KEY_AI_BASE_URL = "wave_ai_base_url"
        private const val KEY_AI_ENABLED = "wave_ai_enabled"
        private const val KEY_PROXY_ENABLED = "wave_proxy_enabled"
        private const val KEY_PROXY_HOST = "wave_proxy_host"
        private const val KEY_PROXY_PORT = "wave_proxy_port"
        private const val KEY_PROXY_PROTOCOL = "wave_proxy_protocol"
        private const val KEY_DOH_PROVIDER = "wave_doh_provider"
        private const val KEY_DISCORD_RPC = "wave_discord_rpc"
        private const val KEY_LASTFM_SCROBBLE = "wave_lastfm_scrobble"
        private const val SECRET_AI_API_KEY = "wave_secret_ai_api_key"
    }
}
