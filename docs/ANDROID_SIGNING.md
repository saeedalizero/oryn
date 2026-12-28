# Android release signing

ORYN must keep the same signing identity across updates. Never commit the keystore, passwords, or private key to this repository.

## 1. Create a release keystore locally

On a computer with a JDK installed, run:

    keytool -genkeypair -v \
      -keystore oryn-release.jks \
      -keyalg RSA -keysize 2048 \
      -validity 10000 \
      -alias oryn

Choose a strong keystore password and key password, and keep a secure offline backup of the keystore. Losing this key can prevent users from installing future updates over the signed app.

## 2. Encode the keystore for GitHub Actions

On Linux or macOS:

    base64 < oryn-release.jks | tr -d '\n' > oryn-release.jks.base64

Copy the contents of the generated .base64 file. Do not commit either file.

## 3. Add repository Actions secrets

In the repository, open **Settings → Secrets and variables → Actions** and add these repository secrets:

| Secret | Value |
|---|---|
| ORYN_KEYSTORE_BASE64 | Entire base64 text from step 2 |
| ORYN_STORE_PASSWORD | Keystore password |
| ORYN_KEY_ALIAS | oryn (or the alias you selected) |
| ORYN_KEY_PASSWORD | Key password |

Do not paste any of these secret values into issues, pull requests, chat, or source files.

## 4. Publish a release

Open **Actions → Publish GitHub Release → Run workflow**, select the main branch, and enter a tag such as v0.1.0. The workflow checks that all four secrets exist, signs the release APK, and attaches it to the GitHub Release.

The normal pull-request CI workflow does not need the release secrets. It continues to produce an unsigned release build artifact and a debug APK for testing.

## Android 4.0.4 compatibility

The app keeps minSdk 15. The release signing configuration uses the Android Gradle Plugin's normal APK signing defaults, including legacy v1 signing for devices that need it. Always test the signed APK on the target Android 4.0.4 device before treating the release as production-ready.
