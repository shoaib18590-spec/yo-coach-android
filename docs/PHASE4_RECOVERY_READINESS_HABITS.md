# Phase 4: Recovery, readiness and adaptive coaching context

Status: source implementation prepared for consolidated verification. This is not a build or verification report.

## Scope

Phase 4 strengthens the local-first recovery and coaching context already present in the app. It does not activate a remote AI provider, make diagnoses, or change a user's programme automatically.

## Recovery check-ins

- Daily check-ins capture self-reported readiness, energy, soreness and a pain flag. Sleep duration is no longer collected; a nullable legacy database column remains only for schema compatibility.
- The training screen shows recent check-in history and uses today's entry for same-day readiness.
- Recovery context sent to the coach summary is now freshness-bounded: only check-ins dated today or within the previous six calendar days are considered. Future, malformed and older dates are ignored.
- Repeated not-ready responses, low energy, high soreness or pain flags across at least two recent logged days can be summarised as a prompt to ask about recovery and real-world context. This is not a diagnosis and does not imply poor effort.
- Free-text pain notes, photographs and diary notes are excluded from the generated coach context.

## Shift-aware recommendations

- Work context is read from the user's profile only when supplied.
- Rotating-shift guidance explicitly distinguishes schedule-related fatigue from fitness, effort or long-term performance.
- Missing shift details are not guessed. The coach should ask only when the current shift materially changes the recommendation.
- Recovery flags can hold progression recommendations, but do not automatically cancel a session or alter a programme.
- Any proposed programme, set, rep or load change remains subject to explicit user approval.

## Habit recognition

- Workout, food-log and hydration timestamps are observed locally over a rolling 28-day window.
- A pattern requires at least three separate dates across at least three distinct calendar weeks, in the same weekday and two-hour time window.
- Single events and short bursts are not labelled as habits.
- Users can confirm or dismiss a detected pattern. An unreviewed pattern is described as an emerging pattern, not a fixed commitment.
- Dismissed patterns are excluded from the coach's routine summary.


## Additional source hardening (17 December 2026)

- Under-18 local Coach context now omits nutrition, hydration, recovery, routine-pattern and work-schedule summaries. The repository also avoids querying under-18 food, hydration and recovery histories for those summaries. Workout consistency remains available as a training-only signal.
- Recovery notes are stored only when the user has also marked pain as reported. Turning the pain flag off no longer leaves a hidden note attached to the check-in.
- Recovery rating rules reject values outside the UI's 1–5 scale before making a progression decision.
- The training-adjustment repository now requires callers to explicitly supply the recovery-concern flag. This removes the default-false shortcut that could otherwise omit a low-energy/high-soreness hold at the proposal boundary.
- Added instrumentation coverage for under-18 Coach-context minimisation and discarded unchecked pain notes, plus a unit test for invalid recovery ratings. These tests have not been executed.

## Verification coverage

- Unit tests cover recovery freshness boundaries, malformed/future dates, readiness/progression thresholds, invalid rating values and recovery-summary formatting.
- Existing tests cover recurring-pattern thresholds, separate activity types, and confirm/dismiss feedback.
- The final Phase 4 verification must include unit tests, lint, debug build and Android instrumentation tests. Phase 3's CI failure remains a separate outstanding verification item; this branch does not mark Phase 3 as passed.


Source review only. No build, unit tests, lint, emulator, instrumentation, APK installation or GitHub Actions run was started. Existing Actions runs remain untouched; Phase 4 is not runtime-verified.
