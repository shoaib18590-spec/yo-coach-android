> **Historical audit note (18 Dec 2026):** This document records earlier branch comparisons. The current source-of-truth branch is `yo-coach-master`; current archive policy is adult-only export with restore disabled for all profiles. Historical statements about enabled restore describe earlier implementation, not current UI availability.

# Yo! Coach Major Branch Consolidation

**Branch:** `major/yo-coach-master-2026-12-17`  
**Starting point:** `integration/yo-coach-feature-preservation-2026-12-17` at `283c16b75e41d17366eeb2931fd66dcc9869f02a`  
**Status:** Active consolidation workspace. Not a release branch. Do not merge to `main` until all acceptance gates pass.

## Mission and rules

Build one major branch containing the strongest compatible implementation of every required Yo! Coach feature. Preserve original branches as evidence and rollback points. Do not force-push or delete source branches. Do not resolve conflicts by blindly choosing the newest or largest branch. A feature counts as retained only when source, persistence, permissions, tests and user-facing flows are present and compatible.

User-approved non-negotiables:
- Android native Kotlin and Jetpack Compose.
- Minimum age 14, with age-appropriate safeguarding and restricted external provider access for ages 14–17.
- Local-first operation, £0 cost target and no surprise paid services.
- Preserve all existing training, nutrition, hydration, recovery, progress, profile, Coach, AI provider, Health Connect/Samsung Health, Firebase/Google sign-in and backup/restore functionality.
- Preserve the user's original launcher icon, splash artwork and selected colour palette. No redesign without explicit approval.
- Preserve feature history and source branches until the final app passes.

## Six-stage execution plan

1. **Inventory:** enumerate every branch, commit head, PR, source tree, resources, tests, workflows and schema snapshots.
2. **Feature matrix:** map each required feature to the branch(es) containing its implementation, tests and known defects.
3. **Implementation selection:** inspect overlapping code and choose the strongest compatible implementation by correctness, safety, test coverage and maintainability, not commit count.
4. **Consolidation:** integrate approved changes into this major branch, preserving migrations, tests, resources, provenance and original branches.
5. **Regression verification:** run unit tests, lint, debug/release builds, migration tests, instrumentation and feature interaction checks. Fix root causes and rerun.
6. **Release readiness:** verify APK/AAB, signing, permissions, privacy/safeguarding, backup recovery, branding, and real-device acceptance. Only then propose merging to main.

## Repository inventory snapshot

The repository branch search returned 34 branches:

- `ci/circleci-android-runner`
- `draft/backup-restore-2026-12-17`
- `draft/yo-coach-full-integration`
- `feature/integration-phases-1-to-4`
- `feature/local-data-foundation`
- `feature/my-body-profile`
- `feature/phase3-nutrition-workflow`
- `feature/phase4-recovery-readiness-habits`
- `feature/phase5-ai-coaching`
- `fix/ci-emulator-disk-root-cause`
- `fix/coach-consent-final-gate`
- `fix/dashboard-date-and-summary`
- `fix/food-photo-storage-integration`
- `fix/nutrition-ui-ci-diagnostics`
- `fix/phase5-coach-safety`
- `fix/training-date-rollover`
- `integration/phases-1-to-4-system-test`
- `integration/yo-coach-feature-preservation-2026-12-17`
- `main`
- `phase3-docs-fix`
- `phase3-work-in-progress`
- `phase3/nutrition-workflow`
- `planning/phase6-readiness`
- `prep/implementation-continuation`
- `review/ci-test-isolation-2026-12-17`
- `review/failure-fixes`
- `work/autonomous-engineering-2026-12-17`
- `work/autonomous-engineering-phase2-2026-12-17`
- `work/combined-validation`
- `work/combined-validation-retry`
- `work/offline-data-safety`
- `work/yo-coach-autonomous-completion-2026-12-17`
- `work/yo-coach-full-integration`
- `work/yo-coach-gold-category-colours-progress-ring`

### Initial branch comparisons

- Current integration candidate is 750 commits ahead of `main` and 6 commits behind it. It has diverged, so it is not safe to merge by fast-forward or assume it includes the latest main fixes.
- The integration candidate is 30 commits ahead of `work/yo-coach-autonomous-completion-2026-12-17`, with no commits behind that branch.
- `work/yo-coach-full-integration` is an ancestor of the autonomous-completion branch (72 commits behind it at comparison time).
- The gold/category-colour branch diverges from autonomous-completion (95 commits ahead and 72 behind), so its work must be reviewed as a distinct implementation stream.
- The backup/restore branch contains a substantial validated staged restore implementation and associated tests; it must be reconciled against the integration candidate's restore code, not blindly copied.
- The combined-validation retry branch contains additional alternate AI usage-limiting/provider-registry and backup-archive policy code. Its backup restore policy deliberately disables destructive restore pending verification, which conflicts with the candidate's enabled restore flow. Review these as competing safety approaches before selection.
- The implementation-continuation branch contains youth privacy guard and onboarding safety instrumentation tests that are not present in the current integration candidate's tree. Their intended data-clearing and account/provider restrictions need careful product and migration review before adoption.
- Initial full tree inspection was completed for `draft/backup-restore-2026-12-17`, `draft/yo-coach-full-integration`, `feature/integration-phases-1-to-4` and `feature/local-data-foundation`. The remaining branch trees still require inspection. This is not yet a completed all-branch audit.

## Initial feature ownership map

