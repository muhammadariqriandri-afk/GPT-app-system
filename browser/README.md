# Orbit Browser

Orbit Browser is a lightweight Android web browser built with Kotlin, Jetpack Compose, and the Android System WebView engine.

## Features
- Lightweight Chromium-based browsing through the Android System WebView.
- Multi-tab interface with tab switching and closing.
- Address bar that accepts website URLs or Google search queries.
- Back, forward, home, and reload controls.
- Popular global website shortcuts.
- Dark, light, and gradient themes.
- Page loading progress and live page title/address updates.
- JavaScript and DOM storage support for modern websites.

## Requirements
- Android 7.0 (API 24) or newer.
- Internet connection.
- Android System WebView or a compatible Chromium WebView provider.

## Build
Run `./gradlew :browser:assembleDebug`.

The debug APK is generated at `browser/build/outputs/apk/debug/browser-debug.apk`.

## Notes
The browser uses the WebView provider installed on the device. Website compatibility, performance, and available media codecs therefore depend partly on the Android System WebView version. This initial version does not include desktop-class extensions, a built-in ad blocker, sync, or private browsing mode.
