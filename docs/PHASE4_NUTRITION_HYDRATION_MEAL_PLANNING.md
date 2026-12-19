# Phase 4 — Nutrition, Hydration and Meal Planning

**Repository:** `shoaib18590-spec/yo-coach-android`  
**Working branch:** `work/device-trial-feedback-2026-12-18`  
**Baseline commit:** `f6db37d504ab65e40e32c4b751c81990051e7233`  
**Status:** COMPLETE — implementation/source close-out.  
**Verification:** NOT RUN by instruction. No Gradle build, Kotlin compilation, unit/instrumentation test, lint, emulator, APK/AAB or CI execution is authorised in this phase.

## Scope and delivery rules

Complete the nutrition diary, food catalogue and manual entry, barcode lookup, food-photo workflow, meal suggestions, Meal Planner, editing/deletion, planned-meal-to-diary handoff, hydration logging, daily summaries, weekly insights, user-controlled nutrition targets and local persistence. Preserve the six primary tabs, existing visual identity, prior phases, age eligibility and privacy rules. Keep data local-first. Do not add a grocery-list workflow. A planned meal must not silently become a diary record; the user must review and save it.

## Requirement register

| # | Requirement | Baseline source evidence | Current status |
|---|---|---|---|
| 1 | Food diary | `NutritionScreen.kt`, `FoodLogDao`, `FoodLogRepository`, `FoodLogEntity` provide date-scoped Room-backed entries. | COMPLETE |
| 2 | Food catalogue | `FoodCatalogDao`, `FoodCatalogSeeder`, `FoodCatalogEntity` and catalogue search in Nutrition; bundled 461-item catalogue seeds transactionally and supports offline search. | COMPLETE |
| 3 | Manual nutrition entry | Validated `FoodLogDraft` and manual entry form. | IMPLEMENTED |
| 4 | Barcode scanning and lookup | ML Kit scanner and strict Open Food Facts parser; package-label verification caveat shown to user. | COMPLETE (device verification deferred) |
| 5 | Food photo handling | Private `FoodPhotoStorage`, bounded image import, EXIF correction, preview, recognition suggestions, shared-reference cleanup and orphan cleanup. | COMPLETE (device verification deferred) |
| 6 | Meal suggestions | `MealSuggestionCatalog`, serving scaling and explicit estimate confirmation. | IMPLEMENTED |
| 7 | Meal Planner | `MealPlannerScreen`, `PlannedMealEntity` and `PlannedMealDao`; date and meal-slot planning. | IMPLEMENTED |
| 8 | Meal edit/delete | Planner edit/remove confirmation; diary edit/delete confirmation and reference-safe photo cleanup. | COMPLETE (verification deferred) |
| 9 | Load planned meals into diary | Planner passes the meal name to Nutrition as a prefilled editable draft; no automatic diary insert. | IMPLEMENTED |
| 10 | Hydration logging | Room-backed `HydrationEntryEntity`/DAO, drink type, volume validation and deletion. | IMPLEMENTED |
| 11 | Daily nutrition summaries | Daily totals and target-progress calculation; Today/Week selector and hydration totals. | IMPLEMENTED |
| 12 | Weekly nutrition insights | Seven-day food/hydration summary and consistency insights. | IMPLEMENTED; category insight quality improved by diary category support |
| 13 | Nutrition target calculations | User-controlled energy and macro targets feed daily consumed/remaining/percentage calculations. Under-18 mode suppresses calorie/macro targets. | IMPLEMENTED as target-progress calculations; target values remain optional and user-entered |
| 14 | Persistence | Room entities/DAOs/repositories; idempotent Meal Planner legacy preference import; existing schema migration chain. | COMPLETE (migration/process-death verification deferred) |

## Source correction delivered

The `food_logs` Room entity already had a nullable `mealCategory` column, but `FoodLogDraft` and repository mappings did not carry it. The diary could not assign a meal category and an edit could write `null` over an existing category. The correction:

- Adds validated optional Breakfast, Lunch, Dinner and Snack categories to `FoodLogDraft`.
- Carries the category through repository insert and update mappings.
- Adds category selection to the Nutrition entry editor and restores the saved category when editing.
- Displays the category in diary entries and treats a changed category as an unsaved draft.
- Extends the existing food-edit instrumentation test source to cover category persistence and invalid-category rejection. The test has not been run.

No Room schema change is required because the nullable `mealCategory` column already exists in the current entity/schema.

The legacy Meal Planner preference-to-Room import previously inserted records one at a time with an abort-on-conflict policy. If an import partially succeeded and then failed, a later retry could hit already-inserted IDs and fail again. The migration now uses an idempotent bulk insert that ignores existing IDs, preserving saved Room rows and allowing safe retries. A DAO regression test source was added; it remains unexecuted.

## Safeguards retained

- Under-18 mode remains meal-journal-focused and does not expose personal calorie/macro targets or barcode nutrition lookup.
- Food-photo recognition and recipe values remain estimates requiring user review; estimates are not presented as verified measurements.
- Open Food Facts results remain identified as community-sourced and users are told to check the package label.
- Planned meals only prefill the diary editor. Saving remains an explicit user action.
- Nutrition targets remain optional and user-controlled; the Coach does not silently modify them.
- No destructive database fallback or automatic cloud backup is introduced.

## Implementation close-out

The source audit is complete for all 14 Phase 4 requirements. The two source defects found during the audit were corrected on the active branch:

1. Meal diary category was present in the Room entity but missing from the draft/repository/UI path. The category now flows through create, edit, display and validation.
2. Legacy Meal Planner migration used per-row abort-on-conflict insertion. It now uses idempotent bulk insertion so a retry after a partial migration does not repeatedly fail on duplicate IDs.

The source review also covered the bundled catalogue and transactional refresh, manual portion scaling, barcode matching and missing-value handling, private food-photo import/EXIF/cleanup, recipe estimate confirmation, planner edit/delete and explicit diary handoff, hydration validation and logging, daily/weekly summary calculations, user-entered nutrition target progress, backup/reset preference coverage, and Room persistence. Regression test source exists or was added for these workflows; none of it has been executed.

**Phase 4 is implementation-complete, not verified.** This close-out does not claim successful compilation, test execution, migration execution, emulator behaviour or physical-device acceptance.

## Verification gate

All authored tests remain unexecuted. Phase 9 owns the first complete verification programme, including database migrations, nutrition workflows, age gates, persistence, photo cleanup, barcode/device behaviour, summaries, navigation and regression coverage. Phase 10 owns physical-device acceptance.
