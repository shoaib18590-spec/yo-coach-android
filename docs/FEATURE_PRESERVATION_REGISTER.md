> **Current status (18 Dec 2026):** The source of truth is `yo-coach-master` at baseline `3447b3d1b403152908128f4a71d1479c276e4a46`. Current candidate work is on `work/yo-coach-pre-ci-verification`. ZIP export is adult-only and restore is disabled for every profile pending separate approval and full recovery verification. Historical branch names and implementation descriptions below are retained as history, not current state.

# Yo! Coach 2.0 Feature-Preservation Register

**Register version:** 1.0 (initial repository inventory)  
**Audit date:** 2026-12-17  
**Integration branch:** `integration/yo-coach-feature-preservation-2026-12-17`  
**Baseline commit:** `87fba4d2a586d4044bbaa7ea052ae321d7e7bfe1`  
**Release status:** NOT RELEASE READY. This register records source presence, not successful runtime verification.

## Status definitions

- **Identified:** source or requirement located; behaviour not yet verified.
- **Integrated:** selected implementation is present on the integration branch.
- **Tested:** a relevant automated test has passed against the exact candidate commit.
- **Verified:** automated and, where applicable, device/service verification evidence exists.
- **Blocked:** an external dependency or unresolved defect prevents verification.
- **Not started:** no sufficient implementation evidence yet.

Code presence alone never qualifies a feature as tested or verified.

## Branch preservation inventory

All branches are retained as historical references. No original branch is to be deleted or force-updated.

| Branch | Head at audit | Role / preservation note |
|---|---|---|
| `main` | `3e04ef09f4bee66aefa6a0081b64b746e15e47a7` | Protected release baseline; six commits ahead of integration by comparison, including Firebase config/rules and a training-screen implementation. |
| `work/yo-coach-autonomous-completion-2026-12-17` | `b34b7ff019ece7a902b53958558226ac702248dc` | Largest completion foundation; artwork and broad application implementation. |
| `integration/yo-coach-feature-preservation-2026-12-17` | `87fba4d2a586d4044bbaa7ea052ae321d7e7bfe1` | Active integration branch; Gradle repair is its latest commit. |
| `work/combined-validation-retry` | `9eb14db5bb81282ca111397c70a79eafda9a6c23` | Large validation/test and reliability workstream; diverged history, requires file-level integration. |
| `work/offline-data-safety` | `85818e9b3789fe292b5dcfb84655c5977bdb27ab` | Health Connect, age eligibility, offline safety and backup/restore work. |
| `feature/phase5-ai-coaching` | `6f9c33451abab938dacff5726ad6d53e299f4b44` | Multi-provider AI architecture, routing, credential and consent work. |
| `fix/coach-consent-final-gate` | `4705ad43d2dd6380eb71be970685bbc6b7e939a6` | Consent-gate follow-up; must be reviewed against the AI branch before selection. |
| `work/yo-coach-gold-category-colours-progress-ring` | `1c52eddd85021e4afcd88752fa4a73f53fd75ed8` | Gold/category visual identity and progress ring; includes overlapping Firebase/account work. |
| `work/yo-coach-full-integration` | `4dcbe09c010998ba024526dc1ed4af5957504e87` | Earlier full integration candidate; ancestor/overlap review required. |
| `integration/phases-1-to-4-system-test` | `9d43de867ca1479fb4fdc59aba95ffdbc47fd3e7` | Earlier phase integration candidate. |
| `feature/integration-phases-1-to-4` | `b5707fac8b594cf8dca0150c67af7e35d8dcb8f3` | Phase integration documentation/schema and workflow changes. |
| `feature/phase3-nutrition-workflow` | `0f1b7173e682fcb2372a18c38e9e82b64428bd18` | Nutrition workflow follow-up. |
| `feature/phase4-recovery-readiness-habits` | `020ad2d4c0f9b603fd12db09c1fa0b6d11464c8b` | Recovery/readiness follow-up. |
| `fix/ci-emulator-disk-root-cause` | `c1856e330f9124c819ee40f450db0dd52ab65a3a` | Emulator runner disk/CI diagnostics. |
| `draft/backup-restore-2026-12-17` | `99ea9f44ac39dcd5add6e00cb00b408416032330` | Expanded backup archive/restore candidate; compare with offline-safety and current implementation. |
| `fix/food-photo-storage-integration` | `2d9b66eeb86d43d82721906755ff93f33b41147b` | Food-photo persistence/storage repair. |
| `fix/nutrition-ui-ci-diagnostics` | `179aa28313b495d6ba5cc16d9e2d8cf51018a423` | Nutrition UI and CI diagnostics. |
| `fix/phase5-coach-safety` | `e252d525ac573a80ac3a56a187afaf617ef8a4d3` | AI safety follow-up. |
| `fix/dashboard-date-and-summary` | `45ef2bd9aed02a08166cb291e5b73ddd67f5eb08` | Dashboard date/summary fix. |
| `fix/training-date-rollover` | `fbb6bbef9aacb1ddd7857dad0bb5ca6c0638aec4` | Training date rollover fix. |
| `review/failure-fixes` | `2162aa79c65310131e6cb9c83fcad72f890f4f10` | Prior failure-fix review branch. |
| `review/ci-test-isolation-2026-12-17` | `a0a830292c1eb6f01f6ccde674bfafe7afe3535b` | Instrumentation isolation review. |
| `work/autonomous-engineering-2026-12-17` | `e299807e0dc61f29a13da2e5536af38ccae62b55` | Earlier autonomous engineering iteration. |
| `work/autonomous-engineering-phase2-2026-12-17` | `0e543e0c24d7d0367f00ee43ca0824f3c84b9810` | Earlier phase-two engineering iteration. |
| `work/combined-validation` | `699bf8c9c3378d0f1078aa6c05904d8413633a01` | Earlier combined validation iteration. |
| `draft/yo-coach-full-integration` | `b736f8e1e32f1eb883e2cb11fc01bcc33d932bc7` | Draft integration reference. |
| `ci/circleci-android-runner` | `579e866d83567c02b714ce12fa0500773b9edb13` | CI runner experiment/reference. |
| `feature/local-data-foundation` | `8a6e260e61a4776299a4daa19d4acb7554c7cadb` | Local data foundation. |
| `feature/my-body-profile` | `a7903cc4cb334972d0511d0bbec93938e6f3d661` | Body profile feature. |
| `phase3-docs-fix` | `7763d2378c95bb6b9acbe001426196d9254616b1` | Phase-three documentation repair. |
| `phase3-work-in-progress` | `7148c1a091cfce4c383b2dd35c3aeac521e7ad60` | Phase-three work in progress. |
| `phase3/nutrition-workflow` | `6b7beb580bb1b5de462d4d8b82d6028e1f844c20` | Earlier nutrition workflow. |
| `planning/phase6-readiness` | `9318ba73b4b6afd7df1b3cea51448e84eae4b2d2` | Phase-six readiness planning. |
| `prep/implementation-continuation` | `cfb76bb57917e2f3aa7b0fc06367954dbc24ccfd` | Continuation preparation. |

