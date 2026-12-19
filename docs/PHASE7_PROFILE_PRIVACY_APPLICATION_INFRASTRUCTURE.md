# Phase 7 — Profile, Privacy and Application Infrastructure

**Status:** COMPLETE — implementation/source close-out only  
**Repository:** `shoaib18590-spec/yo-coach-android`  
**Branch:** `work/device-trial-feedback-2026-12-18`  
**Starting HEAD:** `155296b067a1a9aa9a0e5fe2237a9338104943e2`  
**Verification:** NOT PERFORMED. Verification remains reserved for Phase 9.

## Scope authority and recovered requirements

The ten-phase checklist names Phase 7 as **Profile, privacy and application infrastructure**, but does not enumerate its individual acceptance criteria. The detailed Phase 7 list was recovered from the previously agreed Master Completion Roadmap discussion and reconciled against the repository's `PRIVACY_AND_SAFEGUARDING_REQUIREMENTS.md`, `PRIVACY_POLICY.md`, `SECURITY_PRIVACY_REVIEW.md`, `DEVELOPMENT_STATUS.md`, and the actual source tree.

The 15 confirmed requirements carried into this phase are:

1. Onboarding.
2. Age restrictions and youth safeguards.
3. Profile settings.
4. Work schedule settings.
5. Health Connect integration.
6. Samsung Health step integration.
7. Notifications.
8. Reminder scheduling.
9. Google Sign-In and configuration.
10. Local data persistence.
11. Backup export and restore.
12. Personal-data reset and deletion.
13. Privacy and consent controls.
14. No automatic cloud backup.
15. No sleep tracking.

This close-out does not claim that owner-side configuration or legal review has been completed. The detailed phase list was not present as a standalone checklist in the repository; its recovered source and limitations are documented here.

## Requirement-by-requirement implementation register

