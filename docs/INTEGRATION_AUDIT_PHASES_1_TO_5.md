# Integration audit – Phase 1–5 readiness

Status: source review in progress; not a runtime sign-off. The CI source branches reviewed on 2026-12-15 were:
- Phase 1–4: `f03ec5891e7bc188aea44b93fb19773f23e72c9d`
- Phase 5: `1e334383e2daf996da737df37c7ea41738e35304`

## Confirmed correction already applied

- GitHub Actions no longer attempts to commit/push generated Room schemas back to a moving feature branch.
- Workflow permissions are read-only.
- The emulator instrumentation step is now reachable after build/unit-test/lint/Android-test compilation succeeds.
- The emulator configuration was reduced to API 34 / 2 cores / 3 GB RAM with a Pixel 6 profile and no back camera. The active runs are required to prove this works reliably.

## Source-review checks completed

- Workout sessions have independent IDs and are not unique by date/programme. Completion/cancellation use conditional state transitions, and in-progress sessions can be resumed.
- Programme edits preserve prescription IDs when the exercise is unchanged, protecting historical progression links.
- Nutrition totals are calculated deterministically from persisted diary rows. Food edits target an existing row and report a missing-row error.
- Hydration dashboard totals use a SQL filter for `drinkType = 'WATER'`.
- Recovery context uses freshness filtering and does not include free-text pain notes in the coach summary.
- Coach context is built from bounded factual summaries; category consent is applied by a separate allow-list before provider use.
- Provider routing tests cover fallback after quota, no fallback after authentication/invalid request, and skipping unconfigured providers only when fallback is enabled.
- Database version 11 has a continuous registered migration path: 1→2→3→4→5→6→7→8→9→10→11.
- The v1→v11 instrumentation test seeds legacy food, workout and hydration rows, opens the database using the production migration list, checks Room's final schema validation, verifies selected data preservation, checks media/coach/catalogue tables and runs `PRAGMA foreign_key_check`.

## Findings from the parallel migration and dashboard audit (2026-12-15)

### Database migrations

- **No missing migration edge was found in the registered chain.** The SQL sequence creates the new tables/columns in the order expected by the version-11 entity model.
- **The current migration test is a useful end-to-end upgrade test, but its coverage is narrow.** It starts at v1 and validates the final v11 schema. It does not independently exercise each intermediate starting version (v7, v8, v9, v10), nor does it explicitly build a fresh v11 database and assert its schema.
- **Schema snapshot coverage is incomplete in the repository tree.** Snapshots 7, 9, 10 and 11 are present, while 8 and earlier snapshots are not present in the checked tree. In particular, the missing v8 snapshot makes the 7→8→9 transition harder to review against a checked-in Room schema.
- Follow-up: add migration tests for each supported prior version and a fresh-install schema test. Add/restore the v8 snapshot if v8 was a released or otherwise supported database version. Preserve representative rows across each tested upgrade, and validate foreign keys and indices as well as columns.

### Dashboard data flow

- The Home screen reads persisted Room flows for today's food rows, workout sessions, water volume and body-weight history. Nutrition totals are calculated from the observed food rows; workout counts distinguish completed and in-progress sessions; water is filtered to water only; latest weight comes from the persisted progress DAO.
- **The Home screen currently does not surface recovery check-ins or body measurements**, despite both being persisted and used elsewhere in the app. This is a product/data-integration gap if the intended dashboard is meant to summarise all five domains.
- **The dashboard date is captured once with `remember { LocalDate.now().toString() }`.** If the activity remains alive across local midnight or the device timezone/date changes, the dashboard can continue observing the previous date until the composable is recreated. Add a lifecycle/time-boundary refresh strategy and test midnight/timezone transitions.
- Dashboard reads are currently assembled directly in `MainActivity.kt`, rather than through one dashboard repository/use-case. This is not inherently incorrect, but makes aggregation logic harder to unit-test and increases the risk that screens calculate daily totals differently. A single testable dashboard summary source is recommended before Phase 6 app assembly.
- The dashboard shows today's totals and the latest weight, but this source review does not establish that weekly progress, recovery readiness, or cross-midnight session grouping is presented consistently across all screens.

These are source-review findings, not proof of runtime failure. **Implementation has now been made on draft PR #7** (`fix/dashboard-date-and-summary` → `feature/integration-phases-1-to-4`): the Home date refreshes once per minute, Home reads a single `DashboardRepository` summary, and latest recovery/body-measurement records are surfaced. The PR also adds a fresh-install schema test and direct migration-edge checks for 7→8→9→10→11. These changes are not merged and remain subject to CI.

## Remaining verification gates

1. Re-run and complete the CI checks after the emulator failure is addressed. The latest Phase 1–4 and Phase 5 instrumentation logs show the emulator never registered as `emulator-5554` (`adb: device 'emulator-5554' not found`) and the runner ended with `Timeout waiting for emulator to boot`; this is an emulator provisioning/boot failure, not an app test assertion.
2. Review and pass the new fresh-install and intermediate migration instrumentation tests in draft PR #7; the existing v1→v11 end-to-end migration test remains.
3. Pass CI for the dashboard date refresh and unified persisted dashboard summary in draft PR #7; add explicit midnight/time-zone and dashboard aggregation tests where practical.
4. Verify process death/background restoration for onboarding and active workout flows on emulator/device.
5. Verify paid-provider approval is checked at the final provider invocation path, not only in setup UI.
6. Verify Gemini Nano runtime availability, model download state, system-instruction support and unsupported-device fallback on a compatible physical device.
7. Verify AI consent revocation immediately blocks subsequent requests and that no sensitive notes/photos enter prompt payloads.
8. Verify multi-provider fallback does not instantiate or charge a provider before it is actually selected for a request.
9. Verify timezone/date boundaries, future-dated manual entries, and cross-midnight workout behaviour.
10. Verify all main navigation entry points and empty/error/offline states.

## Phase 6 entry decision

Do not block Phase 6 planning on these checks. Begin implementation only after the essential CI and migration gates pass. Use the Phase 6 plan for scope and acceptance criteria. Keep trial data in a developer-only build/database, never in the normal user profile.
