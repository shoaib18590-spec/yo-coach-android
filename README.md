# Yo! Coach Android

A native Android fitness and nutrition coaching app built around local-first tracking and user-approved coaching.

## Technology

- Kotlin, Jetpack Compose and Material 3
- Minimum Android version: Android 9 (API 28)
- Compile SDK 36 / target SDK 36
- JDK 17, Android Gradle Plugin 8.13.2, Kotlin 2.3.10, KSP 2.3.15 and Gradle 8.13
- Room database and local SharedPreferences
- GitHub Actions build, unit-test, lint and Android emulator instrumentation pipeline; verification artifacts include the debug APK and Room schema snapshots
- Firebase Authentication and owner-scoped Firestore rules are integrated. Google Sign-In still requires the owner's OAuth Web client ID and signing-certificate fingerprints; no Firestore user-data sync or cloud backup is enabled

## Current development phase

The ten-phase Master Completion Roadmap has **Phases 1–7 implementation-complete (70%)**. The current checkpoint is `docs/CURRENT_DEVELOPMENT_CHECKPOINT.md`; the revised checklist and progress tracker are `docs/MASTER_COMPLETION_ROADMAP_CHECKLIST.md` and `docs/MASTER_COMPLETION_ROADMAP_PROGRESS.md`.

Phase 7, **Profile, privacy and application infrastructure**, is closed for implementation. Its requirement-by-requirement source evidence, age safeguards, Firebase account lifecycle, local data management, Health Connect boundaries, reminder infrastructure and known owner-side dependencies are recorded in [Phase 7 Profile, Privacy and Application Infrastructure](docs/PHASE7_PROFILE_PRIVACY_APPLICATION_INFRASTRUCTURE.md). The next phase is **Phase 8 — Full integration and product acceptance**.

Implementation-complete does not mean verified or release accepted. No Gradle build, compilation, tests, lint, emulator, APK/AAB or CI run is authorised before the designated Phase 9 verification phase. Backup restore remains disabled until its recovery workflow has been verified and separately approved. Phase 10 remains physical-device acceptance and release.

## Implemented foundations

