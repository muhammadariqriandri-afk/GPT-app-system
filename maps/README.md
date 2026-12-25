# GeoLite Maps

GeoLite Maps is a standalone Android application module in the GPT-app-system repository. It is built with Kotlin, Jetpack Compose, Material 3, and osmdroid/OpenStreetMap.

## Build

Run `gradle :maps:assembleDebug` with JDK 17 and Android SDK 35. The debug APK is generated at `maps/build/outputs/apk/debug/maps-debug.apk`.

## Current features

- Online OpenStreetMap raster map with pinch-to-zoom and pan.
- Online place, address, and city search using the OpenStreetMap Nominatim geocoding service.
- Search result selection recenters and zooms the map to the selected location.
- Light and dark application themes.
- Runtime coarse/fine location permission request and GPS location overlay.
- English user-facing application text and descriptions.
- Launcher vector icon.

## Planned / not yet implemented

- Offline region downloads and local tile archive support.
- Turn-by-turn routing and route planning.
- Bluetooth Low Energy discovery and nearby-user sharing (opt-in only).
- GPX, KML, GeoJSON, and MBTiles import/export.

## Network and attribution

Location search requires an internet connection. Search requests are sent to OpenStreetMap's Nominatim service with a descriptive application User-Agent. Follow the Nominatim usage policy and service limits; use a dedicated geocoding provider for high-volume production traffic. OpenStreetMap data attribution must remain visible in the map UI and follow the tile provider's usage policy. Do not bulk-download public OSM tiles; use a provider that explicitly supports offline packages or self-hosted tiles.
