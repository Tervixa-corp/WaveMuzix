# WaveMuzix 2.5.0 — Ultimate Changelog (v2.4.0 → v2.5.0)

**Build 30 · versionName 2.5.0 · versionCode 30 · `com.tervixa.wavemuzix` · minSdk 26 · targetSdk 36**

This is the complete old-code vs new-code changelog for the 2.5.0 release. It compares `WaveMuzix-v2.4.0` (Build 29) with `WaveMuzix-v2.5.0` (Build 30): **37 changed Android source files, +4,720 / −1,258 lines, plus 12 new files (~4,500 lines)**. It also records the build blockers and security issues fixed in 2.5.0 so the release builds clean and safe.

---

## 1. New: Redesigned Home Screen

- **Single 56dp sticky header** (`HomeScreen.kt` rewrite, 677 lines): starts transparent over the top ambient artwork glow (`WaveHomeAmbientGlow`, +140dp overflow) and switches to Haze 2.0.1 glass blur on scroll with `AnimatedContent`. Holds the account dropdown (`WaveHomeAccountButton`), the mood filter strip, and the Create & Explore pill (`WaveHomeCreateButton` → `WaveCreateSheet`).
- **Top Mood & Category Filter Chips** (`HomeFilterEngine.kt`, 152 lines): full YouTube Music `FEmusic_home` protobuf filter strip — All, Relax, Sleep, Energize, Sad, Romance, Feel good, Workout, Party, Commute, Focus, Rain & Ambient. Includes a 15-minute 16-entry LRU cache, expandable dismiss button, rotating sweep-gradient loading border, and 24-step smoothstep horizontal edge fades (`WaveHomeChipGroup.kt`, 285 lines).
- **Tactile animations** (`WaveHomeAnimations.kt`, 477 lines): `waveBouncyClick` spring press, desktop/tablet `waveHoverZoom` + floating `WaveHoverPlayButton`, staggered `waveCardEntrance`, and a 6-bar Canvas `WaveAudioPlayingIndicator` equalizer on the playing track.
- **Feed sections** (`WaveHomeAdapterItems.kt`, 577 lines):
  - Quick Picks 4-row snap-fling grid with Play All (`MusicPlayer.playQueue`).
  - Country-scoped Charts with `WaveChartCountryDropdown` — Top Songs, Top Music Videos, Top Artists (`components/charts/WaveChartComponents.kt`, 508 lines; `MainViewModel.selectChartCountry`, `loadHomeCharts`).
  - Moods & Moments 4-row colored-stripe grid (`WaveMoodCategoryCard.kt`, 139 lines; `WaveMoodDefaults`).
  - WaveMuzix Recap entry card (`WaveWrappedEntryCard`).
  - Shimmer skeleton (`WaveHomeShimmer.kt`, 323 lines), offline/downloaded-only banner and recovery state (`WaveOfflineCachedBanner`, `WaveOfflineErrorState`).
- **Branding** (`WaveHolderPainter.kt`, 224 lines; `WaveBadges.kt`, 239 lines): official WaveMuzix dark/light vector logo placeholders (`WaveHolderPainter`, `WavePlaylistCollageThumbnail`, `WaveFiveImagesComponent`). All "Wave Muzix" UI strings normalised to "WaveMuzix".
- **Restored shared cards** (`WaveHomeCards.kt`, 297 lines): `PlaylistCard`, `ArtistCard`, `VideoHorizontalRow`, `VideoCard` were missing after the Home rewrite and are needed by Artist and Search screens. Restored from 2.4.0 so the app compiles and behaves the same.

## 2. Fixed: Build blockers that were in the 2.5.0 snapshot

The 2.5.0 source folder arrived unfinished and did not compile. Fixed:

- **Gradle / toolchain**: AGP 8.8.2 → 9.1.1 and `compileSdk` 36 → 37 (`app`, `shared`) — Compose Material3 1.5.0-alpha27 requires AGP 9.1.0+ and API 37. Added `-Xskip-metadata-version-check` for `:shared` (android, desktop, iOS) so the Haze 2.0.1 library (Kotlin 2.4 metadata) links with Kotlin 2.1.20.
- **`:shared` compile errors**:
  - `WaveSecurityAndDi.kt`: 5 regex strings had single backslashes (`\s`, `\d`, `\-`) → fixed to valid escapes.
  - `WaveDiscoveryScreens.kt`: added the `fontWeight` parameter used by `WaveAdvancedUtilityScreens.kt`.
