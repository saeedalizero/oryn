# Android release signing

ORYN must keep the same signing identity across every release. This is what allows Android to install a new APK over the existing app without uninstalling it.

## Create a signing key once

A private release keystore has been generated for the first ORYN install and is supplied separately to the maintainer. Keep both the `.jks` backup and its passwords private and offline. Never commit the keystore or passwords to this public repository.

If you need to create a different key in the future, do so only before any public release is installed. Once users have installed an APK, every later update must keep using the original key.

## Configure GitHub Actions from a phone

A computer is not required. Open the repository in a mobile browser:

1. Open **Settings → Secrets and variables → Actions**.
2. Add the four repository secrets listed below, using the separately supplied private secrets text file.
3. Do not paste the values into a README, issue, pull request, or chat.

| Secret | Value |
|---|---|
| `ORYN_KEYSTORE_BASE64` | Base64-encoded content of the private ORYN keystore |
| `ORYN_STORE_PASSWORD` | Keystore password |
| `ORYN_KEY_ALIAS` | `oryn-release` |
| `ORYN_KEY_PASSWORD` | Private key password |

## Publish a release

Open **Actions → Publish GitHub Release → Run workflow**. Enter both the version tag and the matching source ref. The workflow checks that the selected source's `versionName` matches the requested tag before signing or publishing.

For the original milestones:
- ORYN `v0.1.0`: source ref `ebf60abf6ed1a9c33ae6aa20c3919da7691c7d02`
- ORYN `v0.2.0`: source ref `2f8bd150bdfe7b80c907123a50229dd4068c270c`

For future releases, use the matching release tag or commit SHA. The workflow builds that exact source revision, signs the APK with the saved secrets, and attaches it to the GitHub Release.

The APK signing configuration explicitly enables v1 signing because Android 4.0.4 requires the legacy JAR signing scheme. Newer Android versions also receive v2 signing.

## Update behavior

No uninstall is needed when all three values stay compatible:
- Application ID: `com.saeedalizero.oryn`
- The release version code is higher than the installed version code.
- The exact same keystore and key alias are used for every release.

If the signing key is lost or replaced, Android will reject an in-place update. That is why the keystore backup is essential.

## Build artifacts

The regular CI workflow produces a debug APK and an unsigned release APK for inspection. Only the signed release APK from the release workflow is intended for normal installation and future in-place updates.
