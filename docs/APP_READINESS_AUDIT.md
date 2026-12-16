# Yo! Coach app readiness register

Status: implementation and preparation phase. This document is not a verification report.

## Scope

The release candidate is the existing native Android application. Keep the current Kotlin, Jetpack Compose, Room and local-first architecture. Do not migrate frameworks, merge into the default branch, or trigger GitHub Actions as part of this preparation pass.

## Confirmed project configuration

- Application ID: `com.yocoach.android`
- Namespace: `com.yocoach.android`
- Minimum Android: API 28 (Android 9)
- Compile / target SDK: 35
- Java/Kotlin bytecode target: 17
- Android Gradle Plugin: 8.7.3
- Kotlin: 2.0.21
- Gradle wrapper: 8.9 (documented in README)
- Main local data store: Room
- Main navigation: Home, Train, Nutrition, Progress, Profile and Coach
- AI provider credentials and paid services are not configured.

## Implementation inventory from the current README

### Present in the documented implementation
- Local food diary, editing, nutrition totals and seven-day summaries.
- Offline food catalogue and portion-scaled logging.
- Meal suggestions with explicitly estimated nutrition and rights-cleared illustrative imagery.
- On-device dish classification with user confirmation and documented limits.
- Hydration logging.
- User-created programmes, independent active states and workout sessions.
- Exercise catalogue with instructions and a limited set of reviewed illustrations.
- Weight and body-measurement history.
- Profile preferences, work schedule and notification controls.
- Local reminders with boot, clock and timezone rescheduling.
- Room migrations and a migration instrumentation test.
- Automated tests for nutrition calculations and training progression guardrails.

### Explicitly incomplete or limited
- Backup restore is not complete. Export must not be described as a complete device-migration solution until restore is implemented and verified.
- Additional exercise-media coverage is incomplete; the existing 14 illustrations are not professional coaching validation.
- Strength timeline, longer-term strength trends and volume summaries remain in development.
- Recovery check-in experience and shift-aware readiness coaching remain incomplete.
- Conversational AI coaching, personalised recommendations and habit learning are not connected.
- Optional integrations remain outstanding.

## Release-preparation work register

The following are required before calling the app ready. A checked item means implementation evidence has been reviewed, not that runtime verification passed.

- [ ] Product flows: inspect every navigation destination, screen action, empty state, loading state and error state.
- [ ] Training: inspect programme create/edit/activate/deactivate/delete, exercise ordering, session start, set logging, completion, history and progression proposal approval/rejection.
- [ ] Nutrition: inspect food search, manual entry, catalogue selection, portion scaling, edit/delete, photo import/preview/cleanup, recipe estimate confirmation, daily/weekly totals and hydration.
- [ ] Progress: inspect weight, measurements, BMI eligibility/wording, charts, date boundaries and history ordering.
- [ ] Recovery and shifts: complete the check-in workflow and ensure shift-aware recommendations are transparent, optional and non-diagnostic.
- [ ] Coach: define offline behavior, consent boundaries, data minimisation, provider configuration, failure handling and explicit user approval for programme changes.
- [ ] Profile: inspect every preference, units, schedule, goals, notification permissions and persistence.
- [ ] Data safety: finish backup restore design, archive validation, version compatibility, rollback strategy, photo reconciliation and corruption handling before enabling restore.
- [ ] Privacy/security: inspect exported fields, secrets, local storage, logs, permissions, backup policy and all external data flows.
- [ ] Accessibility/localisation: inspect semantics, touch targets, font scaling, contrast, content descriptions, locale-independent parsing and RTL behavior.
- [ ] Build/release configuration: inspect Gradle wrapper, dependency versions, generated assets, licences/attributions, manifest, SDK policy, R8/minification, signing, versioning and release notes.
- [ ] Documentation: keep setup, data limitations, privacy disclosures, asset provenance and known limitations aligned with shipped behavior.
- [ ] Final verification (separate phase): clean build, unit tests, lint, migration tests, instrumentation/UI tests, API 28 compatibility, current Android compatibility, physical-device checks and release APK inspection.

## Safety rules for this phase

1. Do not claim an item is tested merely because a test was written or source was reviewed.
2. Do not enable restore or destructive data operations without a tested rollback and recovery path.
3. Do not claim AI functionality is connected while no provider is configured.
4. Do not present illustrative media or classifier output as validated exercise instruction, ingredients, allergens or nutrition.
5. Keep all implementation work on the working branch. Do not merge to the default branch.
6. Do not trigger GitHub Actions until the user explicitly moves the project into the final verification phase.

## Current status

This register is an initial, evidence-based map derived from the repository README, Gradle configuration and Android manifest. It is not proof that every source file or user flow has been audited. The remaining checkboxes must be resolved by inspecting the corresponding implementation and making necessary changes before the final verification phase.
