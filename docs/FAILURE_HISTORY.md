# Yo! Coach failure history

This log records observed failures, root causes, fixes and verification status. It is not a substitute for the full CI logs.

## 2026-12-17 — Unit-test fixture failure

**Run:** `50127316337`  
**Branch:** `work/autonomous-engineering-2026-12-17`  
**Result:** 164/165 unit tests passed.

- Failing test: `CoachContextPolicyTest`.
- Root cause: the test supplied a conversation ending with an assistant message, while `CoachPromptBuilder` intentionally requires the latest message to be from the user.
- Correction: updated the fixture to include a final user message and retained the production validation.
- Follow-up run: `50128629943` reported 165/165 unit tests passing.

## 2026-12-17 — Instrumentation UI tests opened in first-run state

**Run:** `50128629943`  
**Branch:** `work/autonomous-engineering-2026-12-17`  
**Result:** unit tests, lint and debug APK compilation passed; 32 instrumentation tests ran and 4 UI tests failed.

- Failing screens expected navigation nodes such as Train and Nutrition.
- Root cause: Android Test Orchestrator clears app data between tests. The tests launched MainActivity without establishing completed onboarding and AI setup preferences, so the application correctly showed first-run setup instead of the main navigation.
- The generic touch-injection errors were secondary symptoms of missing UI nodes. ADB was connected before and after the run, the emulator booted, and disk capacity was healthy.
- Correction: added `YoCoachAndroidTestRunner` to seed a deterministic completed onboarding/AI setup state before each test activity starts.
- Verification: pending fresh phase-2 emulator run.

## 2026-12-17 — Emulator pre-launch diagnostics did not execute

**Run:** `50128629943`.

- Root cause: the emulator action executes `pre-emulator-launch-script` through `/usr/bin/sh`; the script used Bash-only `set -o pipefail`, so it exited before writing the capacity report.
- Correction: rewrote the pre-launch and instrumentation scripts using POSIX shell syntax and direct log redirection. The instrumentation script now preserves the actual Gradle exit status.
- Verification: pending fresh phase-2 emulator run.

## 2026-12-17 — Kotlin compiler daemon IPC failure

**Run:** `50128629943`.

- Observation: Kotlin compilation reported daemon connection failures before recovering and completing the debug build.
- Correction: configured `kotlin.compiler.execution.strategy=in-process` for more deterministic CI compilation.
- Verification: pending fresh phase-2 CI run.

## Open failure investigations

- Confirm the custom instrumentation runner resolves the onboarding-state failures.
- Confirm the POSIX emulator scripts produce the expected pre-launch, ADB, logcat and instrumentation reports.
- Confirm the Kotlin in-process compiler setting does not cause memory pressure.
- Confirm Room 2.8.5, Firebase BOM 35.3.0, Credential Manager 1.6.0 and target SDK 36 compile and package correctly.
- Confirm R8/resource shrinking produces a working release App Bundle.

## 2026-12-17 — CI debug signing path/alias mismatch

**Run:** `50132280723`  
**Result:** stopped before tests.

- Root cause: Gradle resolved its debug keystore to `$HOME/.config/.android/debug.keystore` with alias `AndroidDebugKey`; the first cache/keytool implementation assumed `$HOME/.android/debug.keystore` and alias `androiddebugkey`.
- Correction: the signing setup now reads the exact debug keystore path and alias from Gradle's `signingReport`, creates the key at that path if missing, then extracts SHA-1/SHA-256 with `keytool`. The cache path was aligned with the observed Android user directory.
- Verification: pending fresh phase-2 CI run.
