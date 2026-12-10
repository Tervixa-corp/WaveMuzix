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

