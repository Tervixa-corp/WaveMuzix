## [2.7.0] - 2026-12-25 (Build 33)
### Added
- **Library Screen Redesign**: New `LibraryScreen.kt` plus `library/` package with redesigned library UI.
- **WaveWrappedEngine Updates**: Improvements to analytics/wrapped engine.
- **iOS Audio Engine (carried from 2.6.0)**: Real seek/progress/speed/duration/buffering via AVPlayer; independent pitch shifting via MTAudioProcessingTap + NewTimePitch; audible effects (10-band biquad EQ, bass boost, spatial 8D, gain).
- **iOS Release (unsigned IPA)**: `WaveMuzix-2.7.0-unsigned.ipa` (sideload via Feather/ESign/AltStore; 7-day expiry); version derived from `iosApp/project.yml`.
- **Android CI Full-Flavor Path**: APK artifact path `app/build/outputs/apk/full/release/app-full-release.apk`.

### Changed
- Version bump: `versionCode` 32 -> 33, `versionName` 2.6.0 -> 2.7.0; iOS `MARKETING_VERSION` 2.6.0 -> 2.7.0.
- `gradlew.bat` updates.

## [2.5.0] - 2026-12-24 (Build 30)
### Added
- **Redesigned HomeScreen UI & Layout**: Single 56dp sticky header with `AnimatedContent` Transparent-to-Haze-2.0.1 glass blur, top ambient artwork glow (`+140dp` overflow), account dropdown menu, and Create/Explore modal sheet.
- **Top Mood & Category Filter Chips (`HomeFilterEngine`)**: Full YouTube Music `FEmusic_home` protobuf filter chip strip (All, Relax, Sleep, Energize, Sad, Romance, Feel good, Workout, Party, Commute, Focus, Rain & Ambient) with expandable dismiss button, rotating sweep-gradient loading border, 24-step smoothstep horizontal edge fades, and 15-minute 16-entry LRU cache.
- **Tactile Click, Press & Hover Animations (`WaveHomeAnimations`)**: Bouncy spring press (`waveBouncyClick`), desktop/tablet hover zoom (`waveHoverZoom`) + floating play button (`WaveHoverPlayButton`), staggered card entrance (`waveCardEntrance`), and 6-bar Canvas live playing equalizer (`WaveAudioPlayingIndicator`).
- **Quick Picks, Charts, Moods & Moments, and Recap**: 4-row snap-fling Quick Picks grid with Play All (`MusicPlayer.playQueue`), country-scoped Charts section with `WaveChartCountryDropdown` (Top Songs, Top Music Videos, Top Artists), 4-row colored-stripe Moods & Moments grid, WaveMuzix Recap entry card, shimmer skeleton, and offline/downloaded-only banner & recovery screen.
- **100% WaveMuzix Branding & Official Vector Logo Placeholders**: Replaced generic/legacy placeholders with official WaveMuzix dark/light vector logos (`WaveHolderPainter`, `WavePlaylistCollageThumbnail`, `WaveFiveImagesComponent`) and normalized all `"Wave Muzix"` strings to `"WaveMuzix"`.