## Brand identity preservation requirement

User-confirmed release requirement: retain the chosen Yo! Coach launcher icon, splash-screen artwork and existing app colour identity. The integration branch currently contains launcher resource `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` (blob SHA-1 `b35c91ef770e99fd26fe90200355fbe8466e6c80`) and the black/gold plus category-accent palette in `app/src/main/java/com/yocoach/android/ui/theme/Theme.kt`. The category accents are Dashboard gold `#E0B34F`, Training blue `#08BFFF`, Coach purple `#C34BFF`, Nutrition green `#24D968`, Recovery red `#FF454F`, and Profile cyan `#35DCEB`. The supplied portrait splash was found at repository root as `1797527762685.jpg` (WebP-encoded, 864 × 1536) and is bundled byte-for-byte as `drawable-nodpi/yo_coach_splash.webp`. The adaptive launcher foreground now uses the preserved approved bitmap; the monochrome layer remains a vector. Visual verification on the Galaxy S23 is still required. No icon, splash or palette redesign without explicit user approval.

## Feature register

Every row is initially **Identified** where an implementation path is present. Automated test filenames are evidence candidates only until run against the candidate commit.

| ID | Requirement / capability | Current implementation evidence on integration branch | Test / verification evidence required | Status |
|---|---|---|---|---|
| CORE-01 | Native Kotlin / Compose app; Android 9 minimum | `app/build.gradle.kts`, `MainActivity.kt`, `app/src/main/AndroidManifest.xml` | Gradle configuration, manifest and debug/release build | Identified |
| CORE-02 | Premium black/gold identity and category colours | `ui/theme/Theme.kt`, `MainActivity.kt`, `README.md` | Theme/token and navigation UI regression tests; visual review | Identified |
| CORE-03 | Full navigation and responsive/accessibility behaviour | `MainActivity.kt`, UI screens under `ui/` | `MainNavigationTest.kt`, accessibility and screen-size review | Identified |
| AGE-01 | Minimum eligible age 14 | `domain/onboarding/OnboardingRules.kt`, onboarding screens; alternate age-gate work on offline-safety branch | Boundary tests for 13/14 and invalid/missing DOB; onboarding UI test | Identified |
| TRAIN-01 | Multiple active gym/home programmes | `ProgrammeEntity.kt`, `ProgrammeDao.kt`, `ProgrammeRepository.kt`, `TrainingLocationRules.kt` | Programme repository and location-rule tests; verify both programme types coexist | Identified |
| TRAIN-02 | Independent sessions and workout history | `WorkoutSessionEntity.kt`, `WorkoutSessionRepository.kt`, `TrainingPersistenceTest.kt` | Same-day multiple-session persistence and history regression | Identified |
| TRAIN-03 | Exercise catalogue and illustrations/media | `ExerciseCatalogSeeder.kt`, `ExerciseMediaCatalogSeeder.kt`, `ExerciseMediaPreview.kt`, `ExerciseMediaCatalogPersistenceTest.kt` | Asset integrity, offline loading and persistence tests | Identified |
| TRAIN-04 | Set-by-set load/repetition recording | `WorkoutSetEntity.kt`, `WorkoutInputRules.kt`, `WorkoutSetSequenceRules.kt`, `TrainingScreen.kt` | Input validation, set sequencing and workout persistence tests | Identified |
| TRAIN-05 | Rest timer and session timing | `RestTimerRules.kt`, `WorkoutDurationRules.kt` | Timer boundary, lifecycle interruption and duration tests | Identified |
| TRAIN-06 | Progressive overload and suggested next loads | `WorkoutCoachingEngine.kt`, `ProgrammeProgressionEligibility.kt`, `TrainingAdjustmentProposalRepository.kt` | Recommendation calculation and explicit user-approval tests | Identified |
| TRAIN-07 | User approval before programme/load changes | `TrainingAdjustmentProposalEntity.kt`, `LoadAdjustmentApprovalCard.kt`, `TrainingAdjustmentProposalRules.kt` | Accept/reject/pending persistence and no-auto-apply tests | Identified |
| DASH-01 | Target/actual weight, weekly checklist and progress ring | `DashboardRepository.kt`, `WeeklyWorkoutStatusRules.kt`, `TrainingConsistencyCalculator.kt`, `WorkoutMilestoneRules.kt` | Date rollover, weekly percentage, traffic-light and ring colour tests | Identified |
| PROG-01 | Strength, body measurements, optional progress photos | `BodyWeightEntryEntity.kt`, `BodyMeasurementEntity.kt`, `ProgressPhotoEntity.kt`, `ProgressPhotoStorage.kt`, `ProgressScreen.kt` | Storage, privacy, retention and progress calculation tests | Identified |
| NUT-01 | Nutrition targets, diary, calories and macros | `FoodLogEntity.kt`, `FoodLogRepository.kt`, `FoodNutritionCalculator.kt`, `DailyNutritionTotals.kt`, `NutritionScreen.kt` | Calculator, validation, diary CRUD and weekly summary tests | Identified |
| NUT-02 | Meal information, photographs and optional logging | `MealSuggestionCatalog.kt`, `MealPhotoMatchResolver.kt`, `FoodPhotoStorage.kt`, nutrition assets | Asset/hash, photo cleanup, offline and source-confirmation tests | Identified |
| NUT-03 | Hydration tracking | `HydrationEntryEntity.kt`, `HydrationEntryRules.kt` | Hydration rules and persistence tests | Identified |
| COACH-01 | Yo! Coach identity and contextual coaching | `CoachScreen.kt`, `CoachConversationService.kt`, `CoachPromptBuilder.kt`, `CoachLocalContextRepository.kt` | Context policy, prompt, conversation and privacy tests | Identified |
| COACH-02 | On-device Gemini Nano when supported | `OnDeviceGeminiNanoCoachAiProvider.kt` | Device capability detection, unsupported-device fallback tests | Identified |
| COACH-03 | Selectable providers, ordering and automatic fallback | `AiProviderCatalog.kt`, `AiProviderRoutingPolicy.kt`, `MultiProviderCoachAiProvider.kt`, `AiConnectionPreferences.kt` | Routing, quota, timeout, invalid credential and fallback tests | Identified |
| COACH-04 | Consent checked before every external provider request | `CoachSharingPreferences.kt`, `CoachContextPolicy.kt`, `CoachConversationService.kt`, `CoachResponseRules.kt` | Consent revocation race and per-request gate tests; compare consent-fix branch | Identified |
| COACH-05 | Secure credential storage and paid-use approval | `AiCredentialStore.kt`, `AiConnectionPreferences.kt` | At-rest storage review, redaction, paid-use deny/allow tests | Identified |
| HEALTH-01 | Health Connect / Samsung Health steps only | `HealthConnectStepsRepository.kt`, `HealthConnectStepRules.kt`, `HealthConnectStepsCard.kt`, `HealthConnectRationaleActivity.kt` | Permission grant/deny/revoke, unavailable provider and foreground refresh tests | Identified |
| AUTH-01 | Firebase and Google sign-in | `GoogleSignInManager.kt`, profile account UI; main contains Firebase config/rules and SDK commits | Auth success/cancel/sign-out tests; config and OAuth SHA-1 validation | Identified |
| AUTH-02 | No implicit cloud upload on sign-in | Local repositories and explicit account/consent layers | Network interception and data-flow audit proving local-only default | Identified |
| DATA-01 | Local-first Room database and offline operation | `YoCoachDatabase.kt`, entities, DAOs, repositories, `DatabaseProvider.kt` | Repository offline tests and complete migration path tests | Identified |
| DATA-02 | Database migrations and schema integrity | `TrainingMigrations.kt`, schema snapshots 7/9/10 | Migration tests from every supported historical schema to current | Identified |
| BACKUP-01 | Export, restore, integrity, validation and rollback | `BackupExport.kt`, `BackupRestore.kt`, `BackupRestoreRulesTest.kt` | Corrupt archive, insufficient storage, interrupted restore, rollback and round-trip tests; compare draft branch | Identified |
| BACKUP-02 | Food/progress photographs included where supported | `FoodPhotoStorage.kt`, `ProgressPhotoStorage.kt`, backup implementation | Export/restore media references and missing-file handling tests | Identified |
| PRIV-01 | Data deletion, privacy and sensitive logging | `LocalDataWiper.kt`, `PrivacyPolicyCard.kt`, `docs/PRIVACY_POLICY.md` | Deletion completeness, log redaction and consent tests | Identified |
| CI-01 | Unit tests, lint and debug/instrumentation compilation | `.github/workflows/android-ci.yml`, `app/src/test/`, `app/src/androidTest/` | Successful workflow run with retained logs/artifacts | Identified |
| CI-02 | Emulator instrumentation and failure diagnostics | CI workflow, `docs/CI_FAILURE_TRIAGE.md` | Emulator boot, connected tests, failure history and artifact review | Identified |
| REL-01 | Signed release APK/AAB, manual release only | `.github/workflows/android-release.yml`, release config | Secret presence, signed artifact verification and reproducible release run | Identified |
| DOC-01 | Architecture, external configuration and device guide | `docs/ARCHITECTURE.md`, `docs/EXTERNAL_CONFIGURATION.md`, `docs/DEVICE_TEST_CHECKLIST.md`, `docs/FINAL_VERIFICATION_PLAN.md` | Cross-check docs against shipped code and external prerequisites | Identified |

