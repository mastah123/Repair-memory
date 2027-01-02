# Repair Memory

**A visual repair journal for taking things apart and putting them back together.**

Repair Memory helps you document a repair while you work. Capture each disassembly stage, attach notes and voice memos, mark tricky steps, track parts and tools, then follow the recorded sequence in reverse during reassembly.

## Features

- **Repair workspace:** Organize multiple repair projects and track their status.
- **Visual disassembly guide:** Record ordered steps with multiple photos, notes and part labels.
- **Photo annotations:** Mark important areas with arrows and circles; inspect images with pinch-to-zoom.
- **Voice notes:** Record, play and remove one voice note per step.
- **Tricky-step flags:** Highlight delicate or easy-to-miss operations.
- **Reverse-order reassembly:** Follow teardown steps backwards, add completion photos and check off finished steps.
- **Parts and tools checklist:** Track removed components and the tools needed for the job.
- **Search and filters:** Find repairs by project, notes or parts and filter by progress.
- **Backup and export:** Export/import a backup archive and create a PDF repair record.
- **Reminders:** Optional weekly reminders for unfinished repairs.
- **Offline-first:** Repair records are stored locally on the device.

## Interface refresh (0.5.0)

## Layout refinement (0.5.1)

The 0.5.1 patch reduces visual density on narrow phones: step photos use a controlled preview height, step actions have tighter and more consistent sizing, the floating step action no longer covers repair content, and the workshop banner and search field use a more compact layout. Existing repair data and workflows remain unchanged.

The 0.5.0 release refreshes the full app interface with a workshop-oriented visual system, consistent Material icons, clearer hierarchy, redesigned project cards, improved step actions, and a dedicated parts/tools checklist layout. The underlying repair data model is unchanged.

## Tech stack

- Kotlin
- Jetpack Compose and Material 3
- Room database
- Coil image loading
- GitHub Actions build pipeline

Minimum Android version: Android 8.0 (API 26). Target SDK: 35.

## Build with GitHub Actions

Push to `master` or run the **Android** workflow manually. For signed release builds, configure these repository secrets:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

The workflow runs the release unit tests and builds the release APK. Download the `repair-memory-apk` artifact from the workflow run.

## Local build

With Gradle 8.11.1 and JDK 17 installed:

```bash
gradle testReleaseUnitTest assembleRelease
```

## Project documentation

- [Changelog](CHANGELOG.md)
- [Manual testing checklist](docs/TESTING.md)
- [Commit message for this release](COMMIT_MESSAGE.txt)

## Version

**0.5.1** (versionCode **7**) · [MIT License](LICENSE)

## New in 0.6.0
Step reordering, guided reassembly with skip and warning prompts, and text, highlight and screw markers.

Since 0.7.0: gallery photos, and tracking of parts, screws and tools.

Since 0.8.0: diagnostic findings, measurements and repair actions.

Since 0.9.0: device details, repair statuses and a history view.

Since 0.10.0: attached documents, verified backups, single-repair export, duplicates and templates.

Since 0.11.0: link schematics and manuals to individual steps.

Current version: 0.11.0
