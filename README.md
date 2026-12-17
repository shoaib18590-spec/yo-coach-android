# Yo! Coach Android

A native Android fitness and nutrition coaching app built around local-first tracking and user-approved coaching.

## Technology

- Kotlin, Jetpack Compose and Material 3
- Minimum Android version: Android 9 (API 28)
- Intended user eligibility: age 14 and over (self-declared; under-18 safeguards and UK child-privacy review remain release blockers)
- Compile SDK: 36; target SDK: 35
- JDK 17, Android Gradle Plugin 8.9.1 and Gradle 8.11.1
- Room database and local SharedPreferences
- GitHub Actions build, unit-test, lint and Android emulator instrumentation pipeline; verification artifacts include the debug APK and Room schema snapshots
- No AI provider credentials, paid services or billing are configured

## Master engineering and verification plan

The [master engineering and verification plan](docs/MASTER_ENGINEERING_VERIFICATION_PLAN.md) is the single control document for requirement traceability, source-gap closure, gated verification, failure injection, defect history and release decisions. It is preparation-only: no new verification run is authorised until source-readiness review is complete and explicitly approved.

## Implementation phases and readiness

Phases 1–6 have reached the source-preparation checkpoint and are awaiting consolidated verification. Phase 7 is closing cross-feature source gaps and release blockers before the same hand-off. Recent lifecycle hardening preserves supported workout, nutrition, progress and profile drafts across tab changes with Compose saveable state. None of the phases is being represented as build- or runtime-verified. The current branch is `prep/implementation-continuation`.

1. [Phase 1: Android foundations](docs/PHASE1_FOUNDATIONS_CHECKLIST.md)
2. [Phase 2: Training and progress](docs/PHASE2_TRAINING_PROGRESS_CHECKLIST.md)
3. [Phase 3: Nutrition](docs/PHASE3_NUTRITION_CHECKLIST.md)
4. [Phase 4: Recovery, readiness and habits](docs/PHASE4_RECOVERY_READINESS_HABITS.md)
5. [Phase 5: Onboarding, safety and privacy](docs/PHASE5_ONBOARDING_SAFETY_PRIVACY.md)
6. [Phase 6: Privacy and data export](docs/PHASE6_PRIVACY_DATA_EXPORT.md)
7. [Phase 7: App-wide integration and release readiness](docs/PHASE7_INTEGRATION_READINESS.md)

Phase 7 covers the remaining cross-feature source integration and release-readiness work. The final verification stage is still separate and must include builds, unit tests, lint, Room migration/schema checks, instrumentation, emulator/device compatibility and APK inspection. Existing GitHub Actions runs have been left untouched.

## Implemented foundations

- First-run onboarding after the 14+ age gate: fitness focus, gym/home preference, training experience, optional workout days and a safety-guidance acknowledgement. Profile remains editable later; nutrition is optional.
- Home dashboard: a Monday–Sunday workout checklist with green completed days, orange incomplete or in-progress sessions, red missed planned days, and a weekly completion percentage/progress bar. Planned days are editable in Profile.
- Six-section navigation: Home, Train, Nutrition, Progress, Profile and Coach.
- Local food diary with manual calories and macros for adults; under-18 accounts use meal-journal mode with food descriptions and optional photographs, without calorie/macro entry or display.
- Imported food photographs are EXIF-orientation corrected, downscaled for private storage, previewed off the main thread and cleaned up safely when no diary entry references them.
- Offline searchable food catalogue with 461 generic foods, USDA reference IDs, per-100 g energy/macros and portion-scaled logging.
- Thirty halal-friendly meal ideas with clearly labelled estimated nutrition, ingredient lists and one-tap loading into an editable diary entry. Users are reminded to verify halal meat and packaged ingredients.
- Sixteen rights-cleared meal photos are bundled for offline use, downscaled and SHA-1 verified during the build. Creator, source and licence details are shown in Profile and included in the app assets.
- Recipe estimates require the user to confirm the dish and serving before saving; changing the selected food name clears stale catalogue or recipe nutrition. Diary entries show and preserve their nutrition source when edited.
- Existing food diary entries can be edited, with validated nutrition corrections and safe photo-reference handling.
- Private food-photo storage with sampled image imports and bounded previews.
- Offline on-device dish suggestions using Google AIY Food Classifier (2,023 dish labels plus background); users confirm or correct the dish, and the model is never used to infer ingredients, allergens or nutrition.
- Photo-recognised dish labels never populate calories, macros or portion sizes. Exact recipe-name matches only offer a separately labelled estimate, with explicit serving confirmation; otherwise users must choose a food reference or enter nutrition manually.
- Hydration logging and daily water totals.
- Adult daily recovery check-ins with freshness-bounded summaries; reported pain, low energy or high soreness conservatively hold progression without automatically cancelling workouts.
- Shift-aware coaching uses only supplied work details and never treats shift timing as evidence of poor fitness or effort.
- Local routine recognition looks for repeated activity across at least three separate weeks, labels unreviewed patterns as emerging, and lets adults confirm or dismiss them.
- User-created training programmes with independent active states, editable programme-day labels, set counts, rep ranges and rest intervals; multi-day programmes start only the selected day.
- Independent workout sessions, including multiple sessions on the same date and sessions linked to their source programme. A workout needs at least one completed set before it can be finished; empty sessions can be cancelled and do not count toward weekly progress.
- Consistency achievements appear after completed-workout milestones (1, 5, 10, 25 and 50 sessions); empty sessions do not count.
- Expandable complete workout history, full exercise-by-session strength history and a weekly weighted-volume trend based on completed sets with logged loads.
- Searchable exercise catalogue with muscle-group filters, movement and difficulty metadata, safety notes, primary and secondary muscle targets, step-by-step instructions and offline start/end demonstration illustrations for 60 catalogue exercises using 58 unique CC0 assets.
- Adult-only weight and body-measurement history, BMI calculation and weight trend visualisation.
- Profile preferences for metric/imperial units, optional work situation and schedule, goals and notification controls.
- Local workout, nutrition and recovery reminder scheduling, including boot and time/time-zone rescheduling. Reminder alarms are cancelled when Android notification access is unavailable. Under-18 profiles cannot enable reminders or export a data archive while historical adult-only records remain in the local database.
- Read-only daily Samsung Health step totals through Health Connect, with an explicit READ_STEPS permission flow, Samsung Health data-origin filtering and no sleep or background-health access. Step syncing is currently unavailable for under-18 accounts pending child-privacy and consent review.
- Deterministic nutrition calculations and training progression guardrails with automated tests.
- Room database migrations with an emulator test that opens a real version-1 database through Room and verifies the migrated schema.

