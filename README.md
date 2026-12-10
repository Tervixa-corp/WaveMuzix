# WaveMuzix (v2.5 — Neon Open-Source Edition)

**WaveMuzix** is a modern, open-source native Android music streaming & offline playback app built with **Jetpack Compose**, **Media3 ExoPlayer**, **Liquid Glass optics**, and **Material 3 Expressive** concentric dock architecture.

Built by **Tervixa Corp / Tervixa Forge** — licensed under **GNU GPL v3.0**.

## Highlights

- **Neon 2026 UI & Liquid Glass**: Concentric floating docks, grouped rounded bento containers (`24.dp`), Spotify-style quick-resume grid, vibrant mood/genre discovery tiles, and full Dark + Light Mode + Material You Dynamic Wallpaper support.
- **Next-Gen Audio Engine**: Media3 ExoPlayer with Crossfade (including DJ mode & same-album skip), Gapless playback, 10-band AudioFX Equalizer + Delay & Reverb DSP, SponsorBlock skipping, Proxy support (HTTP/SOCKS), and offline downloads.
- **Smart Lyrics & Playback**: Word-synced and line-synced lyrics, on-device ICU phonetic Romanization (`LyricsEnhancer`), and YouTube video playback.
- **Real Timestamped Analytics**: Powered by Room `PlayEventEntity` (non-destructive DB migrations) with listening stats, top artists/tracks, and shareable receipts.
- **Security-First Open-Source Architecture**:
  - Android Keystore-backed `EncryptedSharedPreferences` for YouTube cookies, Spotify `sp_dc`, Last.fm session keys, and Discord tokens.
  - Strict HTTPS-only `network_security_config.xml` and excluded secret vaults in `data_extraction_rules.xml`.
  - Remote Control bridge (`RemoteControlRepository`) ready for Tervixa Desktop Control Center integration.

## Building Locally

1. Clone this repository and open it in **Android Studio** (JDK 17+).
2. Copy `local.properties.example` to `local.properties` and optionally configure your Last.fm, Firebase RTDB, or release signing properties.
3. Copy `app/google-services.example.json` to `app/google-services.json` (or provide your own Firebase project config).
4. Sync Gradle and run the `debug` variant.

## Security & Contributing

- See [SECURITY.md](SECURITY.md) to report vulnerabilities privately.
- See [CONTRIBUTING.md](CONTRIBUTING.md) for development guidelines.
- Licensed under [GNU GPL v3.0](LICENSE).