## [2.4.0] - 2026-12-24
### Added (30-Agent 10+10+10 Full Implementation & Hardening Sweep)
- **Offline Feature Store (`WaveOfflineFeatureStore.kt`)**: Atomic JSON persistence for 8,850-profile AutoEq cache, 300-entry PII-scrubbed AppLog ring buffer, 200-track deduplicated Song Recognition history, 365-day Wrapped buckets, and per-output 10-band EQ curves; iOS App Group `group.com.tervixa.wavemuzix` storage routing for WidgetKit & CarPlay.
- **Real Ktor Social & Lyrics Network Clients (`WaveSocialNetworkClients.kt`, `WaveLyricsNetworkClient.kt`)**: Hardened `wss://` Listen Together WebSocket client (replay window, nonce cache, per-peer rate limit), persistent oldest-first Last.fm/Libre.fm/ListenBrainz offline scrobble queue, Return YouTube Dislike + InnerTube comments client, live 8-provider lyrics engine (KuGou Base64 decode, BetterLyrics JSON unwrap, `Mutex` LRU cache), and 12-provider AI translation including free no-key Kilo + searchable `/models`.
- **Persistent Library & Download Controls (`WaveLibraryControlRepository.kt`, `PlaylistImportReport.kt`)**: Smart Downloads (top-N most-played, 24h cycle), Downloaded-Only mode, auto-download new playlist tracks, Pause All/Resume/Retry Failed queue controls, case-normalized Block Songs/Artists, AiSList AI-artist filter, and Spotify/Apple Music unmatched-track report.
- **Audio DSP, Discovery, Wrapped & Platform Polish**: Smooth cubic Bézier AutoEq curve preview, 52-week `WaveYearlyHeatmapCalendar` with streaks, 28.dp Song/Album/Playlist/Artist/Lyrics Share Cards, `WaveAlbumScreen` & `WaveMixForYouScreen` (all 7 discovery screens), Android `OemCompatHelper` (Vivo/OriginOS/MIUI), `SizeMode.Exact` + live `PlaybackService` Glance widget refresh, `ACTION_RECOGNIZE_SONG` intent routing, RTL/CJK/Indic typography fixes + `values-iw`/`values-in` (31 locale folders), WCAG AA `onPrimary` contrast, Android 13+ `<monochrome>` adaptive icons, and Sentry `auto-init=false` opt-in guard.

## [2.3.0] - 2026-12-24
### Added & Hardened (30-Agent 10+10+10 Wave Audit)
- **Full 3-Wave Audit & Sign-Off**: Executed all 30 specialist audits across Waves 1/3, 2/3, and 3/3 and synchronized all targets to **v2.3.0 (Build 28)**.
- **Security & Privacy Fixes**: Applied `WavePiiScrubber` + removed raw `userEmail` in `AppLogger.kt`, enforced strict HTTPS host checks in `ConnectServiceLoginScreen.kt`, and upgraded `AndroidPlatformActuals.kt` `memoryFallback` to `ConcurrentHashMap`.
- **5-OS Packaging & AltStore**: Renamed Winget manifest to `Tervixa.WaveMuzix.yaml`, added `packaging/ios/altstore-source.json`, and synced `seo/`, `DISTRIBUTION_CHECKLIST.md`, Homebrew, Flatpak AppStream, and `.github/workflows/ios-build.yml` to `2.3.0`.

## [2.2.0] - 2026-12-24
### Added
- **Complete iOS Build & Native Integration**: XcodeGen `iosApp/project.yml` (iOS 16.0+, `WaveMuzix` + `WaveWidgetsExtension` targets, App Group `group.com.tervixa.wavemuzix`), Apple `PrivacyInfo.xcprivacy` manifests, `WaveAudioSessionManager` (AirPlay/BT/background audio), `WaveNowPlayingBridge`, `WaveAudioEngineDSP` (10-band EQ + Reverb + Delay + clipping headroom guard), `WaveCarPlaySceneDelegate`, native WidgetKit `WaveWidgetsBundle`, and `.github/workflows/ios-build.yml` macOS-15 Xcode 16 CI workflow.
- **Discovery, Utility & Visual Polish Screens**: `WaveBrowseScreen`, `WaveMoodScreen`, `WavePodcastsScreen` (auto-resume ≥10-min episodes), `WaveCreditsScreen`, `WaveMoreAlbumsScreen`, `WaveDualCoverCrossfadeArt`, `WaveAutoEqCurvePreview`, `WaveShareCardBuilderScreen` (Song/Album/Playlist/Artist/Lyrics), `WaveRecognitionHistoryScreen` (200 tracks), `WaveAndroidAutoConfigScreen`, `WaveUnofficialBuildBanner`, and `StopScrollMarqueeText`.
- **Security, Flavor Isolation & R8 Hardening**: `WaveSecurityAndDi.kt` (`WaveServiceLocator`, `WavePiiScrubber`, `RedactedSecret`, Base32 8-char room codes, 90s TTL QR nonces, `wss://` & deep-link validation), isolated `src/full` vs `src/foss` bootstraps & manifests, F-Droid `dependenciesInfo { includeInApk = false }`, strict R8 Full Mode keep rules, `aboutlibraries.json`, and `ktor-client-websockets`.
- **Audit Fixes**: Added 8 missing base English fallback keys in `values/strings.xml`, aligned Large `TextSizeScale` to `1.18x`, redacted raw emails in `LoginViewModel.kt`, and upgraded `toMpvAudioFilterChain()` with full DSP filters + `alimiter` headroom protection.

