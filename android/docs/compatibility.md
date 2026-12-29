# Android compatibility

**Minimum: Android 7.0 (API 24). Target: Android 17 (API 37).** The same APK includes
ARM64, ARMv7, x86 and x86-64. It keeps the package and signing certificate of `0.9.15-s10.1`.
Update in place to keep local data. Android 7 requires the system-wide **Unknown sources**
setting for installation; turn it off after installing.

In this release, 41 Android libraries declare API 24 as their minimum, including Compose 1.13,
Navigation 3, DataStore, WorkManager, WebKit and Firebase Messaging. DataStore also ships a
native library built for API 24. Supporting Android 6 or earlier would require replacing or
downgrading those dependencies. Core library desugaring supplies Java time, Base64 and file
APIs on Android 7.

## Differences by version

| Android | What changes |
| --- | --- |
| 7.0–7.1 | Add widgets from the launcher and manage notifications in the app’s system settings. Voice visuals use Canvas, audio focus uses the legacy listener, and vibrations use timed pulses. Launcher shortcuts need 7.1+. |
| 8.0–8.1 | Adds notification channels, in-app widget pinning on supported launchers, adaptive icons and video picture-in-picture. Android 8.1 can decode video posters directly at thumbnail size. |
| 7.0–8.1 | Image imports and previews use sampled bitmap decoding with EXIF rotation. Android 9+ uses `ImageDecoder`. Formats and codecs depend on the phone. |
| 7.0–9 | Saving a picture or an APK opens the system Save dialog. Android 10+ writes directly to Pictures or Downloads using MediaStore. Neither path requires broad storage permission. |
| 7.0–10 | The keyboard hides when the drawer opens and returns when you close it on the same session. Android 11+ can animate the keyboard with the drawer. |
| 11–12L | The Galaxy S10+ on Android 12 is in this range. Android 12 adds per-app call routing; earlier versions rely on system headset routing and the speaker switch. |
| 13+ | Native app language settings, notification permission prompts, system session indexing, in-app Quick Settings tile setup and recording attachments for dictation. |
| 17+ | Android may ask for Nearby devices access when connecting to a computer on the local network. |

Keep Android System WebView and the browser updated where possible. The experimental terminal
and embedded web content need a sufficiently recent WebView. If the WebView lacks origin-scoped
messaging, embedded MCP Apps show a load error. You can still read the session. An outdated trust
store may reject some HTTPS servers. Since a paired phone can approve commands on your computer,
use a device that still receives security updates for sensitive work.

## Shared behavior on Android 7–12L

