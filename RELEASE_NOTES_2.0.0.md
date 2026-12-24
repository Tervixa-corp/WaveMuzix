# WaveMuzix 2.0.0

**Ultimate changelog since 1.7.0 (versionCode 24 → 25).** This release is the full Compose Multiplatform migration: one shared Kotlin codebase now ships Android, iOS, and desktop (macOS, Windows, Linux) builds.

## Highlights

- **Compose Multiplatform 1.8.2 + Kotlin 2.1.20 + AGP 8.8.2**: New `:shared` KMP library (`commonMain`, `androidMain`, `iosMain`, `desktopMain`), `:desktopApp` native JVM desktop host, and `iosApp/` SwiftUI Xcode host.
- **expect/actual platform isolation**: Audio engine, EQ/8D FX, Ktor 3.1.0 networking + DoH/proxy, atomic local library store, single-source-of-truth `StateFlow` settings, fail-closed secure storage, auth/cloud sync, performance tiers, dynamic colors, and motion profiles are now shared.
- **Zero Android regressions**: `:app` Android host preserved (versionCode 25, targetSdk 36); `AdminPortalScreen.kt` and `NotificationPushScreen.kt` kept intact.
- **UI parity**: Density-aware hairline strokes, light-only soft ambient elevation, strict 0.dp dark drop shadows, CircleShape pills, WaveMotion springs; floating pill bottom nav (<600.dp), WaveNavigationRail (>=600.dp), ExpandedTwoPane player (>=840.dp); macOS transparent titlebar; desktop keyboard shortcuts.
- **Performance**: Reused `Path()` in `WavySlider.kt` to remove per-frame allocations during playback.
- **Distribution & SEO**: Added `seo/` multiplatform landing/download portal, 5-OS packaging metadata, `DISTRIBUTION_CHECKLIST.md`, and `.github/workflows/multiplatform-release.yml`.

## Version

- `versionName = "2.0.0"`, `versionCode = 25`
- Package: `com.tervixa.wavemuzix`

## APK / Downloads

- Android: `WaveMuzix-2.0.0-stable.apk`
- Desktop: macOS DMG, Windows MSI/EXE, Linux DEB/AppImage
- iOS: built via Xcode from `iosApp/`
- In-app updates open https://wavemuzix.tervixa.in/