## Initial integration risks and required decisions

1. **Main-branch preservation:** the main branch has six commits beyond the integration base, including `app/google-services.json`, Firebase plugin/dependencies, `firebase.json`, `firestore.rules` and a training-screen implementation. These must be reviewed and selectively integrated without downgrading the richer Compose application.
2. **History divergence:** several workstreams have unrelated or diverged histories. Do not merge entire branches blindly; compare and integrate by file/feature with migration and test review.
3. **Room schema:** current integration has schema snapshots 7, 9 and 10. AI work adds schema 11. Establish the actual current database version and migration chain before adopting schema 11.
4. **Backup/restore overlap:** current integration, offline-safety and draft backup branches contain different implementations. Select only after archive format, transactionality, media handling, rollback and tests are compared.
5. **AI consent overlap:** phase-5, coach-consent and coach-safety branches overlap. Verify the final external-request gate in the selected implementation, not merely the UI preference.
6. **Training-screen overlap:** main's training screen is an alternative implementation; retain the richer existing programme/session/set workflows and transplant only missing improvements.
7. **Verification evidence:** previous reports of passing tests are historical baselines, not proof for this commit. Record exact commit SHA and workflow run for each test result.
8. **External release dependencies:** Firebase/OAuth setup, privacy URL, signing secrets and Play Console declarations require owner configuration/verification. No secrets are to be committed.

