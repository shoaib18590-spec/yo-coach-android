# Phase 4: Recovery, readiness and adaptive coaching context

## Scope

Phase 4 strengthens the local-first recovery and coaching context already present in the app. It does not activate a remote AI provider, make diagnoses, or change a user's programme automatically.

## Recovery check-ins

- Daily check-ins capture self-reported readiness, energy, soreness, pain flag and sleep duration.
- The training screen shows recent check-in history and uses today's entry for same-day readiness.
- Recovery context sent to the coach summary is now freshness-bounded: only check-ins dated today or within the previous six calendar days are considered. Future, malformed and older dates are ignored.
- Repeated low energy, high soreness, very short sleep or pain flags across at least two recent logged days can be summarised as a prompt to ask about recovery and real-world context. This is not a diagnosis and does not imply poor effort.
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

## Verification coverage

- Unit tests cover recovery freshness boundaries, malformed/future dates and recovery-summary formatting.
- Existing tests cover recurring-pattern thresholds, separate activity types, and confirm/dismiss feedback.
- The final Phase 4 verification must include unit tests, lint, debug build and Android instrumentation tests. Phase 3's CI failure remains a separate outstanding verification item; this branch does not mark Phase 3 as passed.
