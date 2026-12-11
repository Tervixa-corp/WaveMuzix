# WaveMuzix 1.4.1

Release `1.4.1` (`versionCode 16`) fixes the release-only crash affecting GitHub Actions release APKs and resolves remaining UI/settings polish issues from 1.4.

## Highlights & Fixes
- **Fixed Release-Only Crash (R8 Full Mode)**: Added missing ProGuard/R8 keep rules for Google Tink (`EncryptedSharedPreferences`), Protobuf-JavaLite, NewPipeExtractor, Retrofit/Gson DTOs, `kotlin.Pair`/`Triple`, Haze/Backdrop, and Media3, plus `res/raw/keep.xml` so resource shrinking never strips launcher alias icons or preloaded fonts.
- **Hardened Startup & Secure Storage**: Widened `SecurePrefsHelper` fallback to catch `Throwable` and guarded `MainViewModel` offline cache deserialization against null/corrupted JSON.
- **Settings Polish**: Added **SoundCloud** to the *Now Playing / Player Screen Design* selector and wired *About Us → Version* to display `BuildConfig.VERSION_NAME` (`v1.4.1`).
- **Code & CI Improvements**: Removed remaining `!!` unwraps in `PlaybackService` and `MusicPlayer`, cleaned up unused `HomeScreen` parameter, added `.gitattributes`, and updated GitHub Actions CI to support dynamic release versioning and optional `GOOGLE_SERVICES_JSON_BASE64` Firebase injection.

## Download
- APK: `WaveMuzix-1.4.1-stable.apk`
- Install directly over `1.4` (`versionCode 15`) without uninstalling.