## Still being developed

- Additional exercise-image coverage across the full catalogue. The current 60 illustrated exercise entries use 58 unique reviewed CC0 illustrations; related variations may share an image. They are not photographs or professionally validated coaching demonstrations.
- Per-exercise strength trends (up to 12 recent sessions), a 12-week weighted-volume chart and 28-day primary muscle-group workload breakdowns are available; monthly/yearly reports remain future work.
- All thirty meal suggestions include an offline illustrative photograph. Sixteen distinct rights-cleared photos are reused across related meal types; each is labelled illustrative and is not presented as an exact depiction of the recipe or portion.
- More advanced recovery guidance and provider-connected adaptive coaching remain in development; current recovery context is self-reported and non-diagnostic. See [Phase 4 recovery, readiness and habits](docs/PHASE4_RECOVERY_READINESS_HABITS.md) for implementation scope, safeguards and deferred verification.
- Gemini provider adapters, encrypted key storage and model fallback are prepared, but outbound AI requests are deliberately disabled behind a release gate until privacy, safeguarding, data-protection and cost reviews are complete. Additional independent AI-provider adapters and provider-connected coaching remain in development. Local routine-pattern recognition is implemented and remains user-correctable.
- Local ZIP backup export is available to adult profiles. Export is temporarily unavailable in under-18 mode because the current archive contains retained historical records that are hidden from that profile. Restore code includes archive validation, photo-path remapping and rollback copies, but the restore button and data-layer operation are deliberately disabled until rollback and cross-device recovery tests pass. Archives are unencrypted and must be stored privately.



## Age eligibility and under-18 limitations

Yo! Coach currently accepts a self-declared age of 14 or over; this is not identity verification or parental consent. For users aged 14–17, the profile hides weight-loss/body-weight targets and personal calorie or macro targets; nutrition uses a meal journal without calorie/macro entry or display; body-weight, BMI and body-measurement tracking are hidden; weight-loss goals are not offered; height, exercise-imagery and work-schedule details are not collected; load-progression proposals, recovery check-ins, routine-pattern profiling, Health Connect and reminder notifications are disabled. The dashboard shows food-entry counts rather than calorie totals, and completed workout history hides numeric loads while indicating only whether a load was logged. These are interim safeguards, not a complete youth product review. The app is not ready for release to under-18 users until UK child-privacy, safeguarding, parental involvement/consent, data minimisation, retention, age-appropriate exercise/nutrition guidance and AI restrictions have been reviewed and implemented.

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

