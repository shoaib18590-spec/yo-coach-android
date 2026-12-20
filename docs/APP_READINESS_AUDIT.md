# Current Phase 11 readiness pointer — 20 December 2026

This file contains dated historical phase close-outs. For the authoritative current release decision and latest evidence, use `docs/PHASE11_MASTER_PRODUCT_AUDIT.md`, `docs/TEST_REPORT.md`, `docs/OUTSTANDING_ISSUES.md` and `docs/76_SCREEN_DELIVERY_REGISTER.md`. The latest fully CI-verified candidate is `d13bf2d7e72ffa75d101005e0d1cf0377ae9593d` (Run 1257 / ID `50645209188`, SUCCESS: 253 unit tests, 75 emulator tests, lint with 0 errors, debug/test and unsigned release APK/AAB compilation passed). Later audit repair edits have not yet been run through CI. Product release remains blocked by professional youth review, legal/privacy and age-assurance review, AI semantic moderation/reporting (AI disabled), public privacy/deletion pages, owner release configuration, physical-device acceptance, 76-screen verification and data-export/schema evidence.

---

## Phase 3 Training and Programme Management source close-out (19 December 2026)

This is the latest phase status and supersedes the Phase 2 note below that described Phase 3 as the next phase.

- Phase 3 scope: programme lifecycle management; exercise library; workout start/pause/resume/finish/cancel; one-set-at-a-time logging; rest timer; workout history; strength analysis; deterministic progression proposals with explicit approval; and earned achievements.
- Source review found the scoped capabilities already present across the programme repositories/DAOs, TrainingScreen, workout repositories/DAOs, progression rules/proposal flow, exercise/history screens and navigation.
- The domain workout transition model had omitted the persisted PAUSED state. It now represents IN_PROGRESS → PAUSED/COMPLETED/CANCELLED and PAUSED → IN_PROGRESS/COMPLETED/CANCELLED, with COMPLETED and CANCELLED terminal. Source regression coverage was added.
- A dedicated handover is in [PHASE3_TRAINING_PROGRAMME_MANAGEMENT.md](PHASE3_TRAINING_PROGRAMME_MANAGEMENT.md).
- Phase 3 is **implemented in source, not verified**. No build, compilation, unit test, instrumentation test, lint, emulator session, APK/AAB generation or GitHub Actions workflow was started.
- Do not infer Phase 4 scope from the superseded historical phase labels. Retrieve the latest agreed roadmap before beginning the next phase.

---

## Phase 2 76-screen implementation close-out (19 December 2026)

This is the current source-backed status and supersedes earlier statements below that Phase 2 work is still pending. The implementation pass is closed on the active working branch; this is not a verification or release approval.

- Repository: `shoaib18590-spec/yo-coach-android`
- Branch: `work/device-trial-feedback-2026-12-18`
- Latest implementation snapshot before this documentation close-out: `b8e23e5e653067debdf2b152e9d7f31ca04ac0ae`
- The 76 active screen inventory has source implementations and navigation destinations. The delivery register records **76 IMPLEMENTED, 0 IN PROGRESS, 0 NOT STARTED, 0 VERIFIED and 0 PHONE TESTED**. “Implemented” means source/UI workflow is present; it does not mean tested or accepted.
- Phase 2 implementation work included dashboard/navigation refinements; exercise library/detail loading and approved offline media; Home Stats daily nutrition/hydration; 7/30/90-day Training Analysis; selectable measurement regions with a prefilled entry handoff; workout completion sharing; Coach Plan Approvals/Weekly Review shortcuts; and recovery stress check-in capture.
- Unsaved-edit protection now covers the Train programme builder, Progress weight/measurement and Body Composition forms, Profile and its Personal Info/Goal Selection/Training Setup/Work Schedule/My Targets editors, Nutrition food/quick-meal/hydration forms, Meal Planner and dedicated Log Weight/Log Measurement screens. Root-tab navigation is blocked while one of these editors reports an unresolved draft.
- Current Room source version is **18**, with a contiguous registered migration chain 1→2 through 17→18 and no destructive fallback. The version-18 schema export and missing historical schema exports remain assigned to the separately authorised KSP/schema-evidence stage.
- Intentional/release follow-ups remain visible: backup restore is disabled pending separate recovery verification and approval; the privacy policy still contains controller/contact placeholders; an abruptly terminated active workout may need a user-guided recovery decision; version-specific release notes and store-distributed build acceptance remain.
- **No build, compilation, unit test, instrumentation test, lint, emulator session, APK/AAB generation or GitHub Actions workflow was started.** The user’s instruction to defer verification until implementation is complete was respected. No screen is claimed VERIFIED or PHONE TESTED.
- Next phase: Phase 3, Training and Programme Management. Verification remains a later separately authorised phase.

