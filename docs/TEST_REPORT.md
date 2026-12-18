# Yo! Coach 2.0 Test and Verification Report

**Report date:** 2026-12-18  
**Candidate branch:** `work/yo-coach-pre-ci-verification`  
**Candidate commit:** See the exact head SHA on the next full GitHub Actions run for this candidate.  
**Overall result:** VERIFICATION PENDING / NOT RELEASE READY.

## Latest completed full verification

GitHub Actions Run #960 completed successfully on commit `d2b987399abed30db860c46c26e37ab29db8aac6`.

- Gradle wrapper verification: passed.
- Unit tests: 227 passed, 0 failed.
- Android lint: passed.
- Debug app and instrumentation APK compilation: passed.
- Emulator instrumentation: 48 passed, 0 failed, 0 skipped.
- Unsigned release APK and Android App Bundle compilation: passed.
- Final verification gates: passed.
- The inspected debug APK's native libraries met 16 KB ELF load-segment alignment.

This result applies only to Run #960's exact commit. It does not verify the source changes in the current candidate.

## Documentation-only age-policy run

Run #963 was triggered by the age-policy reconciliation commits. Unit tests, lint and debug/instrumentation APK compilation passed. The emulator stage had not completed when the consolidated source-fix commit superseded that run. Run #963 is not counted as a complete passing verification.

## Current candidate verification

The following source changes are included in the current candidate and require one complete run against its exact head SHA:

- Startup splash resource integration and dark launch theme.
- Adaptive launcher foreground alignment with the preserved bitmap.
- Release UI gating for cloud AI and the OpenAI model update to GPT-6 Luna.
- Signed-release configuration preflight checks.
- Documentation corrections for age policy, backup/restore availability, branch names and artwork.

## External and device verification still outstanding

- Live AI provider calls using user-supplied keys, including quota/error handling and provider billing checks.
- Google Sign-In after Firebase OAuth Web client ID and signing-certificate SHA-1 setup.
- Samsung Galaxy S23 device acceptance, including runtime Gemini Nano availability, Health Connect/Samsung Health steps, notifications, splash/icon appearance, lifecycle and accessibility.
- Full backup restore round-trip, corrupted archive rejection, rollback and photo reconciliation. Restore must remain disabled until those tests pass and re-enablement is separately approved.
- Public privacy notice/controller review, Play Console declarations and signed release configuration.

## Release decision

Do not install this candidate on the user's phone or merge it into `yo-coach-master` until a complete verification run passes on the exact candidate commit and owner-side release dependencies are resolved.


**Consolidated source-fix commit:** `70e88bc7ce8ec5b985b6103dddd4c193a53ad803`. This report update is being committed after that source change so the next automatic workflow verifies the combined candidate. Record the exact workflow head SHA before treating any gate as passed.
