# CI failure triage guide

This document defines how to locate the first failing layer without confusing an app defect with a CI infrastructure failure.

## Verification layers

| Layer | CI step / evidence | Classify as |
|---|---|---|
| Runner and toolchain | Environment diagnostics, Java, SDK, ADB, Gradle | CI environment |
| Unit tests | `testDebugUnitTest`, JUnit XML and HTML reports | App logic / test |
| Static analysis | `lintDebug`, lint HTML report | Code quality / configuration |
| APK compilation | `assembleDebug assembleDebugAndroidTest`, compiler output | Kotlin / Android build |
| Emulator provisioning | Emulator runner output, ADB device list, emulator process list | CI infrastructure |
| Instrumentation execution | Connected Android test XML, logcat, activity dump | App runtime / device |
| Database migration | Migration test names and assertion stack traces | Persistence / schema |

## Required triage procedure

1. Identify the exact run, branch, commit SHA and attempt. Never compare logs from different commits as if they were the same build.
2. Find the earliest failed verification layer. Later skipped steps are consequences, not separate failures.
3. For unit tests, lint and compilation, inspect the corresponding task log and structured report. Record the first actionable error, file, line, task and test name.
4. For emulator failures, distinguish failure to create/boot/register a device from an instrumentation assertion. A missing `emulator-5554` before tests start is infrastructure; a connected device followed by a failed test is app/runtime evidence.
5. For instrumentation, inspect the failing test XML, logcat and activity dump. Capture device state before and after the test command.
6. Re-run only after a targeted correction, and compare the new run against the exact prior commit and failure signature.

## CI evidence retention

The Android CI workflow should:
- Run unit tests, lint and APK compilation as separate gates so one failure does not hide the outcome of the others.
- Continue collecting evidence after an individual gate fails.
- Upload test reports, build logs, emulator/ADB diagnostics and environment details as a single run-and-attempt-specific artifact.
- Write a concise gate-by-gate result table into the GitHub Actions job summary.
- Fail the overall job if any required gate fails, even though diagnostic collection continues.

Artifacts are retained for 14 days. Keep secrets, signing material, API keys and personal user data out of logs and test fixtures.

## Current known failure signatures (2026-12-16)

The dashboard branch has more than one historical CI attempt. The initial combined build attempt (run 49675896767) failed in the combined unit-test/lint/build step, but the later separated-gate attempts (including runs 49677757348 and 49682490565) passed unit tests, lint, and app plus instrumentation APK compilation. Their emulator instrumentation step ran but the overall verification gate failed. Therefore, the earlier statement that the current dashboard failure was a Kotlin interpolation compile error is not supported by the later run evidence and must not be repeated as the current diagnosis.

The exact instrumentation failure must be read from the run-specific diagnostic artifact before attributing it to application code or emulator provisioning. Runs 49677757348 and 49682490565 each published a diagnostic artifact. Do not treat the final enforcement step alone as the root cause.

Other runs (including the emulator investigation runs) failed after the build gates at emulator provisioning/boot. Distinguish runner assignment failures (zero job steps) from a runner that actually executed emulator setup. Do not conflate CI infrastructure failures with source compilation or instrumentation assertions.

## Status reporting rules

- Report each gate as passed, failed, skipped or not run.
- State the first failing gate and its concrete error signature.
- Separate source-review confidence from executed test evidence.
- Never label a phase complete solely because the APK compiles.
- Never provide a percentage unless it is calculated from a defined set of acceptance checks.
