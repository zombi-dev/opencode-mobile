# OpenCode Custom for Android

An unofficial [OpenCode Mobile](https://github.com/anomalyco/opencode-mobile) build for
Android 7.0+ in Kotlin, Jetpack Compose and Material 3 Expressive.

[Screenshots](../README.md) · [Releases](https://github.com/zombi-dev/opencode-mobile/releases) · [Compatibility](docs/compatibility.md)

## Install or update

The signed APK supports Android 7.0 (API 24) and newer. It includes ARM64 for phones such as the
Galaxy S10+ on Android 12. OpenCode Custom has its own package (`ai.opencode.mobilecode.custom`),
signing key and app storage. The official app can stay installed. Pair the custom app separately.

1. Download [opencode-android.apk](https://github.com/zombi-dev/opencode-mobile/releases/latest/download/opencode-android.apk)
   from the [latest release](https://github.com/zombi-dev/opencode-mobile/releases/latest).
2. Open the file. If prompted on Android 8+, allow installs from this source. On Android 7,
   use **Settings → Security → Unknown sources**. Tap **Install**, then turn that permission back off.
3. Open **OpenCode Custom** and [pair with your computer](#pair-with-your-computer).

For updates, install the newer custom APK over the current one. Uninstalling clears local data.

To install from a computer instead: `adb install -r opencode-android.apk`.

## Verify the APK

Save [opencode-android.apk.sha256](https://github.com/zombi-dev/opencode-mobile/releases/latest/download/opencode-android.apk.sha256)
beside the APK from the same release. From that directory, run:

```sh
sha256sum -c opencode-android.apk.sha256
```

Expect `opencode-android.apk: OK`. On macOS, use `shasum -a 256 -c opencode-android.apk.sha256`.
If the checksum fails, discard the file and download both assets again.

To check who signed the APK, use `apksigner` from Android SDK Build Tools:

```sh
apksigner verify --print-certs opencode-android.apk
```

The **signing certificate SHA-256** for OpenCode Custom is
`a8ffa71dc65f3632e2e399dd745acec498f61bca3774c75054a26ba53c1d3dcd`.
The APK checksum changes with each release. The signing certificate stays the same across updates.

## Pair with your computer

On the computer, open **Settings → Pairing → Pair device** in OpenCode Desktop or run:

```sh
opencode pair --remote
```

On the [pairing screen](docs/images/pair.webp), tap **Scan Code** and scan the QR code.
Alternatively, tap **Add Server Manually** and paste the pairing link. To connect using a known
server URL, choose **Enter a Server Address** and enter the server details.
Keep pairing codes, links and passwords out of screenshots and issue reports.

## What to try

- Tap the server card at the top of **Settings** and choose **Test Connection** to diagnose connection failures.
- Long-press a single session and choose **Rename** from the overflow menu. Open the session sheet to archive it.
- With **Settings → Sessions → Agent Selection** on, switch agents in the composer. Each session remembers your model choice for each agent. A new session uses the agent’s configured model when available, then your OpenCode configuration, your most recent available model or the server default.
- Expand a permission request to review the command, file changes or available tool arguments.
- **Settings → Experimental** includes Terminal and Media Carousel. With Terminal enabled,
  type `/terminal` in a session on a compatible server. The shell runs on the paired computer.

## Android 7.0 through 12L

- Change the app language under **Settings → Language**. Add OpenCode tiles from the phone's
  Quick Settings editor. Session search is available inside the app.
- Dictation uses the phone's speech recognition service. Language availability and offline
  support depend on the installed service. Sending the dictation recording as audio requires
  Android 13 or newer. Voice calls remain available.
- On Android 7–9, the system asks where to save pictures and downloaded APKs. On Android 7,
  use the launcher’s widget picker. Video picture-in-picture needs Android 8+ and device support.
- [Compatibility notes](docs/compatibility.md) cover rendering, attachments, notifications
  and differences from upstream. Remote push delivery depends on Google Play services and
  Firebase accepting this package and signing certificate.

## Build

The app targets API 37. Run these commands from `android/` with JDK 17, Android SDK platform 37.1 and Build Tools 37.0.0:

```sh
scripts/check.sh                 # translations, assembly, lint and unit tests
./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
```

The debug build installs separately. See [AGENTS.md](AGENTS.md) for development conventions and
[docs/parity](docs/parity/README.md) for the mapping to the iOS reference app.

### Release signing

To build an unsigned APK, set `OC_VERSION_NAME`, increase `OC_VERSION_CODE` from the previous
release and run `./gradlew :app:assembleRelease`. Version `0.9.17-s10.1` uses build `91701`.

Maintainers sign releases locally with `scripts/sign-custom.sh`. It requires `ANDROID_HOME` and
the original private `opencode-mobile.p12` and `store.pass` files in `$OC_SIGNING_DIR`
(default: `~/.local/share/opencode-mobile-build/signing`). The script aligns the APK, signs it,
verifies the pinned certificate and writes `opencode-android.apk` and its SHA-256 checksum
alongside the unsigned APK. Keep signing files outside Git and back them up securely.
The inherited upstream GitHub Actions workflows are disabled in this repository.

## License

OpenCode Android is licensed under the [MIT License](../LICENSE).
