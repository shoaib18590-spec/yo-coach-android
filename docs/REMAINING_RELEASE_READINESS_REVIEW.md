# Remaining Release-Readiness Review

Review date: 2026-12-17

This is a source and existing-CI-evidence review. No new build, unit-test, lint, instrumentation, or emulator run was started for this review.

## Scope and branch state

The relevant draft work is split across separate branches and is not yet one integrated release candidate:

- PR #5: Phase 1–4 integration branch.
- PR #6: Phase 5 AI-provider work, based on its own Phase 5 branch.
- PR #7 and PR #8: dashboard and training date-refresh fixes, targeting the Phase 1–4 feature integration branch.
- PR #9: final AI sharing-consent gate, targeting the Phase 5 branch.
- PR #10: emulator disk/acceleration investigation, based on the Phase 1–4 integration branch.

All are draft/unmerged in the reviewed repository state. Do not assume that fixes on one head branch are present in another. Reconcile the branch graph before calling the combined app release-ready.

## Database and data protection

- Room schema is version 11.
- The production database builder registers the explicit migration chain from version 1 through version 11.
- No destructive migration fallback is configured. This is the correct default for personal training, nutrition, progress, recovery and conversation records.
- Existing instrumentation coverage includes a real version-1 database opened through Room, a fresh-install version-11 schema check, intermediate migration checks for versions 7–11, and foreign-key checks.
- The current app disables Android automatic backup with `android:allowBackup="false"`. This review branch also adds explicit Android 12+ `dataExtractionRules` exclusions for cloud backup and device transfer across app files, databases, shared preferences and external app storage. This keeps the local-only privacy choice explicit on newer Android versions, but means users have no system backup path.
- Manual export and restore are not implemented. README documentation identifies them as planned work.

Before release, add a versioned, user-initiated backup format and test at least: interrupted export, insufficient storage, corrupted/truncated archive, wrong app/schema version, duplicate restore, partial photo files, missing photo references, path traversal entries, database integrity/foreign-key checks, and rollback when restore fails. The archive must include the Room database, referenced private food photos and required local preferences; it must not include Android Keystore private key material. Restore should validate fully before replacing live data and preserve a recoverable pre-restore state until the replacement is confirmed.

## Samsung Health / Health Connect and Android permissions

This review branch now contains the first Health Connect implementation slice:

- Adds the stable Health Connect 1.1.0 client.
- Declares only `android.permission.health.READ_STEPS`.
- Adds the Health Connect provider package query and permission-rationale intent filter.
- Adds `SamsungHealthStepsRepository`, which aggregates only records attributed to Samsung Health's package name (`com.sec.android.app.shealth`) and uses local-day boundaries in the device timezone.
- Adds a Profile card to request the step permission, show today's Samsung Health total, refresh on demand, and report unavailable/revoked/error states.

This is source committed but not compiled or exercised. It does not yet implement scheduled/background refresh, persisted sync history, or a full device test matrix.

Recommended integration boundary:

- Read steps through Health Connect. Samsung Health should be treated as a Health Connect data source, not as a direct private Samsung Health database integration.
- The current implementation requests only step-read access. Do not request write, background-read, history, sleep, heart-rate or location permissions unless a separately approved feature needs them. Health Connect normally limits reads to the 30 days before permission was granted; no history permission is requested.
- Check provider availability and permission state on every resume/sync; handle revocation, empty data, stale data, duplicate records and partial-day totals without breaking manual tracking.
- Provide a visible connection/sync toggle, last-sync time, permission-management route and a useful no-access state.
- Test permission granted, denied, denied twice, revoked in Settings, Health Connect unavailable, Samsung Health not syncing, no records, timezone/day rollover and duplicate source records.

Current permission review:

- Phase 1–4 declares notification and boot permissions.
- The Phase 5 AI branch adds Internet permission and disables cleartext traffic.
- Reminder permission is requested only when a reminder is enabled, and notification delivery catches permission revocation safely.
- Food photo capture uses the external camera capture contract and gallery selection uses the content picker. The reviewed flow does not require broad storage permission or a direct camera permission.
- No Health Connect permissions are present yet.

Health Connect access also requires a Play Console health-app declaration, an in-app and public privacy disclosure, and a clear explanation of how step data is used. Request the minimum necessary data types.

## Automated test isolation and reporting

Existing historical evidence for commit `9d43de867ca1479fb4fdc59aba95ffdbc47fd3e7`:

