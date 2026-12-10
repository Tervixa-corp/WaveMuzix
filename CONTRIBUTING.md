# Contributing to WaveMuzix

Thank you for your interest in contributing to **WaveMuzix**!

## Local Setup

1. Clone the repository and open it in **Android Studio** (JDK 17+).
2. Copy `local.properties.example` to `local.properties` and fill in any optional keys you want to test locally (Last.fm, Firebase RTDB, etc.).
3. Copy `app/google-services.example.json` to `app/google-services.json` (or download your own Firebase project's `google-services.json`).
4. Sync Gradle and run the `debug` build variant.

## Code Guidelines

- **Kotlin & Jetpack Compose**: Follow existing package structure (`data`, `repository`, `ui`, `uiresource/components`, `uiresource/screens`).
- **Theme Safety**: Never hardcode `Color.White` or `Color.Black` on standard surfaces—always use `MaterialTheme.colorScheme.*` tokens so both Dark Mode and Light Mode remain legible.
- **Security**: Never commit `local.properties`, `app/google-services.json`, API keys, tokens, or `.jks`/`.keystore` files.
- **Room Database**: Always write an explicit `Migration` when bumping the `AppDatabase` version; never rely on destructive migrations.

## Pull Requests

1. Create a feature or fix branch from `main`.
2. Keep commits focused and descriptive.
3. Verify both Dark Mode and Light Mode before opening a PR.
