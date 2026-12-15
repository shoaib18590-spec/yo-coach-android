# Yo! Coach Android

A standalone Android fitness and nutrition coaching app.

## Technology baseline

- Native Android: Kotlin + Jetpack Compose
- Minimum Android version: Android 9 (API 28)
- Compile / target SDK: 35
- UI: Material 3, dark theme with gold accents
- Local persistence: Room
- Build automation: GitHub Actions, JDK 17 and Gradle 8.9
- AI: provider-neutral design; no AI provider credentials or billing are configured

## Current implementation

- Five-section navigation shell: Home, Train, Nutrition, Progress and Profile.
- Offline food diary with user-entered calories and macros, no required meal category, daily totals and local persistence.
- User-created training programmes with independent active states.
- Independent workout session records, including multiple sessions on the same date.
- Exercise catalogue data model and searchable DAO/repository foundation.
- Deterministic nutrition calculations and training progression guardrails with unit tests.

Progress, full exercise/set logging, the complete reviewed exercise catalogue, profile/preferences, recovery, notifications, AI services, export and optional integrations remain under development. This repository is not yet a release-ready app.

## Open in Android Studio

Open this repository as a Gradle project using a compatible Android Studio release and JDK 17. The Gradle wrapper is not yet committed; use Android Studio's compatible Gradle tooling until the wrapper is added.

## Non-negotiable project rules

1. This repository is separate from the existing Operation-80 repository.
2. Keep the total service-cost target at £0. Never enable billing, paid fallback, or surprise upgrades.
3. Never commit API keys, service credentials, signing keys, or personal health data.
4. Do not send health, nutrition, injury, or other personal data to an AI provider until terms, privacy arrangements and UK data-protection design have been reviewed.
5. AI outputs are suggestions. Enforce safety constraints and perform deterministic calculations in application code.
6. Keep core logging and history usable offline.
7. Do not bundle unlicensed or unverified exercise media.
