# WaveMuzix v1.4

## Highlights (Full SimpMusic v2.7.0+ Parity & Crash Hardening)

### New Features
- **Radio Builder (`Create -> Radio`)**: Combine seed artists, songs, and genres with Artist Variety, Music Discovery, and Mood Filters; save favorite presets.
- **Replay Mix**: Daily-refreshing mix powered by your Room `PlayEventEntity` 7-day and 30-day listening history.
- **Spotify & Apple Music Playlist Import**: Paste any public Spotify or Apple Music playlist URL to match and import tracks straight into WaveMuzix.
- **SoundCloud Now Playing Style**: Full-bleed artwork card, interactive scrolling waveform seekbar, timestamped comment overlays, and quick-reaction chips.
- **iOS 27 Liquid Glass Look Slider**: Tune glass refraction and blur depth continuously in Settings.
- **8D Spatial Audio DSP (`EightDAudioProcessor`)**: Real-time stereo head-rotation processor with 3–30s revolution period and CW/CCW direction control.
- **Loudness & Drop-Aware AutoMix (`AutoMixEngine`)**: Fades cleanly over outgoing outros without cutting final drops.
- **AMOLED Pure Black Theme + Music App Colour Presets**: True `#000000` AMOLED mode and Spotify, SoundCloud, Apple Music, and YouTube Music accent presets.
- **5-Icon App Icon Picker**: Switch between Auto, Liquid Glass, Classic Light, Classic Dark, Minimalism Light, and Minimalism Dark.
- **Search in Settings & Scroll Long Text Toggle**: Live settings search bar and marquee opt-out.
- **Multi-Provider AI Catalog**: Support for Gemini, OpenRouter, Groq, DeepSeek, Mistral AI, xAI, Together AI, Fireworks AI, Cerebras, and Anthropic.
- **Offline LRC/eLRC Lyrics Editor, Delete Lyrics & Remix/Live Guard**: Add or edit synced lyrics offline, suppress bad matches, and prevent remix/live tracks from pulling studio-original lyrics.
- **Song Recognition Quick Settings Tile & Android Auto Support**: Quick Settings tile (`Recognize song`) and `automotive_app_desc.xml` media browser registration.
- **Expanded Equalizer Preamp (`-30 dB` to `+8 dB`)**: Smooth volume attenuation for gaming/streaming background listening.

### Crash Fixes & Open-Source Hardening
- Removed committed `app/google-services.json`, RTDB export, root debug dumps, and duplicate CI workflow; installed full GNU GPL v3.0 `LICENSE`.
- Guarded all Firebase calls (`LoginViewModel`, `AdminPortalScreen`, `ManageAccountScreen`, `LibraryScreen`, `MainViewModel`, `NotificationPushScreen`, `AppLogger`) behind `FirebaseGuard.isReady()`.
- Fixed ExoPlayer wrong-thread access in `warmUpRestoredSongCache`, scoped `DownloadManager.cancelAllDownloads` to `"wavemuzix_download"`, hardened `00:00` network-drop recovery and 10-min background service survival, fixed Compose `LazyColumn`/`LazyRow` duplicate-key crashes, and eliminated unsafe `!!` force-unwraps across screens.

## Update: crash fix (versionCode 15)

This build fixes a crash. Install over the old 1.4 build; you do not need to uninstall.
