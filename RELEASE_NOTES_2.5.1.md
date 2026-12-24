# WaveMuzix 2.5.1 — Ultimate Changelog (v2.5.0 → v2.5.1)

**Build 31 · versionName 2.5.1 · versionCode 31 · `com.tervixa.wavemuzix` · minSdk 26 · targetSdk 36 · compileSdk 36**

## Release artifact
- APK: `WaveMuzix-2.5.1-stable.apk`
- Size: 16,688,967 bytes
- SHA-256: `bbdd4fd21588daa6a345f55ca287d12fe09298de4597228a8c1509093adba45e`
- Signed: Sig Scheme v2, cert `CN=WaveMuzix, OU=Mobile, O=Tervixa, C=IN` (alias `wavemuzix`)

## Summary
v2.5.1 is a focused follow-up to v2.5.0. It restores legacy home-card compatibility, adds SimpMusic-style settings components, adjusts the build to compileSdk 36, and hardens shared-module compilation. Across `app/src` and `shared/src`: 34 files changed, +1,688 / −1,779 lines; 1 new file (`HomeLegacyCompatCards.kt`) and 1 new package (`settings/SimpStyleSettingComponents.kt`); `WaveHomeCards.kt` removed in favor of `HomeLegacyCompatCards.kt`.

## Added
- `app/src/.../screens/HomeLegacyCompatCards.kt` — legacy-compatible home cards (artist/playlist/song) for older layouts.
- `app/src/.../screens/settings/SimpStyleSettingComponents.kt` — SimpMusic-style setting components.

## Changed
- Build: `compileSdk` 37 → 36 (app + shared); `versionCode` 30 → 31, `versionName` 2.5.0 → 2.5.1.
- Shared module: Haze metadata-version check now applied via `tasks.withType<KotlinCompilationTask>` plus per-target `freeCompilerArgs` (`-Xskip-metadata-version-check`); removed kotlin-stdlib resolution-strategy override.
- `AndroidManifest.xml`, `MusicPlayer.kt`, `YouTubeRepository.kt`, `WaveTurntableWidget.kt`: incremental fixes.
- Home screen pipeline: `WaveHomeAnimations.kt`, `WaveHomeTopBarActions.kt`, `HomeScreen.kt` updated.
- Screens: `AdminPortalScreen.kt`, `ArtistScreen.kt`, `LibraryScreen.kt`, `LoginViewModel.kt`, `PlayerScreen.kt`, `PlaylistScreen.kt`, `QueueScreen.kt`, `SearchScreen.kt`, `SettingsScreen.kt`, `SoundCloudPlayerScreen.kt` updated.
- Shared: `WaveWrappedEngine.kt`, `WaveSecurityAndDi.kt`, `WaveLyricsNetworkClient.kt`, `WaveDiscoveryScreens.kt` updated.
- Packaging metadata (`homebrew/wavemuzix.rb`, linux metainfo), `seo/*`, `desktopApp/build.gradle.kts`, `gradle/libs.versions.toml`.

## Removed
- `app/src/.../screens/WaveHomeCards.kt` (replaced by `HomeLegacyCompatCards.kt`).

## Build facts
- Gradle 9.3.1, Kotlin 2.1.20, AGP 9.1.1, KSP 2.1.20-1.0.32, Compose (Kotlin 2.1), Haze 2.0.1.
- `:app:assembleFullRelease` → BUILD SUCCESSFUL (3m 46s).
- `:app:compileFullDebugKotlin` → BUILD SUCCESSFUL.
- Lint-vital tasks skipped to avoid JVM heap thrashing; no runtime/device test performed.

## Not verified
- No on-device or emulator run; iOS/desktop builds not produced; FOSS flavor not released.