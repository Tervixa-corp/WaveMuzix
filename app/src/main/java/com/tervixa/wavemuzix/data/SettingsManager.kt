package com.tervixa.wavemuzix.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray

class SettingsManager(context: Context) {
    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences("wave_settings", Context.MODE_PRIVATE)
    private val securePrefs: SharedPreferences get() = SecurePrefsHelper.getSecurePrefs(appContext)

    init {
        if (!secureMigrationsCompleted) {
            secureMigrationsCompleted = true
            SecurePrefsHelper.migrateStringKey(appContext, "wave_settings", "connect_spotify_sp_dc")
            SecurePrefsHelper.migrateStringKey(appContext, "wave_settings", "connect_spotify_client_token")
            SecurePrefsHelper.migrateStringKey(appContext, "wave_settings", "connect_lastfm_session_key")
            SecurePrefsHelper.migrateStringKey(appContext, "wave_settings", "connect_discord_token")
            SecurePrefsHelper.migrateStringKey(appContext, "wave_settings", "ai_api_key")
            hydrateReactiveState()
        }
    }

    fun hydrateReactiveState() {
        reactiveIsLiquidGlass = isLiquidGlass
        reactiveDisableHeavyAnimations = disableHeavyAnimations
        reactiveSwipeRightAction = songSwipeRightAction
        reactiveSwipeLeftAction = songSwipeLeftAction
        reactiveScrollLongText = scrollLongText
        reactiveLiquidGlassIntensity = liquidGlassIntensity
        reactiveUseSystemFont = useSystemFont
        reactiveTextSizeScale = textSizeScale
        reactiveTranslucentBottomBar = translucentBottomBar
        reactiveBlurPlayerBackground = blurPlayerBackground
        reactivePlayerType = playerType
        reactiveUseWaveformSeekbar = useWaveformSeekbar
        reactiveFloatingMiniLyrics = floatingMiniLyricsEnabled
        reactiveKeepScreenOn = isKeepScreenOn
        reactiveAutoCheckUpdate = autoCheckUpdate
        reactiveLyricsStyle = lyricsStyle
        reactiveLyricsRomanization = lyricsRomanization
        reactiveLyricsOffsetMs = lyricsOffsetMs
        reactiveTranslationLanguage = translationLanguage
        reactiveAnimatedLyricsBackground = animatedLyricsBackground
        reactiveBassReactiveLyricsBackground = bassReactiveLyricsBackground
        reactiveIsDataSaverEnabled = isDataSaverEnabled
        reactiveIsDownloadedOnlyMode = isDownloadedOnlyMode
        reactivePreferredVideoQuality = preferredVideoQuality
    }

    // --- Core WaveMuzix Appearance & UI Settings ---
    var isLiquidGlass: Boolean
        get() = prefs.getBoolean("liquid_glass", false)
        set(value) {
            prefs.edit().putBoolean("liquid_glass", value).apply()
            reactiveIsLiquidGlass = value
        }

    var translucentBottomBar: Boolean
        get() = prefs.getBoolean("translucent_bottom_bar", false)
        set(value) {
            prefs.edit().putBoolean("translucent_bottom_bar", value).apply()
            reactiveTranslucentBottomBar = value
        }

    var blurPlayerBackground: Boolean
        get() = prefs.getBoolean("blur_player_background", false)
        set(value) {
            prefs.edit().putBoolean("blur_player_background", value).apply()
            reactiveBlurPlayerBackground = value
        }

    var playerType: String
        get() = prefs.getString("player_type", "Classic") ?: "Classic"
        set(value) {
            prefs.edit().putString("player_type", value).apply()
            reactivePlayerType = value
        }

    var themeMode: String
        get() = prefs.getString("theme_mode", "Dark") ?: "Dark"
        set(value) { prefs.edit().putString("theme_mode", value).apply() }

    var themeColorSource: String
        get() = prefs.getString("theme_color_source", "Custom") ?: "Custom"
        set(value) { prefs.edit().putString("theme_color_source", value).apply() }

    var accentColor: Int
        get() = prefs.getInt("accent_color", 0xFFFF2D55.toInt())
        set(value) { prefs.edit().putInt("accent_color", value).apply() }

