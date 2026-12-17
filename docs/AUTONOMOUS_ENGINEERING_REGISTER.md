# Yo! Coach autonomous engineering register

Review started: 2026-12-17  
Working branch: `work/autonomous-engineering-2026-12-17`  
Baseline branch: `work/yo-coach-full-integration`  
Repository: `shoaib18590-spec/yo-coach-android`

## Operating rules

- This branch is the working integration candidate. Do not develop the product on the starter-only `main` branch.
- Preserve the existing `work/yo-coach-full-integration` baseline and keep changes on this branch until reviewed.
- Never mark a feature VERIFIED without an observable test result.
- Do not merge to `main`, publish a release, enable Firebase billing, or expose secrets as part of autonomous work.
- Keep local-first behaviour. Cloud synchronisation must be explicitly enabled by the user after a clear privacy explanation.
- Record every significant failure, root cause, fix and regression result.

## Verified repository baseline

The repository is accessible and writable. The default branch is `main`, but it is a much smaller starter scaffold. The most complete reviewed application source is on `work/yo-coach-full-integration`, which is 132 commits ahead of `integration/phases-1-to-4-system-test` and includes the Phase 1–5 application work, local persistence, AI provider abstractions, backup export and Health Connect step reading.

The selected baseline has:
- Kotlin, Jetpack Compose and Material 3.
- Room-backed local-first data.
- Home, Train, Nutrition, Progress, Profile and Coach navigation.
- Food diary, food catalogue, hydration, meal suggestions and on-device food classification.
- Multiple programmes and independent workout sessions.
- Progress history, profile preferences, reminders and deterministic progression guardrails.
- Samsung Health step reading through Health Connect, filtered to Samsung Health's data origin.
- Gemini Nano and direct user-key AI provider abstractions, with local credential encryption and explicit sharing controls.
- Manual ZIP backup export, but no in-app restore.

The baseline README still identifies these as unfinished or not fully verified:
- Wider exercise illustration coverage.
- More complete workout-history and strength-performance summaries.
- Further recovery/readiness and shift-aware coaching refinement.
- Conversational AI integration and provider/device compatibility verification.
- Backup restore.
- Optional integrations.

## Critical findings and blockers

| ID | Priority | Finding | Status | Required action |
|---|---|---|---|---|
| BASE-001 | Critical | The default `main` branch is not the most complete application baseline. | VERIFIED | Continue on this dedicated work branch; do not replace the starter branch with partial files. |
| AGE-001 | Critical | The product requirement is minimum age 14, but the selected baseline onboarding rules and copy currently block users under 18. | FAILED | Update validation, UI copy, tests and age-related safeguarding design to the approved 14+ requirement. |
| AUTH-001 | High | Firebase Authentication and Firestore are not yet integrated into the full application branch. | NOT STARTED | Add compatible SDKs, implement Credential Manager Google sign-in, account state and tests. |
| AUTH-002 | High | Google provider is enabled in the user's Firebase console, but the latest OAuth configuration has not been downloaded. | BLOCKED | Generate the debug signing SHA-1 from the actual build environment; user must register it and download the refreshed app configuration. |
| AUTH-003 | High | The old Firebase configuration committed on `main` has an empty OAuth client list and must not be treated as the final Google sign-in configuration. | VERIFIED | Do not copy it into this branch as a completed Google sign-in setup. |
| DATA-001 | High | Firestore database and owner-scoped rules were created by the user, but live app access has not been tested. | IMPLEMENTED / UNVERIFIED | Add rules tests and authenticated/unauthenticated data-access tests before enabling sync. |
| DATA-002 | High | Cloud sync is not implemented in the local-first application baseline. | NOT STARTED | Design explicit opt-in sync, stable IDs, per-user paths, conflict policy, retries and deletion semantics. |
| BACKUP-001 | High | ZIP export exists but in-app restore does not. | IMPLEMENTED / PARTIAL | Implement validated restore with archive limits, path traversal protection, hashes, Room integrity checks and rollback. |
| HEALTH-001 | High | Samsung Health steps are read through Health Connect, but no fresh Samsung-device test has been run for this branch. | IMPLEMENTED / UNVERIFIED | Verify permissions, source sharing, zero/stale records, revocation, day rollover and provider unavailable states. |
| AI-001 | High | AI provider abstractions and Gemini Nano code exist, but real provider/device requests and fallback are not verified end-to-end. | IMPLEMENTED / UNVERIFIED | Audit provider contracts, consent re-check, device support, quotas, error mapping and user-approved fallback. |
| RELEASE-001 | Critical | Current baseline targets API 35; release review identified API 36 migration as required for Google Play submissions after 31 August 2026. | BLOCKED | Migrate target SDK to 36 and test behaviour changes before release. |
| RELEASE-002 | High | Release signing, privacy policy, Play declarations and final branded binary assets are not release-verified. | NOT STARTED | Prepare safe release checklist; request owner-controlled signing and publication inputs only at handover. |
| CI-001 | High | Existing historical evidence documents 117 passing unit tests, lint with zero errors and 17 warnings, and successful debug APK compilation on integration commit `9d43de867ca1479fb4fdc59aba95ffdbc47fd3e7`; emulator provisioning failed before ADB registered a device. | HISTORICAL EVIDENCE | Do not represent this as a fresh run on the current candidate. |
| CI-002 | High | PR #13 adds test isolation and emulator diagnostics, but its own description says no fresh build, lint, unit-test or emulator run has been started. | BLOCKED | Integrate the improvements into the selected candidate and run a fresh pipeline. |

## Existing branch and pull-request topology

- PR #5 is a draft Phase 1–4 integration verification branch.
- PR #6 is a separate draft Phase 5 AI branch.
- PRs #7–#10 contain additional fixes and emulator investigation.
- PR #13 is a draft CI isolation / release-readiness branch based on the Phase 1–4 integration branch, not on the more advanced full-integration branch.
- The full-integration branch contains later code than the Phase 1–4 branch. Do not merge PR #13 wholesale without reconciling its ancestry and checking for regressions.

## Verification evidence rules

For every task, record:
- Exact branch and commit.
- Files changed.
- Test command or procedure.
- Actual exit status.
- Test counts and failures.
- Relevant artifact or log reference.
- Whether verification was local, CI, emulator or physical-device.

The statuses IMPLEMENTED, TESTED and VERIFIED are distinct. A code review or source inspection alone cannot prove runtime behaviour.

## Next execution order

1. Correct the 14+ onboarding mismatch and add regression tests.
2. Reconcile CI isolation and emulator diagnostics onto this full-integration candidate.
3. Add Firebase Gradle integration and Google Credential Manager sign-in without breaking Room/local-first operation.
4. Generate the debug SHA-1 through CI and prepare the one required Firebase owner action.
5. Implement explicit opt-in Firestore sync and test user data isolation.
6. Complete backup restore.
7. Verify Health Connect and Samsung Health flows.
8. Audit and verify AI provider safety, consent, compatibility and fallback.
9. Migrate and verify API 36, release configuration and privacy requirements.
10. Run the full three-gate component, integration and release verification programme.

## Current honest status

This document is the initial source-based baseline. No fresh Android build, lint, unit-test, instrumentation or emulator run has been performed as part of this audit yet. No feature in this register is promoted to VERIFIED solely because it exists in source code.
