# WaveMuzix v2.0.0 — 5-OS Distribution, ASO & SEO Checklist

## 1. Android (Google Play & F-Droid)
- Target SDK: **API 36 (Android 16)** (`versionName = "2.0.0"`, `versionCode = 25`).
- Signed `.aab` via Play App Signing + reproducible `foss` build option without proprietary SDKs.
- Listing: Title (`WaveMuzix: Music Player`, 23/30 chars), Short Description (75/80 chars), 512×512 PNG icon, 1024×500 Feature Graphic, 2–8 screenshots.

## 2. iOS (App Store Connect & TestFlight)
- Bundle ID: `com.tervixa.wavemuzix`, `CFBundleShortVersionString = 2.0.0`, `CFBundleVersion = 25`.
- `Info.plist`: `UIBackgroundModes: [audio, fetch]`, `CADisableMinimumFrameDurationOnPhone = true`, `ITSAppUsesNonExemptEncryption = false`, `NSAllowsArbitraryLoads = false`.
- Metadata: App Name (≤30 chars), Subtitle (≤30 chars), Keywords (≤100 UTF-8 bytes), Privacy Policy + Support URLs, `PrivacyInfo.xcprivacy`.

## 3. macOS (DMG Notarization & Homebrew Cask)
- Hardened Runtime entitlements in `desktopApp/macos/entitlements.plist` and `runtime-entitlements.plist`.
- Sign `.app` and `.dmg` with `Developer ID Application`, submit with `xcrun notarytool submit --wait`, staple with `xcrun stapler staple`, and verify via `spctl`.
- Homebrew Cask template ready in `packaging/homebrew/wavemuzix.rb`.

## 4. Windows (MSI / EXE / Winget)
- Package via `./gradlew :desktopApp:packageMsi :desktopApp:packageExe`.
- Sign installer with EV/OV or Microsoft Trusted Signing certificate.
- Winget v1.12.0 manifest template ready in `packaging/winget/WaveMuzix.WaveMuzix.yaml`.

## 5. Linux (DEB / AppImage / Flathub)
- Package via `./gradlew :desktopApp:packageDeb :desktopApp:packageAppImage`.
- FreeDesktop entry (`packaging/linux/com.tervixa.wavemuzix.desktop`) and Flathub AppStream MetaInfo (`packaging/linux/com.tervixa.wavemuzix.metainfo.xml`).
- Validate with `flatpak-builder-lint`.

## 6. Web & Technical SEO Portal (`seo/`)
- `seo/index.html`: Semantic HTML5, canonical URL, OpenGraph, Twitter Card, JSON-LD `SoftwareApplication` (listing Android, iOS, macOS, Windows, Linux) + `FAQPage`, zero render-blocking JS, Core Web Vitals targets (`LCP ≤ 2.5s`, `INP ≤ 200ms`, `CLS ≤ 0.1`).
- `seo/robots.txt`, `seo/sitemap.xml`, `seo/manifest.webmanifest` included.
- Replace `https://wavemuzix.example` and `<SHA256>` placeholders with production values prior to publishing.