    // Ambient Fluid Background removed from app per user preference
    var isAmbientBackgroundEnabled: Boolean
        get() = false
        set(_) { prefs.edit().putBoolean("is_ambient_background_enabled", false).apply() }

    var floatingMiniLyricsEnabled: Boolean
        get() = prefs.getBoolean("floating_mini_lyrics_enabled", false)
        set(value) {
            prefs.edit().putBoolean("floating_mini_lyrics_enabled", value).apply()
            reactiveFloatingMiniLyrics = value
        }

    var useWaveformSeekbar: Boolean
        get() = prefs.getBoolean("use_waveform_seekbar", true)
        set(value) {
            prefs.edit().putBoolean("use_waveform_seekbar", value).apply()
            reactiveUseWaveformSeekbar = value
        }

    var isKeepScreenOn: Boolean
        get() = prefs.getBoolean("keep_screen_on", false)
        set(value) {
            prefs.edit().putBoolean("keep_screen_on", value).apply()
            reactiveKeepScreenOn = value
        }

    // --- Account & Content Settings ---
    var contentCountry: String
        get() = prefs.getString("content_country", "IN") ?: "IN"
        set(value) { prefs.edit().putString("content_country", value).apply() }

    var preferredAudioLanguage: String
        get() = prefs.getString("preferred_audio_language", "Original Audio") ?: "Original Audio"
        set(value) { prefs.edit().putString("preferred_audio_language", value).apply() }

    var selectedLanguages: Set<String>
        get() {
            val set = prefs.getStringSet("selected_languages", null)
            return if (set.isNullOrEmpty()) setOf("hindi", "english") else set
        }
        set(value) { prefs.edit().putStringSet("selected_languages", value).apply() }

    var selectedArtists: Set<String>
        get() = prefs.getStringSet("selected_artists", emptySet()) ?: emptySet()
        set(value) { prefs.edit().putStringSet("selected_artists", value).apply() }

    var phoneNumber: String
        get() = prefs.getString("user_phone_number", "") ?: ""
        set(value) { prefs.edit().putString("user_phone_number", value).apply() }

    var isPreferHighQuality: Boolean
        get() = prefs.getBoolean("prefer_high_quality", false)
        set(value) { prefs.edit().putBoolean("prefer_high_quality", value).apply() }

    var streamingQuality: String
        get() = prefs.getString("streaming_quality", "Auto (Recommended)") ?: "Auto (Recommended)"
        set(value) { prefs.edit().putString("streaming_quality", value).apply() }

    var downloadQuality: String
        get() = prefs.getString("download_quality", "Standard (OPUS 160kbps)") ?: "Standard (OPUS 160kbps)"
        set(value) { prefs.edit().putString("download_quality", value).apply() }

    var downloadThreads: Int
        get() = prefs.getInt("download_threads", 4)
        set(value) { prefs.edit().putInt("download_threads", value).apply() }

    var autoDownloadLikedSongs: Boolean
        get() = prefs.getBoolean("auto_download_liked_songs", false)
        set(value) { prefs.edit().putBoolean("auto_download_liked_songs", value).apply() }

    var smartDownloadsEnabled: Boolean
        get() = prefs.getBoolean("smart_downloads_enabled", false)
        set(value) { prefs.edit().putBoolean("smart_downloads_enabled", value).apply() }

    var smartDownloadsCount: Int
        get() = prefs.getInt("smart_downloads_count", 50)
        set(value) { prefs.edit().putInt("smart_downloads_count", value).apply() }

    var explicitContentEnabled: Boolean
        get() = prefs.getBoolean("explicit_content_enabled", false)
        set(value) { prefs.edit().putBoolean("explicit_content_enabled", value).apply() }

    var sendBackToGoogle: Boolean
        get() = prefs.getBoolean("send_back_to_google", false)
        set(value) { prefs.edit().putBoolean("send_back_to_google", value).apply() }

    var usingProxy: Boolean
        get() = prefs.getBoolean("using_proxy", false)
        set(value) {
            prefs.edit().putBoolean("using_proxy", value).apply()
            NetworkClientProvider.invalidate()
        }

