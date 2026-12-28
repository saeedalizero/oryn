#!/usr/bin/env bash
set -euo pipefail

GRADLE_FILE="app/build.gradle"
MANIFEST_FILE="app/src/main/AndroidManifest.xml"

fail() {
  echo "::error::$1"
  exit 1
}

[[ -f "$GRADLE_FILE" ]] || fail "Missing $GRADLE_FILE"
[[ -f "$MANIFEST_FILE" ]] || fail "Missing $MANIFEST_FILE"

APP_ID="$(awk '$1 == "applicationId" { gsub(/"/, "", $2); print $2; exit }' "$GRADLE_FILE")"
MIN_SDK="$(awk '$1 == "minSdk" { print $2; exit }' "$GRADLE_FILE")"
VERSION_CODE="$(awk '$1 == "versionCode" { print $2; exit }' "$GRADLE_FILE")"
VERSION_NAME="$(awk '$1 == "versionName" { gsub(/"/, "", $2); print $2; exit }' "$GRADLE_FILE")"

[[ "$APP_ID" == "com.saeedalizero.oryn" ]] || fail "Unexpected applicationId: $APP_ID"
[[ "$MIN_SDK" == "15" ]] || fail "Minimum SDK must remain 15 (Android 4.0.4); found: $MIN_SDK"
[[ "$VERSION_CODE" =~ ^[1-9][0-9]*$ ]] || fail "versionCode must be a positive integer"
[[ "$VERSION_NAME" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || fail "versionName must be semantic x.y.z"

grep -Eq 'enableV1Signing[[:space:]]+true' "$GRADLE_FILE" \
  || fail "Release signing must keep v1 APK signing enabled for Android 4.0.4"
grep -Eq 'enableV2Signing[[:space:]]+true' "$GRADLE_FILE" \
  || fail "Release signing must keep v2 APK signing enabled for newer Android versions"

grep -Fq 'android:name=".MainActivity"' "$MANIFEST_FILE" \
  || fail "MainActivity launcher entry is missing"
grep -Fq 'android.intent.action.MAIN' "$MANIFEST_FILE" \
  || fail "MAIN launcher action is missing"
grep -Fq 'android.intent.category.LAUNCHER' "$MANIFEST_FILE" \
  || fail "LAUNCHER category is missing"

PERMISSION_COUNT="$(grep -c '<uses-permission' "$MANIFEST_FILE" || true)"
[[ "$PERMISSION_COUNT" == "1" ]] \
  || fail "Only the INTERNET permission is allowed for optional update checks"
grep -Fq '<uses-permission android:name="android.permission.INTERNET"' "$MANIFEST_FILE" \
  || fail "The optional update checker requires the INTERNET permission"

echo "Release readiness passed: appId=$APP_ID, minSdk=$MIN_SDK, version=$VERSION_NAME (code $VERSION_CODE), v1/v2 signing enabled, launcher present, INTERNET permission only."
