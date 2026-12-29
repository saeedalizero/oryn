## 3.0.0 — published on 29 December 2026

- Add individually measured portrait and landscape content bounds for all 56 HTML Canvas watch faces, then fit and position each face against the available viewport.
- Reserve safe areas for the date label and Settings controls to reduce clipping and overlap across compact, portrait, landscape, square, and high-resolution screens.
- Add a Playwright-based measurement helper with bounds validation and atomic HTML replacement.
- Expand responsive regression checks to cover all 56 faces across 13 representative viewport sizes.
- Preserve the 28 color palettes, active appearance settings, Android bridge, Android 4.0.4 (API 15)+ minimum, Java 8 source compatibility, and legacy v1 APK signing.
- Set versionCode 16 and versionName 3.0.0. Android CI and the Publish GitHub Release workflow succeeded; the published GitHub Release includes the signed app-release.apk.
# Changelog

## 2.0.3

- Give each of the 56 watch-face designs its own responsive scale/position profile, fitted against viewport width, height, and the date-label safe area.
- Correct the six analog-face indices that previously selected an invalid internal range, and keep long date labels inside compact screens.
- Apply the active palette across the clock menu, Settings cards, theme choices, switches, action controls, and update dialog; refresh system appearance colors where the WebView supports them.
- Replace the native update prompt with a Material 3 Expressive-style in-app popup showing installed and available versions, release notes, and Update Now / Later actions.
- Expand regression coverage across compact, portrait, landscape, square, and high-resolution viewports while preserving Android API 15+ compatibility.

## 2.0.2

- Expand the Appearance palette from 9 to 28 choices, showing 9 immediately and 19 more in a responsive grid.
- Replace the Dark theme glyph with a clearer Material-style crescent icon.
- Rework shared portrait/landscape clock metrics and reserve a consistent date area to prevent watch-face content from colliding with date labels or being clipped on short landscape displays.
- Add automated HTML, palette-catalogue, face-count, and viewport-safe-area regression checks to Android CI.

## 2.0.1

- Replace legacy Holo update prompts with platform-native Material dialogs on Android 5.0+, selecting light or dark framework styling from the system night mode; retain a compatible legacy dialog on Android 4.0.4.
- Add distinct System, Light, Dark, and true AMOLED appearance modes with dedicated Material-style icons.
- Rework landscape clock sizing and date placement to prevent date/time overlap and improve legibility.
- Remove repeated typography-only watch-face variants, keeping 56 distinct clock designs instead of near-duplicate permutations.
- Remove the in-app top-left Back button; Android system Back now closes Settings and returns to the clock.

## 2.0.0

- Expand the bundled offline clock experience to **146 distinct watch faces**, with swipe navigation and persistent face selection.
- Replace the settings screen with Material 3 Expressive-inspired rounded cards, grouped into Appearance, Update, and Other.
- Add a one-tap System / Light / Dark theme cycle, a visual accent-color palette with additional choices, and an optional system accent-color toggle.
- Add a manual GitHub release check, external-link handoff, Share ORYN actions, and an **ORYN is open-source!** repository link.
- Keep the compact UI option out of settings and preserve the Android 4.0.4 (API 15)+ minimum, offline clock operation, and optional non-forced update flow.

## 1.0.0 — published

- Add the first 100-face catalog foundation, combining four clock layout families with 25 curated color palettes.
- Add stable face names and accessibility descriptions for every catalog entry.
- Add unit tests covering catalog size, unique face names, all layout/palette combinations, and palette uniqueness.
- Integrate the supplied HTML clock experience as a bundled offline Android asset while preserving Android 4.0.4 (API 15)+ support.
- Publish the signed v1.0.0 APK; the GitHub Release and uploaded `app-release.apk` were verified on 28 December 2026.

## 0.9.0 — published

- Add an optional background check for the latest stable GitHub release, throttled to once per 24 hours after a successful check.
- Show an **Update** / **Skip this version** dialog only when a newer release is available; skipped versions stay dismissed until a later release.
- Never force updates or interrupt clock use when offline, when the network check fails, or when the prompt is dismissed.
- Open the release page only after the user chooses Update; do not silently download or install APKs.
- Add semantic version comparison tests and TLS 1.2 compatibility for supported Android 4.1–4.4 devices.
- Publish the signed v0.9.0 APK with Android 4.0.4+ clock support and document the API 15 TLS limitation for the optional network checker.

## 0.8.0 — published

- Add a repeatable CI release-readiness check for API 15 minimum support, application identity, semantic version metadata, legacy v1 APK signing, and release manifest checks.
- Add a documented legacy Android QA checklist for clean installs, signed updates, display, gestures, time/date handling, and lifecycle behavior.
- Carry forward focused ticker lifecycle hardening and regression tests.
- Publish the signed v0.8.0 APK.

## 0.7.0 — published

- Add deterministic regression tests for 12-hour/24-hour boundaries, leap-day formatting, calendar time-zone date rollovers, and minute scheduling before/after epoch and at minute boundaries.
- Preserve Android 4.0.4 (API 15)+ compatibility and the lightweight Java-only runtime.
- Keep the existing full-screen and gesture behavior covered by the Android CI build.

## 0.6.0 — published

- Apply one shared responsive text-sizing policy across the clock layouts.
- Fit stacked hour/minute labels inside the available content width on compact screens.
- Fit split-layout hour/minute labels within their individual surface panels instead of allowing text to run into panel edges.
- Add unit tests for proportional text fitting, minimum readable size, and invalid layout measurements.
- Preserve the existing four clock layouts, four palettes, Android 4.0.4 (API 15)+ minimum, and Java 8 compatibility.

## 0.5.0 — published

- Stop forcing the custom clock view into software rendering; allow Android to use its normal hardware-accelerated Canvas path where available.
- Cache the clock typeface instead of recreating it for each text draw.
- Cache hour, minute, and AM/PM components when the clock refreshes, avoiding repeated string splitting and regular-expression work during drawing.
- Keep the analog clock hands in sync with the same cached time snapshot used by the digital layouts.
- Reuse panel and accent rectangles rather than allocating new drawing bounds on each frame.
- Add unit tests for the extracted hour and minute formatting helpers.

## 0.4.0 — published

- Use display-density-aware swipe distance and the platform's minimum fling velocity so navigation behaves consistently on low- and high-density devices.
- Refresh the clock immediately when the activity resumes.
- Stop the minute refresh callback while the clock window is hidden, and safely restart it when the window becomes visible.
- Add focused unit tests for horizontal swipe acceptance and rejection thresholds.
- Keep Android 4.0.4 (API 15) compatibility by relying on platform APIs available on the minimum SDK.

## 0.3.0

- Refresh the clock at the next minute boundary instead of waking and redrawing every second.
- Immediately refresh the visible time and date when the device time, date, or time zone changes.
- Add regression tests for minute-boundary scheduling.

## 0.2.0

- Show the AM/PM marker in the split clock design when 12-hour time is enabled.
- Fit large time and localized date labels to the available screen width.
- Expose the visible time and date as the clock view's accessibility description.
- Explicitly enable legacy v1 APK signing for Android 4.0.4 compatibility.
- Document the stable signing identity required for in-place app updates.

## 0.1.0

- First full-screen time and date display.
- Four clock designs and four swipe-cycling palettes.
- Offline operation.