- 117 unit tests passed, with zero failures/errors/skips.
- Android lint completed with zero errors and 17 warnings.
- Debug APK and debug instrumentation APK both compiled successfully.
- Emulator instrumentation failed before a device was available to ADB. The diagnostic artifact showed no registered device and no surviving emulator process. Disk capacity before AVD setup showed approximately 12 GB available.
- The later PR #10 workflow attempt had no recorded steps or diagnostic artifact, so it does not prove the disk/TCG changes fixed the emulator.

Source-review findings and hardening applied on this review branch:

- Android Test Orchestrator is now configured with per-test app-data clearing to reduce cross-test contamination from SharedPreferences and app-private files.
- The emulator test script now enables `pipefail`, so a failed Gradle instrumentation command cannot be masked by a successful `tee`.
- The ADB property capture redirection is corrected.
- Missing KVM is treated as a supported TCG fallback condition rather than an unconditional pre-launch failure.
- The connected Android test report directory is included in artifact collection.

These changes have not yet been executed. Keep the next full run on hold until the remaining source and configuration work is ready.

## Emulator reliability

The prior documented failure signature was insufficient runner disk capacity while creating the AVD userdata partition. The PR #10 approach reclaims unused runner toolchains, records disk and AVD capacity, checks KVM permissions and opts into TCG when hardware acceleration is unavailable.

The historical evidence confirms that the failure happened before instrumentation assertions. It does not yet establish whether disk cleanup alone, KVM availability, TCG performance, or a combination is decisive. The PR #10 run has no usable step logs, so the root-cause fix remains unverified.

The next run should record disk/inode capacity after cleanup and immediately before AVD creation, AVD config and userdata image size, acceleration check, ADB registration, boot completion, and instrumentation XML. Classify emulator provisioning separately from app test failures.

## Release configuration

Current reviewed configuration:

- Minimum SDK 28 (Android 9), compile/target SDK 35.
- Version code 1 and version name 0.1.0.
- Compile/target SDK are currently 35. For a new Google Play app or app update submitted after 31 August 2026, target API 36 is required; migrate to API 36 and test its behaviour changes before release.
- Release minification is disabled.
- No release signing configuration is present.
- The ProGuard rules file is only a placeholder.
- Historical lint reported 17 warnings and 4 informational notices: 13 dependency-update suggestions, target API age, backup extraction rules, an obsolete SDK guard, a missing app icon, and four Compose primitive-state boxing notices. This review branch addresses the explicit backup extraction rules and obsolete SDK guard; those fixes are not yet lint-verified. The missing app icon and target API 36 migration remain release blockers. Dependency suggestions should be upgraded deliberately with compatibility tests, not blindly.

Before a distributable release, add the final app icon, establish versioning, configure release signing from a user-controlled keystore and CI secrets (never commit the keystore or passwords), verify the signed APK/AAB, and exercise a minified release build with narrowly scoped keep rules. The app also needs a public, app-specific privacy policy and completed Play Console declarations before publication.

## External configuration still required

1. **Health Connect / Samsung Health:** the initial code-side step reader is now committed on this branch; still test on a Samsung phone, enable Samsung Health sharing with Health Connect, grant Yo! Coach step-read permission, and complete the Play Console health-app declaration and privacy disclosures.
2. **Google Sign-In:** this is not implemented in the reviewed source. If retained as a requirement, create a Firebase project, register the Android application ID, add debug and release signing-certificate SHA-1 fingerprints, enable Google as an Authentication provider, add the required Credential Manager/Firebase dependencies, and add the resulting app-level `google-services.json`. Do not commit any service-account secrets.
3. **AI providers:** Phase 5 uses direct user-supplied provider API keys, encrypted locally with Android Keystore. No provider key is committed. Gemini Nano is device/AICore dependent; cloud providers require the user to supply and authorise their own keys and understand provider quotas/billing. A consumer AI subscription is not an API credential.
4. **Release signing:** the owner must create and securely retain the release keystore and provide its values through protected local/CI secrets.
5. **Play publication:** supply the public privacy-policy URL, app icon/store assets, Data safety and Health apps declarations, and complete any Play review requested for the final permission set.

The CircleCI connection is not a blocker for the current verification design: the repository's active verification pipeline is GitHub Actions. Do not introduce a second CI system unless there is a separate reason to do so.

## Exit criteria before the full verification run

- Merge/rebase the approved draft fixes into one candidate branch without losing their independent review history.
- Implement and test backup/restore.
- Implement and test Health Connect step reading and permission revocation.
- Complete Google Sign-In only if it remains in scope.
- Add the app icon and secure release-signing configuration.
- Confirm the final privacy policy and Play declarations.
- Then run unit tests, lint, debug/release compilation, isolated instrumentation tests and emulator boot diagnostics against one recorded commit SHA.