---

## Phase 1 source stabilisation close-out (19 December 2026)

This is the latest source-backed status for branch `work/device-trial-feedback-2026-12-18`. It supersedes earlier Phase 1 schema counts and starting-commit notes below; older material is retained as historical context.

- Audited starting HEAD: `4bf46167bea9f5e5090cac9d08bb3698d425a871`.
- Current Room database source version: **18**. The explicit registered migration path is contiguous from 1→2 through 17→18 (17 transitions). No destructive fallback is registered. Migration 17→18 adds an optional nullable stressLevel field to recovery_check_ins; existing rows remain null. The version-18 schema export is deferred to the authorised KSP/schema-evidence stage.
- Schema exports actually present in `app/schemas/com.yocoach.android.data.local.YoCoachDatabase/`: **7.json, 9.json, 10.json and 11.json**.
- Missing schema exports: **1, 2, 3, 4, 5, 6, 8, 12, 13, 14, 15, 16 and 17**. Repository history lookup for missing 8, 12 and 17 returned no commits containing those paths. No missing snapshot was reconstructed or fabricated.
- `app/build.gradle.kts` configures KSP Room schema output to `app/schemas` and exposes that directory to androidTest assets. Accurate generation requires the matching historical source/toolchain for historical versions, and the current version-17 export requires an authorised Gradle/KSP generation. Both remain outstanding for the later verification phase.
- Migration review: all transitions 1→2 through 16→17 and the registration array were inspected. The chain is complete and ordered. Migration 12→13 nulls legacy `sleepHours` values; the nullable legacy column remains for schema compatibility. Migration 16→17 adds nullable `pausedAtEpochMillis` and non-null `totalPausedDurationMillis` with default 0, preserving existing workout rows.
- Workout lifecycle source repair: finishing a session while paused now has an atomic DAO transition that closes and accumulates the final pause interval. Repository completion validates that the completion instant is not earlier than the pause boundary. Existing active-session completion remains guarded by status and timestamp conditions. A regression test was added to source but was not run.
- Workout pause/resume and duration changes remain uncompiled and untested. A paused session is still resumed through the Train flow before the normal on-screen finish action; the repository now also safely supports completion while paused.
- Navigation review: the six root tabs and nested destination declarations/callbacks were inspected. No unambiguous dead route or missing user entry point was established that justified changing navigation in this foundation pass. Broader Home/dashboard UX work remains Phase 2.
- Persistence review: programme creation and multi-row edits use Room transactions; personal-data database deletion is transactional; workout state changes use conditional SQL updates. Backup restore remains deliberately disabled in source. No broad persistence rewrite was justified.
- Verification status: **no builds, compilation, unit tests, instrumentation tests, lint, emulator sessions, APK/AAB generation or GitHub Actions workflows were started**. Screen register labels remain source-inventory statuses. No screen is verified by this mission or accepted on a physical device.
- The Android CI workflow excludes this exact working branch from push-triggered runs; the release workflow is manual-only. No workflow was dispatched.
- Review scope: all registered Room migrations and DAO contracts were reviewed, alongside the core entities, persistence repositories, reset/export/restore paths, AI credential and consent controls, age safeguards, Health Connect integration, manifest/build configuration, navigation entry points and CI/release workflow triggers. Screen-by-screen acceptance remains separately tracked in the 76-screen register.
- Known follow-up: an abrupt process kill, force-stop or device restart may leave an `IN_PROGRESS` workout whose wall-clock duration includes time while the app was not running. The current source safely handles explicit pause/resume and completion, but does not infer elapsed time after an unclean interruption. A future recovery UX should ask the user how to resolve such a session rather than silently inventing duration. This is recorded as a product follow-up, not a reason to block the completed source-stabilisation pass.
- Source-stabilisation implementation is **closed**. No historical Room schema snapshots were fabricated: the four available exports (7, 9, 10 and 11) are retained, and missing historical/current exports are a schema-evidence task for the separately authorised KSP verification stage. All new source changes remain explicitly unverified because the owner directed that no builds, tests, lint, emulator sessions or workflows be run in this pass. The 76-screen implementation work can now proceed independently; verification remains a later, separately authorised stage.

