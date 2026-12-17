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

## Verification history update - run #741

- Commit tested: `cfb76bb57917e2f3aa7b0fc06367954dbc24ccfd`
- Branch: `prep/implementation-continuation`
- Result: failed at Gradle compilation; instrumentation correctly skipped.
- Workflow run: https://github.com/shoaib18590-spec/yo-coach-android/actions/runs/50068899926
- Diagnostic artifact: `yo-coach-android-verification-50068899926-1`
- Important reporting detail: GitHub's job-step API exposes the post-`continue-on-error` conclusion as success, while the workflow's `steps.<id>.outcome` and captured logs correctly recorded the underlying Gradle failures. Do not interpret the step API conclusion alone as a passing Gradle task.

### Newly confirmed compiler root causes

1. The app uses `collectAsStateWithLifecycle` with the unsupported named argument `initial` in the main, coach, nutrition, progress, and training screens. The supported argument is `initialValue`. This produced a large family of cascading missing-argument and type-inference errors.
2. `ExerciseCatalogSeeder.seedCatalog` passed an `instructions` argument to `ExerciseCatalogDao.upsertAll`, although that DAO accepts only the exercise list. The treadmill instructions belong on the treadmill exercise catalogue entry.
3. `WorkoutSessionExerciseList` used the `under18` safeguard value without accepting it as a parameter. The value is now passed from `TrainingScreen`.

### Corrective commits on `work/combined-validation`

- `cfc8053d428d0f0902dc484b81045ce7b51ad0fc` - MainActivity lifecycle collection argument.
- `080805ac5cb81d2e6f3ccc73c40efa67bd78d42a` - Exercise catalogue seeder argument placement.
- `6075fd2bf1a16c924db4d898da0d62843158ddc4` - Coach lifecycle collection argument.
- `9db6fe6f4defbb0e21fe39c4bb39573676fc1f9a` - Nutrition lifecycle collection arguments.
- `6a66c67ee08463c7d70943eb3b99f5e60a68a4a9` - Progress lifecycle collection arguments.
- `9a6c3cef799e8a54177b191fcd9422d1cc1b8eec` - Training lifecycle collection arguments and under-18 parameter wiring.

## Current status

The additional compiler defects above are corrected on `work/combined-validation`. A fresh CI run has been triggered from the latest commit. Unit tests, lint, APK compilation, and emulator instrumentation remain unverified until that run reports their actual outcomes. No green result is claimed.