This build extends [vincenzosco's API 30 port](https://github.com/vincenzosco/opencode-mobile/commit/669cd313ea0abc5e576485e18929532945e53449)
and incorporates [upstream dev through af719a9a](https://github.com/anomalyco/opencode-mobile/commit/af719a9ad10aae1f8c3e6426f032bb1d7622a589),
including Android changes after [v0.9.17](https://github.com/anomalyco/opencode-mobile/releases/tag/android/v0.9.17).
It adapts [St3rbenK's Android compatibility work](https://github.com/anomalyco/opencode-mobile/pull/308),
including the GLES ports, audio routing, widgets and language handling. References to §10.2 in the
shader source refer to [the original porting notes](https://github.com/anomalyco/opencode-mobile/blob/e7de277cc225b3834ccf42dbe49e800cf9868907/android/docs/android-12-support.md#102-agsl--glsl-es-port--full-visual-parity).

| Area | API 24–32 |
| --- | --- |
| Graphics | Onboarding, Catch Up, message glow, activity and connection visuals use off-screen OpenGL ES 3.0. On Android 8+ voice visuals can use it too. If a pass fails, its caller skips the effect or uses Canvas. Android 13+ retains AGSL. |
| Memory | The onboarding background is at most 960 pixels on its long edge; Catch Up uses 1080. Each pass reuses its readback buffer and three bitmap slots. Rendering falls back above 2,097,152 pixels per pass. |
| Navigation | Compose Back handlers dismiss overlays and selections on older phones. The predictive Back path stays in place on newer versions. |
| Attachments | AndroidX selects the available photo picker or document provider, with up to eight items imported. Legacy geocoding runs off the UI thread. |
| Voice | The installed speech service captures the microphone for dictation. Language and offline support depend on that service. Sending the recording as audio requires Android 13+. |
| Settings | AppCompat persists language choices. Add tiles from the system Quick Settings editor. Android 7–11 use local widget dimensions and AppCompat night mode. |
| Notifications | The system's app-wide switch controls notification access. The Android 13 permission dialog is skipped. Approval notifications with a wildcard direct the user into the app for review. |
| Backup | Android 7–11 use `backup_rules.xml`; newer versions use `data_extraction_rules.xml`. Both exclude `support/` and `documents/`. |

## Testing

The signed [0.9.17-s10.1 APK](https://github.com/zombi-dev/opencode-mobile/releases/tag/android/v0.9.17-s10.1)
was installed over `0.9.15-s10.2` on Android 7.0, 9, 11, 12 and 17 emulators. All five kept
the paired server, open session, unsent draft and app language. Each rendered a code block,
opened the photo picker, sent a denial to the [session lab](../../ios/scripts/SESSION_LAB.md)
and paused a goal while background work was running. No app crash or ANR was recorded.

| Emulator | Additional checks |
| --- | --- |
| Android 7.0, 12 and 17 | Switched to Plan, restarted and sent the draft. The lab received the selected agent and model with one prompt. The app displayed the full streamed reply. |
| Android 7.0 and 17 | Paired manually on a fresh install and reopened the session after restarting. |
| Android 7.0 | Attached a PNG from the system picker and removed it from the draft. |
| Android 12 | Checked the composer and background work panel at 1280 × 800 dp. With Media Carousel enabled, opened the last image of a 15-image tool result and returned to it in the transcript. |
| Android 17 | Declined notifications. In a new session, switching from Build to Plan picked Plan’s model. Switching back restored the model from the server configuration. |

`android/scripts/check.sh` passed with 4,084 offline tests, zero lint errors and all 62
languages validated. The two server checks and the Markdown performance check passed separately.
The lab used sample agents, models, images and a gzip-compressed transcript for these checks.
These tests do not cover a physical Galaxy S10+, Samsung power management, microphone capture,
Bluetooth routing or Firebase push delivery.

## Emulator examples

On Android 7.0, the goal label shortens to fit beside the background work counts. On an Android 12
tablet, both controls sit above the draft, with the session list visible alongside it.

<img src="images/work-api24.webp" alt="Spanish goal and running work controls on Android 7.0" width="22%"> <img src="images/work-tablet.webp" alt="Android 12 tablet showing the session list, active goal, background work and a draft" width="74%">

These examples from the [previous release](https://github.com/zombi-dev/opencode-mobile/releases/tag/android/v0.9.15-s10.2)
also use sample data. From left to right: a session with a code
block on Android 7.0, the Spanish attachment menu on Android 11 and a permission request on Android 12.

<img src="images/session-api24.webp" alt="Android 7.0 session with a list and a syntax-highlighted code block" width="35%"> <img src="images/attachments-api30.webp" alt="Android 11 attachment options in Spanish" width="29.5%"> <img src="images/permission-api31.webp" alt="Android 12 permission review with shell command" width="29.5%">

On Android 7.0, **Controls & Shortcuts** lists the available tiles and widgets. Use the system
tile editor and home screen to add them. This is the tablet layout at 1280 × 800 dp:

![Android 7.0 tablet showing Quick Settings tiles, widgets and sharing](images/controls-api24.webp)

Android 12 in landscape with the session list alongside the transcript:

![Two-pane session view](images/session-tablet.webp)
