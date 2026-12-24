<p align="center">
  <img src="assets/readme/wave-muzix-banner.svg" alt="WaveMuzix Banner" width="100%" />
</p>

# WaveMuzix `v2.6.0`

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Android CI](https://github.com/Tervixa-corp/WaveMuzix/actions/workflows/android.yml/badge.svg)](https://github.com/Tervixa-corp/WaveMuzix/actions/workflows/android.yml)
[![Release](https://img.shields.io/github/v/release/Tervixa-corp/WaveMuzix)](https://github.com/Tervixa-corp/WaveMuzix/releases)

**WaveMuzix** is a modern, open-source native Android music streaming & offline playback app built with **Jetpack Compose**, **Media3 ExoPlayer**, **Liquid Glass optics**, and **Material 3 Expressive** concentric dock architecture.

Built by **Tervixa Corp / Tervixa Forge** — licensed under **GNU GPL v3.0**.

## Highlights

- **Neon UI & Liquid Glass**: Concentric floating docks, grouped rounded bento containers (`24.dp`), quick-resume grid, vibrant mood/genre discovery tiles, and Dark + Light Mode + Material You Dynamic Wallpaper support.
- **Next-Gen Audio Engine**: Media3 ExoPlayer with Crossfade (including DJ mode & same-album skip), Gapless playback, 10-band AudioFX Equalizer + Delay & Reverb DSP, SponsorBlock skipping, Proxy support (HTTP/SOCKS), and offline downloads.
- **Smart Lyrics & Playback**: Word-synced and line-synced lyrics, on-device ICU phonetic Romanization (`LyricsEnhancer`), and YouTube video playback.
- **Real Timestamped Analytics**: Powered by Room `PlayEventEntity` (non-destructive DB migrations) with listening stats, top artists/tracks, and shareable receipts.
- **Security-First Open-Source Architecture**:
  - Android Keystore-backed `EncryptedSharedPreferences` for YouTube cookies, Spotify `sp_dc`, Last.fm session keys, and Discord tokens.
  - Strict HTTPS-only `network_security_config.xml` and excluded secret vaults in `data_extraction_rules.xml`.
  - Remote Control bridge (`RemoteControlRepository`) ready for Tervixa Desktop Control Center integration.

## Building Locally

1. Clone this repository and open it in **Android Studio** (JDK 17+).
2. *(Optional)* Copy `local.properties.example` to `local.properties` to configure Last.fm, Firebase RTDB, or release signing properties.
3. *(Optional — Firebase is not required)* The app builds and runs out-of-the-box without `app/google-services.json`. To enable Firebase Auth/Sync, copy `app/google-services.example.json` to `app/google-services.json` and fill in your own Firebase project credentials.
4. Sync Gradle and run the `debug` variant (`./gradlew assembleDebug`).

For FOSS / F-Droid build guidance, see [docs/FOSS_BUILD.md](docs/FOSS_BUILD.md).

## Documentation, Security & Contributing

- [CHANGELOG.md](CHANGELOG.md) — Version history and release notes
- [CONTRIBUTING.md](CONTRIBUTING.md) — Development and pull request guidelines
- [SECURITY.md](SECURITY.md) — Private vulnerability reporting policy
- [PRIVACY_POLICY.md](PRIVACY_POLICY.md) — Data handling & privacy commitments
- Licensed under [GNU GPL v3.0](LICENSE).

## References & Acknowledgments

WaveMuzix's UI design and workflow are inspired by and referenced from open-source Android music clients:

- **[SimpMusic](https://github.com/maxrave-dev/SimpMusic)** by **maxrave-dev**
- **[InnerTune](https://github.com/z-huang/InnerTune)** by **z-huang**
