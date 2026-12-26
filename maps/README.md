# GeoLite Maps for Android

A lightweight Kotlin and Jetpack Compose mapping application built with OpenStreetMap tiles through osmdroid.

## Build the debug APK

This project is part of the multi-module `GPT-app-system` repository. Build GeoLite Maps with:

```bash
gradle :maps:assembleDebug
```

The APK is generated at `maps/build/outputs/apk/debug/maps-debug.apk` (the exact filename may include the module variant). The GitHub Actions workflow `.github/workflows/geolite-maps-android.yml` builds and uploads the debug APK as the `GeoLiteMaps-debug-apk` artifact.

## Project foundation

- OpenStreetMap raster tiles through osmdroid.
- Jetpack Compose Material 3 interface with light and dark theme toggle.
- Runtime coarse and fine location permission requests.
- Android 12+ Bluetooth scan and connect permission declarations and requests.
- English and Indonesian Android string resources.
- Minimum Android SDK 24, target SDK 35, Java 17.

## Implementation notes

- Location permissions are requested at runtime; a production location layer should check grant results and use the fused location provider before displaying the user's position.
- BLE scanning and device lists are not implemented. Do not scan without explicit user action.
- Offline mode is currently a UI foundation, not a completed map downloader or archive reader. Add an archive-backed tile provider and explicit region download manager before advertising offline coverage.
- GPX, KML, GeoJSON and MBTiles import/export are planned, not implemented.
- Search currently provides the UI only; connect a geocoding provider with rate limits and attribution.

## Privacy and attribution

OpenStreetMap data © OpenStreetMap contributors. Provide visible attribution in the map UI before release. Request only permissions needed for user-invoked features; nearby people and device visibility must be opt-in.