    var proxyType: String
        get() = prefs.getString("proxy_type", "HTTP") ?: "HTTP"
        set(value) {
            prefs.edit().putString("proxy_type", value).apply()
            NetworkClientProvider.invalidate()
        }

    var proxyHost: String
        get() = prefs.getString("proxy_host", "127.0.0.1") ?: "127.0.0.1"
        set(value) {
            prefs.edit().putString("proxy_host", value).apply()
            NetworkClientProvider.invalidate()
        }

    var proxyPort: Int
        get() = prefs.getInt("proxy_port", 8080)
        set(value) {
            prefs.edit().putInt("proxy_port", value).apply()
            NetworkClientProvider.invalidate()
        }

    // --- Connect To Wave (YouTube Music, Spotify, Last.fm, Discord) ---
    var isYouTubeMusicConnected: Boolean
        get() = prefs.getBoolean("connect_ytm_enabled", false)
        set(value) { prefs.edit().putBoolean("connect_ytm_enabled", value).apply() }

    var ytmAccountName: String
        get() = prefs.getString("connect_ytm_account_name", "") ?: ""
        set(value) { prefs.edit().putString("connect_ytm_account_name", value).apply() }

    var isSpotifyConnected: Boolean
        get() = prefs.getBoolean("connect_spotify_enabled", false)
        set(value) { prefs.edit().putBoolean("connect_spotify_enabled", value).apply() }

    var spotifySpDcCookie: String
        get() = securePrefs.getString("connect_spotify_sp_dc", "") ?: ""
        set(value) { securePrefs.edit().putString("connect_spotify_sp_dc", value.trim()).apply() }

    var spotifyClientToken: String
        get() = securePrefs.getString("connect_spotify_client_token", "") ?: ""
        set(value) { securePrefs.edit().putString("connect_spotify_client_token", value.trim()).apply() }

    var isSpotifyMetadataEnabled: Boolean
        get() = prefs.getBoolean("spotify_metadata_enabled", false)
        set(value) { prefs.edit().putBoolean("spotify_metadata_enabled", value).apply() }

    var isSpotifyCanvasEnabled: Boolean
        get() = prefs.getBoolean("spotify_canvas_enabled", false)
        set(value) { prefs.edit().putBoolean("spotify_canvas_enabled", value).apply() }

    var isLastFmConnected: Boolean
        get() = prefs.getBoolean("connect_lastfm_enabled", false)
        set(value) { prefs.edit().putBoolean("connect_lastfm_enabled", value).apply() }

    var lastFmUsername: String
        get() = prefs.getString("connect_lastfm_username", "") ?: ""
        set(value) { prefs.edit().putString("connect_lastfm_username", value).apply() }

    var lastFmSessionKey: String
        get() = securePrefs.getString("connect_lastfm_session_key", "") ?: ""
        set(value) { securePrefs.edit().putString("connect_lastfm_session_key", value.trim()).apply() }

    var isDiscordConnected: Boolean
        get() = prefs.getBoolean("connect_discord_enabled", false)
        set(value) { prefs.edit().putBoolean("connect_discord_enabled", value).apply() }

    var discordToken: String
        get() = securePrefs.getString("connect_discord_token", "") ?: ""
        set(value) { securePrefs.edit().putString("connect_discord_token", value.trim()).apply() }

    // --- Next-Gen Audio Engine & Built-In Equalizer Settings ---
    var isNormalizeVolume: Boolean
        get() = prefs.getBoolean("normalize_volume", false)
        set(value) { prefs.edit().putBoolean("normalize_volume", value).apply() }

    var isPeakLimiterEnabled: Boolean
        get() = prefs.getBoolean("peak_limiter_enabled", false)
        set(value) { prefs.edit().putBoolean("peak_limiter_enabled", value).apply() }

    var isGaplessRenderingEnabled: Boolean
        get() = prefs.getBoolean("gapless_rendering_enabled", false)
        set(value) { prefs.edit().putBoolean("gapless_rendering_enabled", value).apply() }

    // 3D Surround Virtualizer removed from UI and kept off
    var surroundMode: String
        get() = "None"
        set(_) { prefs.edit().putString("surround_mode", "None").apply() }

