# Yo! Coach app readiness register

Status: implementation and preparation phase. This document is not a verification report.

## Current implementation snapshot (17 December 2026)

This section supersedes the earlier baseline notes below where they conflict.

- Product age threshold is 14+. Ages 14–17 have interim restrictions; parental consent is not verified and UK child-privacy/safeguarding review remains a release blocker.
- First-run onboarding is implemented for fitness focus, home/gym preference, training experience, optional workout days and safety guidance. It is not a clinical health screen.
- The Home dashboard has a Monday–Sunday tracker with green completed, orange incomplete/in-progress, red missed planned days and a completion percentage.
- Health Connect reads Samsung Health-origin steps only for adult profiles. It requests READ_STEPS only; no sleep tracking or background health access is included. Real-device data-origin confirmation remains outstanding.
- Local ZIP export is available. Restore implementation is present but deliberately disabled by a release policy until rollback and cross-device recovery verification pass.
- Under-18 mode hides body-weight/BMI/body-measurement tracking and calorie/macro logging, disables load-progression proposals and Health Connect, and disables AI sharing.
- Manual sleep logging and display have been removed. The legacy nullable database field remains but is not displayed or used.
- Gemini provider adapters, encrypted key storage and model failover are prepared, but the AI release gate is false and the manifest has no INTERNET permission. Coach is local-notes-only; no provider request can run.
- No build, tests, lint, emulator or instrumentation have been run on prep/implementation-continuation. One GitHub Actions run was automatically triggered on work/offline-data-safety by earlier branch commits and completed with failure; it was not a deliberate verification run, and its logs have not been reviewed. No runs have been triggered on the continuation branch.

## Seven-phase source readiness alignment (17 December 2026)

- Phase 1 foundations: source checkpoint documented in `docs/PHASE1_FOUNDATIONS_CHECKLIST.md`; awaiting consolidated verification.
- Phase 2 training/progress: source checklist complete; awaiting consolidated verification. Six exercise entries intentionally remain text-led where no exact reviewed illustration was available.
- Phase 3 nutrition: source checklist complete; awaiting consolidated verification. Food values and meal suggestions remain estimates/reference data, not guarantees or halal certification.
- Phase 4 recovery/readiness: source checkpoint complete; awaiting consolidated verification. Recovery is self-reported and non-diagnostic; programme changes remain user-approved.
- Phase 5 onboarding/safety: source checkpoint complete; awaiting consolidated verification. The 14+ age declaration and safety acknowledgement do not establish identity, guardian consent or safeguarding compliance.
- Phase 6 privacy/export: source checkpoint complete; awaiting consolidated verification. Export remains unencrypted and adult-only; restore remains disabled.
- Phase 7 app-wide integration: source review has hardened startup, catalogue atomicity, age-mode screen recreation, youth data minimisation, dashboard projections and reminder isolation. Runtime/device verification remains deferred. The delete-all workflow, historical-data policy on age transition, child-privacy/safeguarding review and full accessibility audit remain release blockers or decisions, not passed features.
- No builds, tests, lint, emulator, instrumentation, APK installation or GitHub Actions runs were started during this alignment. Existing Actions runs remain untouched.

## Scope

The release candidate is the existing native Android application. Keep the current Kotlin, Jetpack Compose, Room and local-first architecture. Do not migrate frameworks, merge into the default branch, or trigger GitHub Actions as part of this preparation pass.

## Confirmed project configuration

- Application ID: `com.yocoach.android`
- Namespace: `com.yocoach.android`
- Minimum Android: API 28 (Android 9)
- Compile / target SDK: 36 / 35
- Java/Kotlin bytecode target: 17
- Android Gradle Plugin: 8.9.1
- Kotlin: 2.0.21
- Gradle wrapper: 8.11.1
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
- Backup restore code is implemented but deliberately disabled by a release policy until rollback, interruption and cross-device recovery tests pass. Export is available; do not describe the archive as a verified device-migration solution yet.
- Additional exercise-media coverage is incomplete; 58 unique CC0 illustrations are mapped across 60 of the 66 catalogue entries; they are not professional coaching validation.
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

### Source-review update (17 December 2026)

- Added an adult-age entry gate before the main app navigation. Access requires a self-declared age from 18 through 120; the screen explicitly says this is not identity verification.
- Aligned Profile age validation with the 18+ product requirement. Age can no longer be cleared or changed to an under-18 value through the Profile save flow.
- These are source changes only. No build, unit test, lint, emulator, instrumentation run or GitHub Actions workflow was started, in accordance with the preparation-phase restriction.
- Remaining onboarding work is still substantial: profile setup, optional nutrition setup, basic health screening, clear consent and a complete first-run progression have not yet been implemented or verified.

### Superseding product decision (17 December 2026): minimum age 14

