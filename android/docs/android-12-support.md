# Android 11 and 12 compatibility

This build starts with [vincenzosco's API 30 port](https://github.com/vincenzosco/opencode-mobile/commit/669cd313ea0abc5e576485e18929532945e53449)
and [upstream dev at d69d73fe](https://github.com/anomalyco/opencode-mobile/commit/d69d73fecc6e42e604935010a5dd6aa18b0e854f).
It adapts [St3rbenK's Android compatibility work](https://github.com/anomalyco/opencode-mobile/pull/308),
including the GLES ports, audio routing, widgets and language handling. References to §10.2 in the
shader source refer to [the original porting notes](https://github.com/anomalyco/opencode-mobile/blob/e7de277cc225b3834ccf42dbe49e800cf9868907/android/docs/android-12-support.md#102-agsl--glsl-es-port--full-visual-parity).

| Area | API 30–32 |
| --- | --- |
| Graphics | Onboarding, Catch Up, message glow, activity, connection and voice visuals use off-screen OpenGL ES 3.0. If a pass fails, its caller skips the effect or uses Canvas. Android 13+ retains AGSL. |
| Memory | The onboarding background is at most 960 pixels on its long edge; Catch Up uses 1080. Each pass reuses its readback buffer and three bitmap slots. Rendering falls back above 2,097,152 pixels per pass. |
| Navigation | Compose Back handlers dismiss overlays and selections on older phones. The predictive Back path stays in place on newer versions. |
| Attachments | AndroidX selects the available photo picker or document provider, with up to eight items imported. Legacy geocoding runs off the UI thread. |
| Voice | Android 11 uses legacy audio routing. On Android 11–12 the speech service captures the microphone itself. The app follows its selected language and includes no additional native speech models. |
| Settings | AppCompat persists language choices. System session indexing and in-app tile insertion start at API 33. Android 11 uses local widget dimensions and an AppCompat night mode setting. |
| Notifications | The system's app-wide switch controls notification access. The Android 13 permission dialog is skipped. Approval notifications with a wildcard direct the user into the app for review. |
| Backup | Android 11 uses `backup_rules.xml`; newer versions use `data_extraction_rules.xml`. Both exclude `support/` and `documents/`. |

For testing, `scripts/check.sh` validates the translations, debug builds, lint and JVM tests.
The loopback session fixture is documented in [SESSION_LAB.md](../../ios/scripts/SESSION_LAB.md).
Use an emulator and fixture data for pairing, transcript, permission and attachment tests.
Real push delivery, speech services, Bluetooth routing and Samsung power management need a
physical device with the corresponding services and permissions.

## Emulator examples

These screens use sample data from the session lab. The Android 11 phone shows the Spanish
attachment menu; the Android 12 phone shows a permission request.

<img src="images/attachments-api30.webp" alt="Android 11 attachment options in Spanish" width="285"> <img src="images/permission-api31.webp" alt="Android 12 permission review with shell command" width="285">

Android 12 in landscape with the session list alongside the transcript (1280 × 800 dp):

![Two-pane session view](images/session-tablet.webp)
