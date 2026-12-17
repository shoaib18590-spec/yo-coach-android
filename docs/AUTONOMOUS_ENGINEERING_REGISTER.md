# Yo! Coach autonomous engineering register

Review date: 2026-12-17  
Active branch: `work/autonomous-engineering-phase2-2026-12-17`  
Parent engineering branch: `work/autonomous-engineering-2026-12-17`  
Baseline branch: `work/yo-coach-full-integration`  
Repository: `shoaib18590-spec/yo-coach-android`

## Operating rules

- Keep all product work on the dedicated engineering branch. The default `main` branch is a smaller starter scaffold, not the verified full application baseline.
- Preserve the full-integration baseline and do not merge to `main` until the complete release gates pass.
- Never mark a feature VERIFIED without observable test evidence.
- Keep local-first behaviour. Cloud synchronisation must remain disabled until it has explicit opt-in, a clear privacy explanation and tested deletion/restore semantics.
- Never enable Firebase Blaze, paid services or billing without explicit owner approval.
- Do not commit API keys, service credentials, private signing keys or personal health data.
- The product minimum age is 14. Users aged 14–17 remain local-only and cannot use external AI or Firebase account features until age-appropriate safeguards are implemented.
- Do not collect, display or send sleep data. The product requirement excludes sleep tracking.

## Repository baseline

The most complete existing application source is `work/yo-coach-full-integration`. It includes the Phase 1–5 application work, local persistence, nutrition workflows, multiple workout programmes, AI provider abstractions, manual backup export and Health Connect step reading.

The selected application architecture includes:
- Kotlin, Jetpack Compose and Material 3.
- Room-backed local-first persistence.
- Home, Train, Nutrition, Progress, Profile and Coach navigation.
- Food diary, food catalogue, hydration, meal suggestions and on-device food classification.
- Multiple active programmes and independent workout sessions.
- Set-by-set workout logging and rest timer.
- Weight and measurement history.
- Samsung Health step reading through Health Connect, filtered to Samsung Health's data origin.
- AI provider abstractions, Gemini Nano/on-device path and user-key provider setup.
- Manual ZIP backup export, but no in-app restore.

## Verified Firebase owner actions

The user created Firebase project `yo-coach-19a53` on the Spark plan, registered Android package `com.yocoach.android`, created Standard Cloud Firestore in `europe-west2` (London), enabled the Google provider and published owner-scoped Firestore rules.

The current repository configuration file is the initial Firebase Android configuration. Its OAuth client list is empty. Google sign-in cannot be considered live until the stable debug SHA-1 is registered in Firebase and the refreshed `google-services.json` is added.

The Firestore SDK and Firebase Authentication dependencies are integrated in the engineering branch. Cloud record synchronisation is not implemented and remains disabled.

## Current engineering work

| ID | Priority | Area | Status | Evidence / next action |
|---|---|---|---|---|
| BASE-001 | Critical | Repository selection | VERIFIED | Work continues on the full-integration lineage, not starter-only `main`. |
| AGE-001 | Critical | Minimum age 14 | IMPLEMENTED / NEEDS RETEST | Onboarding rules, copy and tests were updated; minors are restricted from Firebase and external AI features. Rerun tests on phase-2 branch. |
| AUTH-001 | High | Firebase SDK and Google sign-in | IMPLEMENTED / BLOCKED ON OAUTH | Firebase Auth, Credential Manager, Google ID and Firestore SDK are integrated. Requires stable SHA-1 registration and refreshed config before live sign-in can be tested. |
| AUTH-002 | High | Stable debug signing identity | IMPLEMENTED / NOT VERIFIED | CI now caches a development-only debug keystore and writes SHA-1/SHA-256 signing report. Next CI run must verify the fingerprint output. It is not a release key. |
| DATA-001 | High | Firestore security rules | USER-PUBLISHED / APP TEST PENDING | Owner-scoped rules were published by the user. Add emulator rules tests and authenticated/unauthenticated access checks. |
| DATA-002 | High | Optional cloud sync | NOT STARTED | Keep off by default. Design explicit consent, data categories, conflict handling, retries, deletion and restore before implementation. |
| BACKUP-001 | High | Local backup restore | NOT STARTED | Manual ZIP export exists. Implement bounded archive validation, path traversal protection, hash verification, Room integrity checks and rollback. |
| HEALTH-001 | High | Samsung Health / Health Connect | IMPLEMENTED / DEVICE TEST PENDING | Step reader exists. Verify permission grant/revocation, Samsung data origin, empty/stale records, day rollover and device behaviour on the user's phone. |
| AI-001 | High | AI provider architecture | IMPLEMENTED / END-TO-END TEST PENDING | Audit provider contracts, age gating, consent re-check, device availability, quotas, errors and user-approved fallback. |
| PRIV-001 | Critical | Sleep tracking exclusion | IMPLEMENTED / MIGRATION TEST PENDING | Removed sleep input and coach-context use; Room migration 11→12 clears legacy sleep-hour values. Verify schema generation and migration test. |
| DASH-001 | High | Weekly workout checklist | IMPLEMENTED / TEST PENDING | Added Mon–Sun plan toggles, completed/incomplete/missed/planned/rest states and weekly percentage calculation. Run unit and UI tests. |
| RELEASE-001 | Critical | Android API 36 | IMPLEMENTED / BUILD PENDING | Compile/target SDK set to 36. Run full compatibility and emulator checks. |
| RELEASE-002 | High | Optimized release bundle | IMPLEMENTED / BUILD PENDING | R8/resource shrinking enabled; CI now attempts `bundleRelease`. Inspect output size and fix any keep-rule issues. |
| RELEASE-003 | High | Branded launcher icon | BLOCKED ON ASSET | No approved Yo! Coach launcher icon was found in the current repository or Library search. Obtain the original approved PNG or owner approval to recreate it. |
| RELEASE-004 | High | Release signing and publication | NOT STARTED | Release signing key must be owner-controlled and separate from the CI debug key. No publication or billing changes without approval. |
| PRIV-002 | Critical | UK privacy and age safeguards | IN PROGRESS | Prepare privacy notice, consent model, data inventory, retention/deletion and age-appropriate design review before release. |
| ACCOUNT-001 | High | Account/data deletion | NOT STARTED | Implement recent-authentication handling and deletion of all user-owned records before Firebase account deletion. |
| ACH-001 | Medium | Achievements | NOT STARTED | Audit current UI and add milestone achievements only after core tracking and history are verified. |

