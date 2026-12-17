# Changelog

## [1.4.3] - 2026-12-17

- **Firebase back in the release APK (versionCode 18)**: CI restores `app/google-services.json` from the `GOOGLE_SERVICES_JSON_BASE64` secret before the build, so the Google Services plugin runs and Firebase Auth, Firestore, Storage and Realtime Database are active. The project is `wavemuzix-8225f`.
- **Includes 1.4.2**: Fixed the crash after a song finishes playing, and in-app updates open https://wavemuzix.tervixa.in/ .

## [1.4.2] - 2026-12-17

- **Playback crash fixed (versionCode 17)**: Fixed the crash after a song plays (`PlaybackService`, `MusicPlayer`, `MediaPlayerNotification`).
- **Update link**: In-app updates now open https://wavemuzix.tervixa.in/ .

## [1.4.1] - 2026-12-11

- **Release-only crash fixed (versionCode 16)**: Fixed crashes occurring only in GitHub Actions release builds (`isMinifyEnabled = true` / R8 Full Mode) while Android Studio debug installs worked normally.

### Fixed
- **R8 Full Mode / ProGuard Rules (`app/proguard-rules.pro`)**: Added keep rules for Google Tink (`androidx.security:security-crypto`), Protobuf-JavaLite, NewPipeExtractor + NanoJson, Retrofit API services & DTOs (`SponsorBlockApiService`, `EmailApiService`, `data.model.**`, `repository.VideoDetails`), `kotlin.Pair`/`Triple` for Gson deserialization, Haze/Backdrop, and Media3; re-enabled `SourceFile,LineNumberTable` for readable `last_crash.txt` stack traces.
- **Encrypted Preferences Fallback (`SecurePrefsHelper.kt`)**: Widened `catch (e: Exception)` to `catch (e: Throwable)` so Tink/Protobuf errors in release builds fall back cleanly to private `SharedPreferences`.
- **Resource Shrinking Protection (`res/raw/keep.xml`)**: Protected launcher activity-alias icons (`ic_launcher*`), `ic_app_icon*`, and `preloaded_fonts` from being stripped when `isShrinkResources = true`.
- **Offline Home Cache Null Safety (`MainViewModel.kt`)**: Guarded `HomeResponse` deserialization and `albums` list against nulls and `Throwable` errors on startup.
- **SoundCloud Player Picker (`SettingsScreen.kt`)**: Added `"SoundCloud"` to `PlayerTypeSelectionDialog` so it can be selected directly from Settings.
- **Dynamic Version Label (`SettingsScreen.kt`)**: Replaced hardcoded `v1.0.0` in *About Us → Version* with `BuildConfig.VERSION_NAME`.
- **Null-Safety & Hygiene**: Removed leftover `!!` operators in `PlaybackService.kt` and `MusicPlayer.kt`, removed unused `onOpenRadioBuilder` parameter in `HomeScreen.kt`, added `.gitattributes` for consistent LF line endings, and updated `.github/workflows/android.yml` with dynamic versioning and optional `GOOGLE_SERVICES_JSON_BASE64` secret support.

## [1.4] - 2026-12-11

- **Start-up crash fixed (versionCode 15)**: This build fixes a crash on start. Install over the old 1.4 build; you do not need to uninstall.

### Added (Core Feature Expansion)
- **8D Spatial Audio DSP (`EightDAudioProcessor`)**: Real-time Media3 `AudioProcessor` rotating stereo audio around the listener's head with configurable revolution period (`3–30s`) and clockwise/counter-clockwise toggle.
- **AMOLED Pure Black Theme**: True `#000000` AMOLED mode added alongside Light, Dark, and System themes.
- **Music App Accent Colour Presets**: One-tap Spotify, SoundCloud, Apple Music, and YouTube Music accent presets in the colour picker.
- **Search in Settings**: Live search field at the top of Settings to locate controls quickly.
- **Expanded Equalizer Preamp (`-30 dB` to `+8 dB`)**: Smooth volume attenuation down to `-30 dB` for listening quietly under games or streams.
- **Multi-Provider AI Catalog (`AiProviderConfig`)**: Support for Gemini, OpenRouter, Groq, DeepSeek, Mistral AI, xAI, Together AI, Fireworks AI, Cerebras, and Anthropic with per-provider model picker and encrypted API key storage.
- **Lyrics Controls & Accuracy**: Remix/Live/Acoustic/Slowed candidate-mismatch guard in `LyricsRepository`, local `deleteLyrics` with suppression, offline `saveCustomLyrics` (LRC/eLRC), and Animated / Bass-Reactive Lyrics background toggles.
- **Scroll Long Text Toggle**: Option to disable marquee scrolling for long titles.

### Fixed & Hardened
- **Open-Source Build Safety**: Removed committed `app/google-services.json` and RTDB export, guarded all Firebase calls in `LoginViewModel`, `AdminPortalScreen`, and `NotificationPushScreen` with `FirebaseGuard.isReady()`.
- **ExoPlayer Threading Crash**: Moved `getInstance(context)` inside `Dispatchers.Main` in `MusicPlayer.warmUpRestoredSongCache`.
- **Download Cancel Bug**: Scoped `DownloadManager.cancelAllDownloads` to `cancelAllWorkByTag("wavemuzix_download")` so `AutoBackupWorker` is no longer cancelled.
- **Null-Safety & Layout**: Eliminated critical `!!` force-unwraps in `MainActivity`, `HomeScreen`, `MusicPlayer`, and `AudioFxManager`; removed forced portrait lock in `AndroidManifest.xml`.
- **Repository Hygiene & CI**: Installed full GNU GPL v3.0 `LICENSE`, removed root debug dumps and duplicate workflow, and unified `.github/workflows/android.yml`.