- **`PlayerScreen.kt`**: two truncated statements (`settingsManager.                    },`) restored to `settingsManager.lyricsStyle = newStyle`; removed the invalid `activeColor` / `inactiveColor` arguments from `AppleLiquidSlider`.
- **`HomeScreen.kt`**: called `MainViewModel.loadHome(...)` / `loadMoreHome(...)` which do not exist → now uses the real `refreshFeed(...)` and `loadMore(...)`; `playlistRepository.getAllPlaylists()` / `favoriteRepository.getAllFavorites()` → `playlistRepository.allPlaylists` / `favoriteRepository.favorites`; unread badge now uses `AppNotificationManager.hasUnread`.
- **Missing imports**: `LocalIsDarkTheme` (wrong package `ui.theme` → `uiresource.components`) in `ArtistScreen`, `LibraryScreen`, `SearchScreen`; `AudioManager` in `MusicPlayer`; `border` + `CircleShape` in `QueueScreen`; `LocalPerformanceConfig` import path in `SoundCloudPlayerScreen`.
- **Widgets**: `WaveTurntableWidget` called `MusicPlayer.pause()/resume()/playPrevious()/playNext()` which do not exist → restored working `togglePlayPause(context)`, `playPreviousInQueue(context)`, `playNextInQueue(context)`.
- **Charts**: `YouTubeRepository` used `artist.subscribers` → `artist.subscriberCountText`.
- **Top bar**: `WaveHomeTopBarActions` passed `contentDescription` to `WaveUserAvatar` → `name`.

## 3. Security & stability fixes

- **Removed all 25 `!!` force-unwraps** in screens and the shared lyrics client (PlaylistScreen ×12, ArtistScreen ×5, LibraryScreen ×3, SearchScreen ×3, QueueScreen ×1, AdminPortalScreen ×1, `WaveLyricsNetworkClient` ×2). Dialogs now use null-safe `?.let` with a captured song value; playlist header/actions guard against a null detail.
- **OTP generation**: `(100000..999999).random()` (insecure `java.util.Random`, 3 sites in `LoginViewModel`) → `SecureRandom().nextInt(900000) + 100000`.
- **Widget receivers**: `WaveTurntableWidgetReceiver`, `WavePlaylistsWidgetReceiver`, `WaveListeningInsightsWidgetReceiver` set to `android:exported="false"` (they only receive system APPWIDGET_UPDATE broadcasts).
- **Placeholders**: `wavemuzix.example` → `wavemuzix.tervixa.in` in `seo/index.html` (17), `seo/sitemap.xml` (7), `seo/robots.txt`, `packaging/linux/com.tervixa.wavemuzix.metainfo.xml`, `packaging/homebrew/wavemuzix.rb`, `desktopApp/build.gradle.kts` maintainer mail, and `DISTRIBUTION_CHECKLIST.md`.

## 4. Changed files (2.4.0 → 2.5.0)

App code (`app/src`): 37 files changed. Modified highlight files: `HomeScreen.kt`, `MainViewModel.kt`, `MusicPlayer.kt`, `SettingsManager.kt`, `DownloadManager.kt`, `YouTubeRepository.kt`, `UnifiedMusicRepository.kt`, `MainActivity.kt`, `AndroidManifest.xml`, `PlayerScreen.kt`, `ArtistScreen.kt`, `LibraryScreen.kt`, `SearchScreen.kt`, `QueueScreen.kt`, `PlaylistScreen.kt`, `AdminPortalScreen.kt`, `SoundCloudPlayerScreen.kt`, `LoginScreen.kt`, `LoginViewModel.kt`, `WaveTurntableWidget.kt`, `WaveHomeTopBarActions.kt`, `UpdateDialog.kt`, `UniversalTopBar.kt`, `WaveImage.kt`, `NetworkUtils.kt`, `baseline-prof.txt`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, `shared/build.gradle.kts`.
New files: `HomeFilterEngine.kt`, `WaveBadges.kt`, `WaveHolderPainter.kt`, `WaveHomeAdapterItems.kt`, `WaveHomeAnimations.kt`, `WaveHomeChipGroup.kt`, `WaveHomeSectionStyles.kt`, `WaveHomeShimmer.kt`, `WaveHomeTopBarActions.kt`, `WaveMoodCategoryCard.kt`, `charts/WaveChartComponents.kt`, `WaveHomeCards.kt`.

## 5. Build & release facts

- Release APK: **`WaveMuzix-2.5.0-stable.apk`** (Full flavor: Firebase, Cast, Sentry; R8 minified + resource shrunk; signed with the WaveMuzix release key `CN=WaveMuzix, O=Tervixa`, APK Signature Scheme v2).
- Size: 16,751,785 bytes. SHA-256: `ae103203b6b60c2b59e3601b187b51cc686bbb94987b4b39f1d4f972e0c8c4f2`.
- Checks run: `:app:compileFullDebugKotlin` → BUILD SUCCESSFUL; `:app:assembleFullDebug` → BUILD SUCCESSFUL (47 MB debug APK); `:app:assembleFullRelease` → BUILD SUCCESSFUL (5m 31s).
- Firebase project `wavemuzix-8225f`: Google Services values generated for the Full release (`processFullReleaseGoogleServices`).
- FOSS flavor: not built in this run.

## 6. Upgrade notes

- In-app update check reads Firestore `app_config/update_info`: `latest_version` (integer) and `update_url`. Users on Build 29 or lower see the update dialog and are sent to https://wavemuzix.tervixa.in/.
- In-place upgrade over 2.4.0 works (same applicationId, same signing key, versionCode 30 > 29).
- Known limitation: no device/emulator runtime test was done on this machine; verification was build + signature + version metadata only. iOS build still needs macOS with Xcode.