## Verification history

| Date | Commit / scope | Result | Evidence |
|---|---|---|---|
| 2026-12-17 | Integration baseline `87fba4d` | Gradle script repair committed; full Android build not yet evidenced | Commit history; build verification pending |
| 2026-12-17 | Historical combined-validation branch | 40/42 instrumentation baseline previously reported, not re-run on this candidate | Historical note only; unverified baseline |

## Change log

- 2026-12-17: Created initial feature-preservation register from repository tree, branch inventory and requirement mapping. All statuses deliberately remain **Identified** pending candidate-specific verification.


## Integration decisions and implementation updates (2026-12-17)

### Selected and integrated work

- Selected the visual implementation from `work/yo-coach-gold-category-colours-progress-ring` and integrated its weekly tracker, local plan preferences, red-to-green HSV progress ring, category accent palette and corresponding tests. Integration commit: `e60fcae5305f51fa30a4f45538c36da89675fa9a`.
- Added a shared 14+ age eligibility policy and enforced an adult-only gate for external AI providers. Under-18 profiles may use supported on-device Gemini Nano only. Unit tests cover the age boundaries and allowed provider set.
- Added a per-provider consent gate that rechecks message consent, adult eligibility and paid-use approval immediately before each external API attempt, including fallback. Permission revocation is surfaced as a blocked-sharing result rather than a generic provider failure.
- Selectively integrated Firebase Android client configuration, the Google Services plugin version, Firebase CLI config and owner-scoped Firestore rules from the main branch. The simpler main-branch training screen and stub navigation were deliberately not transplanted over the richer integration implementation.
- Historical correction: the earlier statement that restore accepted profiles aged 14+ is superseded and incorrect for the current candidate. ZIP export is restricted to completed adult profiles (18+), and restore is disabled for every profile. Planned workout dates are included in the export payload.
- Repaired a malformed trailing boolean operator in CoachLocalContextRepository and removed stale sleep wording from the recovery sharing category.
- Added a dashboard repository instrumentation test and unit tests for age policy, consent gating and red-to-green progress colour.