    var isDirectVolumeControlEnabled: Boolean
        get() = prefs.getBoolean("direct_volume_control_enabled", false)
        set(value) { prefs.edit().putBoolean("direct_volume_control_enabled", value).apply() }

    var isSkipSilenceEnabled: Boolean
        get() = prefs.getBoolean("skip_silence_enabled", false)
        set(value) { prefs.edit().putBoolean("skip_silence_enabled", value).apply() }

    var equalizerType: String
        get() = prefs.getString("equalizer_type", "Built-in AudioFX") ?: "Built-in AudioFX"
        set(value) { prefs.edit().putString("equalizer_type", value).apply() }

    var isBuiltInEqEnabled: Boolean
        get() = prefs.getBoolean("builtin_eq_enabled", false)
        set(value) { prefs.edit().putBoolean("builtin_eq_enabled", value).apply() }

    var builtInEqPreset: String
        get() = prefs.getString("builtin_eq_preset", "Flat") ?: "Flat"
        set(value) { prefs.edit().putString("builtin_eq_preset", value).apply() }

    var builtInEqBandsCsv: String
        get() = prefs.getString("builtin_eq_bands_csv", "0,0,0,0,0,0,0,0,0,0") ?: "0,0,0,0,0,0,0,0,0,0"
        set(value) { prefs.edit().putString("builtin_eq_bands_csv", value).apply() }

    var builtInBassBoostStrength: Int
        get() = prefs.getInt("builtin_bass_boost_strength", 0)
        set(value) { prefs.edit().putInt("builtin_bass_boost_strength", value).apply() }

    var builtInVirtualizerStrength: Int
        get() = prefs.getInt("builtin_virtualizer_strength", 0)
        set(value) { prefs.edit().putInt("builtin_virtualizer_strength", value).apply() }

    var builtInPreampDb: Float
        get() = prefs.getFloat("builtin_preamp_db", 0f)
        set(value) { prefs.edit().putFloat("builtin_preamp_db", value).apply() }

    // --- Playback & Crossfade Settings ---
    var isSavePlaybackState: Boolean
        get() = prefs.getBoolean("save_playback_state", false)
        set(value) { prefs.edit().putBoolean("save_playback_state", value).apply() }

    var isSaveLastPlayed: Boolean
        get() = prefs.getBoolean("save_last_played", false)
        set(value) { prefs.edit().putBoolean("save_last_played", value).apply() }

    var lastPlayedPositionMs: Long
        get() = prefs.getLong("last_played_position_ms", 0L)
        set(value) { prefs.edit().putLong("last_played_position_ms", value).apply() }

    // Player Audio Visualizer removed per user request (Queue spectrum uses Compose animation)
    var isVisualizerEnabled: Boolean
        get() = false
        set(_) { prefs.edit().putBoolean("visualizer_enabled", false).apply() }

    var isKeepServiceAlive: Boolean
        get() = prefs.getBoolean("keep_service_alive", false)
        set(value) { prefs.edit().putBoolean("keep_service_alive", value).apply() }

    var isCrossfadeEnabled: Boolean
        get() = prefs.getBoolean("crossfade_enabled", false)
        set(value) { prefs.edit().putBoolean("crossfade_enabled", value).apply() }

    var crossfadeDurationSeconds: Int
        get() = prefs.getInt("crossfade_duration_seconds", 5)
        set(value) { prefs.edit().putInt("crossfade_duration_seconds", value).apply() }

    var crossfadeDjMode: Boolean
        get() = prefs.getBoolean("crossfade_dj_mode", false)
        set(value) {
            prefs.edit().putBoolean("crossfade_dj_mode", value).apply()
        }

    var crossfadeSkipAlbum: Boolean
        get() = prefs.getBoolean("crossfade_skip_album", false)
        set(value) { prefs.edit().putBoolean("crossfade_skip_album", value).apply() }

    // --- Extreme Control (The Cockpit) & SponsorBlock ---
    var isSponsorBlockEnabled: Boolean
        get() = prefs.getBoolean("sponsor_block_enabled", false)
        set(value) { prefs.edit().putBoolean("sponsor_block_enabled", value).apply() }

    var skipSponsorMentions: Boolean
        get() = prefs.getBoolean("skip_sponsor_mentions", false)
        set(value) { prefs.edit().putBoolean("skip_sponsor_mentions", value).apply() }