- The product eligibility threshold is now 14+, replacing the earlier 18+ decision. The entry gate, app-entry state and Profile validation accept ages 14–120.
- Adult BMI reference guidance remains restricted to ages 18 and over. Do not show adult BMI ranges to users aged 14–17; adolescent assessment requires age- and sex-specific clinical references.
- Users under 18 are prompted to involve a parent or guardian before using fitness, nutrition or wellbeing features. This prompt is not proof of parental consent and does not establish legal compliance.
- Because this changes the intended audience to include children, release remains blocked on a dedicated UK child-privacy and safeguarding review, age-appropriate UX, data minimisation/retention, consent and escalation design, and a decision about which features must be unavailable to under-18 users. No live AI provider is connected, and none should be enabled for minors until this review is complete.
- The previous 18+ implementation note above is historical and is superseded by this decision.

### Under-18 product safeguards added (17 December 2026)

- Profile hides weight-loss/body-weight targets and personal calorie/macro targets for ages 14–17. Saving an under-18 profile writes these target preferences as blank, preventing previously saved adult targets from remaining active.
- Nutrition target calculations and the daily target display suppress personal calorie/macro targets for ages 14–17. Food diary logging remains available.
- Progress continues to withhold adult BMI calculations and adult reference interpretation for ages 14–17.
- These are initial product safeguards, not a complete child-safety implementation. The wider nutrition diary still stores energy/macronutrient values, and the programme, reminder, data-export and privacy experiences still require a dedicated age-appropriate review before release to minors.
- Source review only. No build, test, lint, emulator, instrumentation or GitHub Actions run was started.

### Age-policy consistency pass (17 December 2026)

- Added a shared `AgeEligibility` domain policy for the 14+ access threshold, the 14–17 under-18 band and the 18+ adult band. App entry, onboarding, Profile, Nutrition and Progress now use the same policy instead of separate numeric checks.
- Added unit tests for the minimum and maximum accepted ages, malformed/missing/out-of-range input, and the distinction between under-18 and adult safeguards. Tests have been written but deliberately not executed during this preparation phase.
- Updated the README to describe 14+ eligibility and the current under-18 restrictions.
- Source review confirms adult BMI remains unavailable for ages 14–17; adult body-weight goals and calorie/macro targets are hidden for those users and are cleared when their profile is saved; the dashboard suppresses adult target weight.

### Health Connect integration technical review (17 December 2026)

- The current app build uses compileSdk 35, AGP 8.7.3 and Gradle 8.9. The current stable Health Connect client line (1.1.0) requires compileSdk 36 and AGP 8.9.1 or newer. A compatible Gradle wrapper/toolchain update must be planned as one coordinated change before adding the SDK; do not add the dependency to the current toolchain and leave an avoidable build failure.
- Product scope is read-only daily steps from Samsung Health through Health Connect. Request only READ_STEPS; do not request write, sleep, heart-rate, location or background-read permissions. Use aggregate step totals with a Samsung Health DataOrigin filter, rather than summing raw records, to avoid duplicate counting. The exact Samsung Health data-origin package must be confirmed on a real device during final verification.
- Android 14+ provides Health Connect as a system module. Android 9–13 requires the Health Connect app to be installed/updated. The app must show a useful unavailable/update state and must not present missing data as zero activity.
- The integration should refresh only while the app is foregrounded initially. No sleep tracking is to be added.
- Health Connect access for users aged 14–17 remains disabled until the under-18 privacy, parental involvement/consent and safeguarding requirements are reviewed and implemented. This is a release gate, not a permission to collect minors' health data by default.
- Official implementation reference: https://developer.android.com/health-and-fitness/health-connect/get-started and https://developer.android.com/health-and-fitness/health-connect/read-data.

### Health Connect implementation update (17 December 2026)

- Upgraded AGP to 8.9.1, the Gradle wrapper to 8.11.1 and compileSdk to 36 to meet the current stable Health Connect 1.1.0 SDK requirements. targetSdk remains 35; minSdk remains 28.
- Added the stable Health Connect 1.1.0 client dependency, READ_STEPS-only manifest permission, provider package visibility, and permission-usage rationale activity/alias.
- Added a Samsung Health-only repository that uses aggregated daily steps filtered to DataOrigin package `com.sec.android.app.shealth`. No writes, sleep records or background health permission are requested.
- Added an adult-only Home dashboard card with a permission request, Health Connect install/update guidance, foreground refresh, permission-revocation handling and a clear missing-sync message. Under-18 accounts do not see the connection action.
- The source package filter must be confirmed against real Samsung Health records on a physical device. This feature is source-implemented only and remains unverified; no Gradle build, tests, lint, emulator, instrumentation or GitHub Actions run has been started.
- Updated the Android CI workflow to use Gradle 8.11.1 consistently, verify the 8.11.1 wrapper distribution, and install Android API 36 before compilation. This is workflow source preparation only; the workflow has not been triggered.


### Local backup restore implementation update (17 December 2026)

