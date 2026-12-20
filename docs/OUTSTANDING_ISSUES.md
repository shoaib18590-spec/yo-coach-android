> **LATEST RUN CHECK — Run 1258 / ID `50652108483`, commit `2ea692113d0cd736bb5e1788d41d69ef79dd9f76`: FAILED.** 250/253 unit tests passed; 3 existing `ProgressRingColorTest` assertions still expected the old HSV red/yellow/green values after the intentional switch to shared semantic status colours. Android lint, debug/instrumentation APK compilation and unsigned release APK/AAB compilation passed. Emulator instrumentation was **skipped by the workflow prerequisite condition because unit tests failed**, so this run provides no new emulator result. The release build itself succeeded. A focused test-only repair now updates the three expected values to the shared design tokens; it is committed in the next audit batch and has not yet been rerun. No workflow has been started after this repair.

---

# Current Phase 11 position — 20 December 2026

**Latest fully CI-verified commit:** `d13bf2d7e72ffa75d101005e0d1cf0377ae9593d` (Run 1257 / ID `50645209188`, SUCCESS). The run passed 253 unit tests, 75 emulator tests, lint with 0 errors, debug/instrumentation compilation, unsigned release APK/AAB compilation and the final enforcement gate.

**Current audit repair batch:** source changes have been grouped and committed after the above verified candidate. No new CI run has been started after those changes. The next run is deliberately deferred until the audit batch is complete and must be a single consolidated run on its exact final SHA.

**Newly identified and repaired in source, pending verification:** the youth allowlist previously gated only automatic generation. This batch also gates manual library selection, manual programme creation, standalone workout creation, saved-programme start and set logging in an already-open session. The youth allowlist remains empty until a qualified professional reviews the catalogue. Stale under-18 Gemini Nano copy was corrected. Theme and status colours were aligned to approved design tokens.

**Still open:** professional youth-exercise review; UK child privacy/legal/age-assurance review; guardian acknowledgement is self-attestation; semantic AI moderation and in-app report/flag UX (external AI remains disabled); public privacy/contact and account-deletion web pages; Play Console declarations; signed release credentials; physical Galaxy S23 testing; 76-screen acceptance (0 verified / 0 phone tested); uncommitted Room v18 schema and missing historical exports; unencrypted manual ZIP export. No Phase 11 completion checkpoint is authorised.

---

# Yo! Coach — Outstanding Issues and Release Dependencies

**Last updated:** 20 December 2026  
**Working branch:** `work/phase-11-master-product-audit`  
**Latest documented candidate HEAD:** `d213cdd87627c553e88b214e1dccfe597621acf1`

## Current status

Phase 11 is **IN PROGRESS**. Run 1127 passed on exact commit `945eed1797469d6d8e924c6bced2dc0d01371a4a`, but it predates the current audit repairs. Run 1179 passed unit tests and lint, then exposed a test-only debug/instrumentation compilation error caused by an unsupported Compose assertion import. That assertion has been replaced with the supported collection-count assertion. The release build in Run 1179 passed, but instrumentation was skipped and the run is not a complete pass. Run 1188 is verifying the immediately preceding commit; Run 1196 is queued for the latest documented candidate `d213cdd87627c553e88b214e1dccfe597621acf1`.

The current audit tranche also repaired Home/Gym exercise filtering and cross-screen location refresh, improved incomplete-day text contrast, updated the OpenAI model before the published GPT-4.1 mini retirement date, clarified the planned-meal handoff into today's diary and added regression coverage. These changes remain unverified until Run 1196 or a later full run passes.

The AI/provider review found important release blockers: the 14+ app cannot use Google GenAI providers under their current terms; under-18 profiles now have no AI provider; OpenAI is only a candidate adult-only provider and remains disabled by default; and the current response validator does not perform semantic safety moderation. UK child privacy/age assurance and qualified youth-exercise review also remain outstanding.

The 76-screen register remains 76 IMPLEMENTED, 0 VERIFIED and 0 PHONE TESTED. Phase 11 is not complete and no Phase 11 checkpoint exists.

## Repository follow-ups

- [x] Run full CI on the Phase 11 branch: Run 1125 passed 251 unit tests, 70 emulator tests, lint (0 errors), debug/instrumentation compilation and unsigned release APK/AAB compilation.
- [x] Main Android CI now uses `cancel-in-progress: false` so a newer same-branch push queues rather than cancelling an active verification.
- [x] Align the targeted navigation workflow with the same non-cancelling policy (`cancel-in-progress: false`); main CI Run 1127 passed, targeted workflow runtime behaviour remains separately observable.
- [x] Retain unsigned release APK/AAB outputs in the CI artifact. Run 1127 artifact includes them: release APK ~53.4 MiB; AAB ~42.4 MiB. Package contents/signing review remains.
- [ ] Complete individual functional and visual acceptance of all 76 active screens.
- [ ] Complete the remaining accessibility review across font scales, TalkBack, contrast, keyboard, rotation and responsive layouts.
- [x] Repair stale local-date snapshots in Home Stats, Recovery Check-in and Workout Scheduling; pending Runs 1129/1130.
- [x] Correct Workout Scheduling's paused-session state and add instrumentation regression coverage; pending Runs 1129/1130.
- [x] Increase weekly workout tracker day hit targets from 34 dp to 48 × 48 dp; verification pending in the current full candidate.
- [x] Make Exercise Library filtering respect the saved Home/Gym equipment choice and refresh Training when returning from the library; regression test added, verification pending.
- [x] Improve incomplete-day marker text contrast on the orange status background; verification pending.
- [x] Update the OpenAI model from the retiring `gpt-4.1-mini` to `gpt-6-luna`; no live API request has been made.
- [x] Add a planned-meal-to-Nutrition diary handoff test and clarify that it pre-fills today's diary without creating a record until the user saves.
- [ ] Commit the genuine Room/KSP-generated version-18 schema snapshot from CI if the exact generated file can be added. Do not hand-author it.
- [ ] Recover historical Room schema exports only from matching historical source/build evidence. Versions 8 and 12–17 are missing; do not fabricate them.
- [x] Confirm Room version 18 has a contiguous registered migration chain from 1→2 through 17→18 and that the emulator migration test from a genuine version-1 database passes.
- [ ] Add Firebase Rules emulator/integration tests before relying on Firestore rules for any future user-data sync.
- [ ] Complete Galaxy S23 lifecycle, accessibility, visual, performance and Health Connect acceptance.

