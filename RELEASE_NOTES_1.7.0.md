# WaveMuzix 1.7.0

**Ultimate changelog since 1.4.3 (versionCode 18 → 24).** This release bundles the 1.4.4 security/performance hardening, the 1.6.x settings/DSP/reactivity overhauls, the 1.6.4 enterprise security audit, and the 1.7.0 Modern Minimal UI & Expressive Motion overhaul.

## Highlights

- **Modern Minimal UI & Expressive Motion (1.7.0)**: New `WaveMotion` engine with Material 3 Expressive spring physics, `WaveShapes`, stepped tonal graphite dark surfaces, calm editorial tonal surfaces with crisp hairline borders, light-only ambient drop shadows, and `0.dp` dark-theme shadows. Peer-tab vs drill-in navigation transitions, pill capsules, unified 28.dp sheets/dialogs. Modernized Home, Search, Library, Artist, Settings, and Manage Account screens.
- **Security hardening (1.6.4)**: 20-specialist enterprise audit — strict HTTPS host allowlisting for WebView/JS bridge, Keystore/backup protection, path-traversal and external-URL validation, proxy/DoH bypass closure, PII redaction. Audio engine and PlaybackService stability fixes.
- **Settings, DSP, gestures, reactivity (1.6.0–1.6.3)**: Deep multi-domain settings, real YouTube loudness extraction for Normalize Loudness/AutoMix, enterprise settings wiring, reactive live Compose states, secure DNS (DoH), pause-when-muted, downloaded-music-only, blocked songs/artists, text size, album-art dynamic theme color.
- **Security & performance (1.4.4)**: Encrypted token/cookie storage, hardened login WebView, removed unused RECORD_AUDIO permission, eliminated main-thread disk lag, bounded caches, SOCKS/HTTP proxy crash fix, pause-aware sleep timer, Secure DNS, playback/interface controls.

## Version

- `versionName = "1.7.0"`, `versionCode = 24`
- Package: `com.tervixa.wavemuzix`

## APK

- `WaveMuzix-1.7.0-stable.apk`
- In-app updates open https://wavemuzix.tervixa.in/
