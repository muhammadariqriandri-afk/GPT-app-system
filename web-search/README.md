# Nexa Search

A lightweight web-search app for Android and desktop, built with Kotlin and Compose Multiplatform.

## Highlights
- Android 8.0+ and desktop (Linux, Windows, macOS packaging configured).
- DuckDuckGo HTML search; no API key or paid AI API required.
- Light, dark, and system themes.
- Indonesian and English interface.
- File-type filters for PDF, DOCX, PPTX, XLSX, CSV, TXT, JSON, XML, HTML, and ZIP.
- Safe-search toggle and recent search terms during the current session.
- Minimal dependencies and no embedded advertising SDK.

## Build

Requires JDK 17 and Gradle 8.11+.

Android:
```bash
gradle -p web-search :composeApp:assembleDebug
```

Desktop:
```bash
gradle -p web-search :composeApp:run
gradle -p web-search :composeApp:packageDistributionForCurrentOS
```

Android APK: `web-search/composeApp/build/outputs/apk/debug/`

## Search provider
Nexa Search sends queries to DuckDuckGo HTML search. Search availability, ranking, and result markup are controlled by the provider and may change. This initial version does not use an OpenAI API key.