- Added a restore flow beside ZIP export in Profile. The user selects a backup, sees a destructive-replacement confirmation, and can cancel before any local data is changed.
- Restore stages and validates the ZIP before installation: supported manifest/version, required entries, duplicate/unexpected paths, path traversal, expanded-size cap, database byte count and SHA-256, photo manifest/count/bytes and SHA-256, profile/share-setting allowlists, age eligibility, SQLite schema version 11 and SQLite integrity.
- Food-photo absolute paths in the restored Room database are remapped to the receiving installation's private photo directory. Missing archived photos are detached rather than leaving broken or untrusted paths.
- Room is closed before the database file is replaced. Existing database, photos and preferences are retained as rollback copies until the restored database is reopened through Room. A failed install attempts to restore the previous local data.
- Restored ages must be blank or 14–120. For ages 14–17, adult body-weight and calorie/macro targets are cleared during restore as well as during Profile save.
- The archive remains unencrypted and should be kept private. Restore supports the current v1 archive format only when its manifest marks restore as supported; older export-only archives are rejected safely.
- This is source implementation only. No build, unit test, lint, emulator, instrumentation or GitHub Actions run has been started. Restore still needs real-device validation, especially process restart, low-storage failure, interrupted file operations and cross-device photo recovery.


### First-run onboarding implementation update (17 December 2026)

- Added a first-run wizard after age eligibility is confirmed. It collects a broad fitness focus, preferred training location (gym, home or both/not sure), and self-described training experience.
- The selected goal and location now seed the first programme-creation defaults in Training. These preferences are included in local backup export and restore.
- Added a safety-guidance page covering injury, pain, health conditions, clinician advice, stopping when symptoms occur, and the need for parent/guardian involvement for users aged 14–17. The user can acknowledge the guidance or skip setup.
- Nutrition is described as optional. No calorie or macro target is requested during onboarding, and the existing under-18 target restrictions remain in place.
- This is a lightweight first-run setup, not a clinical health screen, verified parental consent flow or complete safeguarding system. UK child-privacy and safeguarding review remains a release blocker.
- Source implementation only. No build, unit test, lint, emulator, instrumentation or GitHub Actions run has been started on the continuation branch.


### Under-18 nutrition and training safeguards update (17 December 2026)

- Under-18 Nutrition now uses meal-journal mode: daily and weekly calorie/macro totals, meal estimates, food-database nutrient values, and diary-entry calorie/macro values are hidden. New entries save zero nutrition values rather than capturing calorie or macro numbers.
- The under-18 meal journal retains meal names, optional portion descriptions, notes and photographs. Historical nutrition values already stored before the age policy changed are retained in the local database but are not displayed in under-18 mode; a deliberate data-retention decision is still required.
- Under-18 Training no longer shows pending load-adjustment proposals or permits new load-progression proposals. The screen explains that age-appropriate exercise safeguards are still pending.
- Removed manual sleep-duration entry and display from recovery check-ins and the dashboard. Training coaching now receives no sleep-duration value. The nullable legacy database field is retained for migration compatibility, but existing historical values are not shown or used.
- These are interim safeguards, not a substitute for UK child-privacy/safeguarding review or professionally reviewed youth exercise and nutrition guidance. The app still requires a clear decision on which other features should be available to ages 14–17.
- Source implementation only. No build, unit test, lint, emulator, instrumentation or GitHub Actions run has been started on the continuation branch.


### Under-18 progress and dashboard safeguards update (17 December 2026)

- Under-18 Progress now shows workout consistency only. Body weight, BMI, weight trends, body measurements and their histories are not displayed or editable in that mode.
- The Home dashboard now shows food-entry counts rather than calorie/macronutrient totals for under-18 accounts, and hides latest body weight and body measurement cards.
- Existing historical body-weight, body-measurement and nutrition values are retained locally and are not displayed in under-18 mode. They are not automatically deleted when an account is identified as under 18; a transparent retention/deletion decision is still needed.
- Source review only. No build, test, lint, emulator, instrumentation or GitHub Actions run has been started on the continuation branch.


### Weekly dashboard integration update (17 December 2026)

- Added optional planned workout days to onboarding and an editable seven-day selection in Profile. The preference is included in local backup export and restore.
- Home now observes the full workout-session history and renders a Monday–Sunday tracker. Completed days are green, in-progress days orange, missed past planned days red, and rest/upcoming days neutral.
- The completion percentage is calculated from planned workout days that are due up to the current date. When no days are selected, the tracker explains how to enable missed-day tracking rather than inventing a schedule.
- The tracker uses saved workout session status and local dates, so it updates as sessions are completed or cancelled. It does not infer that an unplanned rest day was missed.
- Source implementation only. No build, tests, lint, emulator, instrumentation or GitHub Actions run has been started on the continuation branch.


### AI provider integration update (17 December 2026)

