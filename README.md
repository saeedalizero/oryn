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
- Swipe left or right to explore **56 distinct built-in watch faces** and choose from **28 curated color palettes**.
- Keeps the display awake while ORYN is open.
- Includes Appearance, Update, and Other settings for themes, accent palettes, system colors, sharing, and the open-source repository.
- The clock works offline; an optional background check looks for new GitHub releases when internet is available.
- A new-version dialog shows the installed and available versions, release notes, and clearly separated **Update Now** and **Later** actions. Updates are never forced and the clock remains usable.

There are no alarms, widgets, accounts, analytics, or weather features. The only manifest permission is **INTERNET**, used solely for the optional update check; Android does not show a runtime permission prompt for it.

## Compatibility

- Minimum Android version: **Android 4.0.4 (API 15)**.
- Lightweight Android Java shell with a bundled offline HTML5 Canvas clock; no AndroidX or Material runtime dependency.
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

The latest published release is **2.0.3**. It includes individually fitted responsive layouts for all 56 watch faces, 28 color palettes, palette-aware app controls and Settings, and a Material 3 Expressive update dialog.

**Next release in development: v3.0.0 (not yet published).** The existing [PR #29](https://github.com/saeedalizero/oryn/pull/29) adds measured portrait and landscape bounds for all 56 watch faces, viewport-aware positioning, date-label safe areas, and automated responsive-layout regression checks. v3.0.0 will be considered published only after the automatic release workflow succeeds and uploads the signed app-release.apk.

**Published releases with signed APKs:** [v0.1.0](https://github.com/saeedalizero/oryn/releases/tag/v0.1.0), [v0.2.0](https://github.com/saeedalizero/oryn/releases/tag/v0.2.0), [v0.3.0](https://github.com/saeedalizero/oryn/releases/tag/v0.3.0), [v0.4.0](https://github.com/saeedalizero/oryn/releases/tag/v0.4.0), [v0.5.0](https://github.com/saeedalizero/oryn/releases/tag/v0.5.0), [v0.6.0](https://github.com/saeedalizero/oryn/releases/tag/v0.6.0), [v0.7.0](https://github.com/saeedalizero/oryn/releases/tag/v0.7.0), [v0.8.0](https://github.com/saeedalizero/oryn/releases/tag/v0.8.0), and [v0.9.0](https://github.com/saeedalizero/oryn/releases/tag/v0.9.0), and [v1.0.0](https://github.com/saeedalizero/oryn/releases/tag/v1.0.0), [v1.0.1](https://github.com/saeedalizero/oryn/releases/tag/v1.0.1), and [v2.0.0](https://github.com/saeedalizero/oryn/releases/tag/v2.0.0), [v2.0.1](https://github.com/saeedalizero/oryn/releases/tag/v2.0.1), [v2.0.2](https://github.com/saeedalizero/oryn/releases/tag/v2.0.2), and [v2.0.3](https://github.com/saeedalizero/oryn/releases/tag/v2.0.3).

The **Publish GitHub Release** workflow runs automatically after pushes to `main`. It reads the version from `app/build.gradle`, builds the APK with the configured signing key, and publishes a GitHub Release. A repeated push for an already-published version is skipped. To publish manually from a selected source ref, use **Actions → Publish GitHub Release → Run workflow**.

Configure the private signing secrets described in [Android release signing](docs/ANDROID_SIGNING.md). The release workflow refuses to publish without all required signing secrets.

### Installing updates

Install each signed release over the existing ORYN app. **Uninstalling is not required** as long as the application ID stays the same, the version code increases, and every release is signed with the same private keystore. Keep a secure backup of that keystore; a different signing key prevents Android from updating the installed app.

The in-app update prompt only opens the GitHub release page when **Update Now** is selected. Choose **Later** to dismiss it; there is no forced update and no automatic installation.

## Contributing

Bug reports and tested fixes are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening a pull request.

## License

ORYN is released under the [MIT License](LICENSE).