- Six-section navigation: Home, Train, Nutrition, Progress, Profile and Coach, with differentiated selected-tab colours. The Home dashboard includes a seven-day workout checklist and a circular/linear completion indicator that transitions red through amber to green.
- The approved launcher bitmap is retained and used as the adaptive-icon foreground. The supplied portrait artwork is bundled and displayed as the startup splash.
- Local food diary with manual calories and macros, portion notes, optional food photographs, daily totals and seven-day summaries.
- EAN/UPC barcode scanning using Google Play services Code Scanner, with exact-barcode product lookup through Open Food Facts. The community-sourced per-100 g values are clearly labelled, checked against the returned barcode, editable and never presented as verified package-label facts or halal certification.
- Imported food photographs are EXIF-orientation corrected, downscaled for private storage, previewed off the main thread and cleaned up safely when no diary entry references them.
- Offline searchable food catalogue with 461 generic foods, USDA reference IDs, per-100 g energy/macros and portion-scaled logging.
- Thirty halal-friendly meal ideas with clearly labelled estimated nutrition, ingredient lists and one-tap loading into an editable diary entry. Users are reminded to verify halal meat and packaged ingredients.
- Sixteen rights-cleared meal photos are bundled for offline use, downscaled and SHA-1 verified during the build. Creator, source and licence details are shown in Profile and included in the app assets.
- All thirty halal-friendly meal suggestions have offline illustrative photographs. Sixteen distinct rights-cleared photos are reused across related meal types; images are labelled illustrative rather than exact recipe or portion depictions.
- Recipe estimates require the user to confirm the dish and serving before saving; changing the selected food name clears stale catalogue or recipe nutrition. Diary entries show and preserve their nutrition source when edited.
- Existing food diary entries can be edited, with validated nutrition corrections and safe photo-reference handling.
- Private food-photo storage with sampled image imports and bounded previews.
- Offline on-device dish suggestions using Google AIY Food Classifier (2,023 dish labels plus background); users confirm or correct the dish, and the model is never used to infer ingredients, allergens or nutrition.
- Photo-recognised dish labels never populate calories, macros or portion sizes. Exact recipe-name matches only offer a separately labelled estimate, with explicit serving confirmation; otherwise users must choose a food reference or enter nutrition manually.
- Hydration logging and daily water totals.
- User-created training programmes with independent active states.
- Deterministic programme generation for 1–7 adult training days per week from the published offline exercise catalogue; generated plans are editable before saving and home plans include bodyweight-only exercises.
- Independent workout sessions, including multiple sessions on the same date and sessions linked to their source programme.
- Expanded completed workout history and set-level strength performance history.
- Recovery check-ins with shift-aware readiness context and user-approved training-load adjustment proposals.
- Searchable exercise catalogue with muscle-group filters, movement and difficulty metadata, safety notes, primary and secondary muscle targets, step-by-step instructions and offline start/end demonstration illustrations for 14 common exercises.
- Weight and body-measurement history, BMI calculation and weight trend visualisation.
- First-run onboarding with required minimum age 14 (adult-only BMI reference guidance remains restricted to ages 18+), profile goals, home/gym preference, weekly training target, basic health screening and optional nutrition targets.
- Profile preferences for metric/imperial units, work situation and schedule, goals, AI sharing controls and notification preferences.
- Health Connect read-only step integration, filtered to Samsung Health records. Yo! Coach does not collect sleep hours or request sleep data.
- Optional AI Coach connections for Gemini, OpenAI, Groq and OpenRouter, plus on-device Gemini Nano when Android AICore reports support. Provider keys are encrypted with Android Keystore, and category-level sharing consent is required.
- Automatic fallback across only the providers the user has selected, with provider-specific paid-use approval where required.
- A paid-AI master switch that defaults off, requires explicit confirmation to enable and displays each supported provider/model's billing notes; provider routing enforces the master switch and individual approvals.
- A conversational Coach workflow with local message history, a safety-focused prompt, response validation, per-request consent checks and a learning-your-routine explanation. External API providers are restricted to adult profiles; under-18 profiles can use only supported on-device Gemini Nano.
- Monday-to-Sunday dashboard workout checklist, manual day status, automatic session status and a weekly completion bar.
- Weekly, monthly and yearly training consistency, full weight/measurement history, strength history, earned workout milestones and private progress photographs.
- Versioned manual ZIP export for completed adult profiles (18+), including the local database, selected profile settings, planned workout dates and private food/progress photographs. The archive is unencrypted; restore remains disabled for every profile.
- Local workout, nutrition and recovery reminder scheduling, including boot and time/time-zone rescheduling.
- Deterministic nutrition calculations and training progression guardrails with automated tests.
- Room database migrations through schema version 13, with no destructive fallback.
- User-initiated versioned ZIP export for the Room database, referenced food/progress photographs, selected profile preferences and explicit coach-sharing preferences.
- Explicitly confirmed in-app deletion of local database records, app-private photographs, preferences and encrypted AI credentials/Keystore key; exported ZIP files saved outside the app must be deleted separately. Restore code retains archive validation, staging and rollback safeguards, but restore is disabled in both the UI and repository guard for all profiles and has not passed end-to-end recovery verification. AI credentials and Keystore material are excluded.
- Samsung Health step totals are read through Health Connect with READ_STEPS-only access, Samsung Health data-origin filtering, local-day aggregation, permission refresh on app resume and last-successful-sync time.

## Still being developed

- Additional exercise-image coverage across the full catalogue. The current 14 exercise demonstrations use reviewed CC0 illustrations; they are not photographs or professionally validated coaching demonstrations. Available demonstrations now appear directly in the exercise library cards.
- Deeper strength trend charts and training-volume summaries beyond the current full strength history.
- Final visual, accessibility and performance acceptance across all screens, including loading, empty and error states; navigation accents are now restrained while retaining the black/gold brand.
- The latest completed Trial 2 CI run before the current implementation was run #974 on commit `72ef1c271c15cee1d3739384f0663887b5403599`; it failed three `WorkoutCoachingEngineTest` assertions. A source correction and additional generator/barcode tests have since been committed, but remain unverified until the next consolidated run.
- Trial 2 run #994 on commit `b63ef79af76a6cb65c8fee103e9d7188bd254529` failed at Kotlin compilation because the new Google Code Scanner imports used the wrong package namespace. The import fix and a CI gate diagnostic correction are committed on the Trial 2 branch. The run did not produce a usable APK and emulator tests were skipped because compilation failed.
- Google Sign-In source integration and Firebase Android client configuration are present. The owner must still enable Google Authentication, provide the OAuth Web client ID, register debug/release SHA-1 fingerprints and supply protected build environment values. Cloud synchronisation is not part of the local-first design.
- Final privacy-policy review, Play Console health-data declarations, release signing and physical-device acceptance.