---

# Phase 1 source status (19 December 2026)

This section is the current branch-specific source review. Older snapshots below are retained as dated engineering history and must not be read as current branch/version claims.

- Working branch: `work/device-trial-feedback-2026-12-18`
- Audited starting HEAD: `31d402c898b3c7ec6eefa5fe856d3358f96b2c39`
- Room database source version after Phase 1 change: **17**.
- Room migration chain now includes 16→17 for workout pause accounting.
- Schema exports present at audit start: 7, 9, 10 and 11 only. Missing exports: 8 and 12–16. Version 17 export is pending a matching KSP generation during a separately authorised build. Do not claim schema history is reconciled until all required exports are regenerated from their matching source versions.
- Workout duration now stores pause boundaries and cumulative pause time; duration calculations exclude paused intervals. Source changed, not compiled or tested.
- Recovery reminder copy no longer mentions sleep. No sleep tracking is added.
- This is implementation/source-review evidence only. Automated verification and physical-device acceptance remain outstanding.

# Yo! Coach app readiness register

## Trial 2 authoritative update (18 December 2026)

This section supersedes the earlier candidate-branch and no-CI instructions below. Those entries are retained as dated engineering history.

- Active development branch: `work/device-trial-feedback-2026-12-18`.
- Protected branch: `yo-coach-master`. No Trial 2 changes are to be merged into it during device-trial preparation.
- Trial 2 implementation now includes deterministic, editable 1–7-day adult programme generation from the offline published exercise catalogue, with gym/home equipment filtering and youth safeguards.
- Nutrition now includes Google Play services barcode scanning and exact-code Open Food Facts product lookup. The product record must match the requested barcode and contain plausible per-100 g energy and macro values. Product records are community-sourced, editable, not guaranteed package-label truth and not halal certification. No nutrition values are invented when data is missing.
- Paid AI remains OFF by default. The master switch requires explicit confirmation, displays provider/model billing notes and is enforced in provider eligibility and request-time consent gates.
- Category accents have been softened to a restrained palette while preserving the premium black background, gold brand accent, supplied launcher icon and splash artwork.
- The previous completed CI run #974 failed three coaching-goal assertions. The goal-mapping fix, programme generator and tests, barcode parser and scanner integration, paid-AI disclosure and regression tests are new source changes and require verification on the final Trial 2 commit.
- Run #994 (commit `b63ef79af76a6cb65c8fee103e9d7188bd254529`) failed Kotlin compilation because the Google Code Scanner imports used the wrong package namespace. The correct `com.google.mlkit.vision.codescanner` imports are committed. The unit-test, lint, debug-compile and release-compile Gradle steps all had failure outcomes because they depended on that compile; their green GitHub step conclusions were caused by `continue-on-error` and must not be treated as passes. Emulator instrumentation was correctly skipped because prerequisites failed.
- A separate location-policy defect was found: onboarding persisted title-case `Home`/`Gym`, while the exercise filter expected uppercase values. Location normalization is now shared by the builder, active workout and programme generator, with regression coverage.
- The workflow now records both `outcome` and `conclusion`, and gates emulator work on actual successful outcomes rather than the `continue-on-error` conclusion.
- Do not call this candidate release-ready until unit tests, lint, debug/release compilation, instrumentation, database migrations and APK artifact inspection all pass on the exact final SHA.
- Known owner-side release dependencies remain Google OAuth Web client ID and SHA-1 configuration, privacy-policy controller contact/review, Health Connect permissions and Samsung Health data sharing, and release signing credentials. Trial 2 debug APK testing does not require release signing.


