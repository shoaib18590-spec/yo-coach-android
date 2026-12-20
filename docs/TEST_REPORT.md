> **LATEST RUN CHECK — Run 1258 / ID `50652108483`, commit `2ea692113d0cd736bb5e1788d41d69ef79dd9f76`: FAILED.** 250/253 unit tests passed; 3 existing `ProgressRingColorTest` assertions still expected the old HSV red/yellow/green values after the intentional switch to shared semantic status colours. Android lint, debug/instrumentation APK compilation and unsigned release APK/AAB compilation passed. Emulator instrumentation was **skipped by the workflow prerequisite condition because unit tests failed**, so this run provides no new emulator result. The release build itself succeeded. A focused test-only repair now updates the three expected values to the shared design tokens; it is committed in the next audit batch and has not yet been rerun. No workflow has been started after this repair.

---

> **CURRENT POSITION (20 December 2026):** The latest fully successful run is Run 1257 / ID `50645209188` on exact commit `d13bf2d7e72ffa75d101005e0d1cf0377ae9593d`: 253 unit tests, 75 emulator tests, lint with 0 errors, debug/instrumentation compilation, unsigned release APK/AAB compilation and final enforcement all passed. Later audit repair edits are grouped into one batch and remain unverified. No CI run has been started after those edits. The Run 1257 report and current audit-batch status are recorded later in this document; older run notes are historical.

---

# Yo! Coach — Test and Verification Report

**Report date:** 20 December 2026  
**Working branch:** `work/phase-11-master-product-audit`  
**Latest application source commit:** `f153cca04c394850dda17504121ccf6e9afac454`  
**Overall status:** AUTOMATED VERIFICATION IN PROGRESS / NOT RELEASE READY

## Latest completed full verification: Run 1127

- Run number: **1127**
- Run ID: `50550326617`
- Exact commit: `945eed1797469d6d8e924c6bced2dc0d01371a4a`
- Result: **SUCCESS**

| Gate | Actual result |
|---|---|
| Unit tests | 251 passed, 0 failures, 0 errors, 0 skipped |
| Android lint | Passed; 0 errors, 47 warnings, 11 hints |
| Debug app compilation | Passed |
| Instrumentation APK compilation | Passed |
| Emulator instrumentation | 70 passed, 0 failures, 0 errors, 0 skipped |
| Unsigned release APK compilation | Passed |
| Unsigned release App Bundle compilation | Passed |
| Final enforcement gate | Passed |

The downloaded artifact contains debug and instrumentation APKs, unsigned release APK and AAB, reports, lint output, diagnostics and a genuine generated Room schema version 18 with 19 entities. Approximate sizes: debug APK 131.6 MiB, unsigned release APK 53.4 MiB, unsigned AAB 42.4 MiB. These are not signed production packages and the emulator is not a Samsung Galaxy S23.

## Current candidate verification

- Latest application source commit: `b3dc041254d38eb4e66c0300d3f2866eba7a11db`.
- Run 1179 / ID `50565877103` passed unit tests and lint but failed debug/instrumentation compilation because `FeatureDestinationNavigationTest` imported an unsupported `assertDoesNotExist` extension. The release build passed; emulator instrumentation was skipped. This is not a complete passing run.
- The test now uses `onAllNodesWithTag(...).assertCountEquals(0)`; the correction is included in the latest source commit.
- Run 1188 / ID `50566774191` completed with a compile failure on pre-fix commit `2ed49bf175581a697878bfda2be1fb1569d2a0e8`; the unresolved `assertDoesNotExist` import was the cause.
- Run 1189 / ID `50567403070` on corrected commit `b3dc041254d38eb4e66c0300d3f2866eba7a11db` was cancelled and is not verification evidence.
- The previously cited Run 1196 / ID `50567799325` returned no jobs or artifacts during reconciliation and is not counted. A new full run is required on the current branch head after this report update.

## Current audit changes awaiting full verification

- Fixed stale date snapshots, paused-session scheduling state and weekly tracker touch targets.
- Fixed Home/Gym exercise filtering and cross-screen location refresh; added a regression test.
- Improved incomplete-day orange marker text contrast.
- Updated the OpenAI model to `gpt-6-luna` before the published `gpt-4.1-mini` retirement date; no live API request was made.
- Clarified the planned-meal action as loading into today's diary and added an instrumentation test for prefill-without-auto-save.
- Under-18 profiles now have no AI provider or AI-sharing controls. Release routing has an explicit allowlist with OpenAI as the only candidate adult provider, disabled by default.

## Remaining verification and release gaps

