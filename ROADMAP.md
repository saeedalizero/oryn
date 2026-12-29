# ORYN Development Roadmap

This roadmap records ORYN's published release history through v2.0.3 and tracks the next major milestone, v3.0.0.

## Release principles

- Keep **Android 4.0.4 (API 15)+** support as a core requirement.
- Keep the clock lightweight and offline-first; the optional GitHub update check is the only feature that needs internet access.
- Version 2.0.3 is the latest published release. v3.0.0 is the current release target and must remain incomplete until its signed APK is uploaded to a successful GitHub Release.
- Every release candidate must pass Android CI and include a signed APK built with the project's established signing key.
- Features must be tested against the minimum supported Android API; newer visual effects must degrade gracefully on older devices.

## Current milestone — 3.0.0: measured responsive watch-face layouts

**Status: In progress — existing PR #29; not released**

- Measure portrait and landscape content bounds for each of the 56 HTML Canvas watch faces instead of relying on a single generic fit.
- Position each face using its measured geometry and available viewport, preserving a clear safe area for date labels and Settings controls.
- Keep face identity, active palette, all 28 palettes, the Material 3 Expressive Settings/update experience, and the Android bridge intact.
- Add a Playwright-based bounds-regeneration helper with validation and atomic file replacement.
- Run responsive regression checks for all 56 faces across 13 compact, portrait, landscape, square, and high-resolution viewports.
- Keep Android 4.0.4 (API 15)+ support, Java 8 source compatibility, and legacy v1 APK signing.
- Bump versionCode to 16 and versionName to 3.0.0. Mark the milestone published only after Android CI passes and the automatic main-push release workflow uploads app-release.apk.
## Milestones

### 0.4.0 — Legacy interaction and lifecycle reliability
**Status: Complete — published with signed APK**

- Density-aware horizontal swipe thresholds.
- Refresh the displayed time when the activity returns to the foreground.
- Stop the minute ticker while the clock view is hidden and resume it when visible.
- Add gesture regression tests and preserve API 15 compatibility.

### 0.5.0 — Rendering efficiency and clock draw-state optimization
**Status: Complete — published with signed APK**

- Let Android use hardware-accelerated Canvas rendering where supported instead of forcing software rendering.
- Cache typeface and formatted hour, minute, and AM/PM values between clock updates.
- Avoid repeated string parsing and unnecessary drawing-object allocations.
- Keep analog and digital layouts synchronized to the same time snapshot.
- Add focused formatter tests and preserve existing clock layouts and palettes.

### 0.6.0 — Visual consistency and interaction polish
**Status: Complete — published with signed APK**

- Apply one shared responsive text-sizing policy across clock layouts.
- Fit stacked hour/minute labels inside the available content width on compact screens.
- Fit split-layout hour/minute labels within their individual surface panels.
- Add unit tests for proportional scaling, minimum readable size, and invalid layout measurements.
- Preserve the existing four clock layouts and four palettes, API 15+ and Java 8 compatibility.

### 0.7.0 — Legacy Android compatibility and regression testing
**Status: Complete — published with signed APK**

- Keep the app compatible with Android 4.0.4 (API 15)+ and avoid newer runtime dependencies.
- Add deterministic tests for 12-hour/24-hour boundaries, leap-day formatting, and locale-aware date formatting.
- Verify calendar time-zone date rollovers across UTC offsets.
- Cover minute scheduling before/after the Unix epoch and at minute boundaries.
- Preserve guarded full-screen behavior, swipe navigation, and screen-awake lifecycle handling.

### 0.8.0 — Release-candidate preparation
**Status: Complete — published with signed APK**

- Run a shared release-readiness script from both normal Android CI and the signed-release workflow.
- Validate minimum SDK 15, fixed application ID, semantic version metadata, positive version code, v1/v2 APK signing, launcher activity, and release manifest requirements.
- Maintain a repeatable legacy-device QA checklist for clean install, in-place signed update, full-screen behavior, layouts, palettes, gestures, time/date, locale, lifecycle, and screen-awake behavior.
- Apply a shared lifecycle policy so the minute ticker is scheduled only while the clock view is attached and its window is visible.
- Review accessibility, idle behavior, startup, lifecycle, and release packaging.

### 0.9.0 — Optional updates and final compatibility
**Status: Complete — published with signed APK**

- Check GitHub's latest stable release in the background, at most once per 24 hours after a successful check.
- Show a non-blocking dialog only when a newer version is available, with **Update** and **Skip this version** actions.
- Remember a skipped version and ask again only when a still newer release is published.
- Never force an update, close the clock, or prevent use when offline, when the check fails, or when the user dismisses the dialog.
- Open the GitHub release page only after the user selects **Update**; never download or install an APK automatically.
- Use HTTPS and validate the release version and GitHub release-page URL before showing the prompt.
- Preserve API 15 clock support. The optional secure checker may be unavailable on Android 4.0.4 because its platform TLS stack does not support TLS 1.2; API 16–19 explicitly enable TLS 1.2 when supported.
- Freeze the remaining feature set; accept only fixes, compatibility improvements, and release blockers.
- Complete the final API 15+ regression checklist.
- Verify upgrade installation over the previous signed release using the same application ID and signing key.
- Publish the signed 0.9.0 APK. The milestone was marked complete only after verifying the GitHub Release asset.

### 1.0.0 — Stable release
**Status: Complete — published with signed APK**

- First stable ORYN release after the 0.9.0 feature-freeze milestone; published on 28 December 2026.
- Deliver 100+ built-in watch faces. The first implementation adds 100 unique layout/palette combinations: four layout families and 25 curated palettes.\n- Verify every face is reachable by swipe, has a unique accessible name, and renders without clipping on compact and wide screens.
- Integrate the separately prepared HTML clock / screen-saver experience at this milestone, not in earlier 0.x releases. The original HTML source must be available in the repository or reattached before integration can be completed.
- Publish final documentation, compatibility notes, and the signed stable APK. Verified GitHub Release `v1.0.0` includes the uploaded `app-release.apk`.
- Confirm the stable release is installable on Android 4.0.4+ and upgrade-compatible with the preceding signed release.

## Definition of done for each version

A milestone is not complete merely because code has been written. Before marking a version complete:

1. Android CI must pass, including unit tests and APK assembly.
2. The affected layouts and interactions must be checked for regressions.
3. Minimum-SDK compatibility must be preserved or explicitly verified.
4. README and changelog must reflect what actually shipped.
5. The release must include a verified signed APK; only then should the milestone be marked **Complete**.

## Release automation

Merges/pushes to `main` trigger the **Publish GitHub Release** workflow. The workflow reads `versionName` from `app/build.gradle`, builds a signed APK using the configured repository secrets, and publishes the matching version tag and GitHub Release. Version numbers are advanced in the development change itself; the release workflow does not silently invent the next milestone version.