| # | Original Phase 7 requirement | Existing implementation audited | Gap found / change made | Persistence and integration | Status |
|---:|---|---|---|---|---|
| 1 | Onboarding | `OnboardingScreen.kt`, `OnboardingRules.kt`, `MainActivity.kt`. Three-step setup captures age, height where eligible, units, goals, training location, weekly target, health screening and optional nutrition targets. | No foundational onboarding rewrite required. Existing age and profile safeguards retained. | Profile values and onboarding-complete flag persist in private SharedPreferences; tracking remains local/offline. | COMPLETE |
| 2 | Age restrictions and youth safeguards | `AgeEligibility.kt`, `AdultAgeGate.kt`, `OnboardingScreen.kt`, `Under18PrivacyGuard.kt`, `MainActivity.kt`. Minimum age is 14; ages 14–17 require a recorded guardian review acknowledgement; adult body/nutrition fields and external AI are restricted. | Profile allowed an existing adult to change their age into the 14–17 band without a fresh guardian-review acknowledgement. Added a Profile acknowledgement checkbox and save gate, reset the acknowledgement when a youth age is changed, and added a regression-test source case. Under-18 guard now synchronously clears any Firebase Authentication session as well as existing AI safeguards. | Age and acknowledgement remain in local profile preferences. The existing MainActivity startup guard also clears Firebase session and Credential Manager state for youth mode. | COMPLETE — acknowledgement is self-attestation, not verified parental identity or legal consent |
| 3 | Profile settings | `ProfileScreen.kt`, `ProfilePreferences.kt`, `UnitConversions.kt`, profile feature editors. Supports personal details, units, goals, body goals, targets, training preferences, recovery preferences, notifications and local save/unsaved-change handling. | No further data model changes required. | SharedPreferences for profile preferences; Room for personal records. Canonical body weight/height measurements remain stored in kg/cm with display conversion. | COMPLETE |
| 4 | Work schedule settings | `ProfileScreen.kt`, `WorkContextRules.kt`, `CoachLocalContextRepository.kt`, `CoachContextSummaryFormatter.kt`. Optional work situation, shift pattern, availability, next shift and shift times are supported. | No missing implementation identified. Work schedule is optional and not assumed. Youth safeguards remove these fields. | Local profile preferences; bounded work context is only shared through existing explicit Coach consent. | COMPLETE |
| 5 | Health Connect integration | `HealthConnectStepsRepository.kt`, `HealthConnectStepsCard.kt`, `HealthConnectRationaleActivity.kt`, `AndroidManifest.xml`. Requests read permission for steps only, checks availability and permission, refreshes on app resume and handles revoked access/errors. | No source gap identified. Runtime grant/deny/revoke acceptance remains a Phase 9/10 activity. | Read-only Health Connect API; local last-sync timestamp stored in `yo_coach_health_sync`. No health records are written. | COMPLETE — runtime verification deferred |
| 6 | Samsung Health step integration | `HealthConnectStepRules.kt`, `HealthConnectStepsRepository.kt`, `HealthConnectStepsCard.kt`. Aggregate query is filtered to Samsung Health package `com.sec.android.app.shealth` and the current local-day range. | No source gap identified. Samsung Health must be configured by the user to share steps with Health Connect. | Read-only source-filtered aggregate; local display and sync timestamp only. No sleep, heart-rate, location, route or exercise data permission. | COMPLETE — device acceptance deferred |
| 7 | Notifications | `ProfileScreen.kt`, `CoachReminderScheduler.kt`, `AndroidManifest.xml`. Workout, nutrition and recovery reminders default off and are user-controlled. Android 13+ notification permission is requested only when enabled; denial is surfaced without blocking the app. | No source gap identified. | Local profile preferences; notification permission is managed by Android. | COMPLETE |
| 8 | Reminder scheduling | `CoachReminderScheduler.kt`, `ReminderTime.kt`, `ReminderTimeParserTest.kt`. Validates 24-hour times, schedules one-shot local wall-clock alarms, recalculates after delivery, boot, system-time and timezone changes, and cancels disabled reminders. | No source gap identified. DST-safe next-local-occurrence logic is already present. | AlarmManager/PendingIntent plus local profile preferences. Reminders are not cloud scheduled. | COMPLETE — runtime delivery deferred |
| 9 | Google Sign-In and configuration | `GoogleSignInManager.kt`, `GoogleAccountCard.kt`, `app/build.gradle.kts`, `app/google-services.json`. Credential Manager and Firebase Authentication support optional adult-only sign-in and sign-out. | Added explicit **Delete Yo! Coach account** workflow: the user confirms intent, selects the same Google account, the app verifies matching email, reauthenticates, then calls Firebase Auth account deletion. Added shared account eligibility/same-account rules and regression-test source. Sign-out failures are now surfaced rather than silently reported as success. Youth mode clears an existing Firebase session. | Firebase Authentication only. No Firestore personal-record repository or automatic user-data sync is enabled. Deleting the Firebase account leaves local app records intact; the separate local-data deletion action remains available. | COMPLETE — Firebase project/OAuth Web client ID/signing fingerprints remain owner configuration dependencies |
| 10 | Local data persistence | `YoCoachDatabase.kt`, `DatabaseProvider.kt`, Room DAOs/entities, `ProfilePreferences.kt`, private photo storage. Core tracking is Room/SharedPreferences/app-private storage and designed for offline use. | No broad persistence changes justified by this phase. Existing migration chain and local-first boundary retained. | Room database with explicit migrations; private internal media directories; local profile and feature preferences. | COMPLETE |
| 11 | Backup export and restore | `BackupExport.kt`, `BackupRestore.kt`, `ProfileScreen.kt`, `backup_rules.xml`, `data_extraction_rules.xml`. Export creates a user-initiated, adult-only versioned ZIP containing a consistent database snapshot, referenced photos and allow-listed preferences; credentials/Keystore secrets are excluded. Restore source validates archive limits, entry allow-list, paths, hashes, database integrity/foreign keys, migrations and rollback. | No restore activation in this phase. Restore is intentionally disabled for all profiles until separate approval and Phase 9 recovery verification; the UI clearly states this. The ZIP is not encrypted and the UI/privacy notice discloses that limitation. | User-selected document destination; temporary staging in private cache; Android cloud/device backup remains excluded. | IMPLEMENTED IN SOURCE; RESTORE WORKFLOW HELD DISABLED pending Phase 9 verification |
| 12 | Personal-data reset and deletion | `PersonalDataResetRepository.kt`, `PersonalDataResetDao.kt`, `FoodPhotoStorage.kt`, `ProgressPhotoStorage.kt`, `AiCredentialStore.kt`, `ProfileScreen.kt`. Explicit confirmation precedes deletion; database records are removed transactionally, private media and settings/credentials/reminders are cleaned, sign-in is cleared and partial failures are reported. | No missing local reset operation identified. Google account deletion is now a separate, explicit lifecycle action rather than being conflated with local-data deletion. | Room transaction plus cleanup of private media, preferences, credentials/Keystore, reminder alarms and app-owned temporary backup files. Exported archives remain outside app control. | COMPLETE |
| 13 | Privacy and consent controls | `PRIVACY_AND_SAFEGUARDING_REQUIREMENTS.md`, `PRIVACY_POLICY.md`, `SECURITY_PRIVACY_REVIEW.md`, `PrivacyPolicyCard.kt`, `CoachSharingPreferences.kt`, `Under18PrivacyGuard.kt`, `GoogleAccountCard.kt`. Local-first disclosure, configurable HTTPS privacy-policy entry, granular AI consent and youth restrictions are present. | Updated the privacy notice to describe Firebase account deletion, reauthentication and the distinction between deleting the sign-in account and deleting local records. Updated security and engineering requirements to record the account lifecycle and fresh youth-transition acknowledgement. | Consent and policy URL are locally/configuration controlled. No cloud record sync is enabled. | COMPLETE for app source; public notice and legal review remain owner-side blockers |
| 14 | No automatic cloud backup | `AndroidManifest.xml`, `backup_rules.xml`, `data_extraction_rules.xml`. Application declares `allowBackup=false` and explicitly excludes app-private data from cloud and device-transfer extraction. | No gap identified. | Android system backup exclusions; only manual user-initiated ZIP export is offered. | COMPLETE |
| 15 | No sleep tracking | `PRIVACY_AND_SAFEGUARDING_REQUIREMENTS.md`, `PRIVACY_POLICY.md`, recovery UI/context source, `YoCoachDatabase.kt` migrations. No sleep permission or active sleep tracking UI/data flow exists. Legacy nullable `sleepHours` schema field is retained only for migration compatibility and is cleared by the registered migration. | No sleep feature introduced. | No sleep data is collected; legacy stored values are cleared by migration. | COMPLETE |

