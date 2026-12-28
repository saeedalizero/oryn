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

Open this repository in a recent Android Studio installation and sync the Gradle project. The CI workflow also builds a debug APK and an **unsigned release APK** on pushes and pull requests. These are CI artifacts for inspection; the unsigned release APK is not installable until it is signed.

For a command-line build with Gradle 9.6.0 and JDK 17:

```bash
gradle assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Releases

The project began at **0.1.0** and the current development version on this branch is **0.3.0**. Version **1.0.0** is reserved for the first stable release after the 0.9 milestone.

**Release status:** the 0.1.0 and 0.2.0 entries in the changelog describe source milestones; they are not downloadable GitHub Releases yet. A public release is published only after the signed APK workflow succeeds and attaches the APK to a GitHub Release.

To publish an installable release, configure the private signing secrets described in [Android release signing](docs/ANDROID_SIGNING.md), then run **Actions → Publish GitHub Release → Run workflow** with the desired version tag. The release workflow refuses to publish without the signing secrets.


### Installing updates

Install each signed release over the existing ORYN app. **Uninstalling is not required** as long as the application ID stays the same, the version code increases, and every release is signed with the same private keystore. Keep a secure backup of that keystore; a different signing key prevents Android from updating the installed app.

## Roadmap

- [x] 0.1.0 — first full-screen clock, date, swipe navigation, and theme/layout cycling
- [x] 0.2.0 — small-screen text fitting and correct AM/PM display in split layout
- [x] 0.3.0 — minute-aligned refresh and time/date/time-zone resynchronization
- [ ] 0.4.0 — device compatibility fixes
- [ ] 0.5.0 — performance and lifecycle review
- [ ] 0.6.0 — visual consistency pass
- [ ] 0.7.0 — regression testing on legacy Android
- [ ] 0.8.0 — release-candidate preparation
- [ ] 0.9.0 — feature freeze and final compatibility testing
- [ ] **1.0.0 — stable release with 100+ watch faces**, delivered only after 0.9.0; this final milestone will implement the supplied `clock-screensaver.html` as a native Kotlin Android app, preserving its clock designs, typography, colors, layouts, animations, swipe navigation, and theme controls.

## Contributing

Bug reports and tested fixes are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

ORYN is released under the [MIT License](LICENSE).
