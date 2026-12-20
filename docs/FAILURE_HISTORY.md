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

## Current unresolved failures and verification

- Run 1127 / ID `50550326617` passed on exact commit `945eed1797469d6d8e924c6bced2dc0d01371a4a`: 251 unit tests, 70 emulator tests, lint, debug/instrumentation compilation, unsigned release APK/AAB compilation and final enforcement all passed. Its artifact retained unsigned release APK/AAB outputs.
- Run 1179 / ID `50565877103` passed unit tests and lint but failed debug/instrumentation compilation because the new navigation regression test imported an unsupported Compose `assertDoesNotExist` extension. Release compilation passed; emulator instrumentation was skipped. The test now uses `onAllNodesWithTag(...).assertCountEquals(0)`.
- Run 1188 / ID `50566774191` is on the immediately preceding pre-fix commit. Run 1196 / ID `50567799325` was queued for the latest documented candidate before this update. Only a complete successful run on the final candidate counts as verification.
- Same-branch active CI runs are not cancelled by newer pushes. GitHub may replace an older pending run with a newer pending run; a cancelled pending run is neither a test failure nor a passing result.

## 20 December 2026 — Expanded Phase 11 product audit

| Finding | Detection | Resolution / current status |
|---|---|---|
| The 14+ consumer-app policy conflicted with Google GenAI terms. The previous design allowed under-18 profiles to use on-device Gemini Nano; Gemini Developer API terms also restrict consumer use, and ML Kit GenAI terms require 18+. | Review of official Google Gemini API and ML Kit GenAI terms. | Release routing now blocks Gemini Developer API and Gemini Nano; under-18 profiles have no AI provider. Age eligibility, privacy guard, Coach UI and AI-sharing UI were updated. See `docs/AI_PROVIDER_TERMS_REVIEW.md`. |
| Groq and OpenRouter were not suitable for the current release configuration. Groq's agreement says its AI services are not for consumer use; OpenRouter's dynamic route can select models with different terms. | Review of official provider terms and current provider catalog. | Both are blocked from release; unknown future providers fail closed. |
| The Coach response validator checked structure and size but did not perform semantic safety moderation. | Review of `CoachResponseRules` and `CoachPromptBuilder`. | Limitation is now explicit in source/docs. Release cloud AI remains disabled by default; do not enable OpenAI until age-assurance, privacy, semantic response-safety, safeguarding and cost reviews are complete. |
| Exercise Library Home/Gym filtering and Training location state could disagree after returning from the library. | Cross-screen preference/navigation audit. | Filtering now respects the saved Home/Gym preference; Training refreshes its selected location on resume. Regression test added; awaiting full CI. |
| Incomplete workout-day markers used low-contrast white text on the orange incomplete status. | Contrast review of weekly tracker. | Dark text is used on the orange marker; source change awaits full CI and screenshot/device review. |
| OpenAI provider still used `gpt-4.1-mini` ahead of its published 14 January 2027 retirement. | Official OpenAI deprecation documentation. | Updated catalog to `gpt-6-luna` with `reasoning_effort: none`. No live API request has been made. |
| Planned-meal handoff needed explicit date semantics and regression coverage. | Nutrition/Meal Planner navigation audit. | Action now says it loads into today's diary; a test verifies the meal name is prefilled and no record is created until the user saves. Awaiting full CI. |

## Current unresolved acceptance gates

- Complete the full 76-screen functional and visual audit; the register remains 76 IMPLEMENTED, 0 VERIFIED and 0 PHONE TESTED.
- Complete Galaxy S23 physical-device acceptance, including Samsung Health/Health Connect, notifications, lifecycle, accessibility and visual appearance.
- Complete UK child privacy and age-assurance review. The 14–17 guardian-review acknowledgement is self-attestation, not verified guardian identity or consent.
- Complete qualified youth-exercise review; no professionally reviewed youth-specific exercise allowlist exists yet.
- Implement and verify semantic AI response-safety controls before enabling any adult AI provider.
- Complete privacy-policy publication, Firebase OAuth, signing and Play Console declarations.
- Commit genuine Room version-18 schema if exact generated artifact can be added; do not fabricate historical versions 8 and 12–17.
- Add Firebase Rules emulator/integration tests before any future Firestore user-data sync.
- No Phase 11 completion checkpoint until all mandatory acceptance gates pass.