    var skipIntroOutro: Boolean
        get() = prefs.getBoolean("skip_intro_outro", false)
        set(value) { prefs.edit().putBoolean("skip_intro_outro", value).apply() }

    var skipNonMusicSkits: Boolean
        get() = prefs.getBoolean("skip_non_music_skits", false)
        set(value) { prefs.edit().putBoolean("skip_non_music_skits", value).apply() }

    var networkBufferSizeMs: Long
        get() = prefs.getLong("network_buffer_size_ms", 0L)
        set(value) { prefs.edit().putLong("network_buffer_size_ms", value).apply() }

    var isDataSaverEnabled: Boolean
        get() = prefs.getBoolean("is_data_saver_enabled", false)
        set(value) {
            prefs.edit().putBoolean("is_data_saver_enabled", value).apply()
            reactiveIsDataSaverEnabled = value
        }

    var isPlayVideoIfAvailable: Boolean
        get() = prefs.getBoolean("is_play_video_if_available", false)
        set(value) { prefs.edit().putBoolean("is_play_video_if_available", value).apply() }

    var preferredVideoQuality: String
        get() = prefs.getString("preferred_video_quality", "Auto (Recommended)") ?: "Auto (Recommended)"
        set(value) {
            prefs.edit().putString("preferred_video_quality", value).apply()
            reactivePreferredVideoQuality = value
        }

    var radioAudioOnly: Boolean
        get() = prefs.getBoolean("radio_audio_only", false)
        set(value) { prefs.edit().putBoolean("radio_audio_only", value).apply() }

    // --- Lyrics & Romanization Settings ---
    var lyricsProvider: String
        get() = prefs.getString("lyrics_provider", "Auto (Recommended)") ?: "Auto (Recommended)"
        set(value) { prefs.edit().putString("lyrics_provider", value).apply() }

    var lyricsStyle: String
        get() = prefs.getString("lyrics_style", "Apple Music (Blur)") ?: "Apple Music (Blur)"
        set(value) {
            prefs.edit().putString("lyrics_style", value).apply()
            reactiveLyricsStyle = value
        }

    var lyricsRomanization: Boolean
        get() = prefs.getBoolean("lyrics_romanization", false)
        set(value) {
            prefs.edit().putBoolean("lyrics_romanization", value).apply()
            reactiveLyricsRomanization = value
        }

    var lyricsOffsetMs: Int
        get() = prefs.getInt("lyrics_offset_ms", 0)
        set(value) {
            prefs.edit().putInt("lyrics_offset_ms", value).apply()
            reactiveLyricsOffsetMs = value
        }

    var translationLanguage: String
        get() = prefs.getString("translation_language", "en") ?: "en"
        set(value) {
            prefs.edit().putString("translation_language", value).apply()
            reactiveTranslationLanguage = value
        }

    // --- Storage, History, Backup & Misc ---
    var limitPlayerCacheMb: Int
        get() = prefs.getInt("limit_player_cache_mb", 512)
        set(value) { prefs.edit().putInt("limit_player_cache_mb", value).apply() }

    var autoBackupEnabled: Boolean
        get() = prefs.getBoolean("auto_backup_enabled", false)
        set(value) { prefs.edit().putBoolean("auto_backup_enabled", value).apply() }

    var autoBackupFrequency: String
        get() = prefs.getString("auto_backup_frequency", "Daily") ?: "Daily"
        set(value) { prefs.edit().putString("auto_backup_frequency", value).apply() }

    var autoCheckUpdate: Boolean
        get() = prefs.getBoolean("auto_check_update", false)
        set(value) {
            prefs.edit().putBoolean("auto_check_update", value).apply()
            reactiveAutoCheckUpdate = value
        }

    var lastPlayedSongId: String?
        get() = prefs.getString("last_played_song_id", null)
        set(value) { prefs.edit().putString("last_played_song_id", value).apply() }

    var isOnboardingComplete: Boolean
        get() = prefs.getBoolean("onboarding_complete", false)
        set(value) { prefs.edit().putBoolean("onboarding_complete", value).apply() }

