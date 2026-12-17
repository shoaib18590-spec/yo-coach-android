# Yo! Coach combined validation report

## Purpose
A single integration verification lane for the current combined Android implementation. This branch is diagnostic and must not be merged into `main` without a separate review and explicit approval.

## Report history

### 2026-12-17 - Baseline run #740
- Commit tested: `16042cff0fccb6500defb29db353a8dc8f54c6ba`
- Branch: `prep/implementation-continuation`
- Result: failed.
- Unit tests: failed during Kotlin compilation.
- Android lint: failed during Kotlin compilation.
- Debug app and instrumentation APK compilation: failed.
- Emulator instrumentation: skipped because build gates did not pass.
- Diagnostic artifact: `yo-coach-android-verification-49963718845-1`
- Run: https://github.com/shoaib18590-spec/yo-coach-android/actions/runs/49963718845

#### Confirmed compiler root causes
1. `MainActivity.kt`: imported the internal layout `weight` extension and did not import `Row`; downstream Compose errors were cascading.
2. `CoachScreen.kt`: called `observeMessages()`, while `CoachConversationRepository` exposes `observeConversation()`; downstream message-type errors were cascading.
3. `TrainingScreen.kt`: omitted imports for `domain.training.TrainingLocationRules` and `domain.training.ProgrammeGoalRules`; downstream rule and destructuring errors were cascading.
4. `BackupExport.kt`: missing `kotlinx.coroutines.CancellationException` import.

#### Corrective commits made after baseline
- Compose layout imports corrected in `MainActivity.kt`.
- Coach conversation Flow call aligned with the repository API.
- Shared training-rule imports added.
- Coroutine cancellation exception import added to backup export.

#### CI trigger correction
The preparation branch name used the `prep/**` prefix, which was not included in the workflow's push branch filter. The workflow now includes `prep/**`. The dedicated combined-validation branch uses `work/**`, which is already included in the workflow filter.

## Verification gates for each subsequent run
1. Unit tests.
2. Android lint.
3. Debug app APK and instrumentation APK compilation.
4. Emulator provisioning and ADB device registration.
5. Database migration and persistence instrumentation.
6. Photo, preferences, onboarding, and navigation instrumentation.
7. Cross-feature regression checks and artifact review.

## Failure-handling rules
- Preserve logs, test XML, emulator diagnostics, and APKs as workflow artifacts.
- Identify the earliest failing task and root cause before changing code.
- Distinguish primary failures from cascading compiler errors and downstream symptoms.
- Fix only on this validation branch, then rerun the full suite.
- Never treat skipped instrumentation as a pass.
- Never merge or release from this branch automatically.

## Current status
Corrective source changes have been committed to the preparation branch and carried into `work/combined-validation`. The next CI run is the first verification of those corrections. No green result is claimed yet.
