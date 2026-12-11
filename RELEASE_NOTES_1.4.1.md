# WaveMuzix 1.4.1

Release `1.4.1` (`versionCode 16`) fixes the release-only crash affecting GitHub Actions release APKs and resolves remaining polish issues from 1.4.

## Highlights & Fixes
- **Fixed Release-Only Crash (R8 Full Mode)**: Added missing ProGuard/R8 keep rules for Google Tink (`EncryptedSharedPreferences`), Protobuf-JavaLite, NewPipeExtractor, Retrofit/Gson DTOs, `kotlin.Pair`/`Triple`, Haze/Backdrop, and Media3, plus `res/raw/keep.xml` so resource shrinking never strips launcher alias icons or preloaded fonts.
- **Hardened Startup & Secure Storage**: Widened `SecurePrefsHelper` fallback to catch `Throwable`, eliminated `mediaSession!!` in `PlaybackService`, and re-enabled `SourceFile,LineNumberTable` for readable crash logs.
- **CI & Hygiene Improvements**: Added `.gitattributes` and updated GitHub Actions CI to support dynamic release versioning, automatic release publishing, and optional `GOOGLE_SERVICES_JSON_BASE64` Firebase injection.

## Download
- APK: `WaveMuzix-1.4.1-stable.apk`
- Install directly over `1.4` (`versionCode 15`) without uninstalling.