| Area | Known source candidates | Required next review |
|---|---|---|
| Local data, training and progress | `feature/local-data-foundation`, `feature/integration-phases-1-to-4`, integration candidate | Compare entities, DAOs, repositories, migrations, multiple programmes and same-day sessions |
| Nutrition, food catalogue, photos and hydration | `feature/phase3-nutrition-workflow`, `fix/food-photo-storage-integration`, `fix/nutrition-ui-ci-diagnostics`, integration candidate | Compare persistence, image handling, attribution, totals and UI tests |
| Recovery and habits | `feature/phase4-recovery-readiness-habits`, integration candidate | Compare readiness rules, shift context, privacy and date rollover |
| Coach and multi-provider AI | `feature/phase5-ai-coaching`, `fix/phase5-coach-safety`, `fix/coach-consent-final-gate`, integration candidate | Compare provider catalogue, routing, credential handling, consent re-check, context filters and age restrictions |
| Health Connect / Samsung Health | `work/offline-data-safety`, `draft/backup-restore-2026-12-17`, integration candidate | Verify READ_STEPS-only access, source aggregation, permissions, stale/zero data and real-device behaviour |
| Firebase / Google sign-in | `work/yo-coach-gold-category-colours-progress-ring`, PR #14, integration candidate | Review OAuth configuration, SHA fingerprints, adult-only restrictions, Firestore rules and no unintended cloud sync |
| Backup and restore | `draft/backup-restore-2026-12-17`, `work/offline-data-safety`, integration candidate | Compare archive contract, integrity checks, path traversal protection, rollback, age rules and migrations |
| Branding and visual system | gold/category-colour branch, integration candidate, uploaded root artwork | Verify exact image provenance, launcher density variants, splash installation and colour tokens |
| CI and release | `fix/ci-emulator-disk-root-cause`, `review/ci-test-isolation-2026-12-17`, `review/failure-fixes`, integration candidate | Compare test isolation, emulator capacity, diagnostic completeness, signing and release gates |

## Current integration candidate: CI findings

Workflow run **#901**, commit `283c16b75e41d17366eeb2931fd66dcc9869f02a`:

- Unit tests: **FAIL**, 197 tests executed, 3 failed.
- Android lint: **PASS**.
- Debug app and instrumentation APK compilation: **PASS**.
- Emulator instrumentation: **SKIPPED** because the unit-test gate failed.
- Release AAB: not run in this workflow.
- Overall workflow: **FAIL**.

Failed unit tests:
1. `CoachContextPolicyTest.promptBuilderRechecksCategoryAllowListBeforeIncludingContext`: latest conversation message rejected because the test fixture does not end with a user message.
2. `CoachContextSummaryFormatterTest.formatsLocalFactsWithoutFreeFormNotesOrPrivateFields`: assertion failure at test line 26.
3. `AgeEligibilityTest.underEighteenProfilesCanSelectOnlyOnDeviceAi`: assertion failure at test line 38.

These failures require source and expectation review. Do not weaken privacy, consent or youth restrictions just to make tests green. Determine whether the implementation or stale test assumptions are wrong, then add/adjust regression coverage accordingly.

## Branding evidence and status

On the integration candidate:
- Uploaded original root artwork exists as `1797527760871.png` (blob `1084c2bef19ffe188cb14f3f68a6393925baf847`) and `1797527762685.jpg` (blob `60c48781ddecc9edd10182b59e6ef1bcee5d623c`).
- Launcher resource `app/src/main/res/mipmap-xxhdpi/ic_launcher.png` exists (blob `b35c91ef770e99fd26fe90200355fbe8466e6c80`).
- The recursive integration resource tree did not reveal a clearly named installed splash resource. The original uploaded JPG is present at repository root, but its intended exact splash mapping and appearance still require binary inspection and resource review.
- Keep all source artwork unchanged. Do not substitute generated artwork. Do not claim splash installation is complete until verified in the Android resource/theme/manifest path and on a built app.

## Major branch work log

- Created `major/yo-coach-master-2026-12-17` from the current feature-preserving integration candidate. The integration branch and all source branches remain intact.
- Added this audit/ownership register to the major branch.
- Reproduced the three known unit-test failures from CI run #901 and inspected their source/test fixtures.
- Corrected the Coach prompt test fixture so the last message is the user's turn, matching the provider request contract.
- Updated the Coach summary test to verify no sleep data is included, consistent with the product privacy requirement.
- Corrected age-based provider routing to fail closed when age is missing or invalid. Ages 14–17 may use only the on-device provider; adults may use configured providers.
- Added the `major/**` push pattern to Android CI. Fresh major-branch run #901-equivalent is now running as workflow run 50163859798.
- Confirmed the integration tree contains the two original uploaded artwork files and a launcher icon resource. Splash resource installation is still unresolved.

## Completion status

- Stage 1: all 34 branch names and recursive source-tree manifests have been inventoried. Detailed source, test, workflow and migration review remains in progress; tree inventory alone is not proof that every implementation is understood.
- Stage 2: feature ownership matrix started and expanded across training, nutrition, recovery, Coach/AI, Health Connect, Firebase, backup, branding and CI; not complete.
- Stage 3: initial candidates identified, but implementation selection is not complete.
- Stage 4: major branch created and first targeted test/safety fixes applied; feature consolidation is not complete.
- Stage 5: source fixes for the three CI #901 unit failures have been committed on the major branch. New major-branch workflow run 50163859798 is in progress; results must be checked before proceeding.
- Stage 6: not started. No release approval and no merge to `main`.

**Current rule:** keep this branch as the only consolidation workspace. Do not merge into `main` or close source PRs while the audit is incomplete.
