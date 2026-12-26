# Nova Messages

Nova Messages is a lightweight Android messaging app module built with Kotlin, Jetpack Compose, and Material 3.

## Features in this build

- Modern conversation list and chat interface.
- SMS sending through the device's SIM using Android SmsManager (runtime permission required).
- Basic incoming SMS broadcast detection (runtime permission required).
- Phone calls through the system dialer; the app does not place calls silently.
- Camera attachment handoff to the installed camera app.
- Light, dark, and gradient themes.
- English UI foundation and Indonesian Android resource locale.
- Android 7.0 (API 24) and newer.

## Build

From the repository root:

```bash
./gradlew :messages:assembleDebug
```

APK output: `messages/build/outputs/apk/debug/messages-debug.apk`.

## Important scope and platform notes

This is an early, lightweight foundation, not a complete Google Messages replacement.

- SMS sending uses the SIM and requires the user to grant SMS permission. Carrier support, SIM availability, roaming, and SMS balance/rates apply.
- Incoming SMS is currently detected by a receiver for a basic alert only; messages are not yet stored in or synchronized with the Android SMS Provider inbox.
- This app does not request the default SMS role. Full default-SMS-app behavior requires implementing the complete Android SMS role contract and provider integration.
- MMS, RCS, group MMS, rich media transfer, delivery receipts UI, and dual-SIM subscription selection are not implemented.
- Phone calls open the system dialer. Call history management and in-app calling are not implemented.
- Internet chat and VoIP calling require a secure backend, user identity, push delivery, and a real-time media/signaling service; these are not connected in this build.
- Camera capture is handed to the system camera app. The app does not directly access or store camera data.
- The current chat list contains demonstration entries. It is not a live import of the device's contacts or message database.
- The interface currently ships with English copy and an Indonesian locale resource foundation; broader translations can be added using Android resource qualifiers.
- Message content is plain text in this version. Rich message formats and attachments are planned, not claimed as implemented.

## Privacy

SMS permissions are requested only for related actions. No messaging content is uploaded to a server in this build. No analytics SDK or advertising SDK is included.

## License

See the repository license and dependency licenses before redistribution.