AI providers are not pre-connected. Users must supply their own credentials and choose which supported providers to enable. The app cannot universally discover arbitrary installed assistant apps or access their private models.

## Food-photo model attribution and limitations

The app bundles the Google AIY Food Classifier LiteRT model (2,023 food-dish labels plus a background class). Its model card specifies Apache License 2.0. The model and label file are fetched during the build from a pinned upstream commit and checked against their Git blob hashes before packaging; the installed app performs inference locally and does not need internet access. The model is a dish-classification aid only. Google's model card says it is not suitable for identifying ingredients, allergens or nutrition, and notes that its training data is skewed toward North American dishes. Users must confirm or correct every suggested label.

Model card: [Google AIY Food Classifier](https://www.kaggle.com/models/google/aiy/tfLite/vision-classifier-food-v1/1)

## Food data attribution

The bundled 461-food reference catalogue is derived from the CC0 public-domain CalorTracker Food Nutrition Dataset, with nutrient values sourced from USDA FoodData Central (SR Legacy and FNDDS). Values are generic references per 100 g; branded products, recipes, food preparation and portion sizes can differ. Users can edit the resulting diary values and should prefer package labels where available.

Source: U.S. Department of Agriculture, Agricultural Research Service. [FoodData Central](https://fdc.nal.usda.gov/).

Dataset: [CalorTracker Food Nutrition Dataset](https://github.com/DavidArthur2/food-nutrition-dataset), CC0 1.0 Universal.

## Exercise data attribution

Exercise names, instructions and related catalogue data include material from the RepDB free exercise dataset. The free tier permits personal and commercial in-app use with a visible credit; the app displays this credit in Profile.

Exercise data by [RepDB](https://repdb.co)

The dataset's terms are available at [RepDB Free Tier License](https://github.com/RepDB/exercise-dataset/blob/main/LICENSE-DATA.md). The data is used in-app and is not redistributed as a standalone dataset. No RepDB images are currently included in the app.

## Exercise illustration attribution and limitations

The app bundles a visually screened subset of [Open Exercise Illustrations](https://github.com/MarvinNazari/exercise-images), pinned to commit `2786aefa4b36a08faeca8114e0d1eb0af3ef6732`. The illustrations are released under [CC0 1.0 Universal](https://creativecommons.org/publicdomain/zero/1.0/). The build downloads only the selected WebP frames and verifies each file against its pinned Git blob SHA-1 before packaging. At runtime the images are local and available offline.

The images are AI-generated illustrations, not photographs, and the upstream project explicitly warns that they have not been reviewed by a qualified exercise professional. The selected movements were visually screened for obvious pose/order mismatches, but images are explanatory aids only. Written exercise instructions and safety notes remain the primary guidance. The media records retain source, licence, attribution and review details so assets can be replaced without changing exercise or workout history.

## Local data and privacy

Core tracking records, food photographs, progress photographs and workout history are stored in app-private local storage. The app does not currently sync records to a Yo! Coach cloud service. Uninstalling the app or clearing its storage removes local records and photographs.

A manual versioned ZIP export is available for completed adult profiles (18+). The archive contains the local database, selected profile settings, explicit Coach-sharing preferences, food photographs and progress photographs. It excludes AI provider credentials. **The ZIP is not encrypted**, so anyone who obtains it may be able to read its contents. Store it privately. Restore is disabled for every profile until round-trip, corruption, rollback and photo-reconciliation tests pass and the feature is separately approved.

Health Connect access is optional and read-only for steps. The app filters totals to Samsung Health's Health Connect data origin. Yo! Coach does not collect sleep hours or request sleep, heart-rate or location records.

AI connections are optional. When enabled, the message you send and only the context categories you have authorised may be sent directly to the selected provider. Provider API use may incur charges under your own provider account; paid-use approval is required in the app for providers marked as paid. Provider privacy, retention and billing terms apply. API keys are stored encrypted with Android Keystore and are excluded from backup archives.

See [the current privacy policy](docs/PRIVACY_POLICY.md). The policy is a draft and must be reviewed and published before release.

## Build and test

The protected canonical branch is `yo-coach-master`. Trial 2 work remains isolated on `work/device-trial-feedback-2026-12-18`. Do not merge or install it until the consolidated candidate passes a fresh full verification run on its exact commit and owner-side release configuration is complete.


Open the repository in Android Studio with JDK 17. The project uses the committed Gradle 8.13 wrapper. Build with:

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew connectedDebugAndroidTest
```

The Android emulator instrumentation tests run in GitHub Actions. They do not require an interim APK or testing on a personal phone.

## Non-negotiable project rules

1. This repository is separate from the existing Operation-80 repository.
2. Keep the app's own service-cost target at £0 by default. Never enable billing or paid providers automatically. A paid provider requires explicit per-provider approval, and fallback is limited to providers the user selected and approved. No surprise upgrades.
3. Never commit API keys, service credentials, signing keys or personal health data.
4. Do not send health, nutrition, injury or other personal data to an AI provider until terms, privacy arrangements and UK data-protection design have been reviewed.
5. AI outputs are suggestions. Enforce safety constraints and perform deterministic calculations in application code.
6. Keep core logging and history usable offline.
7. Do not bundle unlicensed or unverified exercise media.


## Existing nutrition workflow implementation notes

- USDA food portions use a shared validator that accepts finite amounts greater than 0 g and up to 5,000 g.
- Food diary dates are validated as real ISO calendar dates, not merely strings that resemble a date.
- Hydration volume and drink-type input share tested validation rules; only water contributes to the water total, while other drinks remain separately logged.
- Meal recipe estimates scale calories and all macros by a user-entered 0.1–10 serving count; saving requires explicit confirmation that the recipe and portion match what was eaten.
- Fractional gram portions recalculate all four USDA nutrition values without intermediate rounding; displayed catalogue values retain one decimal place.
- Invalid, blank, non-finite, or out-of-range catalogue portions are blocked at save time so stale macro values cannot be logged against an invalid amount.
- Catalogue-based calorie values retain one decimal place during portion recalculation; protein, carbohydrate, and fat values retain one decimal place.
- Automated unit coverage includes decimal input, whitespace, zero, negative values, malformed numbers, non-finite values, and the 5,000 g upper boundary.
- Android UI instrumentation covers manual diary creation, editing and deletion, the recipe-estimate confirmation gate, and hydration logging and deletion.


## UI/UX design specification

- [Complete 76-screen UI/UX design and Jetpack Compose implementation specification](docs/YO_COACH_UI_UX_DESIGN_SPEC.md)

## Engineering readiness documents

- [Master completion checklist](docs/MASTER_COMPLETION_CHECKLIST.md)
- [App readiness audit](docs/APP_READINESS_AUDIT.md)
- [Final verification plan](docs/FINAL_VERIFICATION_PLAN.md)
- [Samsung Galaxy S23 device test checklist](docs/DEVICE_TEST_CHECKLIST.md)
- [Privacy policy draft](docs/PRIVACY_POLICY.md)


## Trial 2 consolidated verification candidate

- Candidate branch: `work/device-trial-feedback-2026-12-18`
- Candidate source before this verification record: `66a427910da0e18a255ee4588c31573f60cdd5d0`
- Previous successful run #995 verified `ad20af2d91d22876fa88cc807a3bede5f9b0516e`, not the later Trial 2 changes.
- The consolidated workflow must verify the exact commit containing this record before the candidate can be considered ready for Samsung Galaxy S23 testing.
- The protected `yo-coach-master` branch remains separate and is not part of this verification push.