- Added a Gemini REST/Interactions adapter using the current stateless Interactions API with `store: false`. The adapter uses the current Gemini 4 Hydrogen model and a Gemini 3.8 Flash fallback after quota or transient failures.
- Added an Android Keystore AES/GCM encrypted store for a user-supplied Google AI Studio API key. The key is not embedded in source, is not shown again after saving, and is excluded from local backup export. Users can remove it.
- The conversation service contains an explicit release gate that returns before context processing or any network request while AI activation is disabled. The Coach screen is local-notes-only and the manifest has no INTERNET permission.
- Under-18 Coach mode clears sharing preferences and the Gemini key, hides provider controls, and keeps messages local.
- Added a provider fallback chain and unit tests for rate-limit fallback and cancellation behaviour. Tests have not been run.
- This fallback currently switches between two Gemini models only. Android has no universal API for discovering and invoking arbitrary installed AI apps as model providers; other services need their own documented API adapters and credentials.
- No API key is configured, no live Gemini request has been made, and no provider usage/cost has been incurred by this implementation work. The release gate remains disabled pending privacy, safeguarding, terms and cost review. Google's current documentation recommends the Interactions API and shows stateless requests with `store: false`; this avoids server-side conversation state but is not a guarantee of zero operational data retention. API pricing/quotas depend on the user's Google account and can change.
- Source implementation only. No build, unit test, lint, emulator, instrumentation or live API request has been started on the continuation branch.

### Sleep tracking preference implementation update (17 December 2026)

- Removed sleep duration from recovery check-in entry and dashboard display, and stopped passing legacy sleep values into training readiness calculations or Coach context.
- The nullable database field remains for backward-compatible schema handling; existing historical values are retained but are not displayed or used.


### Android 9 backup compatibility and database locking update (17 December 2026)

- Replaced the Android 10+ SQLite VACUUM INTO-only snapshot path with a Room-closed WAL checkpoint and validated database-file copy. This avoids rejecting Android 9 devices whose bundled SQLite version predates VACUUM INTO.
- Added a provider-level database lock held across snapshot creation and restore file replacement, preventing another component from reopening Room in the middle of a file swap.
- Snapshot and restored database copies are checked with SQLite integrity checks. Restore retains rollback copies until Room successfully opens the replacement.
- This remains unverified source code. Android 9, Android 14+ and low-storage/interrupt scenarios still require the eventual verification run.


### Backup restore safety gate (17 December 2026)

- Added a release policy with restore disabled by default. Profile shows the restore action as disabled, and the data-layer restore method rejects calls while the policy is false.
- Export remains available. Restore code must not be enabled until the dedicated verification phase proves rollback and recovery behaviour on supported Android versions and failure scenarios.


### Additional under-18 profile restrictions (17 December 2026)

- Under-18 profiles can select only General fitness, Build strength, Improve endurance or Build healthy habits as their main goal. Weight-loss/body-composition goals are not offered.
- Reminder notification settings are hidden in under-18 mode. Saving an under-18 profile clears all workout, nutrition and recovery reminder flags and reschedules/cancels reminders accordingly.
- Training guidance for under-18 accounts explicitly recommends parent/guardian involvement, age-appropriate exercise and loads, qualified supervision, technique focus and avoiding max-effort lifting.


### Further under-18 data minimisation (17 December 2026)

- Under-18 Profile no longer asks for height or exercise-imagery preference. Existing values are cleared when the profile is saved in under-18 mode.
- Work situation, shift patterns, next-shift times and availability fields are hidden and cleared in under-18 mode.
- These changes reduce optional personal data collection while youth-specific privacy and safeguarding review remains outstanding.


### Under-18 recovery data restriction (17 December 2026)

- Recovery check-in entry is hidden in under-18 Training mode. Historical recovery check-ins are not used to calculate current under-18 readiness or displayed on the Home dashboard.
- Under-18 users see safety guidance to stop if they experience pain, dizziness or unusual symptoms and involve a parent or guardian.


### Under-18 activity profiling restriction (17 December 2026)

- Local routine-pattern recognition from workout, food-log and hydration timestamps is disabled for under-18 accounts, and its suggestions are hidden. This avoids generating behavioural routine profiles while youth privacy review is outstanding.

### Backup restore hardening follow-up (17 December 2026)

- Centralised untrusted ZIP resource limits in BackupArchivePolicy: 500 MB total expanded data, 450 MB database, 20 MB per photo, 1 MB per preferences file, 256 KB manifest, 4,096 archive entries and 2,048 photographs.
- Added strict relative ZIP path checks and maximum entry-name length before extraction. The existing restore allowlist continues to reject unexpected entries, duplicate names and non-JPEG photo paths.
- Added rollback cleanup for SQLite WAL/SHM sidecars so a failed replacement's sidecars are not paired with the previous database.
- Moved restore staging into the app's private no-backup directory. If automatic rollback itself fails, recovery copies are retained and Room is not automatically reopened over a potentially incomplete replacement.
- Added unit tests for path traversal, accepted relative paths and resource-limit policy. Tests are written but deliberately not executed.
- Important remaining work: integration-level restore tests for corrupt/truncated ZIPs, oversized entries, malformed manifests/preferences, invalid or unsupported Room schema, photo remapping, interrupted replacement, low-storage conditions, rollback failure, process restart and cross-device restore. Restore remains disabled by BackupRestorePolicy.ENABLED = false and in the Profile UI.
- No build, test, lint, emulator, instrumentation or GitHub Actions workflow was run for this update.

### Under-18 app-entry privacy guard follow-up (17 December 2026)

