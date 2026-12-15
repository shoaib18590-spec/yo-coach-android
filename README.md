# Yo! Coach Android

A native Android fitness and nutrition coaching app built around local-first tracking and user-approved coaching.

## Technology

- Kotlin, Jetpack Compose and Material 3
- Minimum Android version: Android 9 (API 28)
- Compile / target SDK: 35
- JDK 17 and Gradle 8.9
- Room database and local SharedPreferences
- GitHub Actions build, unit-test, lint and Android emulator instrumentation pipeline
- No AI provider credentials, paid services or billing are configured

## Implemented foundations

- Five-section navigation: Home, Train, Nutrition, Progress and Profile.
- Local food diary with manual calories and macros, portion notes, optional food photographs, daily totals and seven-day summaries.
- Private food-photo storage with sampled image imports and bounded previews.
- Hydration logging and daily water totals.
- User-created training programmes with independent active states.
- Independent workout sessions, including multiple sessions on the same date and sessions linked to their source programme.
- Searchable exercise catalogue with muscle-group filters, movement and difficulty metadata, safety notes, primary and secondary muscle targets, and step-by-step instructions for common exercises.
- Weight and body-measurement history, BMI calculation and weight trend visualisation.
- Profile preferences for metric/imperial units, optional work situation and schedule, goals and notification controls.
- Local workout, nutrition and recovery reminder scheduling, including boot and time/time-zone rescheduling.
- Deterministic nutrition calculations and training progression guardrails with automated tests.
- Room database migrations with an emulator test that opens a real version-1 database through Room and verifies the migrated schema.

## Still being developed

- Further catalogue coverage and licensed demonstration imagery. The current exercise instructions and metadata are bundled; exercise images are not yet bundled because the free dataset contains illustrations rather than the real photographs requested.
- Full set-by-set workout history and richer progress reporting.
- Food database search, meal suggestions and food-photo recognition/calorie estimation. Food photographs currently attach to manually reviewed diary entries; the app does not claim to identify food automatically.
- Recovery check-in experience and more complete shift-aware readiness coaching.
- Conversational AI coaching, personalised recommendations and habit learning. No AI service is connected yet.
- Data export, backup/recovery and optional integrations.


## Exercise data attribution

Exercise names, instructions and related catalogue data include material from the RepDB free exercise dataset. The free tier permits personal and commercial in-app use with a visible credit; the app displays this credit in Profile.

Exercise data by [RepDB](https://repdb.co)

The dataset's terms are available at [RepDB Free Tier License](https://github.com/RepDB/exercise-dataset/blob/main/LICENSE-DATA.md). The data is used in-app and is not redistributed as a standalone dataset. No RepDB images are currently included in the app.

## Local data and privacy

Core tracking data is stored on the device and works without a network connection. App data is not currently backed up, and uninstalling the app removes its local data. No personal health or nutrition data is sent to an AI provider. Any future AI connection must retain the £0 service-cost target and pass privacy, UK data-protection and safety review before use.

## Build and test

Open the repository in Android Studio with JDK 17. The CI workflow generates and commits the Gradle 8.9 wrapper on the development branch if it is missing. Once present, build with:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest
```

The Android emulator instrumentation tests run in GitHub Actions. They do not require an interim APK or testing on a personal phone.

## Non-negotiable project rules

1. This repository is separate from the existing Operation-80 repository.
2. Keep the total service-cost target at £0. Never enable billing, paid fallback or surprise upgrades.
3. Never commit API keys, service credentials, signing keys or personal health data.
4. Do not send health, nutrition, injury or other personal data to an AI provider until terms, privacy arrangements and UK data-protection design have been reviewed.
5. AI outputs are suggestions. Enforce safety constraints and perform deterministic calculations in application code.
6. Keep core logging and history usable offline.
7. Do not bundle unlicensed or unverified exercise media.