Status: implementation and preparation phase. This document is not a verification report.

## Current authoritative status (2026-12-18)

The following summary supersedes older readiness snapshots and dated notes below. Older entries are retained as engineering history, not as current-state claims.

- Source-of-truth branch: `yo-coach-master`; baseline commit: `3447b3d1b403152908128f4a71d1479c276e4a46`.
- Android configuration in the supplied source: min API 28, compile/target SDK 36, AGP 8.13.2, Kotlin 2.3.10, KSP 2.3.15, JDK 17 and Gradle wrapper 8.13.
- First-run onboarding enforces age 14+. Adult BMI references remain 18+ only. External AI API providers are disabled for profiles under 18; only supported on-device Gemini Nano is eligible.
- ZIP export is restricted to completed adult profiles (18+). Restore is deliberately disabled for all profiles until separate approval and complete recovery verification.
- Room database version is 13. A genuine KSP-generated version-13 schema snapshot from the successful baseline CI artifact is included in the pre-CI candidate workspace; version-12 snapshot remains missing and must be generated with the matching historical source/build.
- Baseline CI run `50263606686` passed its configured gates on the baseline SHA above. Any source changes prepared after that run are unverified until a new approved run covers their exact commit.
- The current candidate has not been verified by a fresh build, lint, unit-test or instrumentation run in this workspace. Physical-phone installation remains deferred.
- Firebase Authentication client integration, Firebase Android configuration and owner-scoped Firestore rules are present. Google OAuth Web client ID, SHA-1 registration and protected environment values remain owner dependencies. No personal data sync or cloud backup is enabled.
- Weekly dashboard checklist and red-to-green progress ring are integrated. Category-specific navigation accents are present.
- Health Connect is read-only for Samsung Health step records. No sleep data is collected; a legacy nullable Room column is retained for migration compatibility and cleared by migration 12→13.
- The feature-preservation register is the authoritative map of implementation and verification status.
- The current candidate has not yet passed the complete staged test programme. CI results must be tied to the exact commit SHA. Physical-phone installation remains deferred.

## Scope

The release candidate is the existing native Android application. Keep the current Kotlin, Jetpack Compose, Room and local-first architecture. Do not migrate frameworks or merge into the protected branch. The owner has authorised a single consolidated GitHub Actions verification run after implementation and source review are complete.

## Confirmed project configuration

- Application ID: `com.yocoach.android`
- Namespace: `com.yocoach.android`
- Minimum Android: API 28 (Android 9)
- Compile / target SDK: 36
- Java/Kotlin bytecode target: 17
- Android Gradle Plugin: 8.13.2
- Kotlin: 2.3.10
- KSP: 2.3.15
- Gradle wrapper: 8.13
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
6. The owner explicitly moved the project into autonomous Trial 2 implementation and consolidated verification on 2026-12-18. Trigger verification only after the implementation batch is complete.

## Current status

This register is an initial, evidence-based map derived from the repository README, Gradle configuration and Android manifest. It is not proof that every source file or user flow has been audited. The remaining checkboxes must be resolved by inspecting the corresponding implementation and making necessary changes before the final verification phase.


## Source-review update (16 December 2026)

The first broad source review has inspected the main navigation and screens, Room entities/DAOs and migration chain, training and nutrition repositories/rules, photo lifecycle, backup export, coach consent boundary, reminder scheduling, build configuration and Android CI workflow.