- Added a shared local privacy guard that runs before the app UI for a saved age of 14–17, immediately after a minor confirms age at the entry gate, and when a minor saves Profile.
- The guard removes adult-only profile context and routine-feedback preferences, clears AI data-sharing permissions and the encrypted Gemini key, sets reminder flags off, and cancels scheduled alarms plus visible reminder notifications. Failure to persist the profile cleanup or clear the AI key now fails closed rather than silently continuing.
- Removed the under-18 weekly workout target field. The dashboard now avoids calculating nutrition totals in youth mode, and Nutrition avoids daily/weekly calorie-macro aggregation and routine-pattern processing in that mode.
- Corrected Home and Profile privacy copy so under-18 users are not told that AI or adult work/recovery context is being used.
- Historical weight, measurement, recovery and food records are still retained locally and hidden where restricted. A documented retention/deletion decision is still required. The app has no verified guardian-consent flow or identity/age assurance; the onboarding acknowledgement is not consent. UK child-privacy and safeguarding review remains a release blocker.
- Source changes only. No build, tests, lint, emulator, instrumentation or GitHub Actions workflow was run.

### Sequential workout set flow update (17 December 2026)

- Replaced the all-sets-editable layout with a session-wide sequential flow: completed sets are displayed as summaries with an explicit correction action, and only one set editor across all exercises can be active at once.
- Completing a set opens a rest-timer dialog. The next set remains unavailable until the saved-time countdown reaches zero or the user explicitly skips rest. The timer is keyed by completed set ID and derives remaining time from the persisted completion timestamp.
- The old inline timer card has been replaced by a modal dialog. The session list owns the timer and locks every exercise editor until rest completes or is skipped. Runtime verification remains required for skip, zero-second rest, app background/foreground, activity recreation, process restart and completing the final set. No build, tests, lint, emulator, instrumentation or GitHub Actions workflow was run.

### AI release-gate wiring correction (17 December 2026)

- Connected CoachConversationService's injectable aiEnabled predicate to CoachAiReleasePolicy.ENABLED by default. The service now has an explicit, default-off gate before it loads shareable context or calls a provider; tests can inject the gate state for deterministic coverage.
- Corrected a source-level constructor mismatch that left the service referring to aiEnabled without declaring the parameter. Existing service tests already exercise the false gate and the explicit enabled test path, but none have been run.
- The production Coach screen remains local-notes-only and no provider is wired into the UI. The Gemini adapter and fallback abstraction are prepared but not active. A working live AI feature still needs an adult-only configuration/consent experience, provider-specific terms and data-retention review, a verified free-tier/no-billing policy, and a final safeguarding decision. No AI key is configured and no request has been sent.

### Additional defence-in-depth follow-up (17 December 2026)

- Added a second AI release-gate check inside GeminiCoachAiProvider so a direct adapter call cannot bypass the default-off CoachConversationService gate. Added a unit test proving the adapter refuses before network access; test not run.
- Under-18 Progress now returns before calculating adult weight/measurement trends. Nutrition now avoids aggregating any legacy macro totals in youth mode and does not offer generic recipe nutrition estimates from photo matches to under-18 users.
- These are source-only changes. The AI feature remains local-notes-only, with no internet permission and no provider configured.
- Backup export now uses the same archive limits as restore, including database and per-photo size, photo count, safe entry names, metadata/manifest size and total expanded size. This avoids producing backups that the restore validator would reject. Export/restore integration remains untested and restore remains disabled.

### Home equipment constraint follow-up (17 December 2026)

- Added home-only catalogue filtering for both active workout exercise selection and programme prescription search. Only exercises explicitly tagged BODYWEIGHT are available in HOME mode.
- Enforced the same rule inside ProgrammeRepository create/update, not only in the UI. Starting an older saved HOME programme checks its prescriptions and blocks session creation if any exercise requires equipment.
- The active workout's location is resolved from its linked programme, falling back to the user's preferred training location for standalone sessions. Runtime verification remains outstanding; no build or tests were run.
- Moved approved CC0 start/end movement illustrations into the main exercise-library cards so available pictures are visible without opening each exercise's detail panel. Exercises without a packaged asset remain text-led and are explicitly identified; no unlicensed imagery is substituted.
- Centralised the HOME/BODYWEIGHT rule in `TrainingLocationRules` and added unit tests for HOME versus GYM/OTHER eligibility. Tests were written but not executed.
- Tightened the catalogue taxonomy so Box Squat is tagged as requiring a box and Hanging Knee Raise as requiring a pull-up bar; neither can slip through the no-equipment home filter merely because the movement uses bodyweight. The home-policy unit test now covers both categories.
- Added the same location-aware check to WorkoutExerciseRepository so a caller cannot bypass the home equipment restriction by adding an exercise directly to an active standalone or programme workout. Exercise-library actions remain disabled until the curated catalogue metadata refresh completes, ensuring the updated BOX and PULL_UP_BAR tags are in place before a workout can start.
- Added age-aware programme goal policy and UI. Under-18 users can choose only general fitness, strength, endurance or healthy-habit goals; repository create/update rejects adult body-composition targets even if UI validation is bypassed. A legacy programme with an adult-only goal must be changed before a minor can save it. Unit tests are written but not run.
- Under-18 programmes cannot prescribe starting resistance loads. The UI hides the field, ProgrammeRepository rejects non-null target loads, WorkoutExerciseRepository enforces the rule when seeding a workout, and starting a legacy programme checks both its goal and target loads. Actual set logging remains available, accompanied by qualified-supervision guidance. This is a conservative software guard, not a substitute for a professional youth training review.

