# Yo! Coach master engineering and verification plan

Date: 17 December 2026  
Branch: `prep/implementation-continuation`  
Status: **Planning and source-readiness only. Verification runs are not authorised.**

## 1. Purpose and operating rules

This document is the single control plan for bringing Phases 1–7 together, finding failures systematically, fixing root causes and deciding whether a release candidate is supported by evidence.

The objective is not to maximise a completion percentage. It is to establish, requirement by requirement, what exists, what is integrated, what has been tested, what evidence supports the result and what remains unsafe or unknown.

### Non-negotiable controls

1. Work on `prep/implementation-continuation`; do not merge to `main` as part of preparation.
2. Do not start, poll, cancel, restart or modify existing GitHub Actions runs during source preparation. Existing runs remain untouched.
3. Do not start builds, tests, lint, emulator/device sessions, APK generation or installation until the source-readiness review is complete and the user explicitly authorises the verification campaign.
4. Never describe source inspection or a written test as a passing runtime test.
5. Never fabricate Room schema exports, test output, screenshots, APKs, logs or coverage.
6. Every defect must have a stable ID, severity, owner/next action, evidence and retest status. Fix root causes, not symptoms.
7. A failed or skipped check stays visible. A green build is not proof that the app is safe, usable or release-ready.
8. Keep secrets, personal data, real health data and production credentials out of test logs and repository artifacts.

## 2. Better overall method: risk-led, evidence-driven, incremental verification

Use a requirements traceability matrix, a dependency map, a defect register and gated verification. This is stronger than one giant build because it separates implementation, integration, runtime correctness and release suitability.

### Work sequence

| Order | Work package | Exit condition |
|---|---|---|
| 0 | Preserve baseline and inventory | Branch and current commit recorded; existing Actions untouched; source tree and workflows inventoried |
| 1 | Requirements and architecture audit | Every agreed requirement mapped to code, data, permission, test and release status |
| 2 | Source gap closure | Critical/high source gaps fixed or explicitly blocked with rationale |
| 3 | Verification harness review | Test commands, environments, artifacts, schema handling and failure reporting are documented and reproducible |
| 4 | Build and static verification | Compilation, lint, dependency/configuration checks complete with captured logs |
| 5 | Data and component verification | Room migrations, catalogue seeding, storage, domain rules and screen-level tests pass |
| 6 | Cross-feature and lifecycle verification | Realistic user journeys and cross-feature invariants pass |
| 7 | Failure-injection and recovery | Permission denial, interruption, low storage, process death and provider failure behave safely |
| 8 | Device/accessibility verification | Supported Android/device matrix, accessibility and performance evidence captured |
| 9 | Release assessment | All release gates have evidence; unresolved blockers are clearly stated; release decision recorded |

Do not advance merely because a stage has been attempted. Advance only when its exit condition is met or the remaining gap is explicitly accepted as a blocker.

## 2A. Live source-audit findings (17 December 2026)

