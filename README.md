# Lumi Calendar

A lightweight, offline-first Android calendar built with Kotlin and Jetpack Compose.

## Current MVP

- Month calendar with locale-aware weekday and month labels.
- Select a date and add or delete events.
- Events are saved locally on the device.
- Light and dark themes.
- GitHub Actions builds a debug APK on pushes and pull requests to `main`.

## Build

Requirements: JDK 17, Android SDK 35, and Gradle 8.11.1.

```bash
gradle :app:assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

Open the repository's **Actions** tab after pushing to `main`. Download the generated APK from the workflow run's **Artifacts** section.

## App details

- Name: Lumi Calendar
- Application ID: `com.lumi.calendar`
- Minimum Android: 8.0 (API 26)
- Target SDK: 35
