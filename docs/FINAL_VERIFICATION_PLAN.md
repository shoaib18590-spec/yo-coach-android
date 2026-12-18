# Yo! Coach final verification plan

**Working branch:** pre-ci-readiness  
**Protected release branch:** main (do not update until acceptance criteria pass)  
**Current database version:** 13

The user authorised autonomous engineering and staged verification. Prepare changes on a non-CI candidate branch. Do not trigger GitHub Actions until pre-CI work is complete and the user approves the final verification run. Do not install on the user's phone until all automated gates pass and the release candidate is approved.

## Before starting the run

- [ ] Review the complete working-branch diff against the stable baseline.
- [ ] Confirm all requested implementation items are complete or explicitly recorded as external blockers.
- [x] Add the genuine Room/KSP-generated version-13 schema snapshot produced by the baseline CI build.\n- [ ] Generate the missing version-12 schema snapshot from the matching historical source/build using Room/KSP. Never hand-author generated schema JSON.
- [ ] Confirm the version 12→13 migration clears legacy sleep-hours values.
- [ ] Confirm all external image/model assets are pinned and their hashes match.
- [ ] Confirm the draft branch remains excluded from automatic push-triggered CI.

## Automated verification sequence

1. Verify Gradle wrapper and Android SDK 36 / build-tools 36 installation.
2. Run unit tests.
3. Run Android lint.
4. Compile debug and release variants.
5. Compile instrumentation APK.
6. Run full Android instrumentation suite on the configured Android Test Device image.
7. Inspect test XML, logcat, emulator diagnostics and build artifacts.
8. Verify the final workflow summary and artifact contents.
9. Fix root causes before rerunning failed checks. Do not repeatedly rerun an unchanged failing build.
10. After all gates pass, merge the integrated work into the stable integration branch and produce the final installable APK.

## Required verification coverage

- Onboarding, age gate and weekly target persistence.
- AI provider credential storage, consent revocation, paid-provider approval and fallback.
- Health Connect permission grant/revoke and Samsung Health origin filtering.
- One-set workout flow, multiple active programmes, session isolation, timer resume and progression approval.
- Meal photo details interaction, food estimate confirmation and hydration separation.
- Weight, measurements, strength history, recovery, photo storage and achievements.
- Backup export allow-list, adult-only export guard and archive integrity. Restore must remain disabled for all profiles until separately approved and a complete round-trip/rollback test suite passes.
- Navigation, screen recreation, offline behavior, empty/error states and accessibility semantics.

## Artifacts to retain

- Unit-test and instrumentation-test reports.
- Lint report.
- Debug APK and release APK outputs.
- Room schema snapshot for version 13.
- Emulator logs and diagnostics.
- A concise verification summary listing passed, failed and not-applicable checks.

## External release gates

- Firebase project and Google OAuth client configuration for Google sign-in.
- User-owned AI provider credentials for live API testing.
- Final privacy-policy review and publication.
- Play Console Health Connect declarations.
- Release signing credentials and key custody.
- Samsung Galaxy S23 acceptance using docs/DEVICE_TEST_CHECKLIST.md.
