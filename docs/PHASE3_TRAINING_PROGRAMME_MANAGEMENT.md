# Phase 3: Training and Programme Management

**Repository:** `shoaib18590-spec/yo-coach-android`  
**Working branch:** `work/device-trial-feedback-2026-12-18`  
**Baseline handover:** `cbd0f37e75aa8d9b5b280a3e2501471c55591438`  
**Implementation policy:** source implementation only; no builds, tests, lint, emulator sessions, APK generation or GitHub Actions runs during this phase.

## Authoritative scope

The 19 December 2026 Phase 2 close-out identifies Phase 3 as **Training and Programme Management**. This supersedes older roadmap notes that labelled nutrition as Phase 3.

The agreed Phase 3 requirements are:

1. Create, edit, activate, deactivate, complete, archive and reactivate training programmes without destroying workout history.
2. Browse and search the published exercise library, inspect exercise instructions and safety notes, and select compatible exercises.
3. Start programme-based and standalone workout sessions, including day selection for multi-day programmes.
4. Record one set at a time with completed repetitions and optional load, with validation and edit support.
5. Enforce rest timing between sets, including pause/resume, time adjustment and skip.
6. Pause, resume, finish and cancel workouts while preserving set history and calculating active duration without paused time.
7. Recover safely from interrupted sessions by asking the user to resolve ambiguous elapsed time rather than guessing.
8. Retain full workout history and session-level exercise/set details.
9. Derive strength records and trends only from saved completed sets.
10. Provide deterministic progressive-overload eligibility based on exercise-specific performance and recovery evidence.
11. Present load changes as proposals requiring explicit user approval; never apply AI or coaching changes automatically.
12. Award achievements only from qualifying completed workouts, without streak penalties.

## Source implementation review

The following existing implementation was inspected on the working branch:

- `ProgrammeRepository.kt` and `ProgrammeDao.kt`: programme creation, transactional exercise-prescription edits, activation/deactivation, completion and reactivation.
- `TrainingScreen.kt`: programme builder and editing flow, programme-day start, workout lifecycle UI, set-by-set progression, rest timer, pause/resume, interruption handling and completion summary.
- `WorkoutSessionRepository.kt` and `WorkoutSessionDao.kt`: persisted session transitions, pause accounting, safe completion/cancellation and resumable-session queries.
- `TrainingSessionDao.kt`: saved set validation, programme-prescription association, completed-session performance evidence, strength history and workload summaries.
- `WorkoutExerciseRepository.kt`: exercise/session linkage and saved set operations.
- `ProgrammeProgressionEligibility.kt` and `TrainingAdjustmentProposalRules.kt`: deterministic evidence and recovery gates.
- `TrainingAdjustmentProposalRepository.kt` and `TrainingAdjustmentProposalDao.kt`: one pending proposal per exercise, conflict-safe approval and rejection, and atomic application of an approved load.
- `FeatureScreens.kt`, `AppNavigation.kt` and the 76-screen delivery register: exercise library, exercise details, workout history and related navigation destinations.
- `TrainingDecisionRules.kt`: deterministic progression decisions and workout lifecycle transition model.

## Phase 3 implementation correction committed

The persisted workout lifecycle supports four states: `IN_PROGRESS`, `PAUSED`, `COMPLETED` and `CANCELLED`. The domain transition model previously omitted `PAUSED`, so it did not represent the lifecycle implemented by the Room DAO and repository.

The transition model now includes:

- `IN_PROGRESS → PAUSED`, `COMPLETED` or `CANCELLED`.
- `PAUSED → IN_PROGRESS`, `COMPLETED` or `CANCELLED`.
- `COMPLETED` and `CANCELLED` are terminal states.

Source-level regression coverage was added for pause, resume, finish-while-paused and cancel-while-paused. These tests were not run, in accordance with the implementation-only instruction.

## Verification status and limits

- **Implemented in source:** the Phase 3 feature set listed above is present in the inspected branch, including programme management, workout lifecycle, set logging, history, strength/progression and achievements.
- **Partially implemented:** no additional partial Phase 3 feature was established by this focused source review. The broader screen register records outstanding accessibility, lifecycle, migration and device acceptance work.
- **Not implemented:** no additional missing Phase 3 source requirement was established in this review.
- **Not verified:** all Phase 3 functionality remains unverified on the current final commit. No build, compilation, unit test, instrumentation test, lint, emulator session, APK/AAB generation or CI workflow was started.
- The latest screen register continues to distinguish source implementation from verification and physical-device acceptance. Do not describe any Phase 3 screen as verified or phone tested.

## Relevant follow-up risks

- Confirm process recreation, timer drift, pause/resume and interrupted-session recovery in the later authorised verification phase.
- Verify programme state transitions, exercise replacement, multi-day progression and home/no-equipment restrictions.
- Verify proposal freshness/conflict handling, rejection, explicit approval and youth safeguards.
- Verify strength charts, achievements and history aggregation against real saved workout records.
- Do not change the protected `yo-coach-master` branch before the required acceptance gates.

