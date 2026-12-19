# Yo! Coach Phase 10 — Device Acceptance and Release Preparation

**Status:** IN PROGRESS. Phase 10 baseline automated CI passed; physical-device acceptance and owner-controlled production release requirements remain outstanding.  
**Starting checkpoint:** `checkpoint/phase-9-complete-2026-12-19`  
**Starting commit:** `58c1f91b0676a4ed97295b942ee4f361a4deeb94`  
**Working branch:** `work/phase-10-device-acceptance`  
**Target hardware:** Samsung Galaxy S23, Android 17.

## 1. Checkpoint and change control

- Verified the protected Phase 9 branch resolves to the exact starting commit above.
- Created the Phase 10 working branch directly from that commit.
- No changes have been made to the Phase 9 checkpoint.
- The initial Phase 10 audit has not identified a source-code defect that justifies changing application behaviour. Existing release, health, persistence and device-readiness safeguards are retained pending automated evidence.
- This record does not claim physical-device acceptance.

## 2. Release configuration audit

| Item | Repository finding | Assessment |
|---|---|---|
| Namespace | `com.yocoach.android` | Verified by source inspection |
| Application ID | `com.yocoach.android` | Verified by source inspection |
| App label | `Yo! Coach` | Verified in manifest |
| Version | `0.2.0-trial2`, versionCode `2` | Verified in Gradle |
| Minimum SDK | API 28 (Android 9) | Verified in Gradle |
| Target SDK | API 36 | Verified in Gradle |
| Compile SDK | API 36 | Verified in Gradle |
| Java/Kotlin target | Java 17 / JVM 17 | Verified in Gradle |
| Release minification | Enabled | Verified in Gradle |
| Resource shrinking | Enabled | Verified in Gradle |
| R8 rules | Default optimized rules plus `app/proguard-rules.pro` | File present; release runtime behaviour requires build/device evidence |
| Signing | Release signing reads protected environment variables; signing is attached only when a keystore path is supplied | Unsigned release build is not a production-signed release |
| Release workflow | Manual `workflow_dispatch` workflow validates required owner secrets, signs APK/AAB, verifies signatures and uploads artifacts | Workflow source inspected; not run |
| Manifest | INTERNET, READ_STEPS, POST_NOTIFICATIONS and RECEIVE_BOOT_COMPLETED declared; launcher and Health Connect rationale components exported intentionally; reminder receiver non-exported | Source inspected |
| Cleartext traffic | Disabled | Verified in manifest |
| Backup | Android auto-backup disabled; backup and device-transfer rules explicitly exclude app data | Verified in manifest/resources |

No version bump was made: a new public release version was not part of the Phase 10 acceptance brief and no release has been published. No signing credentials, API keys or secrets were added to source.

## 3. Install and first-launch readiness

Source inspection confirms the manifest launcher entry, app label, launcher icon resources and Compose startup artwork path. Startup currently displays the approved portrait artwork before entering the existing onboarding / age eligibility / AI setup flow. The existing flow remains unchanged.

Clean install, upgrade install, first-launch visual rendering, launcher identity on Samsung One UI, and crash-free launch have **not** been physically verified.

## 4. Samsung compatibility

The app's declared minimum is Android 9 and target is API 36. Existing Compose layouts and the existing device checklist cover scrolling, touch, text scaling, TalkBack, orientation, lifecycle and notification scenarios. The manifest theme defines dark status/navigation bars. These are source-level observations, not proof of Galaxy S23 rendering.

The current automated emulator workflow uses an API 36 Google Android Test Device image with a Pixel 6 profile. It is useful automated coverage but is not a Samsung One UI device test and does not prove Android 17 hardware compatibility.

**Physical hardware verified:** None in this environment.

## 5. Health Connect / Samsung Health

Source inspection confirms:

- The integration is read-only and requests the Health Connect Steps read permission only.
- Step aggregation filters records to Samsung Health's package origin.
- Today's local-day range is calculated using the device timezone.
- Missing permission returns no step total; unavailable or update-required Health Connect states are surfaced.
- The UI clears the displayed step total when permission is missing or revoked and refreshes on resume.
- Security and general read errors are caught and shown as user-facing status.
- No sleep, heart-rate, location, background-read, historical-read or write permission is declared by this integration.

Live Samsung Health sharing, Health Connect permission screens, Samsung-origin totals, revocation and resynchronisation remain unverified until the S23 test.

## 6. Local persistence and recovery

Source inspection confirms a process-wide Room database named `yo-coach.db`, a version-18 database declaration and an explicit migration chain from 1→2 through 17→18. Android auto-backup and device-transfer of app-private data are disabled, consistent with the local-first decision. Manual export exists; restore remains disabled in the product safeguards and must not be advertised as an available recovery path.

The committed Room schema directory currently contains snapshots 7, 9, 10 and 11 only, while the database source is version 18. This is a documentation/evidence gap for schema traceability. It is not evidence that migrations are broken, and no schema was fabricated. The latest successful automated instrumentation evidence must be reviewed for migration coverage; the missing historical snapshots should be retained as an explicit limitation unless genuine generated schema artifacts can be recovered from a successful build.

Force-stop/relaunch, process death during a workout, real device restart, storage pressure and user-data retention have not been exercised on the S23.

## 7. Release artefacts and signing

The Android CI workflow is configured to compile an unsigned release APK and AAB. A separate manual release workflow is configured for signed outputs and checks the required privacy URL, Firebase/OAuth configuration and upload-keystore secrets before building.

The manual signing workflow has not been run in this phase. No production signing credential is available to this audit. A signed production APK/AAB therefore cannot be claimed. The owner must supply the protected release values and keystore through the documented secret mechanism. Never commit the keystore or print secrets.

## 8. Physical-device acceptance record

### Verified automatically / by source inspection

- [x] Phase 9 checkpoint ref and exact starting SHA verified.
- [x] Phase 10 working branch created from the exact starting SHA.
- [x] Application ID, namespace, version and SDK values inspected.
- [x] Manifest permissions and exported component declarations inspected.
- [x] Release minification, resource shrinking and ProGuard file inspected.
- [x] Release signing configuration and manual signing workflow inspected.
- [x] Health Connect read-only Steps and Samsung-origin filtering inspected.
- [x] Room version, migration chain and local backup policy inspected.
- [x] Phase 10 baseline automated unit/lint/build/instrumentation/unsigned-release verification: run 1109 on exact baseline SHA `1e4d2997c877d4b3f4e8f10b4b09386e7f224581` passed. The later integrated Phase 11 branch also passed run 1125 on `014836d9a8169355c96f085544f49b5c57ec5e63`.
- [ ] Release APK/AAB output existence and package metadata (pending CI artifacts).

### Verified on physical hardware

- None. No Galaxy S23 was connected or available to this repository session.

### Awaiting physical hardware

- [ ] Install the Phase 10 debug APK on the Samsung Galaxy S23 running Android 17.
- [ ] Confirm clean install and first launch.
- [ ] Confirm launcher/adaptive icon, platform splash and Compose portrait splash.
- [ ] Complete onboarding and test relaunch persistence.
- [ ] Check status/navigation bars, cut-outs, gesture navigation and edge-to-edge spacing.
- [ ] Check display scaling, large font, keyboard, focus, scrolling and screen overflow.
- [ ] Exercise bottom navigation and every primary workflow.
- [ ] Test notification permission granted/denied, reminder delivery, reboot and battery restrictions.
- [ ] Connect Samsung Health to Health Connect and grant Steps read permission.
- [ ] Compare today's Yo! Coach total with Samsung Health's shared step records.
- [ ] Revoke permission and confirm data clears; regrant and confirm sync recovers.
- [ ] Confirm no sleep data is requested or displayed.
- [ ] Force-stop and relaunch; restart the phone and confirm local records remain.
- [ ] Exercise airplane mode and return online.
- [ ] Check TalkBack, touch target usability and contrast.
- [ ] Record Android version/build number, app version, date, outcomes and screenshots for failures.