## Phase 7 source changes

1. **Account deletion with recent reauthentication**
   - Added `GoogleSignInManager.deleteAccount`.
   - Requires a completed adult profile and a currently signed-in Firebase user.
   - Requests a fresh Google credential, checks that it matches the existing Firebase user's email, reauthenticates the same user and only then deletes the Firebase Authentication account.
   - Clears the Firebase session and Credential Manager state after successful deletion.
   - UI confirmation explicitly distinguishes the Yo! Coach Firebase sign-in account from the user's Google Account and explains that local fitness data remains on-device.
   - The app currently has no Firestore personal-record repository or automatic upload, so there are no app-managed cloud fitness records to delete.

2. **Youth account and profile transition safeguards**
   - The under-18 privacy guard now clears an existing Firebase Authentication session.
   - Changing an existing Profile age to 14–17 resets the prior acknowledgement and requires a fresh parent/guardian review acknowledgement before save.
   - The acknowledgement is accurately described as self-attestation, not identity verification or independently verified parental consent.

3. **Account lifecycle rules and regression source**
   - Added `AccountLifecycleRules` to centralise adult-profile eligibility and exact Google-account matching.
   - Added unit-test source for adult account eligibility and same-account reauthentication.
   - Added a profile age-transition safeguard regression-test source case.
   - No tests were run.

4. **Sign-out feedback**
   - Google sign-out errors are no longer swallowed or reported as success when the Firebase/Credential Manager operation fails.

## Files changed in Phase 7

- `app/src/main/java/com/yocoach/android/data/auth/GoogleSignInManager.kt`
- `app/src/main/java/com/yocoach/android/data/settings/Under18PrivacyGuard.kt`
- `app/src/main/java/com/yocoach/android/ui/profile/ProfileScreen.kt`
- `app/src/main/java/com/yocoach/android/ui/profile/GoogleAccountCard.kt`
- `app/src/main/java/com/yocoach/android/domain/auth/AccountLifecycleRules.kt` (new)
- `app/src/test/java/com/yocoach/android/domain/auth/AccountLifecycleRulesTest.kt` (new)
- `app/src/test/java/com/yocoach/android/domain/onboarding/OnboardingRulesTest.kt`
- `docs/PRIVACY_POLICY.md`
- `docs/PRIVACY_AND_SAFEGUARDING_REQUIREMENTS.md`
- `docs/SECURITY_PRIVACY_REVIEW.md`

## Existing functionality retained

- All Phases 1–6 source and documentation.
- Native Kotlin/Jetpack Compose app, six primary navigation tabs and existing near-black/gold design.
- Local-first Room database and migration chain.
- Existing onboarding, profile, work schedule, target and unit preferences.
- Health Connect read-only steps, Samsung Health origin filter and no sleep tracking.
- User-controlled reminders and notification permissions.
- Manual adult-only ZIP export; restore remains disabled pending Phase 9.
- Explicit local-data deletion and app-private media cleanup.
- Google Sign-In remains optional and does not enable Firestore sync or upload personal records.
- Under-18 safeguards and local-only operation.
- No automatic cloud backup.

## External configuration and release dependencies

