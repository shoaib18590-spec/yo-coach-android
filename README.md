# Yo! Coach Android

A new, standalone Android fitness and nutrition coaching app.

## Project baseline

- Native Android: Kotlin + Jetpack Compose
- Minimum Android version: Android 9 (API 28)
- Compile / target SDK: 35
- UI: Material 3 with a dark, gold-accented starter theme
- Local-first foundation: Room is planned for persistent app data
- Background work: WorkManager is planned for reliable scheduled work
- Health integration: Health Connect is planned and permission-gated
- AI: provider-neutral gateway; no provider credentials or billing are configured

## Open in Android Studio

Open this repository as a Gradle project using a compatible Android Studio release and JDK 17. The project build files are the initial application scaffold. Generate or add the Gradle wrapper from Android Studio/Gradle before command-line builds if the wrapper files are not present.

## Important project rules

1. This repository is separate from the existing Operation-80 repository.
2. Never commit API keys, service credentials, signing keys, or personal health data.
3. Do not add a paid service or enable billing without explicit approval.
4. Do not send health, nutrition, injury, or other personal data to an AI provider until its terms, privacy arrangements, and the app's data-protection design have been reviewed.
5. Treat AI outputs as suggestions. Enforce safety constraints and perform deterministic calculations in application code.
6. Keep core logging and history usable offline.

## Current status

This is the initial Android application foundation, not a completed coaching app. Training, nutrition, progress, sync, Health Connect, and AI integrations will be implemented and tested in later milestones.
