# WaveMuzix v2.3.0 (Build 28)

Released 2026-12-24 — verified across all 30 specialist engineering audits (3 sequential 10-agent waves).

## Highlights
- **30-Agent Full Feature Parity & Security Audit**: Completed Waves 1/3 (Audio, DSP, Playback, Lyrics, Networking, Storage, Downloads), 2/3 (Settings, QR Sync, Discovery, Now Playing, Wrapped, Glance/Auto, 29 Locales, AMOLED, Liquid Glass, Responsive), and 3/3 (Security, Cloud/FOSS, Motion, 120Hz Transitions, Metal/Low-RAM, Gestures, 5-OS Packaging, SEO, CI/CD, Enterprise Sign-Off).
- **Complete iOS Build & Native Integration**: XcodeGen `iosApp/project.yml`, `PrivacyInfo.xcprivacy`, `WaveAudioSessionManager`, `WaveNowPlayingBridge`, `WaveAudioEngineDSP` (full headroom guard + 85% delay cap), `WaveCarPlaySceneDelegate`, native WidgetKit `WaveWidgetsBundle`, AltStore source feed, and `.github/workflows/ios-build.yml`.
- **Android Full vs FOSS Flavor Hardening**: Zero GMS/Cast/Sentry leakage into FOSS (`processFoss*GoogleServices` disabled, `dependenciesInfo { includeInApk = false }`), R8 Full Mode rules, and `isMinifyEnabled = true` / `isShrinkResources = true` preserved.
- **Security Hardening**: `AppLogger.kt` PII scrubbing (`userEmail` removed), `ConnectServiceLoginScreen.kt` strict HTTPS host matching, thread-safe `ConcurrentHashMap` fallback in `AndroidPlatformActuals.kt`, Base32 8-char room codes, and 90s TTL QR nonces.
- **Version Sync Across All 5 OS Targets**: Unified `2.3.0` (`versionCode 28`) across Android, iOS, Desktop, Winget (`Tervixa.WaveMuzix.yaml`), Homebrew, Flatpak AppStream, SEO portal, and CI workflows.
