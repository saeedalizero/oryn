# Changelog

## 1.0.0 — stable-release preparation

- Port the supplied HTML screensaver to a native Kotlin and Android Canvas implementation.
- Add all 114 reference faces: 108 digital layouts and 6 analog designs.
- Preserve the four custom vector digit styles and recreate segmented and dot-matrix digits.
- Add all 12 reference color palettes and Dark, Light, and AMOLED theme modes.
- Restore swipe-based face navigation, animated slide transitions, and the reference spring motion on changing digits.
- Persist the selected watch face and theme, and adapt drawing geometry to portrait and landscape screens.
- Preserve the original HTML reference and extract its vector digit paths into a bundled data asset.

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
- Offline operation with no runtime permissions.