Core tracking data is stored on the device and works without a network connection. App data is not backed up or synced to the cloud. Profile can export a local ZIP archive. Restore code is present but disabled until rollback and cross-device recovery verification passes. The archive is not encrypted, so store it privately. Uninstalling the app or clearing its storage removes local records and photographs. An exported ZIP can be kept safely elsewhere, but restore is disabled in this build until verification is complete. No AI data is sent in this build. The provider code is present but the release gate is disabled, the Gemini key is cleared from Coach settings, and the app has no runtime internet permission. Future activation requires privacy, UK data-protection, safeguarding and cost review, plus explicit user consent. The app cannot guarantee a free API tier.

## Build and test

Open the repository in Android Studio with JDK 17. The CI workflow can generate the Gradle 8.11.1 wrapper inside its temporary runner workspace if it is missing; it does not commit generated wrapper files to the repository. Once present, build with:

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


## Phase 6 privacy and data-export review

The Phase 6 source review and interim youth export restriction are recorded in [docs/PHASE6_PRIVACY_DATA_EXPORT.md](docs/PHASE6_PRIVACY_DATA_EXPORT.md). This does not settle the historical-record retention policy or constitute legal review.

## Phase 3 nutrition workflow

The Phase 3 source implementation checklist and known limitations are recorded in [docs/PHASE3_NUTRITION_CHECKLIST.md](docs/PHASE3_NUTRITION_CHECKLIST.md). This is not a verification pass; tests and runtime checks remain deferred until final consolidated verification.

- USDA food portions use a shared validator that accepts finite amounts greater than 0 g and up to 5,000 g.
- Food diary dates are validated as real ISO calendar dates, not merely strings that resemble a date.
- Hydration volume and drink-type input share tested validation rules; only water contributes to the water total, while other drinks remain separately logged.
- Meal recipe estimates scale calories and all macros by a user-entered 0.1–10 serving count; saving requires explicit confirmation that the recipe and portion match what was eaten.
- Fractional gram portions recalculate all four USDA nutrition values without intermediate rounding; displayed catalogue values retain one decimal place.
- Invalid, blank, non-finite, or out-of-range catalogue portions are blocked at save time so stale macro values cannot be logged against an invalid amount.
- Catalogue-based calorie values retain one decimal place during portion recalculation; protein, carbohydrate, and fat values retain one decimal place.
- Automated unit coverage includes decimal input, whitespace, zero, negative values, malformed numbers, non-finite values, and the 5,000 g upper boundary.
- Android UI instrumentation covers manual diary creation, editing and deletion, the recipe-estimate confirmation gate, and hydration logging and deletion.

### Backup and restore safety update (17 December 2026)

- Restore archive input now has per-entry size limits for the database, photographs and JSON metadata, a total expanded-size limit, a maximum ZIP entry count, a maximum photo count and a maximum entry-name length.
- ZIP entry names reject absolute paths, directory entries, empty path segments, dot segments and backslash separators. The allowlist still restricts extracted content to the expected backup files and JPEG photo names.
- Restore rollback now removes SQLite WAL/SHM sidecars created by a failed replacement before attempting to put the previous database back. If rollback itself fails, private recovery copies are retained rather than automatically deleted.
- The restore staging area uses the app's private no-backup files area. Room is left closed after an incomplete rollback so the app does not immediately reopen a potentially damaged replacement database.
- Added unit tests for path validation and archive resource limits. These tests have been written but not run.
- Restore remains disabled in both the Profile UI and data layer. These changes are source preparation, not proof of safe restore. Process death, low-storage, rollback failure, Android-version and cross-device recovery still require deliberate verification before enabling restore.

### Under-18 local privacy safeguards (17 December 2026)

- A saved age of 14–17 triggers the local privacy guard before app screens are created. Confirming an under-18 age in the entry gate and saving an under-18 Profile also run the same guard.
- The guard removes adult-only profile context (height, body and nutrition targets, work/shift details, reminder times and routine-feedback preferences), clears AI sharing choices and the encrypted Gemini key, and cancels scheduled and visible coach reminders.
- Under-18 Profile no longer offers a weekly workout target. The Home dashboard does not calculate nutrition totals in this mode, and the Nutrition screen does not aggregate daily or weekly calorie/macro totals or run routine-pattern recognition.
- Historical body, recovery and food records are retained locally but hidden where restricted. Their retention/deletion policy still needs an explicit product and child-privacy decision.
- The age is self-declared. The guardian reminder and acknowledgement are not verified parental consent. A UK child-privacy and safeguarding review remains a release blocker; these safeguards do not establish legal compliance.

### Workout set flow update (17 December 2026)

- The active workout now presents only the next incomplete set across the entire session, not one editable set per exercise. Previously completed sets are shown as compact records with an explicit edit action, while only one set editor can be active at once.
- Completing a set opens a rest-timer dialog based on the saved completion timestamp. The next set remains hidden until the timer finishes or the user chooses Skip rest. The same timestamp-based countdown resumes accurately after leaving and returning to the app.
- This is source implementation only. The dialog, activity lifecycle, process recreation and full workout completion still require runtime verification; no tests or builds were run.

