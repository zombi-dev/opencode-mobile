# OpenCode Custom for Android

The OpenCode app for Android, in Kotlin with Jetpack Compose and Material 3
Expressive. The iOS app is the spec: same features, flows, copy and server contract, with
Android-native visuals. Contributor and agent rules are in [AGENTS.md](AGENTS.md); parity with
iOS is tracked file by file in [docs/parity](docs/parity/README.md).

## Install or update

This private build supports Android 11 (API 30) and newer, including the Galaxy S10+ on
Android 12. It uses its own package (`ai.opencode.mobilecode.custom`), signing key and app
storage. The official app can stay installed. Pair the custom app separately.

1. Sign in to GitHub on the phone and download `opencode-android.apk` from the
   [latest private release](https://github.com/zombi-dev/opencode-mobile/releases/latest).
2. Open the file. If prompted, go to **Settings → Allow from this source**, return to the
   installer and tap **Install**. You can turn the permission off again afterward.
3. Open **OpenCode Custom**. On the computer, use **Settings → Pairing** in OpenCode Desktop
   or run `opencode pair --remote` in the CLI and scan the QR code. You can also enter the
   server address manually.

For updates, install the newer custom APK over the current one. Uninstalling clears local data.

To install from a computer instead: `adb install -r opencode-android.apk`.

## What to try

- Tap the server card at the top of **Settings** and choose **Test Connection** to diagnose connection failures.
- Long-press a single session and choose **Rename** from the overflow menu. Open the session sheet to archive it.
- Expand a permission request to review the command, file changes or available tool arguments.
- **Settings → Experimental** includes Terminal and Media Carousel. With Terminal enabled,
  type `/terminal` in a session on a compatible server. The shell runs on the paired computer.

## Android 11 and 12

- Change the app language under **Settings → Language**. Add OpenCode tiles from the phone's
  Quick Settings editor. Session search is available inside the app.
- Dictation uses the phone's speech recognition service. Language availability and offline
  support depend on the installed service. Sending the dictation recording as audio requires
  Android 13 or newer. Voice calls remain available.
- [Compatibility notes](docs/android-12-support.md) cover rendering, attachments, notifications
  and differences from upstream. Remote push delivery depends on Google Play services and
  Firebase accepting this package and signing certificate.

## Build

```sh
scripts/check.sh                 # assemble, lint and unit tests for every module (what CI runs)
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
```

Use JDK 17, the Android SDK platform 37.1 and build tools 37.0.0. To make an unsigned release
from `android/`, set `OC_VERSION_NAME` and increase `OC_VERSION_CODE` from the previous build,
then run `./gradlew :app:assembleRelease`. The first custom release uses `0.9.15-s10.1` (91501).
Run `scripts/sign-custom.sh` with `ANDROID_HOME` set and the private `opencode-mobile.p12` and
`store.pass` files in `$OC_SIGNING_DIR` (default: `~/.local/share/opencode-mobile-build/signing`).
It aligns the APK, signs it, verifies the original custom certificate and writes `opencode-android.apk`
and its SHA-256 checksum alongside the unsigned APK. Keep the signing directory backed up securely
outside Git. The upstream Play and sideload workflows use separate keys.

## License

OpenCode Android is licensed under the [MIT License](../LICENSE).
