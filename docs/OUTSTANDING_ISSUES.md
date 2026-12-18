# Yo! Coach 2.0 Outstanding Issues and Release Dependencies

**Last updated:** 2026-12-17  
**Source-of-truth branch:** `yo-coach-master`  
**Current candidate branch:** `pre-ci-readiness`

## Release-blocking verification

- [ ] Complete a clean Android debug build and compile the instrumentation APK on the final candidate commit.
- [ ] Complete unit tests and Android lint; resolve every failure rather than waive it.
- [ ] Complete emulator instrumentation, including migration, navigation, training, nutrition, AI safety, dashboard, photo and backup/restore cases.
- [x] Add the genuine Room/KSP-generated version-13 schema snapshot produced by the successful baseline CI run on `3447b3d1b403152908128f4a71d1479c276e4a46`.\n- [ ] Generate the missing version-12 schema snapshot through Room/KSP using the matching historical source. Version 11 is already present; do not hand-author schema JSON.
- [ ] Verify every historical Room migration and backup restore from the supported legacy schemas.
- [ ] Complete failure testing for offline/network errors, provider timeout/quota/invalid key, Health Connect denial/revocation, corrupt backup, insufficient storage, process interruption and duplicate actions.
- [ ] Produce a final release APK/AAB and retain exact commit SHA, build artifacts, reports and diagnostic logs.

## Owner-controlled external dependencies

- [ ] Enable Google as a Firebase Authentication provider.
- [ ] Create/configure the OAuth 2.0 Web client and set `YOCOACH_GOOGLE_WEB_CLIENT_ID`.
- [ ] Register debug and release signing-certificate SHA-1 fingerprints with Firebase.
- [ ] Supply protected `YOCOACH_FIREBASE_API_KEY`, `YOCOACH_FIREBASE_APP_ID`, `YOCOACH_FIREBASE_PROJECT_ID` and `YOCOACH_PRIVACY_POLICY_URL` build values.
- [ ] Complete the public privacy notice with the actual controller name and monitored contact address, then publish it over HTTPS.
- [ ] Provide and securely retain the release upload keystore and protected signing secrets.
- [ ] Complete the Play Console Health Connect declaration and related privacy disclosures.
- [ ] Install the exact owner-supplied PNG icon and portrait splash binaries unchanged; current source-writing tools cannot transfer the binary files into Android resources.
- [ ] Use user-owned provider API keys for live provider integration testing. Paid usage remains disabled unless explicitly approved.

## Product/privacy limitations to resolve before production

- The manual ZIP backup is not encrypted. Export is adult-only; restore is disabled for all profiles until separate approval and end-to-end recovery verification. Users must be warned and keep the file private.
- UK child privacy and age-appropriate design review is required for the 14–17 age band. External AI API providers are disabled for this band; only supported on-device Gemini Nano is allowed.
- Firebase Firestore rules are present, but Firestore personal-record sync is not implemented. Do not imply that Google sign-in backs up or synchronises app records.
- The AI providers are direct HTTPS API connections from the device. Provider privacy, retention, regional processing, training use and billing terms must be assessed before production.
- The committed Room entity retains a nullable legacy `sleepHours` column for compatibility. Current UI and Coach context do not collect or share sleep data, and migration 12→13 clears historical values.

## Deferred by design

- Do not install a half-built app on the user's phone.
- Do not merge into `main` until all release acceptance criteria pass and the owner reviews the candidate.
- Do not enable cloud backup or personal-record sync without separate approval.
