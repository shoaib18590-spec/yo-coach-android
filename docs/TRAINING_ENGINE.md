# Training engine foundation

## Programmes
A user can own several programmes at once. Each programme has its own location and goal, and active state is independent. Programme prescriptions link to canonical exercise catalogue IDs and store order, sets, rep range, rest and an optional starting working load.

## Session history
Every workout is a separate session with a stable ID and optional originating programme ID. Starting a programme workout copies its saved prescriptions into session-level records, retaining the exact programme-exercise ID, exercise name, sets, rep range, rest and working-load snapshot. Later programme or catalogue edits do not rewrite historical sessions. Standalone additions remain unlinked and cannot be used as evidence for a programme-specific load change. Sets store target and completed reps, weight, completion time and optional perceived effort.

The session remains IN_PROGRESS while the app is backgrounded or the phone is locked. Returning to the app reloads the same session and its recorded sets. Only an explicit finish or cancel action changes its status.

## Progression guardrails
The deterministic progression gate requires two consecutive successful sessions and a READY recovery state before an increase may be considered. Pain or NOT_READY recovery blocks progression. UNKNOWN recovery holds the current load. This gate does not change a programme or weight automatically; the coach may recommend a change and the user must approve it.

## Exercise media
Catalogue entries refer to licensed media asset identifiers. Male/female demonstration selection is resolved from the user's registration preference once suitable, rights-cleared assets are available. No unverified image URLs or unlicensed exercise photography are bundled.