## Owner-controlled production release dependencies

- [ ] Enable Google as a Firebase Authentication provider.
- [ ] Create/configure the OAuth 2.0 Web client and supply `YOCOACH_GOOGLE_WEB_CLIENT_ID` through protected configuration.
- [ ] Register debug and release signing-certificate SHA-1 fingerprints in Firebase.
- [ ] Supply protected Firebase build values: `YOCOACH_FIREBASE_API_KEY`, `YOCOACH_FIREBASE_APP_ID`, `YOCOACH_FIREBASE_PROJECT_ID`. The Android client API key in `google-services.json` is public client configuration, not a service-account secret; apply suitable API restrictions in Google Cloud.
- [ ] Generate and securely retain the upload keystore. Supply `YOCOACH_UPLOAD_KEYSTORE_BASE64`, store password, key alias and key password through protected GitHub secrets. Never send them in chat or commit them.
- [ ] Complete and publish the privacy notice with the real data-controller name and monitored contact address; complete lawful-basis, retention and UK child-privacy review.
- [ ] Complete the Google Play Console Health Connect declaration and related privacy disclosures.
- [ ] Keep release AI disabled until age-assurance, provider-terms, privacy, semantic response-safety, safeguarding and cost reviews pass. OpenAI is only a candidate adult-only provider; no provider is available to under-18 profiles.
- [ ] Do not enable Gemini Developer API, ML Kit GenAI/Gemini Nano, Groq or OpenRouter in release builds under the current 14+ policy. See `docs/AI_PROVIDER_TERMS_REVIEW.md`.
- [ ] Supply user-owned OpenAI API credentials only for a deliberate adult live integration test after explicit owner approval. Paid use remains off unless explicitly approved.
- [ ] Obtain explicit owner approval before any Google Play publication.

## Product/privacy limitations

- Manual ZIP export is unencrypted. Export is adult-only; restore is deliberately disabled for every profile pending separate approval and complete round-trip/rollback/photo-reconciliation verification.
- Do not claim Google sign-in backs up or synchronises workout, nutrition or health records. Firestore rules exist, but personal-record sync is not implemented.
- Health Connect access is read-only for Samsung Health step records. No sleep, heart-rate, location or write permissions are requested. A nullable legacy sleep column remains only for migration compatibility; historical values are cleared by migration 12→13.
- Release cloud AI is disabled by default. Under-18 profiles have no AI provider, no AI-sharing controls and local Coach notes only. OpenAI is the only candidate adult release provider; Gemini Developer API, ML Kit GenAI/Gemini Nano, Groq and OpenRouter are blocked. See `docs/AI_PROVIDER_TERMS_REVIEW.md`.
- Coach prompts include safety instructions and a visible non-medical disclaimer, but response validation checks structure and size only; there is no semantic output-safety moderation. Keep AI disabled until that gap is addressed.
- Youth exercise warnings exist, but there is no professionally reviewed youth-specific exercise allowlist. Complete qualified review before public release.
- The guardian-review step for ages 14–17 is self-attestation, not independent guardian identity verification. UK child privacy, age-assurance and age-appropriate design review is mandatory.
- The Galaxy S23 is not on Google's current ML Kit GenAI supported-device list; Gemini Nano is not a valid S23 acceptance target and is blocked from release under the 14+ policy.
- Run 1127 artifact sizes: debug APK ~131.6 MiB, unsigned release APK ~53.4 MiB, unsigned AAB ~42.4 MiB. These are not signed production packages.
- The 70 emulator tests do not individually verify all 76 screens.

## Latest audit-tranche verification

- Run 1179 / ID `50565877103`: unit tests and lint passed; debug/instrumentation compilation failed on an unsupported `assertDoesNotExist` import in the new navigation regression test. The release build passed; emulator instrumentation was skipped. This is not a complete passing run.
- The unsupported assertion was replaced with `onAllNodesWithTag(...).assertCountEquals(0)`.
- Run 1188 / ID `50566774191` is on the preceding commit and remains in progress; it contains the same pre-fix test source and is not the final candidate.
- Run 1196 / ID `50567799325` is queued for the latest documented candidate `d213cdd87627c553e88b214e1dccfe597621acf1`. It must complete all gates before these repairs are marked verified.

## Checkpoint register

- Phase 9 checkpoint branch `checkpoint/phase-9-complete-2026-12-19`: `58c1f91b0676a4ed97295b942ee4f361a4deeb94`.
- Phase 10 baseline branch `work/phase-10-device-acceptance`: `1e4d2997c877d4b3f4e8f10b4b09386e7f224581`; no official Phase 10 completion checkpoint exists.
- GitHub branch protection is disabled on the Phase 9 and Phase 10 branches. Preserve them by project policy; do not claim server-side protection is active.
- No Phase 11 completion checkpoint exists. Do not create one until mandatory acceptance gates pass.
