# Phase 2: Training and progress implementation checklist

Status: source implementation prepared for consolidated verification. This is not a build or verification report.

## Implemented in source

- [x] Curated exercise catalogue contains 66 published exercises.
- [x] All 66 exercises have written instructions and required primary-muscle, equipment, movement-pattern and difficulty metadata.
- [x] 58 unique CC0 media assets are pinned by upstream blob hash and linked across 60 exercise entries. Six exercises remain text-led because no exact, visually appropriate source image was available.
- [x] Exercise library and programme search show downsampled thumbnails; expanded exercise details load the larger start/end movement frames.
- [x] Programme create/edit supports multiple active programmes, home/gym/both location, programme goal, day label, sets, minimum/maximum reps, rest interval and optional adult starting load.
- [x] Home programmes are restricted to exercises tagged as requiring no equipment, enforced in the UI and repository.
- [x] Multi-day programmes offer a day selector and start only the chosen day's prescriptions.
- [x] Workout sessions remain independent, including multiple sessions on one date. Sessions can be resumed, completed or cancelled.
- [x] A session must contain at least one completed set before it can be marked complete. Cancelled sessions do not count as completed or as a missed-day orange status.
- [x] Active workouts use one set editor at a time. Completing a set opens a timestamp-based rest timer; users can skip rest, edit completed sets, and resume sessions.
- [x] Progression proposals are based on the exact programme prescription and require successful logged performance plus readiness eligibility. Accept/reject remains an explicit user action.
- [x] Workout history expands on demand and loads exercise/set detail only when opened.
- [x] Full exercise/session strength history, per-exercise trends (up to 12 recent sessions), a 12-week weighted-volume chart and 28-day primary-muscle-group workload breakdown are available.
- [x] Consistency achievements appear after the 1, 5, 10, 25 and 50 completed-workout milestones.
- [x] Under-18 training history hides numeric loads. Under-18 Progress and Home avoid subscribing to adult-only body/recovery/performance data. Recovery check-ins, load proposals, routine profiling, Health Connect and reminder notifications remain disabled in youth mode.

## Deliberate limitations and remaining product decisions

- Six catalogue entries remain without a matching illustration: neutral-grip lat pulldown, lying hamstring curl, split squat, cable rear-delt fly, incline-bench Y raise and suitcase carry. Do not substitute a visually different movement merely to fill the image slot.
- Monthly/yearly training reports and longer-range comparisons beyond the current 12-week view remain future work.
- AI-generated workout recommendations are not active in this phase. The provider gateway remains disabled; Phase 4 handles recovery/readiness and AI release decisions.
- Youth exercise and nutrition guidance still requires qualified review and a UK child-privacy/safeguarding assessment before release to users aged 14–17.

## Source-level test coverage added or updated

- Exercise catalogue test checks 66 entries, non-empty instructions/metadata, 60 illustrated entries and decoding of all 58 packaged media records.
- Exercise media persistence instrumentation covers idempotent reseeding and verifies that a missing exercise link rolls back media inserts within the same Room transaction. This new test has not been run.
- Training persistence instrumentation source checks programme prescription editing, separate same-day sessions, full strength history, per-exercise trends, daily volume, muscle-group workload and rejection of empty-session completion.
- Unit tests cover programme-day grouping, weekly volume aggregation and gaps, and achievement milestone boundaries.

## Deferred final verification

No Gradle build, unit test, lint, emulator, instrumentation test or GitHub Actions run has been started as part of this Phase 2 source pass. These remain deliberately deferred until all implementation phases are complete and the user is ready for one consolidated verification stage.
