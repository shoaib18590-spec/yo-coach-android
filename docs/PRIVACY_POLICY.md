# Yo! Coach Privacy Policy

**Status:** Draft for the current local-first Android build  
**Last updated:** 17 December 2026

Yo! Coach is designed to keep its core fitness records on your Android device. This policy describes the current implementation. Features that are not yet configured, including Google account sign-in and cloud synchronisation, are not active.

## Information stored on your device

Depending on the features you use, Yo! Coach may store:

- Profile information such as age, height, units, goals and training preferences.
- Workout programmes, exercises, sets, repetitions, weights and workout history.
- Weight entries, body measurements and optional progress photographs.
- Food diary entries, nutrition estimates, hydration records and food photographs.
- Optional recovery check-ins, shift context and routines.
- Coach conversations and the context-sharing preferences you select.
- App settings and notification preferences.

These records are stored in the app's private local storage. Core app records are not uploaded to a Yo! Coach cloud service in the current build.

## Health Connect and Samsung Health

If you choose to connect Health Connect, Yo! Coach requests **read-only access to step records**.

The current integration filters step totals to records whose Health Connect data origin is Samsung Health (com.sec.android.app.shealth). It does not request permission to write health records or read sleep, heart rate, location or other Health Connect data. Yo! Coach does not collect sleep hours in its recovery check-ins.

Step totals are used for the app's dashboard. Health Connect step data is not included in Coach prompts or sent to AI providers by this integration. You can revoke access in Health Connect settings at any time. Samsung Health must be configured to share steps with Health Connect for data to appear.

## AI Coach and third-party providers

AI features are optional. You choose which supported AI providers to connect and which context categories may be shared.

When you send a Coach message, the app may send the message and the categories you have enabled, such as goals, progress, training, nutrition, hydration, recovery, routines or work schedule, to the selected provider so it can generate a response.

The app does not send progress-photo files or Health Connect step records to the AI provider. Food and training summaries may be included only when the relevant sharing category is enabled.

Provider API credentials are stored encrypted using Android Keystore-backed encryption and are not included in backup archives. Each provider processes information under its own privacy policy and terms. You should review the provider's terms before connecting it.

The app rechecks sharing consent before a provider request. You can change or revoke sharing categories in the Coach screen.

## Photographs

Food photographs and optional progress photographs are stored in app-private directories. Progress photographs are not sent to the AI Coach. You can delete individual photographs from the app.

## Backups

You can manually export a ZIP backup containing the local database, profile settings, food photographs and progress photographs. The archive is **not encrypted**. Anyone who obtains the file may be able to read its contents, so store it somewhere private and do not share it casually.

AI provider credentials and secrets are excluded from backups. After restoring on another device, reconnect your AI providers and grant Health Connect permissions again. Restoring replaces the current local app data.

## Permissions

Depending on the features you use, Android may ask for:

- Health Connect access to read steps.
- Camera access through the system camera app when taking a progress photograph.
- Photo selection access through Android's system photo picker.
- Notification permission for reminders.

Yo! Coach does not require location access for the features described here.

## Retention and deletion

Local records remain on the device until you delete them in the app or remove Yo! Coach's app data. Uninstalling the app or clearing its storage removes local records and private photographs. Exported backup files are separate and must be deleted wherever you stored them.

You can revoke Health Connect access in Health Connect settings and disconnect AI providers or revoke context sharing inside Yo! Coach.

## Current limitations

The current build does not provide cloud synchronisation or Google account sign-in. It does not automatically upload your records to a Yo! Coach server. This policy must be reviewed and updated before any cloud, account, analytics, advertising or additional health-data features are released.

## Contact

For privacy questions, use the support contact published with the Yo! Coach app listing when one is available.