- Lifecycle collection: the Compose lifecycle-runtime dependency is already present. MainActivity dashboard flows and the Training, Nutrition, Progress and Coach screen flows have been moved from ordinary `collectAsState` to `collectAsStateWithLifecycle`. Home/Training minute polling remains bounded by `repeatOnLifecycle(STARTED)`; Nutrition/Progress date refresh and Health Connect refresh use resume events. This is a source change only. Device/process-recreation behavior remains unverified.
- Draft persistence: the existing saveable-state work preserves selected scalar drafts and tab state. Complex editor selections, bitmap/URI references and active timers remain deliberately outside saveable state pending a safe design. Do not serialize Room entities or assume document URI grants survive recreation.
- Reset implementation: current source includes a transactional deletion of personal Room records, private food-photo cleanup, profile and sharing preference clearing, AI credential clearing, reminder/notification cancellation and app-owned temporary-file cleanup. It is **not yet signed off**: the full persistent-store inventory, file-root failure handling, retry idempotency and end-to-end reset behavior still require source review and later tests. A collected photo-path list is currently unused and should be removed or made purposeful after confirming the deletion strategy.
- Age transition: Profile currently saves an edited age and updates the app root; the source path still needs an explicit confirmation/policy for a transition from under-18 to adult before adult-only retained history can become visible. Do not silently erase or reveal historical data.
- Timer lifecycle: workout-duration and rest-timer tickers now run only while the screen lifecycle is STARTED. Their displayed time is derived from saved epoch timestamps, so elapsed background time is reflected when the app resumes; no timer state is blindly serialized.
- Age transition: Profile now masks adult-only profile fields while an under-18 user edits their age toward adulthood, requires an explicit acknowledgement before the transition can be saved, and warns that retained adult-only history may become visible. No historical records are silently deleted. Device verification remains pending.
- Personal-data reset: source cleanup now reports missing/inaccessible cache and noBackup roots rather than silently skipping them; removed an unused photo-path query; propagates coroutine cancellation; and Profile prevents backup, restore and reset from overlapping. The reset is designed to be idempotently retried after database deletion, but the full store inventory and runtime failure matrix remain open.
- Complex programme editor: selected Room entity drafts and mutable exercise-selection maps remain transient across process recreation/tab removal. A safe restoration design must persist primitive IDs and validated draft values, then re-resolve catalogue records; do not serialise Room entities, bitmaps, content URIs or live timer objects.
- Accessibility source fix: custom Progress Canvas charts now expose concise spoken summaries for strength, training volume, weight and measurement trends. This is an improvement, not accessibility certification; TalkBack traversal, 200% font scaling, touch-target and contrast measurements, keyboard/switch navigation and RTL still require screen/device evidence.
- Verification status: no builds, tests, lint, emulator/device sessions or APK generation have been run as part of this audit.

## 3. Requirement traceability register

This is the initial register. IDs are stable; add rows rather than renumbering existing items. Status definitions:

- **SOURCE-PREPARED**: source has been inspected or implementation is recorded, but runtime verification has not passed.
- **OPEN**: source work, decision or review remains.
- **BLOCKED**: cannot be released until a decision, external review or evidence is obtained.
- **PENDING-VERIFY**: implementation appears present; verification evidence is outstanding.
- **PASS**: only after a reproducible check has passed and evidence is recorded.
- **FAIL**: a check failed; create or link a defect.
- **NOT-APPLICABLE**: reason documented.