### Updated implementation locations

| ID | Current implementation evidence | Status |
|---|---|---|
| CORE-02 | `ui/theme/Theme.kt` (`YoCoachCategoryColors`), `MainActivity.kt`, `ui/home/ProgressRingColor.kt` | Integrated |
| AGE-01 | `domain/onboarding/OnboardingRules.kt`, `domain/eligibility/AgeEligibility.kt`, `ui/onboarding/OnboardingScreen.kt` | Integrated |
| TRAIN-07 | `domain/training/WeeklyWorkoutTracker.kt`, `ui/home/WeeklyWorkoutTrackerCard.kt`, `data/settings/WeeklyWorkoutPlanPreferences.kt` | Integrated |
| DASH-01 | `MainActivity.kt`, `ui/home/WeeklyWorkoutTrackerCard.kt`, `ProgressRingColor.kt` | Integrated |
| COACH-03 | `domain/coach/MultiProviderCoachAiProvider.kt`, `domain/eligibility/AgeEligibility.kt`, `ui/coach/CoachScreen.kt` | Integrated |
| COACH-04 | `domain/coach/CoachConversationService.kt`, `domain/coach/ConsentGatedCoachAiProvider.kt`, `ui/coach/CoachScreen.kt` | Integrated |
| AUTH-01 | `data/auth/GoogleSignInManager.kt`, `ui/profile/GoogleAccountCard.kt`, `app/google-services.json`, `firebase.json`, `firestore.rules` | Integrated; OAuth setup blocked on owner |
| BACKUP-01 | `data/local/BackupExport.kt`, `data/local/BackupRestore.kt` | Integrated; end-to-end verification pending |
| BACKUP-02 | `BackupExport.kt`, `BackupRestore.kt`, `FoodPhotoStorage.kt`, `ProgressPhotoStorage.kt` | Integrated; media round-trip verification pending |

### Migration and verification findings

- Room database version is 13 and the production migration chain contains 1→2 through 12→13. The version 12→13 migration clears legacy `sleepHours` values; the nullable column remains only for schema compatibility and is not populated by current UI or Coach context.
- Committed Room schema snapshots currently include versions 7, 9 and 10. The phase-5 branch contains version 11, but snapshots 12 and 13 are not yet committed. Generate the authoritative snapshots through Room/KSP during the build; never hand-author them.
- Current backup implementation is preferred over the draft backup branch because it includes both food and progress photos, SHA-256 manifests, staging migration and rollback handling. The draft branch is retained unchanged as a historical reference.
- The latest complete test result must be attached to the exact current candidate commit. The statuses above mean implementation is integrated, not yet verified.

