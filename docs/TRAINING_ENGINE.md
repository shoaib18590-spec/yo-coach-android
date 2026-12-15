# Training engine foundation

## Programmes
A user can own several programmes at once. Each programme has its own location and goal, and active state is independent. Programme prescriptions link to canonical exercise catalogue IDs and store order, sets, rep range, rest and an optional starting working load.

## Session history
Every workout is a separate session with a stable ID and optional originating programme ID. Starting a programme workout copies its saved prescriptions into session-level records, retaining the exact programme-exercise ID, exercise name, sets, rep range, rest and working-load snapshot. Later programme or catalogue edits do not rewrite historical sessions. Standalone additions remain unlinked and cannot be used as evidence for a programme-specific load change. Sets store target and completed reps, weight, completion time and optional perceived effort.

The session remains IN_PROGRESS while the app is backgrounded or the phone is locked. Returning to the app reloads the same session and its recorded sets. Only an explicit finish or cancel action changes its status.

## Progression guardrails
The deterministic progression gate requires two consecutive successful sessions and a READY recovery state before an increase may be considered. Pain or NOT_READY recovery blocks progression. UNKNOWN recovery holds the current load. For a programme-specific review, the two most recent completed sessions must belong to that exact prescription, complete every planned set and minimum rep target, and log the saved programme load. A READY check-in and no reported pain are also required. The user enters the proposed next load because the app must not guess equipment increments. The proposal is stored locally and does not change the programme until accepted; rejection leaves it untouched. Acceptance is transactional and fails safely if the programme load has changed since the proposal was created.

## Exercise media
Catalogue entries refer to licensed media asset identifiers. Male/female demonstration selection is resolved from the user's registration preference once suitable, rights-cleared assets are available. No unverified image URLs or unlicensed exercise photography are bundled.