| ID | Requirement / invariant | Area | Current status | Required evidence / next action |
|---|---|---|---|---|
| BASE-001 | Preserve prep branch and do not disturb existing Actions runs | Project control | SOURCE-PREPARED | Record baseline commit and branch before authorised run |
| BASE-002 | All seven phase requirements trace to implementation and tests | Project control | OPEN | Complete full repository audit and map every checklist item |
| BASE-003 | No feature labelled verified without evidence | Project control | SOURCE-PREPARED | Maintain this register and evidence index |
| AND-001 | Android 9/API 28 minimum and declared SDK/toolchain are coherent | Platform | PENDING-VERIFY | Inspect Gradle/manifest; later build and device matrix |
| AGE-001 | Self-declared minimum age 14 gate is enforced consistently | Eligibility | PENDING-VERIFY | Onboarding and persisted-age tests; age assurance is separate blocker |
| YTH-001 | Ages 14–17 receive the documented interim restrictions across all screens and data queries | Youth safeguards | BLOCKED | Full data-flow review, tests and UK child-product review |
| YTH-002 | UK child privacy, safeguarding, guardian involvement/consent, age assurance, retention and age-appropriate guidance are resolved | Compliance | BLOCKED | Qualified UK legal/privacy/safeguarding review and implementation |
| DATA-001 | Room migrations preserve data and produce the correct current schema | Database | PENDING-VERIFY | Run migration matrix; generate schema from Room, never hand-create |
| DATA-002 | Catalogue seeding is repeatable, transactional and recoverable | Database/catalogues | PENDING-VERIFY | Repeat/concurrency/partial-failure tests |
| DATA-003 | Personal-data reset deletes all personal records and related private files/settings/credentials/alarms while preserving bundled catalogues | Privacy/data | OPEN | Finish source audit; test every store and partial-failure/retry path |
| DATA-004 | Backup export and restore have safe cleanup, rollback and interruption handling | Backup | BLOCKED | Export matrix; restore stays disabled until full recovery matrix passes |
| DATA-005 | Self-declared age transition cannot unexpectedly expose retained adult-only history | Privacy/eligibility | BLOCKED | Implement explicit transition policy and verify both directions |
| NAV-001 | Six destinations preserve safe drafts across tab switches and process recreation | Lifecycle | PENDING-VERIFY | Rotation/process-death/tab-switch tests; no Room entities or live timers serialized |
| TRN-001 | Multiple programmes and sessions remain independent, including same-day sessions | Training | PENDING-VERIFY | End-to-end programme/session tests |
| TRN-002 | Set logging, timer, finish/cancel and history use consistent session status rules | Training | PENDING-VERIFY | Domain and UI integration tests |
| TRN-003 | Home-workout equipment restrictions and programme-day selection are enforced | Training | PENDING-VERIFY | Home/gym and multi-day tests |
| NUT-001 | Food logging/editing validates data and preserves correct nutrition provenance | Nutrition | PENDING-VERIFY | Catalogue/manual/recipe/edit/delete tests |
| NUT-002 | Recipe estimate requires explicit dish and serving confirmation | Nutrition | PENDING-VERIFY | Validator and UI tests, including edit and stale-estimate cases |
| NUT-003 | Food photos remain private and are cleaned only when unreferenced | Nutrition/storage | PENDING-VERIFY | Import/edit/delete/interruption/orphan cleanup tests |
| NUT-004 | Hydration totals count water only and summaries respect eligibility | Nutrition | PENDING-VERIFY | Type and adult/youth data-flow tests |
| PRO-001 | Progress history and charts agree with completed-session and eligibility rules | Progress | PENDING-VERIFY | Cross-check database fixtures against UI aggregates |
| REC-001 | Recovery and progression rules are deterministic, non-diagnostic and user-approved | Recovery | PENDING-VERIFY | Domain boundary tests and UI approval tests |
| COA-001 | AI remains disabled until privacy/safeguarding/cost release gates are met | Coach/AI | BLOCKED | Verify no network path/permission/key use; separate approval required |
| HLT-001 | Health Connect is read-only, Samsung-origin filtered, permission-gated and unavailable in youth mode | Health | PENDING-VERIFY | Grant/deny/revoke/provider-unavailable tests |
| NOT-001 | Reminder schedules respect app settings and Android permission changes | Notifications | PENDING-VERIFY | Grant/deny/revoke/reboot/time-zone/under-18 tests |
| ACC-001 | TalkBack, large font, touch targets, contrast, keyboard/switch and RTL are usable | Accessibility | OPEN | Screen-by-screen audit and measured evidence |
| PERF-001 | IO-heavy work does not block UI and screens remain responsive on supported devices | Performance | PENDING-VERIFY | Profiling and low-memory/low-storage checks |
| REL-001 | Release candidate installs and runs on supported Android versions | Release | NOT-STARTED | Only after earlier gates pass; retain signed-off build metadata |
| REL-002 | Release report distinguishes passed, failed, skipped, blocked and untested | Release | SOURCE-PREPARED | Produce evidence-linked final report |

## 4. Architecture and data-flow review

Before runtime tests, create and maintain a compact dependency map covering:

- App entry, age gate, onboarding, navigation and saved-state ownership.
- Room database, entities, DAOs, migrations, transactions and bundled catalogue seeders.
- Repositories and domain validators for training, nutrition, recovery and progress.
- Private files, photo references, cache/noBackup temporary files and backup archive paths.
- SharedPreferences stores, encrypted credential/Keystore alias, notification alarms and posted notifications.
- Health Connect permission/data-origin flow.
- AI release gate, provider adapters and all potential network paths.
- Android manifest permissions, Gradle plugins/dependencies, build variants and CI workflows.

For each personal-data store, record: creation path, read paths, update/delete path, backup inclusion/exclusion, youth eligibility, retention, and reset behavior. A delete-all feature is not complete until this inventory has no unaccounted-for personal store.

## 5. Verification campaign design

### 5.1 Build and static checks

Run in this order after explicit authorisation:

1. Confirm branch, commit, working tree and workflow trigger filters.
2. Validate Gradle wrapper/toolchain and dependency resolution.
3. Compile the app and test source sets.
4. Run unit tests.
5. Run lint/static analysis and inspect dependency/configuration warnings.
6. Preserve complete logs and machine-readable test reports.

A failure here stops downstream verification until diagnosed. Do not run emulator tests against a source tree that does not compile.

### 5.2 Database and local-data checks

- Fresh install creates the expected schema.
- Every supported migration path opens a real historical database and preserves expected rows.
- Room schema export is generated by the configured Room compiler and committed as generated output.
- Catalogue seeding is idempotent and transactionally safe.
- Reset deletes personal records but preserves bundled reference catalogues and can be retried after partial cleanup.
- Backup export handles cancellation, exceptions and low storage; restore remains disabled until rollback and process-death tests pass.
- No credential is exported in plaintext or logged.

### 5.3 Feature-level checks

Test each feature independently before cross-feature flows:

- Training: create/edit programmes, home/gym constraints, start selected day, multiple sessions, set-by-set logging, rest timer, finish/cancel, history and achievements.
- Nutrition: search, manual logging, meal suggestion, estimate confirmation, edit/delete, photo import/classification and hydration.
- Progress: adult metrics, history, charts, unit conversion and youth-safe aggregate display.
- Recovery/Coach: invalid values, pain/soreness/energy rules, consent boundaries, user-approved proposals and AI-off behavior.
- Profile: age transition, preferences, reminders, export, reset and permission explanations.

### 5.4 Cross-feature user journeys

Use repeatable scripted scenarios with synthetic data:

1. Fresh install → age gate → onboarding → dashboard.
2. Adult → create two programmes → complete multiple sessions → verify dashboard, history, achievements and charts.
3. Adult → add/edit/delete meals and photos → verify diary, hydration and summaries.
4. Adult → recovery check-in → proposed adjustment → approve or reject → verify next session.
5. Youth profile → inspect every tab, query and action for hidden adult-only data leakage.
6. Age transition in both directions → verify the selected retained-history policy and navigation state.
7. Delete all personal data → relaunch → verify onboarding restarts, private files and credentials are gone, catalogues remain available.
8. Export archive → cancel/fail/succeed → verify temporary-file cleanup and archive contents.

### 5.5 Failure-injection matrix

| Failure condition | Expected behavior | Evidence |
|---|---|---|
| Notification permission denied or revoked | Core app works; alarms are cancelled or not scheduled | Test output + device log |
| Health Connect missing, denied or revoked | Clear explanation; no crash; no youth permission request | Test output + device log |
| Catalogue seed interrupted | No partial published catalogue/media links; retry works | Database assertions |
| Photo decode/write interrupted | No broken diary reference; safe cleanup/retry | File and database assertions |
| Database write fails | User sees recoverable error; no false success | UI test + database state |
| App process killed during draft/session | Only explicitly saveable state restores; no duplicate save or timer | Process recreation test |
| Low storage during export/photo save | Clear failure; no corrupt final archive or orphaned temp file | Filesystem assertions |
| Keystore invalidated | Credential safely cleared; AI remains disabled | Device test |
| Delete-all partially fails | Report exactly what failed; retry is safe and idempotent | Per-store assertions |
| Malformed/old backup | Rejected safely; original data remains intact | Restore validation test |
| Clock/time zone/reboot | Reminder schedule is recalculated correctly | Device test |