### Additional release safeguards (17 December 2026)

- The Gemini REST adapter now checks the global AI release gate itself as well as relying on CoachConversationService. Direct adapter calls therefore fail before network access while AI remains disabled. A unit test was added but not run.
- Under-18 Progress mode returns before calculating adult body-weight and measurement trends. The Nutrition screen also avoids aggregating legacy macro values and hides generic recipe nutrition estimates in youth meal-journal mode.
- Backup export now applies the same per-file, photo-count, entry-name, metadata and total-size limits as restore, preventing the app from generating archives that its restore validator would reject.

### Home workout equipment rule (17 December 2026)

- Home programme exercise search and active home-workout libraries now show only catalogue exercises marked BODYWEIGHT. Programme create/update validation also rejects equipment-based exercises in a HOME programme, and starting a legacy home programme checks for incompatible exercises before creating a session.
- Existing home programmes with incompatible exercises must be edited before they can be started. Gym and Both / not sure programmes retain the full catalogue.
- Approved CC0 exercise start/end illustrations are now shown directly in the exercise library cards rather than being hidden behind the expanded-details control. Exercises without a packaged approved asset continue to show the written guidance and availability note.
- Under-18 programme creation/editing now offers only general fitness, strength, endurance and healthy-habit goals. Repository validation rejects adult body-composition goals for youth profiles, including when editing a legacy programme.
- Under-18 programmes cannot prescribe starting resistance loads. The starting-load input is hidden, repository validation rejects non-null target loads, and legacy programmes with adult-only goals or prescribed loads must be corrected before a minor can start them. Actual set logging remains available with the existing qualified-supervision guidance.

### Halal-friendly nutrition catalogue filtering (17 December 2026)

- Nutrition catalogue search now filters obvious pork products, alcohol, lard and gelatin-containing references. Meal ideas already carry halal-friendly guidance; the screen reminds users that generic meat entries are not halal certification and that packaged sauces, stocks, seasonings and cheese rennet need checking.


### Phase 5 onboarding and safety source-review update (17 December 2026)

- Corrected the adult onboarding “Skip for now” path: skipping optional profile preferences now moves to the safety-guidance page instead of marking onboarding complete and bypassing acknowledgement.
- Added adult UI instrumentation coverage for the skip-preferences path. Existing youth onboarding coverage continues to require safety acknowledgement.
- See [Phase 5 onboarding, safety and privacy hardening](docs/PHASE5_ONBOARDING_SAFETY_PRIVACY.md).
- Source changes and test additions only. No build, tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched.


### Phase 5 accessibility source-review update (17 December 2026)

- Weekly workout day tiles now expose full weekday names and spoken status descriptions for screen readers, including completion, in-progress, missed, upcoming, due-today and rest states. Visual status cues remain accompanied by a text legend.
- This focused change is not a full accessibility audit. Large-font reflow, touch targets, contrast, remaining screen semantics, assistive navigation and RTL still need review.

- Profile explains the Android 13+ notification permission prompt before users opt into reminders, including that permission can be denied/revoked without affecting core logging.


### Phase 6 privacy and data-export hardening (17 December 2026)

- Confirmed that the shared under-18 privacy guard removes adult-only profile context and reminder settings, disables AI sharing and clears the Gemini credential, but deliberately retains historical weight, measurement, recovery and food records locally pending a documented retention/deletion decision.
- Identified that the current ZIP export serialises the local database as a whole. An under-18 profile could therefore export historical records that are hidden in the app's youth interface.
- Temporarily disabled data-archive export for under-18 profiles and added an explanation in Profile. Adult export remains available with the existing unencrypted-archive warning. Restore remains disabled for every profile.
- This is a conservative interim restriction, not a final retention policy or legal-compliance determination. A product and UK child-privacy review must decide whether historical records should be retained, deleted, separately consented to or exported in a filtered archive.
- Source review only. No build, tests, lint, emulator, instrumentation, APK installation or GitHub Actions run was performed; existing Actions runs remain untouched.


### Phase 6 defence-in-depth follow-up

- Adult-only backup export is enforced in the export data layer as well as Profile, with checks before snapshot creation and before writing the destination. Instrumentation tests cover under-18 and missing-age callers; not run.
- Reminder alarms are not scheduled while Android notification access is disabled and are stopped if access is revoked before delivery.
- An in-app delete-all-data flow and the policy for retained history after a self-declared age change remain outstanding. See [Phase 6 privacy and data-export review](docs/PHASE6_PRIVACY_DATA_EXPORT.md).