- The targeted navigation workflow is configured with the same non-cancelling concurrency policy.
- CI retains unsigned release APK/AAB outputs; package contents and signing still require release review.
- The 76 active screen register remains 76 IMPLEMENTED, 0 VERIFIED and 0 PHONE TESTED. The 70 emulator tests cover selected journeys, not every screen.
- Room version 18 was generated in CI but the schema file is not yet committed. Historical snapshots 8 and 12–17 remain missing.
- No signed production APK/AAB, Play Store upload, Galaxy S23 installation or physical-device acceptance is claimed.
- Restore remains disabled; the manual ZIP export is unencrypted.
- Google GenAI, Groq and OpenRouter are blocked from release under the current 14+ policy; OpenAI remains a candidate only after age-assurance, privacy, semantic response-safety, safeguarding and cost review.
- The Coach response validator checks structure and size only; semantic output-safety moderation is not implemented.
- The 14–17 guardian acknowledgement is self-attestation; UK child privacy and age-assurance review remains outstanding.
- There is no professionally reviewed youth-specific exercise allowlist.
- Privacy publication, OAuth configuration, signing credentials and Play Console declarations remain outstanding.

**Release decision:** Not release ready. Do not publish to Google Play or create a Phase 11 completion checkpoint.


## Verification reconciliation — 20 December 2026

The retained Run 1188 artifact confirms that its failure was limited to compiling the instrumentation test source: `FeatureDestinationNavigationTest.kt` imported unresolved `assertDoesNotExist`. Unit tests, lint and unsigned release compilation passed; debug/instrumentation compilation failed, emulator instrumentation was skipped and final enforcement failed. This run used the pre-fix commit `2ed49bf175581a697878bfda2be1fb1569d2a0e8`.

The import/assertion correction is in commit `b3dc041254d38eb4e66c0300d3f2866eba7a11db`. Its Run 1189 was cancelled. Run 1196 could not be reconciled to a job or artifact and is not counted.

**Current status: AUTOMATED VERIFICATION PENDING / NOT RELEASE READY.** The next full Android CI run triggered by this documentation update must pass on the exact new branch HEAD before any current-tranche repair is marked verified.


## Third audit tranche — Workout Calendar rollover

A source audit found that Workout Calendar still used direct `LocalDate.now()` / `YearMonth.now()` snapshots and could remain on a stale date after local midnight. It now shares the lifecycle-aware date monitor. Automatic following advances the selected day/month only while the user is following Today; manual month/day selection disables automatic following so browsing is not overwritten. The selected-date fallback also uses the observed date value.

Commits: `eade96ffb0f25b6f72ab61e01095a2112a6fc6f3`, `e1c419f5c1b3765f69a4d098feb6192dc3ddf4c8`.

Run 1208 / ID `50590448548` was pending on the first calendar fix. The subsequent fallback correction and this report update require verification on the exact latest candidate. The source repair is not yet marked verified.


## Fourth audit tranche — paused workout state

A cross-screen state review found that the weekly tracker omitted `PAUSED` from its active-session predicate. This could classify a paused session on a past planned day as MISSED, even though scheduling and calendar screens correctly recognise it as active. The tracker now classifies PAUSED as INCOMPLETE, and its unit test covers IN_PROGRESS, PAUSED and CANCELLED states.

Commits: `176c7d4fa069e1872fc8526b0d2a32803ad27f9d`, `98e0ce8df49dc95900af838d65047d45d0a1c7ff`.

The repair is not verified until a complete passing CI run covers the exact latest source candidate.


### Workout Calendar follow-mode recovery

The Workout Calendar now provides a visible Today shortcut. Selecting a date or navigating months disables automatic date following to preserve deliberate browsing; tapping Today restores the current month/date and re-enables follow mode. An instrumentation regression test covers navigating to the previous month and returning to Today.

Commits: `209fed0fb7187f4bec7b847e6b7fbeb33ca2e42a`, `4921f02eaa5dd4362e06911302dbf2445e637b01`. Awaiting full CI verification.


### AI release-gate copy accuracy

Corrected the blocked-provider message. It no longer claims on-device coaching remains available when the current release policy blocks Gemini Nano and external providers alike. Source commit: `f153cca04c394850dda17504121ccf6e9afac454`. Awaiting full CI verification.


### Finding register reconciliation

The latest audit register assigns the Workout Calendar date-rollover defect to P11-MED-011, paused-session weekly tracker inconsistency to P11-MED-012, the Today follow-mode shortcut to P11-LOW-004, and the release-gate copy correction to P11-LOW-005. The register totals are now High 4, Medium 12 and Low 5 within the reviewed scope. All newly added repairs remain unverified pending a complete passing run.


## Run 1238 exact evidence reconciliation — 20 December 2026

- Repository: `shoaib18590-spec/yo-coach-android`
- Branch: `work/phase-11-master-product-audit`
- Commit: `c70c9b6ef63939512b41be4e09931334b84b06e8`
- Workflow run: **1238**, ID `50641165964`, push event, completed **success**.
- Verification job: ID `156261447343`, all substantive steps including final enforcement completed successfully.
- Artifact: ID `17373595057`, downloaded and inspected.