### Source corrections made during review
- Dashboard hydration summary now uses the Long returned by the Room aggregate query.
- Restored the missing coach prompt builder and provider-not-configured exception. Prompt construction re-applies the explicit category allow-list before personal context or conversation messages are included.
- Added a unit test proving that the coach prompt builder excludes unapproved context categories.
- Corrected the adult BMI reference test expectation to match the documented BMI 24.9 upper bound at 170 cm.
- Added the missing java.io.FileOutputStream import in the food-photo instrumentation test.
- Made work-situation and meal-label normalization independent of the device default locale, with Turkish-locale regression tests.
- Corrected README wording so it accurately describes the manual export-only ZIP and the fact that CI wrapper generation occurs only in the runner workspace.

### Verification evidence and unresolved items
- Run #671 completed with 136 unit tests, one failure, Android lint success, and a failure compiling the instrumentation test APK. The two reported source/test defects have since been corrected on this branch. The emulator stage was skipped because the earlier gates failed; this run provides no emulator result.
- The failed unit assertion expected 72.009 kg for the upper adult BMI reference at 170 cm. The calculator correctly returns 71.961 kg for BMI 24.9.
- The instrumentation compile error was a missing java.io.FileOutputStream import in FoodPhotoStorageTest.
- The next full verification is deliberately paused until the source review and review fixes are complete.
- No PR has been merged and no changes have been made to the Operation-80 repository.

### Still requiring dedicated review or runtime verification
- A complete age-18+ onboarding gate is not present. The age field is optional and currently accepts 13–120; adult BMI guidance is correctly withheld unless age is 18–120. Confirm whether the intended 18+ audience requires a hard entry gate before release.
- Backup export has no restore implementation or dedicated backup-export instrumentation coverage. Routine-feedback preference keys are now included in the export, but the archive still needs end-to-end coverage.
- The repository currently tracks schema snapshots through Room version 10 while the current database is version 11. The migration instrumentation test opens a real v1 database through the v11 chain, but a committed v11 schema snapshot should be generated and checked in.
- The Coach screen currently stores local notes and consent preferences only. The provider interface and service boundary are not connected to a live AI provider; no conversational AI functionality should be advertised as active.
- Exercise illustrations cover only 14 catalogue exercises and are explicitly explanatory aids, not professionally validated coaching instructions.
- The Android emulator boot and instrumentation stage remains unverified. The current workflow diagnostics should be used to establish the root cause before changing emulator configuration.
- Physical-device testing, Android 9 compatibility and release signing/APK inspection remain outstanding.

### Product requirements cross-check
- The app currently opens directly to Home. The agreed onboarding flow (adult-age confirmation, profile setup, optional nutrition setup and basic health screening) is not implemented.
- The current Home screen is a set of summary cards. The agreed weekly completion checklist and traffic-light workout status are not present yet.
- The requested AI-app discovery and user-selected provider permissions are not implemented. No provider is connected; the app must not claim it can automatically use arbitrary AI apps installed on the phone.
- Health Connect / Samsung Health step integration is not implemented. No sleep tracking is currently included.
- The agreed premium dark visual treatment and differentiated bottom-tab presentation require a separate visual review on a real device; source review alone cannot confirm the finished appearance.
- Multiple independent programmes and sessions are represented in the data model, but complete user-facing home/gym programme creation and independent tracking flows still require instrumentation and device testing.
- The current training screen includes session and set logging plus progression proposals, but the one-set-at-a-time workflow, rest-timer popup behavior and all navigation/resume cases still require runtime confirmation.

- Food-photo orphan cleanup now uses a 24-hour grace period so a newly imported photo cannot be deleted during the short interval before its diary row is saved; instrumentation coverage protects fresh unreferenced photos.
- The profile export warning now explicitly states that the ZIP is unencrypted and contains personal diary and coach-note data. Users are told to store it privately.

- The verification workflow now packages the debug APK, instrumentation APK and generated Room schema snapshots alongside its diagnostic logs. This will make the installable test build and missing v11 schema available from the next deliberate verification run.


## Superseding integration update (17 December 2026)

