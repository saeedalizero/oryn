# Legacy Android QA Checklist

Use this checklist before the 0.8.0 release candidate and repeat it for 0.9.0 final compatibility.

## Install and update

- [ ] Install the signed APK cleanly on Android 4.0.4 (API 15).
- [ ] Confirm the application launches from the launcher and reports no missing components.
- [ ] Install the next signed APK over the previous release without uninstalling.
- [ ] Confirm the update retains the same application ID and is accepted with the original signing key.
- [ ] Confirm a fresh install and an in-place update both open directly to the clock.

## Full-screen and lifecycle

- [ ] Confirm the clock opens without an action bar or status bar.
- [ ] Confirm navigation-bar behavior is usable on API 15 and newer Android versions.
- [ ] Turn the screen off/on and return to the app; verify the clock is current.
- [ ] Switch away from ORYN and return; verify the time and date refresh immediately.
- [ ] Hide/show the app window and confirm the minute ticker resumes only while visible.
- [ ] Close the activity and confirm its ticker and time-change receiver are detached.

## Layouts, themes, and gestures

- [ ] Swipe left through all four clock layouts and all four palettes.
- [ ] Swipe right and confirm navigation returns through the same sequence.
- [ ] Confirm mostly vertical, short, and slow gestures do not unexpectedly change layouts.
- [ ] Check portrait and landscape layouts.
- [ ] Check compact and wide aspect ratios for clipped or overlapping hour, minute, AM/PM, and date labels.
- [ ] Confirm split-layout text stays within its own surface panel.

## Time, date, locale, and device settings

- [ ] Check 12-hour mode at midnight, before noon, noon, and after noon.
- [ ] Check 24-hour mode at 00:00 and 23:59.
- [ ] Change the device date across a day boundary and verify the displayed date updates.
- [ ] Change the device time zone and verify the date/time refreshes without restarting the app.
- [ ] Check a locale with a longer weekday/month name and confirm the date remains readable.
- [ ] Verify date formatting around UTC/local date boundaries and leap day.

## Power, privacy, and permissions

- [ ] Confirm the display remains awake while ORYN is in the foreground.
- [ ] Confirm the minute ticker does not redraw continuously between minute changes.
- [ ] Confirm ORYN works offline.
- [ ] Confirm the app manifest requests no runtime permissions.

## Release build and documentation

- [ ] Confirm Android CI passes unit tests and assembles debug and release APKs.
- [ ] Confirm the release-readiness script passes.
- [ ] Confirm the signed release APK includes the legacy v1 signature required by Android 4.0.4.
- [ ] Confirm the GitHub Release includes `app-release.apk`.
- [ ] Mark the README milestone complete only after the signed release and APK asset are verified.

Record device model, Android version/API, display size/density, locale, and any failed check when reporting a problem.
