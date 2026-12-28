# ORYN Clock

A minimal, full-screen clock for older Android devices. ORYN shows only the current time and date. Swipe left or right to cycle through clock layouts and color themes.

<p align="center">
  <strong>ORYN</strong><br/>
  <em>Time, beautifully still.</em>
</p>

[![Android CI](https://github.com/saeedalizero/oryn/actions/workflows/android-ci.yml/badge.svg)](https://github.com/saeedalizero/oryn/actions/workflows/android-ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Minimum SDK](https://img.shields.io/badge/Android-4.0.4%20(API%2015)-brightgreen.svg)](#compatibility)

## What it does

- Displays the current time and date in a distraction-free, full-screen view.
- Swipe left or right to explore **100 built-in watch faces** across four layout families and 25 curated palettes.
- Keeps the display awake while ORYN is open.
- The clock works offline; an optional background check looks for new GitHub releases when internet is available.
- A new-version dialog offers **Update** or **Skip this version**. Skipping is remembered until a newer version is published. Updates are never forced and the clock remains usable.

There are no alarms, widgets, accounts, analytics, or weather features. The only manifest permission is **INTERNET**, used solely for the optional update check; Android does not show a runtime permission prompt for it.

## Compatibility

- Minimum Android version: **Android 4.0.4 (API 15)**.
- Native Android Java implementation; no AndroidX or Material runtime dependency.
- Modern build tooling is used to compile an APK that can still run on the minimum supported Android version.
- The clock experience remains available offline on every supported version.

The optional secure update check uses GitHub's HTTPS API. Android 4.0.4 (API 15) does not provide TLS 1.2, which GitHub requires, so the checker may be unavailable on API 15; this never blocks or limits the clock. On Android 4.1–4.4, ORYN explicitly enables the platform's supported TLS 1.2 protocol for this request.

The Material 3 Expressive appearance is recreated with custom Canvas drawing. It is not the official Material 3 library, because that library targets newer Android versions.

## Build

Open this repository in a recent Android Studio installation and sync the Gradle project. The CI workflow builds a debug APK and an **unsigned release APK** on pushes and pull requests. These are CI artifacts for inspection; the unsigned release APK is not installable until it is signed.

For a command-line build with Gradle 9.6.0 and JDK 17:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Releases

The latest published release is **1.0.0**. ORYN 1.0.0 is the first stable release, with the 100-face catalog and bundled HTML clock experience.

**Published releases with signed APKs:** [v0.1.0](https://github.com/saeedalizero/oryn/releases/tag/v0.1.0), [v0.2.0](https://github.com/saeedalizero/oryn/releases/tag/v0.2.0), [v0.3.0](https://github.com/saeedalizero/oryn/releases/tag/v0.3.0), [v0.4.0](https://github.com/saeedalizero/oryn/releases/tag/v0.4.0), [v0.5.0](https://github.com/saeedalizero/oryn/releases/tag/v0.5.0), [v0.6.0](https://github.com/saeedalizero/oryn/releases/tag/v0.6.0), [v0.7.0](https://github.com/saeedalizero/oryn/releases/tag/v0.7.0), [v0.8.0](https://github.com/saeedalizero/oryn/releases/tag/v0.8.0), and [v0.9.0](https://github.com/saeedalizero/oryn/releases/tag/v0.9.0), and [v1.0.0](https://github.com/saeedalizero/oryn/releases/tag/v1.0.0).

The **Publish GitHub Release** workflow runs automatically after pushes to `main`. It reads the version from `app/build.gradle`, builds the APK with the configured signing key, and publishes a GitHub Release. A repeated push for an already-published version is skipped. To publish manually from a selected source ref, use **Actions → Publish GitHub Release → Run workflow**.

Configure the private signing secrets described in [Android release signing](docs/ANDROID_SIGNING.md). The release workflow refuses to publish without all required signing secrets.

### Installing updates

Install each signed release over the existing ORYN app. **Uninstalling is not required** as long as the application ID stays the same, the version code increases, and every release is signed with the same private keystore. Keep a secure backup of that keystore; a different signing key prevents Android from updating the installed app.

The in-app update prompt only opens the GitHub release page when **Update** is selected. You can dismiss it or choose **Skip this version**; there is no forced update and no automatic installation.

## Roadmap

See the detailed [ORYN Development Roadmap](ROADMAP.md) for milestone scope, status, release criteria, and the plan through 1.0.0. Use the [legacy Android QA checklist](docs/LEGACY_ANDROID_QA.md) for pre-release device validation.

- [x] 0.1.0 — first full-screen clock, date, swipe navigation, and theme/layout cycling
- [x] 0.2.0 — small-screen text fitting and correct AM/PM display in split layout
- [x] 0.3.0 — minute-aligned refresh and time/date/time-zone resynchronization
- [x] 0.4.0 — density-aware gesture handling and foreground/background lifecycle fixes
- [x] 0.5.0 — rendering efficiency, cached clock draw state, and lower drawing overhead
- [x] 0.6.0 — responsive typography and clock-label fitting across layouts
- [x] 0.7.0 — legacy Android regression coverage for time formats, date/time-zone boundaries, and minute scheduling
- [x] 0.8.0 — release-candidate readiness, compatibility QA and signing checks
- [x] 0.9.0 — optional non-forced update prompt, semantic version checks and final compatibility safeguards
- [x] **1.0.0 — stable release with 100+ watch faces and the HTML clock experience**

## Contributing

Bug reports and tested fixes are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

ORYN is released under the [MIT License](LICENSE).
