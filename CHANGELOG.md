# Changelog

## 0.7.0 — in development

- Add an explicit lifecycle policy for minute-ticker scheduling so detached or hidden clock views never keep a refresh callback running.
- Add regression tests for attached/visible, detached, and hidden ticker states.
- Expand date-format tests for local-date boundaries across UTC offsets and default-locale fallback.
- Continue compatibility coverage for Android 4.0.4 (API 15)+, 12-hour/24-hour time, and time/date/time-zone resynchronization.
- Preserve the lightweight Java-only runtime and guard newer platform UI flags by Android API level.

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
- Offline operation with no runtime permissions.
