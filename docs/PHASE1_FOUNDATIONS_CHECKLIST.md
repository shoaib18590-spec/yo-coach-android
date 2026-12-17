# Phase 1: Android foundations and local-first architecture

Status: source implementation checkpoint, prepared for consolidated verification. This is not a build, test or release pass.

## Implemented in source

- [x] Native Android application using Kotlin, Jetpack Compose and Material 3.
- [x] Minimum Android API 28 (Android 9); compile SDK 36 and target SDK 35.
- [x] JDK 17, Android Gradle Plugin 8.9.1 and Gradle 8.11.1 project configuration.
- [x] Six app destinations: Home, Train, Nutrition, Progress, Profile and Coach.
- [x] Self-declared 14+ age gate and first-run onboarding with mandatory safety-guidance acknowledgement.
- [x] Local Room database with a versioned migration chain through schema version 11.
- [x] Local SharedPreferences for profile and app preferences; no cloud account or cloud backup requirement for core tracking.
- [x] Local-first training, nutrition, hydration, progress, recovery and Coach notes.
- [x] Samsung Health step totals are read-only through Health Connect, filtered to Samsung Health data origin, and unavailable in under-18 mode.
- [x] Local backup export has adult-only checks in both UI and repository. Restore remains deliberately disabled pending recovery verification.
- [x] AI provider activation is disabled. Coach remains local-notes-only, credentials are cleared, the app manifest has no runtime INTERNET permission, and direct provider calls are guarded by the release gate.
- [x] No billing or paid service is configured; the intended service-cost target remains £0.

## Known limitations and release blockers

- The age gate is self-declared and does not verify age, identity or parental consent.
- UK child-privacy, safeguarding, parental involvement/consent and age-appropriate exercise/nutrition review must be completed before release to users aged 14–17.
- The exported ZIP archive is unencrypted. Users are warned to store it privately.
- Restore remains disabled until archive validation, rollback, interruption, low-storage, process-death and cross-device recovery behavior have passed verification.
- The exported Room schema for version 11 is not present in the repository yet. It must be generated from the real Room compiler during controlled verification; do not hand-author or fabricate it.
- Accessibility, Android-version/device coverage, migration behavior and release packaging remain subject to consolidated verification.

## Verification status

Source implementation and documentation are prepared for the final verification stage. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow has been run as part of this source-only preparation. Existing Actions runs remain untouched. Phase 1 is not runtime-verified or release-approved.