This section supersedes the 16 December product-gap snapshot above where the implementation has since changed. It records source-level implementation only. No CI, build, emulator or device verification has been run during this integration pass.

### Integrated on the working branch

- First-run onboarding now requires an age from 18 to 120, stores height/units/goals, home-or-gym training preference, weekly training target, basic health screening and optional nutrition targets.
- The app re-checks the saved adult age before allowing an existing installation to bypass onboarding.
- AI provider setup now offers supported Gemini, OpenAI, Groq and OpenRouter API connections, plus Gemini Nano when Android AICore reports support. Credentials use Android Keystore-backed AES-GCM encryption.
- AI requests use explicit message consent and per-category context permissions, re-read consent immediately before the provider call, and apply the allow-list again when building the prompt.
- Automatic provider fallback is limited to providers the user selected. Authentication, invalid-request and consent failures do not trigger fallback. Paid-provider approval is separate from supplying a key.
- The UI explicitly explains that arbitrary installed AI apps cannot be universally scanned or granted access. The app supports documented provider APIs and Android's on-device model availability only.
- Health Connect read-only step access is implemented, filtered to Samsung Health's package data origin. Permission state refreshes when the app resumes. No sleep permission is requested.
- The Home screen has a Monday-to-Sunday workout checklist. Completed sessions set green, in-progress or incomplete sessions set orange, and users can manually mark a day incomplete or missed. The weekly target is collected during onboarding and editable in Profile.
- Training has a one-incomplete-set-at-a-time flow, completed-set summaries, rest-timer dialog and expanded completed-session history. Home programmes are guarded against equipment-based exercises.
- Progress includes weight and measurement trend charts, week/month/year training consistency, expandable strength history and private progress-photo storage.
- Version-2 manual backup export and restore source paths are present. Restore validates archive entries and hashes, stages/migrates/checks the Room database, remaps photo paths, preserves a rollback copy and excludes AI credentials. The archive is not encrypted and the UI/documentation disclose that limitation.
- A draft privacy policy and master completion checklist are present.
- A custom black/gold/green Yo! Coach launcher icon is now included, and selected bottom-navigation tabs use differentiated accent colours.

### Corrections made during integration

- Fixed malformed Java package declarations in the Home screen import section introduced during checklist integration.
- Added and persisted the onboarding weekly workout target, including a 1–7 day slider.
- Changed misleading "automatic backup" AI wording to "automatic provider fallback".
- Updated privacy wording so local profile storage is not incorrectly described as meaning no data can ever be sent to an AI provider.
- Added backup size, photo-count and per-photo limits to keep export and restore constraints aligned.
- Preserved the rollback directory if restore rollback itself fails, rather than deleting the only recovery copy.
- Added the missing current strength-history DAO query so the Progress screen is not capped at an arbitrary 200 rows.
- Added home/gym training context to the Coach's local summary.
- Added Health Connect permission-rationale action compatibility and a privacy-policy link.
- Added the full-history progress-photo view scaling adjustment.

### Still outstanding before the final verification phase

- Generate and commit the current Room schema snapshot for database version 13. Existing checked-in snapshots do not include the current schema; this must be generated from the actual build tooling, so it is deliberately not fabricated during this no-runs phase.
- Review and polish every screen's layout, empty/loading/error states, accessibility semantics, text scaling, contrast, locale and RTL behavior.
- Add deeper strength trend and volume summaries.
- Verify notification runtime permission and scheduling behavior across Android 9 through current Android versions.
- Add real Firebase/Google OAuth sign-in only after project configuration exists. No placeholder credentials will be committed.
- Complete privacy policy review and Play Console Health Connect declarations.
- Perform a careful source-level review of the full backup/restore transaction and Room migration chain, then verify valid restore, corrupted archive rejection, rollback, and photo reconciliation in the final run.
- Confirm AI provider model/endpoint availability and quota behavior with user-supplied keys during explicit testing. No live API calls are made in this integration pass.
- The Galaxy S23's Gemini Nano support is device/firmware dependent. The app must present the on-device provider as unavailable when AICore reports that state and rely only on cloud providers the user selected.
- No CI, build, emulator or device tests have been run during this integration pass. Source implementation must not be treated as verified.

