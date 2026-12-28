# ORYN Clock

A native, full-screen Android clock screensaver. ORYN recreates the supplied HTML reference in Kotlin and Android Canvas, preserving its custom digit artwork, layouts, color palettes, motion, and touch behavior.

<p align="center">
  <strong>ORYN</strong><br/>
  <em>Time, beautifully still.</em>
</p>

[![Android CI](https://github.com/saeedalizero/oryn/actions/workflows/android-ci.yml/badge.svg)](https://github.com/saeedalizero/oryn/actions/workflows/android-ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Minimum SDK](https://img.shields.io/badge/Android-4.0.4%20(API%2015)-brightgreen.svg)](#compatibility)

## What it does

- Includes **114 watch faces**: 108 digital compositions and 6 analog faces.
- Preserves the HTML reference's six digit treatments: black, round, thin, script, segmented, and dot-matrix.
- Recreates all 18 digital layouts, 12 paired color palettes, and Dark, Light, and AMOLED themes.
- Swipe left or right to move between faces, with the original-style sliding transition.
- Tap the top-right control to cycle themes; the selected face and theme are saved locally.
- Uses the reference's spring-style digit transitions when the displayed time changes.
- Adapts its composition to portrait, landscape, and different screen aspect ratios.
- Keeps the screen awake while ORYN is open; works offline and requests no runtime permissions.

There are no alarms, widgets, accounts, analytics, weather, or network features.

## Compatibility

- Minimum Android version: **Android 4.0.4 (API 15)**.
- Native Kotlin activity and custom Android Canvas renderer; the app does not use a WebView.
- Backward-compatible Android framework APIs are used for drawing, touch, and animation.
- The original HTML reference is preserved at [docs/reference/clock-screensaver.html](docs/reference/clock-screensaver.html). Its custom vector digit paths are bundled as [digit-paths.json](app/src/main/assets/digit-paths.json).

The visual language is Material 3 Expressive-inspired, while staying independent of modern Material runtime libraries that do not support Android 4.0.4.

## Build

Open this repository in Android Studio and sync the Gradle project. CI runs unit tests and builds debug and release APKs.

For a command-line build with Gradle 9.6.0 and JDK 17:

```bash
gradle testDebugUnitTest assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Releases

The latest published version is **0.3.0**. The current 1.0.0 development branch prepares the first stable release with 114 native watch faces. Version 1.0.0 is not considered released until CI passes and the signed APK is published as a GitHub Release.

To publish an installable release, configure the private signing secrets described in [Android release signing](docs/ANDROID_SIGNING.md), then run **Actions → Publish GitHub Release → Run workflow** with version `v1.0.0` and source ref `main`. The release workflow refuses to publish without the signing secrets.

### Installing updates

Install each signed release over the existing ORYN app. Uninstalling is not required as long as the application ID stays the same, the version code increases, and every release is signed with the same private keystore. Keep a secure backup of that keystore; a different signing key prevents Android from updating the installed app.

## Roadmap

- [x] 0.1.0 — first full-screen clock, date, swipe navigation, and theme/layout cycling
- [x] 0.2.0 — small-screen text fitting and correct AM/PM display in split layout
- [x] 0.3.0 — minute-aligned refresh and time/date/time-zone resynchronization
- [ ] 0.4.0 — legacy device compatibility fixes and regression checks
- [ ] 0.5.0 — performance and lifecycle review on low-memory devices
- [ ] 0.6.0 — visual parity review across screen sizes and aspect ratios
- [ ] 0.7.0 — portrait/landscape and API 15+ device test matrix
- [ ] 0.8.0 — signed release-candidate preparation
- [ ] 0.9.0 — feature freeze and final compatibility verification
- [ ] **1.0.0 — Stable release with 100+ watch faces (114 total), native Kotlin rendering, all HTML-reference layouts, three themes, and spring digit animations**

## Contributing

Bug reports and tested fixes are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

ORYN is released under the [MIT License](LICENSE).