## 6. Defect register and failure history

Create one defect record per root cause, not one per downstream symptom.

Required fields:

- Defect ID and concise title.
- Severity: **Critical**, **High**, **Medium**, **Low**.
- Requirement IDs affected.
- First observed stage and source commit.
- Reproduction steps and expected/actual behavior.
- Root cause, not merely stack trace.
- Fix commit(s).
- Regression test added.
- Retest run ID, result and evidence location.
- Status: **Open**, **In progress**, **Fixed awaiting retest**, **Retest passed**, **Accepted blocker**.

Severity guidance:

- **Critical:** data loss/corruption, privacy breach, unsafe youth exposure, credential leak, app cannot launch.
- **High:** core feature unusable, major cross-feature inconsistency, deletion/backup failure.
- **Medium:** degraded feature with workaround, accessibility barrier affecting a user group, non-fatal lifecycle defect.
- **Low:** cosmetic or minor usability issue without material data or safety impact.

Keep raw logs as run artifacts; keep concise summaries and links in the repository. Redact personal data, credentials, tokens, local paths containing usernames and health information.

## 7. Evidence and reporting standard

Each verification campaign must record:

- Campaign ID, date/time and author/runner.
- Repository, branch and exact commit SHA.
- Toolchain, Android SDK, emulator/device model and API level.
- Exact commands and workflow/run identifiers.
- Pass/fail/skipped counts and duration.
- Test reports, logs, screenshots/video where relevant, schema output and APK checksum.
- Linked requirement IDs and defect IDs.
- Known limitations and environmental failures.

Final status vocabulary:

- **Implemented:** source code exists.
- **Integrated:** connected to required app flows.
- **Verified:** the defined test passed with evidence.
- **Blocked:** release or verification cannot proceed until a named condition is met.
- **Untested:** no valid evidence yet.
- **Failed:** evidence shows the expected behavior did not occur.

Do not collapse these into one percentage. Report separate counts for implementation, integration, verification and release blockers.

## 8. Release gates

A release candidate must not be approved while any of the following remain unresolved:

- UK child privacy, safeguarding, parental involvement/consent, age assurance and age-appropriate product review for the 14–17 audience.
- Adult-only historical data exposure when a self-declared age changes.
- Incomplete delete-all personal-data workflow.
- Backup restore without proven rollback, interruption and cross-device recovery.
- Critical/high unresolved defects or unverified data integrity.
- Accessibility or compatibility gaps that materially prevent safe use.
- AI/provider activation before privacy, safeguarding, data-protection and cost approval.

The app may be technically buildable while still not being release-ready. Release approval requires both technical evidence and product/legal sign-off.

## 9. Immediate work queue before any verification run

Work in this order, without starting builds/tests:

1. Complete the remaining lifecycle and draft-state audit. The source-flow collection pass is now applied; finish the complex draft and state-transition review, then leave runtime lifecycle checks pending for the authorised campaign.
2. Finish the delete-all data inventory and implementation, including all stores, files, credentials, reminders and idempotent partial-failure recovery.
3. Implement an explicit, understandable adult-history age-transition policy. Do not silently reveal or erase retained history.
4. Complete accessibility and failure-path source reviews; fix straightforward issues and document anything requiring device evidence.
5. Keep UK youth privacy/safeguarding requirements as explicit release blockers and record the required external review.

Then perform a full repository-to-register reconciliation and a verification-harness review. Only after that should a proposed verification campaign be presented for explicit approval.

## 10. Current campaign decision

**No verification campaign is authorised by this document.** This plan is a preparation artifact. No build, test, lint, emulator, APK or Actions run is started by creating or updating it.

The first verification campaign should be a controlled baseline run on this preparation branch, with existing Actions runs untouched, and should begin only after source-readiness sign-off and explicit user approval.
