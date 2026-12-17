# Yo! Coach release checklist

Release status: NOT READY. This checklist is intentionally conservative.

## Engineering and build

- [ ] Phase-2 CI passes unit tests, lint, debug APK build, release AAB build and emulator instrumentation.
- [ ] Room schema 12 snapshot is generated and committed.
- [ ] Room migration tests cover upgrades from the supported historical schema versions.
- [ ] R8/resource-shrunk release bundle is inspected for size and runtime compatibility.
- [ ] Debug and release signing identities are separate.
- [ ] Owner-controlled release keystore is configured through protected GitHub secrets; never commit it.
- [ ] Branded launcher icon and adaptive icon assets are supplied/approved.
- [ ] Version code/name and release notes are prepared.

## Firebase and account lifecycle

- [ ] Register the stable CI debug SHA-1 in Firebase and download the refreshed `google-services.json`.
- [ ] Verify adult Google sign-in on the actual app.
- [ ] Verify sign-out and authentication restoration.
- [ ] Verify Firestore authenticated owner access and unauthenticated/cross-user denial.
- [ ] Implement and test account deletion, including user-owned record deletion and recent-login handling.
- [ ] Keep cloud synchronisation disabled until explicit opt-in, data-category explanation, conflict handling and deletion are implemented.
- [ ] Confirm Spark-only operation; no Blaze upgrade or billing.

## Product and device verification

- [ ] Verify onboarding for ages 14–17 and adults.
- [ ] Verify external AI and Firebase account features remain restricted for ages 14–17.
- [ ] Verify no sleep input, display or AI context remains; confirm migration 11→12 clears old values.
- [ ] Verify weekly workout tracker plan toggles, traffic-light statuses and percentage.
- [ ] Verify one-set-at-a-time workout logging and rest timer.
- [ ] Verify multiple active programmes and workout history.
- [ ] Verify Samsung Health steps through Health Connect on the user's Samsung device.
- [ ] Verify permission grant, revocation, empty/stale step data and day rollover.
- [ ] Verify local export and implement restore before promising backup recovery.
- [ ] Verify AI provider availability, consent, age restrictions, quotas, fallback and safe failure behaviour.
- [ ] Verify offline use and app restart recovery.

## Privacy, safety and store readiness

- [ ] Publish a clear privacy notice and support contact.
- [ ] Complete appropriate UK GDPR / Data Protection Act 2018 review for health-related data.
- [ ] Complete age-appropriate design / Children's Code review for the 14+ audience.
- [ ] Document data purposes, retention, export, deletion and third-party processing.
- [ ] Complete Google Play health-app declarations and Data Safety disclosures.
- [ ] Confirm Health Connect permissions and data use match the published disclosures.
- [ ] Review exercise instructions and illustrations; keep safety notes visible.
- [ ] Ensure AI coaching does not diagnose, prescribe or silently modify programmes.
- [ ] Complete accessibility, crash, performance and minimum-Android-version testing.

## Release approval

Release may be approved only after:
1. Component verification passes.
2. System integration verification passes.
3. Release verification passes.
4. No unresolved critical security, privacy, data-loss or authentication defects remain.
5. The owner explicitly approves the signed release and publication actions.