# Changelog

## [2.1.0] - 2026-12-24 — Full Feature Parity Release (Widgets, 10-Band EQ/AutoEq, Listen Together, 28 Languages, Cast & Flavors)

### New Features & Modules
- **3 Jetpack Glance Home Screen Widgets**: Added `WaveTurntableWidget`, `WavePlaylistsWidget`, and `WaveListeningInsightsWidget` branded for WaveMuzix and registered in `AndroidManifest.xml`.
- **5 Distinct Adaptive Launcher Icons**: Added distinct vector adaptive icons for `Liquid Glass`, `Old-School`, `Minimal Light`, `Minimal Dark`, and `Pixel`.
- **28 Languages Localization**: Added localized string packs across Android `res/values-*` and Compose Multiplatform `composeResources/values-*`.
- **10-Band EQ, 22 Presets, Per-Output Curves, AutoEq & Full DSP**: Added `WaveEqualizerEngine.kt` with per-output curves (Speaker, Wired, Bluetooth, Cast), offline searchable AutoEq catalog + 8,850-profile `INDEX.md` parser, Delay, Reverb, Chorus, Flanger, Distortion, Headphone Crossfeed, Night Mode, Mono, Left/Right Balance, and 8D Spatial.
- **Social, Casting, Scrobbling & Diagnostics**: Added `WaveSocialHub.kt` (Listen Together synced rooms, Last.fm + ListenBrainz + Libre.fm with offline oldest-first retry queue, QR Login Sync, Google/LAN Cast router, 200-track Song Recognition history, Android Auto config, opt-out crash telemetry, and In-App Diagnostic Log Viewer).
- **Lyrics & AI Expansion**: Added 8 reorderable lyrics providers (WaveMuzix, LRCLIB, BetterLyrics, KuGou, NetEase, lrc.red, Spotify, YouTube Transcript), Multi-Script Romanizer (Greek, Cyrillic, Georgian, Hindi, Malayalam, Tamil, Bengali, Gujarati, Telugu, Kannada), and 12 AI translation providers including free no-key Kilo.
- **Playback Policies & Wrapped**: Added resume >=10-min tracks, pause on mute, flexible sleep timer (minutes / N songs / end of queue), separate Wi-Fi/Mobile/Download media quality, Smart Downloads / Downloaded-only mode, Blocklist + AiSList AI-artist filter, Listening Wrapped + 28-day heatmap + Share-as-Image card builder.
- **Themes & Build Flavors**: Added pure-black `AMOLED` theme, Text Size scale (`Small`/`Default`/`Large`), Stop-Scrolling Titles toggle, 3 Player Styles (`Classic`, `M3 Expressive`, `Apple Music`), Settings Search bar, `full` vs `foss` Gradle product flavors (`isMinifyEnabled = true` and `isShrinkResources = true` preserved), and Desktop `mpv`/FFmpeg process bridge.

## [2.0.0] - 2026-12-24 — Compose Multiplatform (Android, iOS, macOS, Windows & Linux)

### Multiplatform Architecture
- **Compose Multiplatform 1.8.2 + Kotlin 2.1.20 + AGP 8.8.2**: Added `:shared` KMP library (`commonMain`, `androidMain`, `iosMain`, `desktopMain`), `:desktopApp` native JVM Desktop host (macOS DMG, Windows MSI/EXE, Linux DEB/AppImage), and `iosApp/` SwiftUI Xcode host (`AVAudioSession` `.playback`, `OnFocusBehavior.DoNothing`, `120Hz` ProMotion).
- **100% `expect`/`actual` Platform Isolation**: Decoupled audio engine, EQ/8D FX, Ktor 3.1.0 networking + DoH/proxy, atomic local library store, single-source-of-truth `StateFlow` `WaveSettingsRepository`, fail-closed secure storage, auth/cloud sync, performance tiers, dynamic colors, and motion profiles.
- **Zero Android Regressions**: Preserved `:app` Android host (`versionCode 25`, `targetSdk 36`), `AdminPortalScreen.kt` (841 lines), and `NotificationPushScreen.kt` (242 lines) 100% intact.

