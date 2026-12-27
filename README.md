# OpenCode Mobile

**[Download OpenCode Custom for Android 11+](https://github.com/zombi-dev/opencode-mobile/releases/latest)** · [Installation and compatibility](android/README.md)

This private copy combines [vincenzosco's Android 11 branch](https://github.com/vincenzosco/opencode-mobile/tree/android-11-support)
with [upstream OpenCode Mobile](https://github.com/anomalyco/opencode-mobile) and selected Android fixes.
The signed APK installs alongside the official app. The original `android-11-support` branch is kept
for reference; `dev` contains the integrated build.

The OpenCode apps for iOS and Android, the notification relay, and the packages they share.

| Folder | What | Stack |
| --- | --- | --- |
| [ios/](ios/) | OpenCode for iOS | SwiftUI, TCA, Tuist-style `Project.swift` |
| [android/](android/) | OpenCode for Android | Kotlin, Jetpack Compose, Gradle |
| [relay/](relay/) | Notify relay: completion callbacks to APNs and FCM | Cloudflare Worker, Bun |
| [packages/voice-logs/](packages/voice-logs/) | Developer voice log sink | TypeScript, Worker |

## Branches and releases

Custom Android releases are built locally and published to this private repository.
The upstream workflows in `.github/workflows` are disabled here. They reference upstream Play,
App Store and relay deployment environments.
