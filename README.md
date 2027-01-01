# Repair Memory

An Android app that remembers how you took something apart. Photograph each step, then follow the steps in reverse to put it back together.

## Features
- Multiple repairs, each with ordered steps
- Several photos, a note and a screw/part label per step
- Arrows and circles on photos, full-screen pinch zoom
- Voice notes and tricky-step warnings
- Search, repair status, parts and tools list
- Backup export and import
- Rebuild photos, PDF export and weekly reminders
- Reverse-order reassembly with saved check-offs
- Works offline; data stays on the device

## Tech
Kotlin, Jetpack Compose, Room, GitHub Actions. Android 8.0+.

## Build
Add the secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`, then push to `master`. Download the APK from the workflow run.

Version 0.4.1 · [Changelog](CHANGELOG.md) · [Testing](docs/TESTING.md) · [MIT license](LICENSE)