### UI Parity & Polish
- **Skiko & HWUI Parity**: Density-aware hairline strokes (`0.75.dp` on `>= 2.0x` displays, `1.dp` on `< 2.0x` desktop monitors), Light-only soft ambient elevation, strict `0.dp` Dark drop shadows (fixed `WaveStandoutVisuals.kt` outlier), `CircleShape` pills, and `WaveMotion` springs.
- **Adaptive Layouts & Shortcuts**: Floating pill `BottomNavBar` (`< 600.dp`), floating `WaveNavigationRail` (`>= 600.dp`), `ExpandedTwoPane` Player (`>= 840.dp`), macOS unified transparent titlebar, and desktop keyboard shortcuts (`Space`, `Ctrl/Cmd+Arrows`, `Ctrl/Cmd+1..4`, `Esc`).
- **Performance Fix**: Reused `Path()` inside `WavySlider.kt` to eliminate per-frame allocations during playback.

### Distribution, ASO & Technical SEO
- Added `seo/` multiplatform web landing/download portal (`index.html` with OpenGraph, Twitter Cards, JSON-LD `SoftwareApplication` for all 5 OSes + `FAQPage`, `robots.txt`, `sitemap.xml`, `manifest.webmanifest`).
- Added 5-OS packaging metadata (`packaging/linux/`, `packaging/homebrew/`, `packaging/winget/`, `desktopApp/macos/`), `DISTRIBUTION_CHECKLIST.md`, and `.github/workflows/multiplatform-release.yml`.

## [1.7.0] - 2026-12-24
### Modern Minimal UI & Expressive Motion Overhaul
- **Core Design System & Motion Engine (`WaveMotion.kt`, `Theme.kt`, `NeonDesignTokens.kt`, `LiquidGlass.kt`, `GlassComponents.kt`)**:
  - Introduced `WaveMotion` with Material 3 Expressive spring physics (`OverlayEnterSpring`, `PressSpring`), emphasized cubic-bezier easings (`EmphasizedDecel`, `EmphasizedAccel`, `StandardSmooth`), `Modifier.modernPressScale()`, and theme-aware `Modifier.modernCardSurface()`.
  - Added `WaveShapes` (`12/20/24/28.dp`) across `WaveMuzixTheme` and `ForceDarkContent`, and softened non-AMOLED dark surfaces into stepped tonal graphite containers (`#0E0E10` -> `#141417` -> `#1A1A1E` -> `#222228` -> `#2B2B33`).
  - Eliminated neon/cyberpunk glows (`BlendMode.Plus`, harsh radial blooms, neon gradients) in favor of calm editorial tonal surfaces and crisp `0.6–0.75.dp` hairline borders.
  - Enforced strict **Light-only ambient drop shadows** and **`0.dp` Dark-theme drop shadows** across cards, bars, artwork, and floating capsules.
- **Navigation, Player, MiniPlayer, Sheets & Dialogs (`MainActivity.kt`, `BottomNavBar.kt`, `MiniPlayerBar.kt`, `PlayerScreen.kt`, `SoundCloudPlayerScreen.kt`, `UniversalTopBar.kt`, `SongOptionsBottomSheet.kt`, `AudioFxBottomSheet.kt`, `UpdateDialog.kt`, `QueueScreen.kt`)**:
  - Differentiated peer-tab transitions (subtle fade + scale + short slide) from drill-in depth navigation and upgraded Player/Queue overlays to damped `WaveMotion.OverlayEnterSpring`, gated on `SettingsManager.reactiveDisableHeavyAnimations`.
  - Transformed `MiniPlayerBar`, `WaveFilterChip`, `UpdateDialog` actions, `QueueScreen` load-more, and SoundCloud comment/reaction chips into sleek pill (`CircleShape` / 50%) capsules.
  - Unified floating bottom sheets and dialogs to `28.dp` corners with centered `36×4.dp` drag handles and `0.75.dp` hairlines; fixed light-mode `QueueSolidGrey` fallback in `UniversalTopBar`.
  - Removed dark-mode drop shadows from `PlayerScreen` artwork & metadata badges, unified artwork to `24.dp`, and toned down lyrics glow to a calm editorial highlight.