### Halal-friendly nutrition catalogue filter (17 December 2026)

- Added a conservative `HalalFoodRules` filter to the offline food catalogue search. It hides obvious pork products and derivatives, alcohol-category items, lard and gelatin references while retaining generic beef/chicken and vegetarian nutrition entries.
- The Nutrition UI explicitly clarifies that meat entries are generic nutrition references, not halal certification, and advises checking halal certification plus sauces, stocks, seasonings and cheese rennet. Added unit tests for obvious exclusions and the hamburger/ham word-boundary case. Tests not run.
- Clearing Gemini credentials now removes both the encrypted SharedPreferences entry and its Android Keystore AES key alias. A later save creates a fresh key; this cleanup is included in the under-18 privacy guard.
- Active sessions created before an account was switched to under-18 mode also mask any legacy prescribed target loads in the workout card and set editor. This prevents old adult programme targets from being surfaced to a youth profile while leaving actual set logging available.
- Backup export now attempts to delete a partially written SAF document if the final copy to the user's selected destination fails. Cleanup is best-effort because not every document provider supports deletion; the export reports failure rather than treating a partial file as a successful backup.
- Updated the initial age gate to state explicitly that age is self-declared and does not verify identity or parental consent. The onboarding safety acknowledgement likewise states it is not parental consent. A compliant consent and child-privacy review remains a release blocker.
- Under-18 set editors no longer prefill legacy actual weight values from prior adult sessions, and completed-set summaries show only whether a load was logged, not the numeric value. A minor can still record a load manually, with a qualified-supervision reminder; no target or progression load is surfaced.
### AI provider discovery boundary

- The fallback abstraction can route between explicitly supplied `CoachAiProvider` adapters, but it cannot safely discover and invoke arbitrary AI apps installed on an Android phone. Android package visibility and app sandboxing do not provide a universal AI-provider API. The supported design is an explicit registry of providers with documented APIs or app integrations, each with its own user consent and cost policy. Gemini is the only prepared network adapter at present; there is no provider picker, no installed-app scanner, no second independent provider, and no automatic cross-provider fallback in the active UI.
- AI remains disabled in the app and in the Gemini adapter. Do not enable it until adult-only consent, provider data terms, free-tier/no-billing controls and safeguarding review are completed.


### Phase 2 training and progress implementation update (17 December 2026)

- All 66 catalogue exercises now have step-by-step written instructions in the seeded source catalogue.
- Added 44 new CC0 illustration mappings, bringing the curated media library to 58 unique assets linked across 60 of 66 catalogue exercises. Related exercise variations share two matching assets. The remaining six entries (`back_neutral_pulldown`, `legs_lying_curl`, `legs_split_squat`, `shoulder_cable_rear_delt`, `shoulder_y_raise` and `core_suitcase_carry`) have no exact visually appropriate source illustration and remain text-led rather than being assigned a misleading image.
- All 112 downloaded start/end/hold image files are pinned to the upstream CC0 repository's exact blob hashes in Gradle. The media instrumentation test now checks that all 58 approved asset records exist and that each packaged frame decodes. This test has been updated but not run.
- Programme editing now exposes programme-day labels, set counts, minimum and maximum reps, and rest seconds. Repository validation remains authoritative for valid ranges.
- Multi-day programme start now offers a day selector and seeds only the selected day's exercises into the workout. The day grouping rule has dedicated unit tests.
- Training history can expand beyond the ten most recent sessions. Strength history is no longer truncated by the DAO and can be expanded to show all recorded exercise/session rows.
- Added post-completion consistency achievements at 1, 5, 10, 25 and 50 completed workouts. The count requires at least one completed set, so empty sessions cannot unlock a milestone.
- Finishing a session now requires at least one completed set. An unfinished session can be cancelled explicitly; cancelled sessions no longer appear as an in-progress/orange day on the weekly tracker.
- Added full per-exercise strength trend data and charts, using the highest logged load per completed session or completed reps when load is unavailable. Same-day sessions remain separate; the chart displays up to 12 recent sessions.
- Added a 12-week weighted-volume summary and chart, grouped into Monday-starting weeks. It calculates logged external load multiplied by completed reps; bodyweight-only sets contribute to completed-set and session counts but not weighted volume. Domain tests and Room instrumentation assertions have been added.
- Added a rolling 28-day primary-muscle-group set breakdown. It counts each completed set once under the exercise's primary group, avoiding double-counting secondary muscles.
- Under-18 Home and Progress now avoid subscribing to adult-only weight, measurement and recovery data flows; Progress also skips strength-history, exercise-trend and weighted-volume queries and retains only workout-consistency totals. Completed workout history hides numeric recorded loads and displays only whether a load was logged.
- Updated the training persistence instrumentation source for the expanded media catalogue, current repository constructor, complete strength-history query and daily weighted-volume totals.
- These are source changes and test additions only. No build, unit tests, lint, emulator, instrumentation or GitHub Actions workflow has been run on this branch.


