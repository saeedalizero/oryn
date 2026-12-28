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
- Swipe left or right to change the clock design and theme.
- Keeps the display awake while ORYN is open.
- Works offline and requests no permissions.
- Uses a custom, Material 3 Expressive-inspired visual treatment without depending on modern Material libraries that do not support Android 4.0.4.

There are no alarms, widgets, accounts, analytics, weather, or other extra features.

## Compatibility

- Minimum Android version: **Android 4.0.4 (API 15)**.
- Native Android Java implementation; no AndroidX or Material runtime dependency.
- Modern build tooling is used to compile an APK that can still run on the minimum supported Android version.

The Material 3 Expressive appearance is recreated with custom Canvas drawing. It is not the official Material 3 library, because that library targets newer Android versions.

## Build

Open this repository in a recent Android Studio installation and sync the Gradle project. The CI workflow builds a debug APK and an **unsigned release APK** on pushes and pull requests. These are CI artifacts for inspection; the unsigned release APK is not installable until it is signed.

For a command-line build with Gradle 9.6.0 and JDK 17:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Releases

The latest published release is **0.7.0**. The next development milestone is **0.8.0**. Version **1.0.0** remains reserved for the stable release after the 0.9 milestone.

**Published releases with signed APKs:** [v0.1.0](https://github.com/saeedalizero/oryn/releases/tag/v0.1.0), [v0.2.0](https://github.com/saeedalizero/oryn/releases/tag/v0.2.0), [v0.3.0](https://github.com/saeedalizero/oryn/releases/tag/v0.3.0), [v0.4.0](https://github.com/saeedalizero/oryn/releases/tag/v0.4.0), [v0.5.0](https://github.com/saeedalizero/oryn/releases/tag/v0.5.0), [v0.6.0](https://github.com/saeedalizero/oryn/releases/tag/v0.6.0), and [v0.7.0](https://github.com/saeedalizero/oryn/releases/tag/v0.7.0).

The **Publish GitHub Release** workflow runs automatically after pushes to `main`. It reads the version from `app/build.gradle`, builds the APK with the configured signing key, and publishes a GitHub Release. A repeated push for an already-published version is skipped. To publish manually from a selected source ref, use **Actions → Publish GitHub Release → Run workflow**.

Configure the private signing secrets described in [Android release signing](docs/ANDROID_SIGNING.md). The release workflow refuses to publish without all required signing secrets.

### Installing updates

Install each signed release over the existing ORYN app. **Uninstalling is not required** as long as the application ID stays the same, the version code increases, and every release is signed with the same private keystore. Keep a secure backup of that keystore; a different signing key prevents Android from updating the installed app.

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
- [ ] 0.9.0 — feature freeze and final compatibility testing
- [ ] **1.0.0 — stable release with 100+ watch faces**

## Contributing

Bug reports and tested fixes are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

ORYN is released under the [MIT License](LICENSE).
