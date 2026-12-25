# GeoLite Maps

GeoLite Maps is a separate Android application module in the GPT-app-system repository. It uses Kotlin, Jetpack Compose, Material 3 and osmdroid/OpenStreetMap tiles.

## Build
Run `gradle :maps:assembleDebug` with JDK 17 and Android SDK 35. The APK is at `maps/build/outputs/apk/debug/maps-debug.apk`.

## Current features
- Online OpenStreetMap raster map with pinch zoom and pan.
- Light/dark application theme.
- Runtime coarse/fine location permission request and GPS location overlay.
- Indonesian and English app-name resources.
- Launcher vector icon.
- Bluetooth scan/connect permissions declared; permission request is initiated from Nearby.

## Planned / not yet implemented
- Offline region downloader and local tile archive reader.
- Place search/geocoding and routing.
- BLE scanning UI and nearby-user sharing (must be opt-in).
- GPX, KML, GeoJSON and MBTiles import/export.

OpenStreetMap attribution must be visible in the production map UI. Respect tile provider usage policies; do not bulk-download public OSM tiles. Use a provider that explicitly supports offline packs or self-hosted tiles.