### External dependencies

- Google sign-in: Firebase project, Android app registration, OAuth client ID and configuration.
- AI services: user-supplied provider API keys and the provider's own billing/retention terms.
- Health Connect: user permission and Samsung Health configured to share steps.
- Release: signing credentials, Play Console declarations, final privacy review and physical-device acceptance.


### Additional source-review corrections (17 December 2026)

- Fixed the Home screen's Java import declarations after a line-ending mismatch prevented the initial correction from applying.
- Added a hard 4,000-character Coach message limit in the UI and service before local persistence, plus a regression test for oversized messages.
- Added a clear Coach learning-state explanation: early routine signals need consistent logs over about a week, while a month gives a steadier picture.
- Reworded the Groq billing note to avoid promising free access; account/model pricing and availability must be checked before connection.
- Updated README implementation status so completed Coach, recovery, meal-photo and restore foundations are not incorrectly described as unimplemented.


- Bounded legacy Coach conversation entries to 4,000 characters at prompt construction, preventing older local notes from blocking all future requests while leaving originals untouched.
- Added an explicit AI accuracy / non-medical-care disclaimer and corrected the invalid-response status copy so it does not imply content moderation that the current structural validator does not perform.


- Changed meal idea photos into interactive details toggles: tapping a photo reveals the dish ingredients and keeps the dish name visible without opening an image-only popup; added an instrumentation test.
- Moved available exercise demonstrations onto the exercise-library cards so the visual reference is visible before expanding written details, and added bitmap disposal to reduce retained image memory.
- Added completed-workout milestone achievements (1, 5, 10, 25, 50 and 100 sessions) with unit coverage. Achievements appear only after the milestone is reached.


- Removed sleep-hours collection from recovery check-ins, dashboard summaries, training progression rules and Coach context. Existing legacy values are cleared by the version 12→13 database migration, and a regression test confirms they are not shared with Coach.


- Added a structured Galaxy S23 acceptance checklist and a final automated verification plan. These documents are preparatory only; no device or CI run has been started.


## Age-policy reconciliation (18 December 2026)

The definitive product requirement is a minimum age of 14, not 18. The current source implementation in `AgeEligibility.kt`, `AdultAgeGate.kt` and `OnboardingScreen.kt` enforces these rules:

- Under 14: onboarding is blocked.
- Ages 14–17: onboarding can continue only after the user records that a parent or guardian has reviewed the app and agrees to its use. This is a self-attested acknowledgement only; the app does not verify the adult's identity or independently confirm parental consent.
- Ages 18–120: adult onboarding is available.
- Under-18 safeguards suppress adult body/nutrition targets and restrict AI access to supported on-device Gemini Nano. External AI providers are not available to these profiles.
- Adult BMI guidance remains restricted to adults.

The 16–17 December historical notes below that describe an 18+ entry gate or ask whether an 18+ gate is required are superseded by this decision and must not be treated as current requirements. The 14+ age-boundary and youth-safeguard tests are present; the latest successful CI run is recorded separately and does not replace the remaining real-device and safeguarding review.


## Deep-dive reconciliation (18 December 2026)

- Candidate branch: `work/yo-coach-pre-ci-verification`. The protected canonical branch `yo-coach-master` remains untouched.
- Run #960 passed its configured unit-test, lint, debug/instrumentation compilation, emulator instrumentation and unsigned release-compilation gates on `d2b987399abed30db860c46c26e37ab29db8aac6`.
- Run #963 was triggered by the age-policy documentation commits. Unit tests, lint and debug/instrumentation APK compilation passed; its emulator stage was superseded by the consolidated source-fix commit. It is not a complete passing run.
- The current candidate requires a new full CI run against its exact head SHA before device installation.

### AI release configuration

