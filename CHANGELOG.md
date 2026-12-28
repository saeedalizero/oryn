# Changelog

## 0.4.0 — in development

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
- Offline operation with no runtime permissions.

