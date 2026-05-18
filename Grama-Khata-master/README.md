# Grama-Khata

Grama-Khata is a native Android micro-finance ledger for village grocery shops. It replaces a paper "Vahi" book with an offline-first customer ledger, instant net-due calculation, reminders, and a daily collection report.

## Features

- Customer profiles with name, phone number, and optional photo.
- Room database for offline storage and data integrity.
- Give/Take transaction flow for credit and payment entries.
- Dashboard sorted by highest outstanding due.
- Instant net balance updates through ViewModel + Flow.
- WhatsApp, SMS, and share intents for due reminders.
- Daily Collection Report generated as shareable text.
- One-hand friendly bottom action bar for busy shopkeepers.

## Tech Stack

- Kotlin
- Jetpack Compose
- Room DB
- Android ViewModel
- Gradle / Android Gradle Plugin

## Run

Open this folder in Android Studio, let Gradle sync, and run the `app` configuration.

From PowerShell, you can also build with:

```powershell
.\gradlew.bat :app:assembleDebug
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```
