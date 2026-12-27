<p align="center">
  <img src="android/docs/images/banner.webp" width="100%" alt="OpenCode Custom for Android 11+">
</p>

<p align="center">
  <a href="https://github.com/zombi-dev/opencode-mobile/releases/latest/download/opencode-android.apk"><strong>Download APK</strong></a> &nbsp;·&nbsp;
  <a href="#install-and-pair"><strong>Install and pair</strong></a> &nbsp;·&nbsp;
  <a href="https://github.com/zombi-dev/opencode-mobile/releases/latest">Release notes</a> &nbsp;·&nbsp;
  <a href="https://github.com/zombi-dev/opencode-mobile/issues/new/choose">Report an issue</a>
</p>

<p align="center">
  <a href="https://github.com/zombi-dev/opencode-mobile/releases/tag/android/v0.9.15-s10.1"><img alt="Release 0.9.15-s10.1" src="https://img.shields.io/badge/release-0.9.15--s10.1-126b75"></a>
  <a href="android/docs/android-12-support.md"><img alt="Android 11 and newer" src="https://img.shields.io/badge/Android-11%2B-127561?logo=android&amp;logoColor=white"></a>
  <a href="android/README.md#build"><img alt="Kotlin and Jetpack Compose" src="https://img.shields.io/badge/Kotlin-Jetpack_Compose-345887?logo=kotlin&amp;logoColor=white"></a>
  <a href="LICENSE"><img alt="MIT license" src="https://img.shields.io/badge/license-MIT-126b75"></a>
</p>

**OpenCode Custom** is an unofficial Android client for [OpenCode](https://github.com/anomalyco/opencode).
Start a task at your desk, read the proposed fix on your phone and decide whether to run the tests.
OpenCode runs the commands on your paired computer.

<p align="center">
  <a href="android/docs/images/sessions.webp"><img src="android/docs/images/sessions.webp" width="32%" alt="Recent sessions on Workstation with Skip duplicate tracks selected"></a>
  <a href="android/docs/images/code.webp"><img src="android/docs/images/code.webp" width="32%" alt="A Kotlin fix that keeps the first copy of each track in the queue"></a>
  <a href="android/docs/images/review.webp"><img src="android/docs/images/review.webp" width="32%" alt="A request to run the player tests with Gradle, with Allow Once and Deny controls"></a>
  <br>
  <sub>Mixtape plays every song twice. Find the session, check the Kotlin fix, then review the Gradle command.<br>Sample project on an Android 12 emulator. Tap a screenshot to enlarge it.</sub>
</p>

## Install and pair

You need **Android 11 or newer** and a computer running OpenCode Desktop or the CLI.
The signed APK installs alongside the official app. Each app has its own settings and pairing.

1. [Download **opencode-android.apk**](https://github.com/zombi-dev/opencode-mobile/releases/latest/download/opencode-android.apk) on your phone and open it. If Android asks, allow installs from that source, then tap **Install**.
2. On your computer, open **Settings → Pairing → Pair device** in OpenCode Desktop. If you use the CLI, run `opencode pair --remote` instead.
3. Open **OpenCode Custom** and tap **Scan Code**. Scan the QR code on your computer, then open a recent session or start a new one.

No camera? Choose **Add Server Manually** and paste the pairing link. Keep that link and the QR code private.

[Pairing screen](android/docs/images/pair.webp) · [Verify the APK](android/README.md#verify-the-apk) · [Update instructions](android/README.md#install-or-update)

## Working away from your desk

- **Catch up on a project.** Search recent sessions, rename a thread or archive finished work. Choose what opens next time in **Settings → Sessions → Open at Launch**.
- **Review a request.** Expand a permission card to inspect the command, file changes or tool arguments. Allow it once or tell the agent what to do instead.
- **Send context.** Attach a screenshot, pick a file or dictate a follow-up. Copy a code block directly from a reply.
- **Open a terminal.** Enable **Terminal** in **Settings → Experimental**, then type `/terminal` in a session. The shell runs on your computer and requires a compatible server.

On a tablet, the session list stays beside the conversation so you can switch tasks without closing the transcript.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="android/docs/images/tablet-dark.webp">
    <img src="android/docs/images/tablet-light.webp" width="90%" alt="OpenCode in landscape with the session list alongside the Mixtape conversation">
  </picture>
  <br>
  <sub>Android 12 · 1280 × 800 dp · <a href="android/docs/images/tablet-light.webp">Light</a> · <a href="android/docs/images/tablet-dark.webp">Dark</a></sub>
</p>

## Android 11 and 12

This build brings app language selection, graphics effects, photo picking and Back navigation to older phones, including the Galaxy S10+ on Android 12. Dictation uses the phone’s speech service. Sending the recording as audio requires Android 13+.

The signed APK was tested on Android 11 and 12 emulators. Physical Samsung devices, microphone and Bluetooth routing, and push delivery still need device testing. See the [compatibility notes](android/docs/android-12-support.md) for details.

## Source and credits

[Build the Android app](android/README.md#build) · [Browse the source](android/) · [MIT license](LICENSE)

This project combines [OpenCode Mobile](https://github.com/anomalyco/opencode-mobile) with [vincenzosco’s Android 11 port](https://github.com/vincenzosco/opencode-mobile/commit/669cd313ea0abc5e576485e18929532945e53449), [St3rbenK’s compatibility work](https://github.com/anomalyco/opencode-mobile/pull/308) and [Will1022’s dictation fix](https://github.com/anomalyco/opencode-mobile/pull/295). Thanks to the contributors behind the [36 community commits](https://github.com/zombi-dev/opencode-mobile/compare/f95750ba...20f00774) included in the first release.

`dev` is the integrated branch. This repository publishes Android APKs only. It retains the upstream [iOS app](ios/), [notification relay](relay/) and [shared packages](packages/) for reference.

[Upstream reviews](tools/upstream-sync/README.md) collect new OpenCode Mobile commits in one pull request. Merging and releasing an APK are separate decisions.