- **Core Screens & Settings (`HomeScreen.kt`, `SearchScreen.kt`, `LibraryScreen.kt`, `ArtistScreen.kt`, `SettingsScreen.kt`, `ManageAccountScreen.kt`)**:
  - Disabled top-right ambient glow on `HomeScreen` and removed `AmbientThemeGlow` from `SettingsScreen` and `QueueScreen`.
  - Upgraded `SearchScreen` pinned bar, `LibraryScreen` Play All / Shuffle / Filter controls, and `SettingsScreen` search bar to sleek pill (`CircleShape`) controls.
  - Fixed dark-mode `SleeveFan` drop shadow on `LibraryScreen`, modernized `ArtistScreen` About card (`20.dp`, light-only shadow), refined `SettingsScreen` section headers and `28.dp` dialogs, and made `ManageAccountScreen` fully theme-aware while keeping `AdminPortalScreen.kt` and `NotificationPushScreen.kt` untouched.

## [1.6.4] - 2026-12-24
### Security Hardening (20-Specialist Enterprise Audit)
- **WebView & JS Bridge Hardening (`ConnectServiceLoginScreen`)**: Replaced suffix `endsWith` host checks with strict `https://` exact/subdomain allowlisting (`spotify.com`, `discord.com`, `last.fm`), gated `WaveSpotifyBridge` strictly to Spotify/Discord, blocked non-HTTPS redirects, disabled `databaseEnabled`, and latched Last.fm auth polling.
- **Keystore & Backup Protection (`SecurePrefsHelper`, `DataBackupManager`, `file_paths.xml`, `data_extraction_rules.xml`)**: Stopped caching plaintext Keystore fallback globally, verified encrypted writes before removing legacy keys, scoped `FileProvider` strictly to `downloads/` and `share/`, excluded `app_metadata/` from cloud backup/transfer, expanded secret blocklist (`sp_dc`, `secret`, `password`, `auth`, `credential`, `bearer`, `private_key`, `home_feed_cache`) on both backup and restore, preserved `Long` keys on restore, and switched `settings.json` writes to atomic rename.
- **Path Traversal & External URL Validation (`DownloadWorker`, `DownloadManager`, `UpdateManager`, `MainActivity`, `HomeScreen`, `PlaylistImportRepository`, `RemoteControlRepository`, `NotificationPushScreen`)**: Added strict `videoId` allowlist regex + canonical-path containment checks before writing/deleting download files, sanitized export temp filenames, enforced `https://` + host validation on update intents, playlist imports, remote announcements, and push notification image URLs.
- **Zero Proxy/DoH Bypasses & PII Redaction**: Routed `RetrofitClient`, `MyDownloader`, `LastFmManager`, `SpotifyRepository`, `LyricsRepository`, `YouTubeRepository`, `RemoteControlRepository`, `PlaylistImportRepository`, and `DownloadManager` thumbnail fetches through `NetworkClientProvider` (now sharing a single base `ConnectionPool`/`Dispatcher` across timeout variants); redacted user emails from `LoginViewModel` and `FirebaseSyncManager` logs and stopped falling back to `phoneNumber` as `displayName`.

### Stability, Audio Engine & UI/Animation Fixes
- **Audio Engine & PlaybackService (`AudioFxManager`, `EightDAudioProcessor`, `AutoMixEngine`, `MusicPlayer`, `PlaybackService`)**: Fixed Android 12–15 `ForegroundServiceDidNotStartInTimeException` in `PlaybackService.onStartCommand`, released `mediaSession` before `MusicPlayer.release()`, fixed `crossfadeSkipAlbum` playback deadlock and `fadeBetween` cancellation guard, enabled 1–12s crossfade range in `AutoMixEngine`, isolated per-effect hardware FX errors with `Locale.US` CSV formatting and `LoudnessEnhancer` reset on disable, added `@Volatile phaseRadians`, guarded SponsorBlock segment bounds, concurrent queue shrink, `replaceMediaItem` index bounds, recycled bitmaps before `Palette.from`, and upgraded `WifiLock` for API 29+.
- **Player, Theme, Liquid Glass & Gestures (`PlayerScreen`, `Theme`, `LiquidGlass`, `WavySlider`, `MiniPlayerBar`, `StandardLoader`, `SoundCloudPlayerScreen`, `SettingsManager`)**: Fixed `PlayerScreen` delete-before-lookup downloaded audio file leak, wired `reactiveUseWaveformSeekbar` into `Material3PlayerScreen`, keyed `translatedLinesMap` on `(lyrics, targetTranslationLang)`, rebuilt dark typography inside `ForceDarkContent` to fix Light Mode dark-on-dark text, skipped `lens()` and zero-radius blur at 0% glass intensity, gated `WavySlider` infinite animation & `StandardLoader` on `reactiveDisableHeavyAnimations`, fixed `MiniPlayerBar` track-skip on `onDragCancel` and multi-fire vertical expand, guarded `SettingsManager` one-time Keystore migrations, and pruned 35+ unused imports and dead variables across core screens and ViewModels.
- **Build & Hygiene (`app/build.gradle.kts`, `AdminPortalScreen`, `NotificationPushScreen`)**: Escaped backslashes in `secretProp`, removed missing `benchmark-rules.pro` reference, and kept `AdminPortalScreen` and `NotificationPushScreen` intact.