### Phase 3 nutrition source-review update (17 December 2026)

- Reviewed the current Nutrition screen, food and hydration DAOs/entities, food-log repository and validation, food catalogue seeding, USDA portion calculator, recipe estimate calculator and confirmation rules, meal suggestion catalogue, halal-friendly catalogue filter, weekly summary, nutrition progress calculations, and the associated unit/UI test sources.
- Closed a validation-boundary gap: recipe-estimate confirmation was previously enforced only by the Compose screen. The transient confirmation flag now travels with the food-log draft and the shared validator rejects any unconfirmed MEAL_SUGGESTION_ESTIMATE add or update. Editing an already-confirmed estimate retains its confirmed state. Added a unit test for rejection and acceptance.
- Added docs/PHASE3_NUTRITION_CHECKLIST.md with the reviewed scope, limitations and deferred verification status. README now links to it.
- Nutrition source review is not a test result. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions run was started. Existing Actions runs remain untouched.
- Halal-friendly meal ideas and catalogue filtering are not halal certification. Users must verify meat certification and packaged ingredients. Generic USDA nutrition values and recipe estimates are references, not guarantees.
- Under-18 nutrition restrictions remain interim safeguards; UK child-privacy, safeguarding, retention and age-appropriate nutrition review remains a release blocker.


### Phase 4 recovery, readiness and adaptive context source-review update (17 December 2026)

- Reviewed recovery check-in persistence and UI, freshness filtering, recovery-based progression holds, training-adjustment proposal validation, shift-aware coaching rules, local routine-pattern recognition and user feedback, Coach local-context assembly and category-based provider-sharing policy.
- Corrected stale Phase 4 documentation: sleep duration is no longer collected or used; the nullable Room field is retained only for schema compatibility. Recovery trend wording now reflects actual supported inputs (not-ready, low energy, high soreness and pain).
- Tightened recovery data handling: pain notes are stored only when pain is marked as reported. Added instrumentation coverage for discarding notes when pain is off.
- Recovery rating rules now reject values outside the 1–5 UI scale. The training-adjustment proposal repository requires callers to explicitly provide the recovery-concern flag rather than silently defaulting it to false.
- Under-18 Coach local-context generation now omits and avoids querying nutrition, hydration and recovery histories for those summaries, does not profile routine patterns, and omits work-schedule context. Added instrumentation coverage for these boundaries.
- README and docs/PHASE4_RECOVERY_READINESS_HABITS.md now reflect the implemented source behavior and current limitations.
- These are source changes and test additions only. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was started. Existing Actions runs remain untouched.
- AI provider requests remain disabled. Recovery summaries are self-reported and non-diagnostic. Any proposed programme/load change still requires explicit user approval. UK child-privacy and safeguarding review remains a release blocker.


### Phase 5 onboarding and safety source-review update (17 December 2026)

- Found an adult onboarding bypass: “Skip for now” saved onboarding as complete without presenting the safety guidance or requiring its acknowledgement.
- Replaced the bypass with “Skip preferences”, which advances to the final safety-guidance page. The final setup action remains disabled until acknowledgement.
- Added adult UI instrumentation coverage for this path. Existing youth coverage continues to require acknowledgement and disallow skipping.
- This acknowledgement is not medical clearance, verified age/identity, guardian consent or a safeguarding review. UK child-privacy and safeguarding work remains a release blocker.
- Source changes and test additions only. The new test has not been run; no build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched.


### Phase 5 accessibility source-review update (17 December 2026)

- Added accessible descriptions to weekly workout tracker tiles so screen readers announce the full weekday and status rather than relying on abbreviated labels, symbols or colour alone.
- This is a focused source improvement only. TalkBack, large-font reflow, touch-target sizing, contrast measurements, keyboard/switch navigation, RTL and remaining screen semantics have not been verified.
- No build, tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched.


### Phase 5 notification permission disclosure update (17 December 2026)

- Added an upfront Profile explanation that reminders are optional and Android 13+ requests notification permission when an enabled reminder is saved. It clarifies denial/revocation and that core tracking remains usable.
- Added a navigation instrumentation assertion for the disclosure. It has not been run. No build, tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched.


### Phase 6 privacy and data-export hardening update (17 December 2026)

- Reviewed the under-18 profile privacy guard, local preference persistence, reminder scheduler and Profile's backup export/restore controls.
- Confirmed that the under-18 guard clears adult-only profile context, reminder flags, routine feedback, AI sharing choices and the encrypted Gemini key, then cancels scheduled and visible reminders. It does not delete historical weight, measurement, recovery or food records.
- Found that the whole-database ZIP export could include those retained historical records even though the under-18 interface hides them. This was a privacy disclosure path not addressed by the UI visibility restrictions.
- Disabled ZIP export for under-18 profiles and added an explanation. Adult export continues to warn that the archive is unencrypted and includes diary and coach-note data. Restore remains disabled for all users.
- The restriction is an interim safeguard. The retention/deletion/export policy for historical records requires a deliberate product and UK child-privacy decision. No claim of legal compliance is made.
- Source changes only. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched.