- Cloud AI is deliberately disabled in release builds unless the owner sets `YOCOACH_EXTERNAL_AI_ENABLED=true` in the protected release variables. The connection UI now mirrors that gate and does not invite users to save cloud API keys in a release where calls are blocked.
- The Galaxy S23 must be treated as not guaranteed to support Gemini Nano. The app's AICore/ML Kit runtime feature check is authoritative; if unavailable, adult Coach use requires an owner-enabled cloud provider and the user's own API key.
- The OpenAI connector now uses `gpt-6-luna` through the existing Chat Completions endpoint. GPT-4.1 mini is deprecated and scheduled to shut down on 14 January 2027. Live calls still require a user-supplied key and explicit paid-use approval.
- Gemini, Groq and OpenRouter model endpoints remain unverified by live API calls; no user provider keys were available during this source audit.

### Backup and account configuration

- ZIP export is available only for completed adult profiles (18+); the archive is unencrypted and excludes AI credentials.
- Restore remains disabled for every profile in both the UI and repository guard. The restore implementation is not end-to-end verified and must not be advertised as available.
- Firebase Android client configuration is present, but the committed `google-services.json` has no OAuth client entry. Google Sign-In therefore remains owner-blocked until the Web client ID and debug/release SHA-1 registrations are configured.
- The signed-release workflow now fails early if the public HTTPS privacy URL, Google Web client ID, Firebase values or signing credentials are missing.

### Artwork

- The approved launcher bitmap is preserved and is now also used as the adaptive-icon foreground; the existing vector is retained for monochrome themed icons.
- The portrait splash artwork was found at repository root as `1797527762685.jpg` (WebP-encoded, 864 × 1536), copied unchanged to Android resources and displayed during startup.
- The separate square coach artwork `1797527760871.png` remains unused and was not substituted for the approved launcher image.
- Galaxy S23 visual acceptance, API-provider live checks, Google Sign-In and signed release remain outstanding.


## Phase 1 source stabilisation update (19 December 2026)

- Audited against working-branch HEAD `31d402c898b3c7ec6eefa5fe856d3358f96b2c39`; branch: `work/device-trial-feedback-2026-12-18`. GitHub exposes committed repository state only, so local uncommitted workspace changes cannot be observed through this audit.
- Confirmed the Room database was version 16 and the production migration chain ended at 15→16. The committed schema directory contained snapshots 7, 9, 10 and 11 only; snapshots 8 and 12–16 were absent. This gap is documented rather than fabricated. Version 17 is introduced for pause accounting; its KSP-generated schema snapshot must be committed after the separately authorised verification/build stage.
- Added explicit workout pause-start and accumulated-pause fields, a non-destructive 16→17 migration, atomic pause/resume DAO transitions, repository timestamps, and active-duration calculations that exclude completed and currently open pause intervals. Completed-history and workout-completion summaries use the same duration rule. Existing session rows and set history are retained.
- Updated duration-rule test source for completed pauses, open pauses, repeated pause intervals and invalid inputs. These tests were authored but not executed.
- Changed recovery reminder copy to refer to energy and soreness, not sleep. No sleep collection or permissions were introduced.
- Home's numerous feature shortcuts are confirmed to be explicit feature-entry points, not proven debug-only controls. Removing them in Phase 1 would risk hiding destinations that do not yet have alternate discoverable entry points. A dashboard information-architecture pass is deferred to Phase 2.
- This source-only update is not a verification report. No build, tests, lint, emulator, APK or GitHub Actions workflow was run.


### Phase 2 recovery check-in expansion (19 December 2026)
- Room database source version is now 18 after adding optional user-reported stress level to recovery check-ins through a non-destructive 17→18 migration.
- Existing rows receive NULL for stressLevel. Legacy sleepHours remains unused; no sleep tracking is collected or displayed.
- Recovery check-in repository validation, UI busy-state handling, recent history, Home summary and local coach recovery trend were updated.
- Migration and persistence regression test source was updated but not executed. No build, lint, emulator session or GitHub Actions workflow was started.
- Version-18 schema export remains outstanding for the later authorised KSP/schema-evidence stage.
