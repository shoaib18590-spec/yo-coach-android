# Yo! Coach — Outstanding Issues and Release Dependencies

**Last updated:** 19 December 2026  
**Working branch:** `work/phase-11-master-product-audit`  
**Current audited HEAD:** `0654b8fe407a6285f7c48dfb63fe45e5e8f7d061`

## Current status

Phase 11 is **IN PROGRESS**. Run 1125 passed on exact commit `014836d9a8169355c96f085544f49b5c57ec5e63`. Run 1126 is running on the current audited HEAD; unit tests, lint and debug/instrumentation compilation have passed, while emulator and unsigned release gates remain outstanding.

No critical or high application defect has been confirmed in the reviewed scope. The full audit is not complete: the 76-screen register remains 76 IMPLEMENTED, 0 VERIFIED and 0 PHONE TESTED.

## Repository follow-ups

- [x] Run full CI on the Phase 11 branch: Run 1125 passed 251 unit tests, 70 emulator tests, lint (0 errors), debug/instrumentation compilation and unsigned release APK/AAB compilation.
- [x] Main Android CI now uses `cancel-in-progress: false` so a newer same-branch push queues rather than cancelling an active verification.
- [ ] Align the targeted navigation workflow with the same non-cancelling policy.
- [ ] Retain unsigned release APK/AAB outputs in the CI artifact so package size/content can be inspected.
- [ ] Complete individual functional and visual acceptance of all 76 active screens.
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
- [ ] Supply user-owned AI provider credentials only for deliberate live integration tests. Paid use remains off unless explicitly approved.
- [ ] Obtain explicit owner approval before any Google Play publication.

## Product/privacy limitations

- Manual ZIP export is unencrypted. Export is adult-only; restore is deliberately disabled for every profile pending separate approval and complete round-trip/rollback/photo-reconciliation verification.
- Do not claim Google sign-in backs up or synchronises workout, nutrition or health records. Firestore rules exist, but personal-record sync is not implemented.
- Health Connect access is read-only for Samsung Health step records. No sleep, heart-rate, location or write permissions are requested. A nullable legacy sleep column remains only for migration compatibility; historical values are cleared by migration 12→13.
- External AI providers use direct HTTPS requests from the device. Provider privacy, retention, regional processing, training use and billing terms require owner review. Release cloud AI is disabled by default.
- The guardian-review step for ages 14–17 is self-attestation, not independent guardian identity verification. UK child privacy/age-appropriate design review is mandatory.
- Run 1125's debug APK is approximately 132 MiB. Optimized release package size remains unknown until unsigned release outputs are retained and inspected.
- The 70 emulator tests do not individually verify all 76 screens.

## Checkpoint register

- Phase 9 checkpoint branch `checkpoint/phase-9-complete-2026-12-19`: `58c1f91b0676a4ed97295b942ee4f361a4deeb94`.
- Phase 10 baseline branch `work/phase-10-device-acceptance`: `1e4d2997c877d4b3f4e8f10b4b09386e7f224581`; no official Phase 10 completion checkpoint exists.
- GitHub branch protection is disabled on the Phase 9 and Phase 10 branches. Preserve them by project policy; do not claim server-side protection is active.
- No Phase 11 completion checkpoint exists. Do not create one until mandatory acceptance gates pass.