## 9. Current blockers / limitations

1. **Physical device:** no S23 hardware session has occurred; Samsung One UI and Android 17 acceptance remain outstanding.
2. **Automated verification:** Phase 10 baseline CI run 1109 passed on its exact commit; the integrated Phase 11 branch's run 1125 also passed. A post-CI-workflow-change run is still required.
3. **Signed production release:** owner-controlled signing keystore and protected Firebase/OAuth/privacy configuration are required. The signed workflow is not run.
4. **Schema traceability:** Room version 18 is declared but only snapshots 7, 9, 10 and 11 are committed. Do not invent missing snapshots.
5. **Production readiness:** public privacy-policy publication and Google/Firebase OAuth setup remain owner-side release requirements documented in `docs/EXTERNAL_CONFIGURATION.md`.

## 10. Phase 10 exit decision

Phase 10 is **not complete** until its automated verification passes and the remaining device-dependent work is either genuinely completed on the Galaxy S23 or explicitly retained as a hardware acceptance dependency. A successful emulator run cannot be relabelled as physical-device acceptance. Phase 11 is active on `work/phase-11-master-product-audit`; it is a separate whole-product audit and is not complete.


## Phase 10 branch verification trigger

The audit record was committed at `78a5401292f006eba66e597cacba0ecd71e5ccc6`. The branch head was verified against that commit. The CI run list was initially empty immediately after the Git ref update, so this follow-up documentation commit is used to generate a normal branch push event and request the repository's existing Android CI workflow. Automated results must be read from the run attached to the resulting commit; no pass is assumed.


---

## Automated verification update — 19 December 2026

The automated Phase 10 verification pending above has since completed successfully on this document's baseline commit `1e4d2997c877d4b3f4e8f10b4b09386e7f224581`.

- GitHub Actions workflow: **Android CI**, run **1109**, ID `50540372385`.
- Unit tests: passed.
- Android lint: passed.
- Debug app and instrumentation APK compilation: passed.
- Emulator instrumentation: **70 tests, 0 failures, 0 errors, 0 skipped**.
- Unsigned release APK and App Bundle compilation: passed.
- The emulator used API 36 Google ATD with Pixel 6 profile. It is not Samsung Galaxy S23 physical-device verification.
- The workflow produced a diagnostic artifact. No signed production APK/AAB is claimed.

**Updated exit position:** automated Phase 10 gates are green. Physical Galaxy S23 acceptance and owner-controlled signing, OAuth and published privacy-policy requirements remain outstanding. Phase 10 is therefore still in progress; no Phase 10 completion checkpoint is claimed.


## Phase 10 / Phase 11 automated verification update — 19 December 2026

The Phase 10 baseline verification is no longer pending. Android CI run **1109 / ID 50540372385** passed on the exact Phase 10 baseline SHA `1e4d2997c877d4b3f4e8f10b4b09386e7f224581`. Its recorded result was 251 unit tests and 70 emulator instrumentation tests passing, with lint, debug/test APK and unsigned release APK/AAB compilation passing.

The integrated Phase 11 branch subsequently passed Android CI **run 1125 / ID 50546634106** on `014836d9a8169355c96f085544f49b5c57ec5e63`: 251 unit tests passed, lint reported 0 errors (47 warnings, 11 hints), 70 emulator instrumentation tests passed, and debug/instrumentation plus unsigned release APK/AAB compilation passed.

Neither run constitutes physical Galaxy S23 acceptance or signed production release acceptance. The latest Phase 11 CI workflow reliability change requires another run before the final verification record is closed.
