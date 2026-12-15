# Integration audit – Phase 1–5 readiness

Status: source review in progress; not a runtime sign-off. Reviewed against the Phase 5 branch at commit 0c68d757a1ef45c4404daf6fd7f25d4381e03ef7.

## Confirmed correction already applied

- GitHub Actions no longer attempts to commit/push generated Room schemas back to a moving feature branch.
- Workflow permissions are read-only.
- The emulator instrumentation step is now reachable after build/unit-test/lint/Android-test compilation succeeds.
- This removes the observed CI push-race failure. The replacement workflow runs are still required to prove the full test sequence passes.

## Source-review checks completed

- Workout sessions have independent IDs and are not unique by date/programme. Completion/cancellation use conditional state transitions, and in-progress sessions can be resumed.
- Programme edits preserve prescription IDs when the exercise is unchanged, protecting historical progression links.
- Nutrition totals are calculated deterministically from persisted diary rows. Food edits target an existing row and report a missing-row error.
- Hydration coach context explicitly filters drink type to WATER.
- Recovery context uses freshness filtering and does not include free-text pain notes in the coach summary.
- Coach context is built from bounded factual summaries; category consent is applied by a separate allow-list before provider use.
- Provider routing tests cover fallback after quota, no fallback after authentication/invalid request, and skipping unconfigured providers only when fallback is enabled.
- Database version 11 has a single registered migration chain from versions 1 through 11; the migration instrumentation test opens a real v1 database and relies on Room schema validation.

## Remaining verification gates

1. Complete both active CI runs, including emulator instrumentation. Review exact failed test names and logs if either run fails.
2. Confirm all migration transitions and schema snapshots are compatible, especially fresh-install schema and v1-to-v11 upgrade.
3. Verify daily dashboard aggregation from actual persisted workout, nutrition, hydration, recovery and progress records. Current repository source review confirms component-level persistence but is not proof that every dashboard screen consumes the same source of truth.
4. Verify process death/background restoration for onboarding and active workout flows on emulator/device.
5. Verify paid-provider approval is checked at the final provider invocation path, not only in setup UI.
6. Verify Gemini Nano runtime availability, model download state, system-instruction support and unsupported-device fallback on a compatible physical device.
7. Verify AI consent revocation immediately blocks subsequent requests and that no sensitive notes/photos enter prompt payloads.
8. Verify multi-provider fallback does not instantiate or charge a provider before it is actually selected for a request.
9. Verify timezone/date boundaries, future-dated manual entries, and cross-midnight workout behaviour.
10. Verify all main navigation entry points and empty/error/offline states.

## Phase 6 entry decision

Do not block Phase 6 planning on these checks. Begin implementation only after the essential CI and migration gates pass. Use the Phase 6 plan for scope and acceptance criteria. Keep trial data in a developer-only build/database, never in the normal user profile.