## [1.2] - 2026-12-10

The 1.1 repository on master still held the old `com.example.wavemuzix` trial app (versionCode 1). This release replaces it with the Neon source tree (`com.tervixa.wavemuzix`). Changes below come from the diff `9b06377..92d1937` (249 files).

### Bugs fixed
- Lyrics now match the exact video: `LyricsRepository` looks up by `videoId` and checks title, artist and duration tolerance.
- Art Track (`- Topic`) audio now resolves to the official music video before playback (`YouTubeRepository`, `MusicPlayer`).
- Player ignores stale `onMediaItemTransition` callbacks for an old song (`MusicPlayer`, "Ignoring stale onMediaItemTransition").
- HTTP media and artwork URLs are upgraded to HTTPS, and `usesCleartextTraffic` is now `false` with a new `network_security_config.xml`.
- Unused `RECORD_AUDIO` and `ACCESS_FINE_LOCATION` permissions removed from `AndroidManifest.xml`.
- App backup turned off (`allowBackup="false"`) with new `data_extraction_rules.xml`.

### New features
- Analytics screen with listening charts (`AnalyticsScreen.kt`).
- Built-in audio FX engine: equalizer, bass boost and DSP presets (`AudioFxManager.kt`).
- Background downloads with a progress notification (`DownloadWorker.kt`, `DownloadNotification.kt`).
- Discord Rich Presence (`DiscordRpcManager.kt`).
- Last.fm scrobbling (`LastFmManager.kt`).
- Lyrics from LRCLIB, Netease, KuGou and BetterLyrics providers.
- SponsorBlock segment cache stored in Room (`SponsorBlockCacheEntity`, `SongDao`).
- Sleep timer in the player (`MusicPlayer.sleepTimerMillis`).
- Spotify and Discord login screen (`ConnectServiceLoginScreen.kt`).
- Neon UI kit: design tokens, liquid glass, glass components, wavy slider, mini player, bottom nav bar, universal top bar.
- Full Compose screens: Home, Search, Library, Player, Queue, Playlist, Artist, Settings, Splash.
- Adaptive launcher icon (dark, light, monochrome), Inter and Poppins fonts with `preloaded_fonts`.

### Other changes
- Application ID changed from `com.example.wavemuzix` to `com.tervixa.wavemuzix`.
- Version set to `versionName "1.2"`, `versionCode 12`.
- `compileSdk`/`targetSdk` 37, `minSdk` 26, Java 17 bytecode.
- Google Services plugin now applies only when `app/google-services.json` exists; a `resValue` placeholder keeps open-source builds working.
- Secrets (`SENDGRID_API_KEY`, `GMAIL_*`, `LASTFM_*`, `FIREBASE_RTDB_URL`, `REMOTE_CONTROL_ENDPOINT`) come from env vars or `local.properties`.
- Optional release signing config reads `RELEASE_STORE_FILE` and related keys; no keystore is in the repo, so CI ships a debug-signed APK.
- Haze library upgraded 1.3.0 to 2.0.1 (`haze-blur`, `haze-glass`).
- Added LICENSE (GPL v3), README, PRIVACY_POLICY, SECURITY, CONTRIBUTING, `docs/FOSS_BUILD.md`, and the launcher artwork.
- Removed `.idea`, `.kotlin` build logs, the committed old ZIP and the duplicate `google-services (3).json`.

## [1.1.0] - 2026-10-19

### Added
- **Minimal & Semi-Modern Analytics Screen**: Complete redesign featuring a dynamic palette Hero Top Song header, Period Navigator, 2x2 borderless Quick Facts, 5-tile `FiveImagesComponent` mosaics for Top Artists & Top Albums, `MusicRatioChart` concentric arcs, 5-axis `FingerprintChart` pentagon radar, 24-hour `ListeningClockChart`, `DecadeChart`, Day/Week/Month timeline, and interactive Receiptify `ShareReceiptSheet`.
- **Apple Liquid Slider**: White active progress track with a low-blur, low-refraction oval liquid pill thumb in the Classic Player and Landscape Video Preview.
- **Landscape Video Gestures**: Added pinch-to-zoom (`1.0x – 3.5x`) with pan support and double-tap left/right (`-5s` / `+5s`) seek with visual badges.
- **Floating Volume Container**: Separated the volume control into its own floating Liquid Glass container above the Player Options Bottom Sheet.
- **YouTube Music `FEmusic_home` Scraper**: Direct `WEB_REMIX` home feed and continuation scraping for both logged-in (`Connect To Wave`) and non-logged-in users.

### Fixed
- **Album Loading (`MPREb_...` & `OLAK5uy_...`)**: Resolved false "No Internet Connection" errors when opening albums by querying `WEB_REMIX` `browse` first and assigning 1:1 square album covers to all album tracks.
- **16:9 Thumbnail Sidebars**: Cropped 16:9 colored pillarbox bars on audio song thumbnails so 1:1 boxes always display clean square covers.
- **Spotify & Discord WebView Logins**: Fixed Discord `/app` & `/channels/@me` token extraction and regional Spotify `/status` `sp_dc` cookie capture, plus added a manual Cookie/Token entry sheet.
- **DJ Transition, SponsorBlock & Skip Silence**: Removed volume fade dips in DJ Transition mode, restricted SponsorBlock strictly to video tracks with pre-trimming before playback start, and disabled tempo-warping beat silence skipping during song intros.
- **Lyrics Matching Accuracy**: Added exact `videoId` lookup and strict title/artist/duration tolerance checks so lyrics never play for the wrong song.
