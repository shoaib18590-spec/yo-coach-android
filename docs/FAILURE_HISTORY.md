# Yo! Coach 2.0 Failure and Resolution History

**Branch:** `integration/yo-coach-feature-preservation-2026-12-17`  
**Last updated:** 2026-12-17

| Finding / failure | Detection | Resolution | Evidence / status |
|---|---|---|---|
| Malformed Gradle configuration in the initial integration foundation | Source/build configuration review | Repaired and committed as `87fba4d2a586d4044bbaa7ea052ae321d7e7bfe1` | Historical repair; full build still required |
| Google Services plugin applied without a root plugin version | Gradle source inspection | Declared plugin version 4.4.2 while retaining AGP 8.10.1 | Commit `7a62dbc79d429b10c742b759dc6a84b3a717cf1d`; build verification pending |
| Firebase config/rules present on main but missing from integration foundation | Branch comparison | Added Firebase client config, Firebase CLI config and owner-scoped Firestore rules; retained the richer integration app shell | Commits `17132e9dc51d61ce7533f93e96d7f9169ab23f9b`, `35e96d23f5fa2a20db829ab264908d009340451a` |
| Weekly checklist/progress-ring implementation absent from integration candidate | Feature comparison against approved gold/category branch | Integrated weekly tracker, planned-date persistence, category colours and red-to-green ring with tests | Commit `e60fcae5305f51fa30a4f45538c36da89675fa9a` |
| External AI provider selection was not age-gated | Security review of provider routing and connection UI | Restricted external providers to adult profiles; under-18 profiles can select supported on-device Gemini Nano only | Commits `c676727474658b04701121e1daab4336a8f1660a`, `296dfd326be0ea8be43fedc7fbf4f5e80052c1f5`; tests added |
| Consent could be revoked after the first provider attempt while automatic fallback remained eligible | Review of multi-provider retry path | Added a fresh consent/age/paid-use check inside each external provider wrapper; permission revocation is mapped to a blocked-sharing result | Commits `c4a231b48a92e89be3e941ef807e98725c47b6bd`, `d003790b9e0a87c09cf29b3401cb6196085a2656`; unit tests added |
| Eligible 14–17 profiles could export a backup but restore required age 18+ | Review of backup export/restore profile validation | Changed restore eligibility to the shared 14+ policy and added boundary tests | Commits `56d04002fd9fd55ae15725627f9ae3ab50396589`, `d4a14fe024f24e644fc05b3feba8d26a132a7dfe` |
| Planned workout dates were not included in the explicit backup profile allow-list | Data-preservation audit after weekly tracker integration | Added `planned_workout_dates` to export and restore allow-lists | Commit `06b0d4314a6fdffab96f638233e0a926a7f1d6eb` |
| Recovery context source contained a dangling boolean OR and the sharing label still mentioned sleep | Static source inspection | Removed the dangling operator; changed recovery sharing description to energy, soreness, pain and readiness | Commit `c5ce6f37cd784542e409a8f614bd76d1e6c4fa44` |
| CI attempts were cancelled during rapid successive commits | GitHub Actions run history | Batch further changes before the next complete verification run; do not interpret cancellation as a code-test failure | Runs 50152122094, 50152267347, 50152331464 and 50152338383 were cancelled after newer pushes superseded them |

## Current unresolved failures

Run 1125 completed successfully on exact commit `014836d9a8169355c96f085544f49b5c57ec5e63`: 251 unit tests and 70 emulator tests passed; lint, debug/instrumentation and unsigned release APK/AAB compilation passed. Run 1126 is in progress on `0654b8fe407a6285f7c48dfb63fe45e5e8f7d061`; unit tests, lint and debug/instrumentation compilation have passed, with emulator and release gates pending. The main CI workflow now queues rather than cancels same-branch runs. A cancelled workflow is neither a test failure nor a passing result.


## Current unresolved acceptance gates

- Complete Run 1126 and the next full run after targeted workflow/artifact changes.
- Finish individual verification of all 76 screens and their visual/accessibility states.
- Complete Samsung Galaxy S23 physical-device acceptance.
- Commit genuine Room version-18 schema if exact generated artifact can be added; do not fabricate historical versions 8 and 12–17.
- Complete privacy-policy publication, UK child privacy review, Firebase OAuth, signing and Play Console declarations.
- No Phase 11 completion checkpoint until all mandatory acceptance gates pass.