## [1.6.3] - 2026-12-24
### Deep Multi-Domain Settings, DSP, Gesture & Reactivity Refinement
- **Audio & DSP**: Implemented real YouTube track loudness extraction (`fetchLoudnessDb`) so **Normalize Loudness** and **AutoMix** operate audibly; enforced **Downloaded Music Only** in `MusicPlayer.fetchAndPlay()`; fixed `AudioFxManager.setEnabled()` preamp volume refresh, `Locale.US` EQ band CSV persistence, and hardware effect teardown leaks in `MusicPlayer.release()`; prevented 8D Spatial Audio clipping (`1.02` gain); fixed `crossfadeSkipAlbum` `STATE_ENDED` deadlock and added `@Volatile` on `isCrossfadeTriggered`.
- **UI, Theme & Animations**: Added **Album Art** dynamic theme color source in `Theme.kt` and `SettingsScreen.kt`; fixed `ForceDarkContent` to follow active `themeColorSource`; gated `Material3PlayerScreen` on `useWaveformSeekbar`; skipped `LiquidGlass` `lens()` at 0% intensity and fixed remaining non-reactive `isLiquidGlass` reads in `SearchScreen` & `ArtistSelectionScreen`; gated heavy infinite animations (`ShimmerEffect`, `WavySlider`, lyrics pulse) on `disableHeavyAnimations`; added reusable zero-lag `SwipeableSongRow` supporting all 9 swipe actions.
- **Architecture & Sync**: Hydrated reactive settings & invalidated network clients after `FirebaseSyncManager.syncFromFirebase()`; aligned `MainViewModel` initial defaults with `SettingsManager`; removed orphaned `localTrackingEnabled`; added manual **Check for Updates Now** button; moved crossfade slider persistence to `onValueChangeFinished`.

## [1.6.2] - 2026-12-24
### Enterprise Settings Wiring & Parity Overhaul
- **UI, Theme & Layout**: Added `reactiveIsLiquidGlass` and wired `isLiquidGlass` cleanly across `GlassComponents`, `HomeScreen`, and `MainViewModel`; wired `translucentBottomBar` to `BottomNavBar` and `UniversalTopBar`; fixed `LiquidGlass` intensity scaling (`0%–100%`); separated `Default` vs `Custom` in `Theme.kt`; wired `blurPlayerBackground` to `SoundCloudPlayerScreen`; gated all remaining 33 `basicMarquee` sites across 8 screens behind `scrollLongText`; auto-synced app icon on theme change.
- **Audio, Playback & Quality**: Fixed `streamingQuality` option matching in `MusicPlayer.resolveStreamPriority()` and honored quality/bitrate in `YouTubeRepository.getStreamingUrl()`; added 4K (2160p) and 2K (1440p) video quality mapping; fixed inverted `isGaplessRenderingEnabled` prefetch logic; fixed `createPlayer()` DVC audio focus default; wired `crossfadeDurationSeconds` slider UI and live fade duration; added `crossfadeSkipAlbum` guard to `PlayerMessage` trigger; wired `isResumeLongTracks` playback seek restoration; fixed `smartDownloadsCount` caps; added `Play Music Video` toggle and Data Saver video sync.
- **Downloads, Network & Backup**: Wired `downloadQuality` into `DownloadManager`; switched `RetrofitClient` to dynamic `Call.Factory` and routed `MyDownloader` through live proxy/DoH; added `Custom` Secure DNS URL and encrypted `AI API Key` dialogs; added `Clear Search History` and immediate player cache trimming; added non-secret `settings.json` backup/restore + reactive hydration in `DataBackupManager`.