## CI and failure history

### Run 50127316337 — parent branch, commit `7ab13cf`

- Unit tests: 164 passed, 1 failed.
- Failure: `CoachContextPolicyTest` supplied a conversation whose last message was from the assistant, contrary to the prompt builder's required latest-user-message contract.
- Fix: corrected the test fixture to end with a user message. The prompt-builder validation was not weakened.

### Run 50128629943 — parent branch, commit `e299807`

- Unit tests: 165/165 passed.
- Android lint: passed.
- Debug app and instrumentation APK compilation: passed.
- Emulator boot: successful; ADB device was visible before and after tests; disk capacity was healthy.
- Instrumentation: 32 tests executed, 4 UI tests failed because the app was launched in first-run onboarding/AI setup state. Navigation nodes such as Train and Nutrition were therefore absent. The generic touch-injection messages were symptoms of the missing UI nodes, not evidence of a broken touch driver.
- CI script defect: the emulator action executes its pre-launch script with `/usr/bin/sh`; `set -o pipefail` is not POSIX and caused the pre-launch diagnostic script to exit before writing its report.
- Kotlin compiler daemon IPC also failed transiently before compilation recovered.

### Corrective changes on phase-2 branch

- Added a custom instrumentation runner that seeds completed onboarding and AI setup before each test. This is required because Android Test Orchestrator clears app data between tests.
- Rewrote emulator pre-launch and test scripts to use POSIX shell constructs and direct log redirection, preserving the real Gradle exit code.
- Set Kotlin compiler execution to in-process on CI to avoid flaky daemon IPC.
- Added stable CI debug-keystore caching and SHA-1/SHA-256 reporting.
- Added an optimized release App Bundle build gate and Room schema artifact capture.

These corrective changes have not yet been verified by a fresh phase-2 CI run.

## Three release gates

1. **Component verification:** every feature has a passing focused test.
2. **System integration verification:** authentication/profile, programme/workout, workout/progress, Health Connect/dashboard and local persistence/sync paths work together.
3. **Release verification:** target API 36, optimized AAB, installation, authentication, Firestore security, workout completion, persistence, permission recovery and supported-device compatibility are verified.

A successful Kotlin compile or APK package is not proof of a working feature.

## Immediate next execution order

1. Run the phase-2 unit, lint, debug build, optimized release bundle and emulator pipeline.
2. Fix any Room 11→12 migration, dependency-upgrade, R8 or UI-test failures.
3. Generate and inspect the stable CI debug SHA-1/SHA-256.
4. Ask the user to register the SHA-1 in Firebase and download the refreshed `google-services.json`.
5. Verify Google sign-in and user-scoped Firestore access on the actual Android app.
6. Complete local backup restore and account/data deletion.
7. Complete Health Connect and Samsung Health physical-device verification.
8. Complete AI provider compatibility, consent, age gating and fallback verification.
9. Obtain the approved launcher icon and owner-controlled release signing configuration.
10. Complete privacy/safeguarding review and all three release gates.

## Honest status

The parent branch has passed unit tests, lint and debug APK compilation, but its emulator UI tests exposed a test-state setup defect. The phase-2 branch contains corrective changes and additional product work, but no phase-2 verification result is claimed yet. Google sign-in, Firestore runtime access, cloud sync, restore, account deletion, physical Health Connect behaviour and release signing remain unverified or incomplete.