| Gate | Exact result |
|---|---|
| Unit tests | **252 passed**, 0 failures, 0 errors, 0 skipped (58 JUnit XML files aggregated) |
| Android lint | Passed, 0 errors, 47 warnings, 11 hints |
| Debug compilation | Passed |
| Instrumentation APK compilation | Passed |
| Emulator instrumentation | **75 passed**, 0 failures, 0 errors, 0 skipped |
| Unsigned release APK | Passed and retained (56,148,154 bytes) |
| Unsigned release AAB | Passed and retained (44,629,552 bytes) |
| Final enforcement gate | Passed |

The retained emulator logs show transient ADB/emulator-console startup diagnostics. The instrumentation XML is authoritative for test totals: 75 tests, zero failures, errors or skips; the CI script validated it and recorded a successful instrumentation gate.

Merged manifest metadata in the artifact: application ID `com.yocoach.android`, versionCode 2, versionName `0.2.0-trial2`, minSdk 28, targetSdk 36. Release Gradle configuration enables minification and resource shrinking; without owner-provided signing credentials, both release outputs are unsigned.

**Interpretation:** Run 1238 is a successful automated verification baseline for this exact commit. It is not evidence of Galaxy S23 acceptance, all-76-screen verification, semantic AI safety, legal approval, production signing or Play Console readiness. The latest source changes after this commit must trigger and pass a new full run before they can be called verified.


## Youth recommendation safety change — verification pending

After Run 1238, a source review confirmed that the automatic programme generator still selected ordinary published catalogue exercises for under-18 profiles, relying on reduced sets and a warning note rather than a professionally reviewed youth allowlist.

A fail-closed technical restriction has now been added:
- New `YouthExerciseSafetyPolicy` has an intentionally empty allowlist.
- `ProgrammeAutoGenerator` filters all under-18 candidates through this policy and refuses to generate a youth programme while no professional approvals exist.
- Adult programme generation remains unchanged.
- Unit tests now assert youth generation fails closed and adult generation remains available.

The professional review package is `docs/YOUTH_EXERCISE_REVIEW_PACKAGE.md`; it inventories all 66 starter catalogue entries for qualified review. No exercise has been approved for minors.

Latest source/document candidate at the time of this report update: `b3db75fe52829f795ab5673bb3f1b916ee87171a`. The relevant automated verification has not yet been observed on this candidate. Do not count Run 1238 as verification of these later changes. The exact final branch SHA and its complete CI result must be recorded after the next run completes.


## Release hardening and Play policy audit — verification pending

Additional changes after Run 1238:
- Release build variants now hard-set `EXTERNAL_AI_ENABLED=false`, overriding any environment value. Debug builds retain their separate development configuration.
- The manual signed-release workflow now supplies `YOCOACH_EXTERNAL_AI_ENABLED=false`; a repository variable cannot accidentally enable AI in the signed release workflow.
- The in-app privacy-policy description now accurately says external AI is disabled by default and any future owner-approved adult-only build would require separate consent.
- The device checklist now verifies youth auto-program generation is blocked while the professional allowlist is empty.
- Added `docs/PLAY_STORE_READINESS.md` and `docs/ACCOUNT_DELETION_WEB_PAGE_TEMPLATE.md`.

The source and workflow changes require a full passing CI run on the exact final commit. Run 1238 is historical evidence for its own SHA only. The current candidate is not yet verified.


## Latest completed full verification — Run 1257 (20 December 2026)

- Run ID: `50645209188`.
- Exact verified commit: `d13bf2d7e72ffa75d101005e0d1cf0377ae9593d`.
- Result: **SUCCESS**; every workflow step and the final enforcement gate completed successfully.
- Unit tests: **253 passed**, 0 failures, 0 errors, 0 skipped (58 XML reports).
- Android lint: passed, 0 errors, 47 warnings, 11 hints.
- Emulator instrumentation: **75 passed**, 0 failures, 0 errors, 0 skipped.
- Debug app and instrumentation APK compilation: passed.
- Unsigned release APK and App Bundle compilation: passed.
- Artifact ID: `17375660127`, name `yo-coach-android-verification-50645209188-1`.
- The CI emulator is API 36 Google ATD / Pixel 6 profile, not a physical Samsung Galaxy S23. Release packages are unsigned.

The subsequent whole-product audit found that the empty youth exercise allowlist was not applied to every manual exercise and workout entry path. A consolidated repair batch now extends the fail-closed rule to the library, manual programme builder, standalone workouts, saved programme start and set logging in an already-open session. It also corrects stale youth AI copy and aligns visual colour tokens. **No CI run has been started after that batch.** Those changes and the new regression test are pending one final consolidated verification run.

**Current report status: latest baseline CI PASSED; post-Run-1257 audit repair batch UNVERIFIED; product NOT RELEASE READY.**