## [1.6] - 2026-12-24
### Settings Reactivity & Full Wiring Overhaul
- Hydrated all reactive `SettingsManager` Compose states on app startup (`SettingsManager.init` + `WaveMuzixApp.onCreate`) so saved theme, font, text size, Liquid Glass intensity, swipe actions, and animation settings persist immediately on launch.
- Converted 15 additional player, mini-player, lyrics, and UI settings to instant live Compose states (`translucentBottomBar`, `blurPlayerBackground`, `playerType`, `useWaveformSeekbar`, `floatingMiniLyricsEnabled`, `isKeepScreenOn`, `autoCheckUpdate`, `lyricsStyle`, `lyricsRomanization`, `lyricsOffsetMs`, `translationLanguage`, `animatedLyricsBackground`, `bassReactiveLyricsBackground`, `isDataSaverEnabled`, `preferredVideoQuality`).
- Wired `scrollLongText` (`basicMarquee`) across both `MiniPlayerBar` and `PlayerScreen` so disabling scrolling immediately switches long titles/artists to clean ellipsis.
- Wired `animatedLyricsBackground` and `bassReactiveLyricsBackground` into the live lyrics overlay background.
- Updated `MainActivity`, `MiniPlayerBar`, and `PlayerScreen` to read reactive settings directly with zero restart required.

## [1.4.4] - 2026-12-24

### Security
- **Encrypted Token & Cookie Storage (`SettingsManager.kt`)**: Migrated `spotifySpDcCookie`, `spotifyClientToken`, `lastFmSessionKey`, and `discordToken` from plaintext `SharedPreferences` into Android Keystore-backed `EncryptedSharedPreferences` (`SecurePrefsHelper`) with automatic migration for existing sessions.
- **Hardened Login WebView (`ConnectServiceLoginScreen.kt`)**: Disabled `allowFileAccess`, `allowContentAccess`, file-URL cross-origin access, and mixed HTTP content; added strict `spotify.com` / `discord.com` host validation on JS bridge and `onJsAlert` callbacks.
- **Removed Unused Permission (`AndroidManifest.xml`)**: Removed unused `RECORD_AUDIO` microphone permission.

### Performance & Reliability
- **Eliminated Main-Thread Disk Lag (`SettingsManager.kt`)**: Replaced all 91 synchronous `.commit()` disk writes (including 2-second playback position saves) with non-blocking `.apply()`.
- **Removed Dead Visualizer Code & Per-100ms Overhead (`MusicPlayer.kt`)**: Stripped 100+ lines of unreachable `Visualizer` code and removed per-100ms visualizer polling in `startProgressUpdate()`.
- **Bounded In-Memory Caches**: Added size caps and teardown cleanup across `MusicPlayer`, `NetworkClientProvider`, and `LyricsEnhancer` to prevent long-session RAM bloat.
- **Fixed SOCKS/HTTP Proxy Hostname Crash & Live Switching (`NetworkClientProvider.kt`, `MusicPlayer.kt`)**: Switched to `InetSocketAddress.createUnresolved` to prevent `NetworkOnMainThreadException` on startup, and made ExoPlayer's `OkHttpDataSource` dynamically pull the active client so Proxy & Secure DNS changes apply immediately without restarting.
- **Pause-Aware Sleep Timer (`MusicPlayer.kt`)**: Sleep timer now pauses its countdown while playback is paused and supports stopping after N songs.

### Added
- **Secure DNS (DNS-over-HTTPS)**: Cloudflare, Google, Quad9, AdGuard, and Custom DoH resolver built into `NetworkClientProvider` and Settings.
- **Playback & Interface Controls**: Added **Pause When Muted**, **Resume Long Tracks (10+ min)**, **Downloaded Music Only**, **Blocked Songs & Artists** filtering, **Use System Font**, and **Text Size** (`Small` / `Default` / `Large`).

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