    var userLocation: String?
        get() = prefs.getString("user_location", null)
        set(value) { prefs.edit().putString("user_location", value).apply() }

    var lastIgnoredVersion: Int
        get() = prefs.getInt("last_ignored_version", 0)
        set(value) { prefs.edit().putInt("last_ignored_version", value).apply() }

    var shouldShowLoginPrompt: Boolean
        get() = prefs.getBoolean("should_show_login_prompt", true)
        set(value) { prefs.edit().putBoolean("should_show_login_prompt", value).apply() }

    var userVolume: Float
        get() = prefs.getFloat("user_volume", 1.0f)
        set(value) { prefs.edit().putFloat("user_volume", value).apply() }

    var hasSeenPlayerTutorial: Boolean
        get() = prefs.getBoolean("has_seen_player_tutorial", false)
        set(value) { prefs.edit().putBoolean("has_seen_player_tutorial", value).apply() }

    var hasSeenLibraryTutorial: Boolean
        get() = prefs.getBoolean("has_seen_library_tutorial", false)
        set(value) { prefs.edit().putBoolean("has_seen_library_tutorial", value).apply() }

    var hasSeenSettingsTutorial: Boolean
        get() = prefs.getBoolean("has_seen_settings_tutorial", false)
        set(value) { prefs.edit().putBoolean("has_seen_settings_tutorial", value).apply() }

    var homeFeedCache: String?
        get() = prefs.getString("home_feed_cache", null)
        set(value) { prefs.edit().putString("home_feed_cache", value).apply() }

