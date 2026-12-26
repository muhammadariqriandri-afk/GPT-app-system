# Nexa Search

Nexa Search is a lightweight Android web-search app built with Kotlin and Compose Multiplatform.

## Features
- Live web search through DuckDuckGo HTML search; no search API key required.
- Search filters for common document and data formats: PDF, DOCX, PPTX, XLSX, CSV, TXT, JSON, XML, HTML, and ZIP.
- Search-safe toggle, recent queries for the current session, and clickable source links.
- System, light, dark, and gradient themes.
- Interface translations for Indonesian, English, Spanish, French, and Japanese. Search itself supports multilingual queries.
- Optional AI research overview powered by Gemini 2.5 Flash using a user-provided API key.
- AI prompts are grounded in returned search titles, snippets, and exact URLs. The app labels AI output as generated and asks users to verify primary sources.
- Minimal dependencies and no advertising or analytics SDK.

## Privacy and API keys
- Internet permission is used for web search and optional AI requests.
- The Gemini API key is entered by the user in Settings and is kept only in the current app session; it is not embedded in the APK or committed to this repository.
- Search queries are sent to DuckDuckGo. When AI analysis is requested, the query and selected search snippets/URLs are sent to Google's Gemini API.
- Search availability, ranking, and HTML markup are controlled by the search provider and may change.

## Build
Requires JDK 17 and Gradle 8.11+.

Android debug APK:
```bash
gradle -p web-search --no-daemon :composeApp:assembleDebug
```

Output: `web-search/composeApp/build/outputs/apk/debug/`

Desktop build:
```bash
gradle -p web-search --no-daemon :composeApp:packageDistributionForCurrentOS
```

## Notes
This is a lightweight search and AI-assisted research client, not a general-purpose browser or a guarantee of factual correctness. Always open and verify original sources for important information.