### Phase 6 privacy and export defence-in-depth update (17 December 2026)

- Moved the under-18 archive export restriction into `BackupExport.export` itself, so direct data-layer callers cannot bypass the Profile UI. It rejects under-18, missing-age and ineligible profiles before snapshot creation and re-checks before writing to the selected destination.
- Added instrumentation tests for under-18 and missing-age direct export attempts. They have not been run.
- Reminder scheduling now checks app-level notification availability and cancels alarms when notification access is unavailable. Delivery also stops the repeating alarm chain if permission or app-level notifications have been revoked.
- Source review identified two unresolved product/privacy matters: changing a self-declared under-18 age to adult can reveal retained adult-only history; and there is no in-app delete-all-data workflow covering Room, photos, preferences, reminders, credentials and temporary files. No destructive deletion was performed.
- No build, tests, lint, emulator, instrumentation, APK installation or GitHub Actions workflow was run. Existing Actions runs remain untouched.
- Further reviewed the engineering boundary for a delete-all control. Room contains both user records and seeded exercise/food catalogues; food photos, profile and sharing preferences, credentials, alarms, notifications and temporary files are outside or separate from Room. A blind `clearAllTables()` would both leave personal files/settings behind and remove catalogue data. The deletion UI is deliberately deferred until a coordinated, instrumented reset can preserve/reseed catalogues and clear every app-owned personal-data store with truthful partial-failure handling. No destructive reset control was added.


### Reset and cancellation source-review follow-up (17 December 2026)

- Personal-data reset now treats a cache or no-backup directory that does not exist as an empty cleanup target; an existing non-directory or unreadable root is still reported as a cleanup failure. This avoids a false reset failure when there are no app-owned temporary files to remove.
- Cleanup attempts now rethrow coroutine cancellation rather than recording cancellation as an ordinary filesystem failure. The Profile export, reset and restore coroutine wrappers also preserve cancellation instead of swallowing it through `runCatching`.
- These are source-level corrections only. Reset idempotency, cancellation at each cleanup boundary, export interruption and restore rollback remain pending automated verification. No test, build, lint, emulator or APK run was started.

- The dashboard's Health Connect refresh now rethrows coroutine cancellation before handling permission revocation or provider errors, preventing a cancelled lifecycle refresh from being converted into a misleading connection error. This remains source-reviewed only; permission grant/deny/revoke and Samsung Health data-origin behavior still require the planned automated and device checks.
- Android 15 edge-to-edge source review: the age gate, first-run onboarding and Health Connect permission-rationale activity now apply status-bar and navigation-bar insets; the age gate also applies IME insets so the age field and continue action remain reachable with the keyboard open. Visual verification on API 35/36 and display cutouts remains pending.
- Extended cancellation-safe coroutine handling to workout actions, food-photo classification and Coach message/context operations. This prevents lifecycle cancellation from being mistaken for an ordinary feature error and, importantly, avoids continuing a partially cancelled user journey. No runtime evidence is claimed.
- Camera capture currently uses Android's `TakePicturePreview` activity-result contract, which delegates capture to the installed camera app; the app does not declare or request the `CAMERA` runtime permission. Gallery import uses the system content picker. A camera-permission prompt should not be added unless a future in-app camera implementation actually needs it.
- Instrumentation isolation review: the end-to-end workout journey now removes its uniquely created programme, exercises, sets and completed/in-progress sessions during cleanup, preventing persistent Room history from polluting later runs. Nutrition UI tests now complete the age gate/onboarding when necessary rather than depending on another test having run first. These test changes have not been executed.
- Reset instrumentation isolation: the reset test now uses a unique photo filename, snapshots and restores pre-existing private food photos, restores the prior reminder schedule after restoring preferences, and continues to use an in-memory Room database. This reduces the risk of the test damaging unrelated fixtures. It remains unexecuted.
- Database schema-version consistency: the Room schema version is now a single compile-time constant shared by the database annotation, backup-restore compatibility validation and migration instrumentation assertion. This removes three independent hard-coded version values. The v1-to-current migration test remains pending execution.
- Emulator diagnostics: the previous instrumentation run did in fact boot the emulator and execute 42 UI/instrumentation tests; transient ADB-offline messages were not a permanent boot failure. The CI script now records ADB state and boot-complete status immediately before tests, captures the instrumentation log, then records post-test ADB state, logcat and memory diagnostics even when instrumentation fails. This improves evidence for the next authorised run; it does not claim the emulator issue is fully resolved.
- Backup-export temp-file lifecycle: creation of the ZIP staging file now occurs inside the cleanup-protected region, so a low-storage failure while allocating the second temp file cannot strand the already-created database snapshot. Static inspection caught and corrected the cleanup-reference edit before any test run.
