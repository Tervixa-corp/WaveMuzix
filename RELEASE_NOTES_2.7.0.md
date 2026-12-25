# WaveMuzix 2.7.0 — Release Notes

**Build 33 · versionName 2.7.0 · versionCode 33 · `com.tervixa.wavemuzix` · minSdk 26 · targetSdk 36 · compileSdk 36**

## Release artifact
- APK: `WaveMuzix-2.7.0-stable.apk`
- Size: 16,686,331 bytes
- SHA-256: `4801f21a72e95e637c7def69573ba71198e87be43e589bba57f525f913ab617d`
- Signed: Sig Scheme v2, cert `CN=WaveMuzix, OU=Mobile, O=Tervixa, C=IN` (alias `wavemuzix`)

## Summary
v2.7.0 follows v2.5.1. It renames several UI components to Wave-prefixed names to strip out unwanted naming, bumps versionCode to 32, and includes incremental fixes across app and shared modules. Across `app/src` and `shared/src`: 151 files changed, +2,217 / −4,156 lines.

## Renamed (Wave-prefixed)
- `SimpStyleSettingComponents.kt` → `WaveSettingComponents.kt`
- `GlassLuminance.kt` → `WaveGlassLuminance.kt`
- `HeartBurstEffect.kt` → `WaveHeartBurst.kt`
- `LiquidGlass.kt` → `WaveLiquidGlass.kt`
- `AutoBackupWorker.kt` → `WaveAutoBackupWorker.kt` (references updated in `MainViewModel.kt`, `SettingsScreen.kt`)
- `RadioBuilderScreen.kt` → `WaveRadioBuilderScreen.kt`

## Changed
- Build: `versionCode` 31 → 32, `versionName` 2.5.1 → 2.7.0.
- Incremental updates across screens, data, repository, shared modules.

## Build facts
- Gradle 9.3.1, Kotlin 2.1.20, AGP 9.1.1, KSP 2.1.20-1.0.32, Compose (Kotlin 2.1), Haze 2.0.1.
- `:app:assembleFullRelease` → BUILD SUCCESSFUL.
- `:app:assembleFossDebug` → BUILD SUCCESSFUL.

## Not verified
- No on-device or emulator run; iOS/desktop builds not produced; FOSS flavor not released.