- Firebase API key, app ID, project ID, OAuth Web client ID, Google provider enablement and debug/release SHA-1 signing fingerprints must be completed by the repository owner in Firebase/Google Cloud. These values cannot be invented or inferred from the source tree.
- The public privacy notice remains a draft with `[APP OWNER / DATA CONTROLLER NAME]` and `[APP OWNER PRIVACY EMAIL ADDRESS]` placeholders. The owner must supply a monitored contact, complete review and publish the notice at an HTTPS URL configured through `YOCOACH_PRIVACY_POLICY_URL`.
- UK GDPR, Data Protection Act 2018, Children's Code/age-appropriate design, lawful basis/special-category condition, retention, DPIA (if required), Health Connect and Google Play Health/Data Safety declarations require owner-side qualified review. This source close-out is not legal approval or a compliance claim.
- The 14–17 parent/guardian checkbox is self-attestation, not verified identity or legal consent.
- Firebase App Check is not evidenced. Before any future Firestore user-data feature, assess App Check, authentication enforcement, rules tests, data minimisation and owner-scoped deletion.
- Backup ZIP export is not encrypted. Restore stays disabled for every profile until Phase 9 verification and explicit release approval.
- Health Connect, notification delivery, Google Sign-In, account deletion and backup recovery have not been exercised on a physical device.
- OAuth credentials, signing keys and user-supplied provider credentials must not be committed or written to CI logs.

## Phase 7 commit register

| Commit | Change |
|---|---|
| `0657c246ba56bc9b73008bc25509471d49709048` | Add recent-authenticated Firebase account deletion |
| `527424cbc66179179798c0c5ff9417622047b0a4` | Clear Firebase session for youth profiles |
| `9975f7ca49b1ea759d7e0ca85b2053987ed2bdd3` | Require guardian review on youth profile age transition |
| `65ed3126fbea488e45936eb46a7b65810f6df8fc` | Correct profile age eligibility reference |
| `c02b7fcf5d01ded140c8b394713247efb2fd2d3c` | Add confirmed Google account deletion UI |
| `186bc656c6069c6398944ed8353f0bf3793e42ee` | Reset guardian acknowledgement when age changes to youth mode |
| `6943b1209d9ce522ff3d94fbfdb9845e721e80ed` | Add youth age-acknowledgement regression-test source |
| `9e63a056f481b04a4e6f5229d28865613eb143b4` | Centralise adult account lifecycle rules |
| `33f73275f390e2c1f47c70c87830c4a8c6af5917` | Apply shared account lifecycle rules to Firebase auth |
| `59c6114feaaaff76e6a3ff5402143e3ff971cddf` | Add account lifecycle regression-test source |
| `8d27cfc97304198516f56b85308c48b8ad10cbae` | Remove obsolete age eligibility import |
| `312e564c9f93a72894d22f2b90b777930b25c2e3` | Apply adult account gate to deletion flow |
| `227600bba0d0c5c917fd820571541b99508442ba` | Tidy account status messaging |
| `1927d5464fe9b6b0d7f7486c57e4fef15a74cc3c` | Record account lifecycle and youth safeguards in security review |
| `fa85fb90de0cc20f3075291670e80dac68f666e7` | Explain Google account deletion and local-data separation |
| `848c51b3d2187a620eee9c39fe24ada7443b4cb3` | Record account lifecycle implementation boundaries |
| `83e11a8d091328fe8e4baf6b1c07e46a163b9724` | Record youth profile transition safeguard requirements |
| `479ec83377ebb19cee72ff4f736afe68067c1a64` | Date the updated privacy notice |
| `faa48c15ff1f984f958e4fe0689dc87c0a6d5089` | Create Phase 7 requirement-by-requirement close-out |
| `f2452575cd6653cecb3001b4bf053fb445cefb3b` | Record Phase 7 completion in progress tracker |
| `6a99da9d964acb938b5a3bc05b5c11cbe58edd13` | Mark Phase 7 complete in master checklist |
| `22fcde7393287c758370fdabf3a7ae907b973c1f` | Advance permanent checkpoint to Phase 8 |
| `d9f72054b0a458328ea8159aff04d030c98a06b4` | Record Phase 7 development status |
| `1b8226cb2dcd02f79f1b86e7d8f3e31a12f59840` | Update README to Phase 7 checkpoint |
| `39eebc3f98d896c6b15d611814ab263145ff895b` | Tidy remaining roadmap phase status |
| `36a73337ff25119b5a5056d035075f2c0b76e5c6` | Complete Phase 7 commit register |

## Verification statement

**No verification runs were started during Phase 7.** No Gradle build, Kotlin compilation, unit test, instrumentation test, lint, emulator session, APK/AAB generation, APK installation, GitHub Actions workflow or CI run was started. Test source was added/updated only. Phase 9 remains the designated verification phase; Phase 10 remains physical-device acceptance and release.

---

**Phase 7 implementation/source close-out: COMPLETE. Phases 1–7: 70% implementation progress. Phases 8–10: NOT STARTED.**