    // --- Search History Persistence ---
    var searchHistory: List<String>
        get() {
            val raw = prefs.getString("search_history_json", null) ?: return emptyList()
            return try {
                val arr = JSONArray(raw)
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotEmpty()) list.add(item)
                }
                list
            } catch (_: Exception) {
                emptyList()
            }
        }
        set(value) {
            val arr = JSONArray()
            value.distinct().take(25).forEach { arr.put(it) }
            prefs.edit().putString("search_history_json", arr.toString()).apply()
        }

    fun addSearchHistory(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        val updated = mutableListOf(clean)
        updated.addAll(searchHistory.filterNot { it.equals(clean, ignoreCase = true) })
        searchHistory = updated.take(25)
    }

    fun removeSearchHistory(query: String) {
        searchHistory = searchHistory.filterNot { it.equals(query, ignoreCase = true) }
    }

    fun clearSearchHistory() {
        searchHistory = emptyList()
    }

    var disableHeavyAnimations: Boolean
        get() = prefs.getBoolean("disable_heavy_animations", false)
        set(value) {
            prefs.edit().putBoolean("disable_heavy_animations", value).apply()
            reactiveDisableHeavyAnimations = value
        }

    var songSwipeRightAction: String
        get() = prefs.getString("song_swipe_right_action", "Like") ?: "Like"
        set(value) {
            prefs.edit().putString("song_swipe_right_action", value).apply()
            reactiveSwipeRightAction = value
        }

    var songSwipeLeftAction: String
        get() = prefs.getString("song_swipe_left_action", "Play Next") ?: "Play Next"
        set(value) {
            prefs.edit().putString("song_swipe_left_action", value).apply()
            reactiveSwipeLeftAction = value
        }

    // 8D Spatial Audio
    var is8dAudioEnabled: Boolean
        get() = prefs.getBoolean("is_8d_audio_enabled", false)
        set(value) { prefs.edit().putBoolean("is_8d_audio_enabled", value).apply() }

    var eightDRotationSeconds: Float
        get() = prefs.getFloat("eight_d_rotation_seconds", 10f).coerceIn(3f, 30f)
        set(value) { prefs.edit().putFloat("eight_d_rotation_seconds", value.coerceIn(3f, 30f)).apply() }

    var eightDClockwise: Boolean
        get() = prefs.getBoolean("eight_d_clockwise", true)
        set(value) { prefs.edit().putBoolean("eight_d_clockwise", value).apply() }

    // Interface & Lyrics
    var scrollLongText: Boolean
        get() = prefs.getBoolean("scroll_long_text", true)
        set(value) {
            prefs.edit().putBoolean("scroll_long_text", value).apply()
            reactiveScrollLongText = value
        }

    var animatedLyricsBackground: Boolean
        get() = prefs.getBoolean("animated_lyrics_background", true)
        set(value) {
            prefs.edit().putBoolean("animated_lyrics_background", value).apply()
            reactiveAnimatedLyricsBackground = value
        }

    var bassReactiveLyricsBackground: Boolean
        get() = prefs.getBoolean("bass_reactive_lyrics_background", false)
        set(value) {
            prefs.edit().putBoolean("bass_reactive_lyrics_background", value).apply()
            reactiveBassReactiveLyricsBackground = value
        }

    // Multi-Provider AI Settings
    var aiProviderId: String
        get() = prefs.getString("ai_provider_id", "gemini") ?: "gemini"
        set(value) { prefs.edit().putString("ai_provider_id", value).apply() }

    var aiModelId: String
        get() = prefs.getString("ai_model_id", AiProviderCatalog.findById(aiProviderId).defaultModel)
            ?: AiProviderCatalog.findById(aiProviderId).defaultModel
        set(value) { prefs.edit().putString("ai_model_id", value).apply() }

    var aiApiKey: String
        get() = securePrefs.getString("ai_api_key", "") ?: ""
        set(value) { securePrefs.edit().putString("ai_api_key", value.trim()).apply() }

    // Liquid Glass Look Slider
    var liquidGlassIntensity: Float
        get() = prefs.getFloat("liquid_glass_intensity", 0.75f).coerceIn(0f, 1f)
        set(value) {
            val clamped = value.coerceIn(0f, 1f)
            prefs.edit().putFloat("liquid_glass_intensity", clamped).apply()
            reactiveLiquidGlassIntensity = clamped
        }

    // 5-Icon Picker
    var appIconStyle: String
        get() = prefs.getString("app_icon_style", "Auto (Follow Theme)") ?: "Auto (Follow Theme)"
        set(value) { prefs.edit().putString("app_icon_style", value).apply() }

    // Loudness & Drop-Aware AutoMix Crossfade
    var isAutoMixEnabled: Boolean
        get() = prefs.getBoolean("is_automix_enabled", true)
        set(value) { prefs.edit().putBoolean("is_automix_enabled", value).apply() }

    // Secure DNS (DoH)
    var secureDnsMode: String
        get() = prefs.getString("secure_dns_mode", "Off") ?: "Off"
        set(value) {
            prefs.edit().putString("secure_dns_mode", value).apply()
            NetworkClientProvider.invalidate()
        }

    var customDnsUrl: String
        get() = prefs.getString("custom_dns_url", "") ?: ""
        set(value) {
            prefs.edit().putString("custom_dns_url", value.trim()).apply()
            NetworkClientProvider.invalidate()
        }

    // Downloaded Music Only mode
    var isDownloadedOnlyMode: Boolean
        get() = prefs.getBoolean("downloaded_only_mode", false)
        set(value) { prefs.edit().putBoolean("downloaded_only_mode", value).apply() }

    // Pause automatically when device media volume is muted
    var isPauseWhenMuted: Boolean
        get() = prefs.getBoolean("pause_when_muted", false)
        set(value) { prefs.edit().putBoolean("pause_when_muted", value).apply() }

    // Resume podcasts and long tracks (>= 10 min) where you left off
    var isResumeLongTracks: Boolean
        get() = prefs.getBoolean("resume_long_tracks", true)
        set(value) { prefs.edit().putBoolean("resume_long_tracks", value).apply() }

    fun saveLongTrackPosition(videoId: String, positionMs: Long) {
        if (videoId.isBlank()) return
        prefs.edit().putLong("long_pos_$videoId", positionMs.coerceAtLeast(0L)).apply()
    }

    fun getLongTrackPosition(videoId: String): Long {
        if (videoId.isBlank() || !isResumeLongTracks) return 0L
        return prefs.getLong("long_pos_$videoId", 0L).coerceAtLeast(0L)
    }

    fun clearLongTrackPosition(videoId: String) {
        if (videoId.isBlank()) return
        prefs.edit().remove("long_pos_$videoId").apply()
    }

    // Interface Typography: System Font & Text Size
    var useSystemFont: Boolean
        get() = prefs.getBoolean("use_system_font", false)
        set(value) {
            prefs.edit().putBoolean("use_system_font", value).apply()
            reactiveUseSystemFont = value
        }

    var textSizeMode: String
        get() = prefs.getString("text_size_mode", "Default") ?: "Default"
        set(value) {
            prefs.edit().putString("text_size_mode", value).apply()
            reactiveTextSizeScale = textSizeScale
        }

    val textSizeScale: Float
        get() = when (textSizeMode) {
            "Small" -> 0.90f
            "Large" -> 1.18f
            else -> 1.0f
        }

    // Blocked Songs & Artists (filtered out of Home, Radio, and Endless Queue)
    var blockedSongIds: Set<String>
        get() = prefs.getStringSet("blocked_song_ids", emptySet())?.toSet() ?: emptySet()
        set(value) { prefs.edit().putStringSet("blocked_song_ids", value.toSet()).apply() }

    var blockedArtists: Set<String>
        get() = prefs.getStringSet("blocked_artists", emptySet())?.toSet() ?: emptySet()
        set(value) { prefs.edit().putStringSet("blocked_artists", value.toSet()).apply() }

    fun blockSong(videoId: String) {
        if (videoId.isBlank()) return
        blockedSongIds = blockedSongIds + videoId
    }

    fun unblockSong(videoId: String) {
        blockedSongIds = blockedSongIds - videoId
    }

    fun blockArtist(artistName: String) {
        val norm = artistName.trim().lowercase()
        if (norm.isBlank()) return
        blockedArtists = blockedArtists + norm
    }

    fun unblockArtist(artistName: String) {
        blockedArtists = blockedArtists - artistName.trim().lowercase()
    }

    fun clearBlockedItems() {
        blockedSongIds = emptySet()
        blockedArtists = emptySet()
    }

    fun isTrackBlocked(videoId: String, artistName: String): Boolean {
        if (videoId in blockedSongIds) return true
        val normArtist = artistName.trim().lowercase()
        if (normArtist.isBlank()) return false
        return blockedArtists.any { blocked -> blocked.isNotBlank() && normArtist.contains(blocked) }
    }

    companion object {
        @Volatile
        private var secureMigrationsCompleted: Boolean = false
        val SWIPE_ACTION_OPTIONS = listOf(
            "Like",
            "Play Next",
            "Add to Queue",
            "Add to Playlist",
            "Download",
            "Start Radio",
            "Share",
            "View Artist",
            "None"
        )
        var reactiveIsLiquidGlass by mutableStateOf(false)
        var reactiveDisableHeavyAnimations by mutableStateOf(false)
        var reactiveSwipeRightAction by mutableStateOf("Like")
        var reactiveSwipeLeftAction by mutableStateOf("Play Next")
        var reactiveScrollLongText by mutableStateOf(true)
        var reactiveLiquidGlassIntensity by mutableFloatStateOf(0.75f)
        var reactiveUseSystemFont by mutableStateOf(false)
        var reactiveTextSizeScale by mutableFloatStateOf(1.0f)
        var reactiveTranslucentBottomBar by mutableStateOf(false)
        var reactiveBlurPlayerBackground by mutableStateOf(false)
        var reactivePlayerType by mutableStateOf("Classic")
        var reactiveUseWaveformSeekbar by mutableStateOf(true)
        var reactiveFloatingMiniLyrics by mutableStateOf(false)
        var reactiveKeepScreenOn by mutableStateOf(false)
        var reactiveAutoCheckUpdate by mutableStateOf(false)
        var reactiveLyricsStyle by mutableStateOf("Apple Music (Blur)")
        var reactiveLyricsRomanization by mutableStateOf(false)
        var reactiveLyricsOffsetMs by mutableStateOf(0)
        var reactiveTranslationLanguage by mutableStateOf("en")
        var reactiveAnimatedLyricsBackground by mutableStateOf(true)
        var reactiveBassReactiveLyricsBackground by mutableStateOf(false)
        var reactiveIsDataSaverEnabled by mutableStateOf(false)
        var reactiveIsDownloadedOnlyMode by mutableStateOf(false)
        var reactivePreferredVideoQuality by mutableStateOf("Auto (Recommended)")
    }
}
