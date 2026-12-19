# Phase 4 — Nutrition, Hydration and Meal Planning

**Repository:** `shoaib18590-spec/yo-coach-android`  
**Working branch:** `work/device-trial-feedback-2026-12-18`  
**Baseline commit:** `f6db37d504ab65e40e32c4b751c81990051e7233`  
**Status:** IN PROGRESS.  
**Verification:** NOT RUN by instruction. No Gradle build, Kotlin compilation, unit/instrumentation test, lint, emulator, APK/AAB or CI execution is authorised in this phase.

## Scope and delivery rules

Complete the nutrition diary, food catalogue and manual entry, barcode lookup, food-photo workflow, meal suggestions, Meal Planner, editing/deletion, planned-meal-to-diary handoff, hydration logging, daily summaries, weekly insights, user-controlled nutrition targets and local persistence. Preserve the six primary tabs, existing visual identity, prior phases, age eligibility and privacy rules. Keep data local-first. Do not add a grocery-list workflow. A planned meal must not silently become a diary record; the user must review and save it.

## Requirement register

| # | Requirement | Baseline source evidence | Current status |
|---|---|---|---|
| 1 | Food diary | `NutritionScreen.kt`, `FoodLogDao`, `FoodLogRepository`, `FoodLogEntity` provide date-scoped Room-backed entries. | IMPLEMENTED; category/edit flow strengthened |
| 2 | Food catalogue | `FoodCatalogDao`, `FoodCatalogSeeder`, `FoodCatalogEntity` and catalogue search in Nutrition. | IMPLEMENTED; source review pending |
| 3 | Manual nutrition entry | Validated `FoodLogDraft` and manual entry form. | IMPLEMENTED |
| 4 | Barcode scanning and lookup | ML Kit scanner and `OpenFoodFactsRepository`; package-label verification caveat shown to user. | IMPLEMENTED; device verification pending |
| 5 | Food photo handling | Private `FoodPhotoStorage`, image selection, preview, recognition suggestions and cleanup paths. | IMPLEMENTED; lifecycle/device verification pending |
| 6 | Meal suggestions | `MealSuggestionCatalog`, serving scaling and explicit estimate confirmation. | IMPLEMENTED |
| 7 | Meal Planner | `MealPlannerScreen`, `PlannedMealEntity` and `PlannedMealDao`; date and meal-slot planning. | IMPLEMENTED |
| 8 | Meal edit/delete | Planner edit/remove confirmation; diary edit/delete confirmation. | IMPLEMENTED; source regression coverage pending execution |
| 9 | Load planned meals into diary | Planner passes the meal name to Nutrition as a prefilled editable draft; no automatic diary insert. | IMPLEMENTED |
| 10 | Hydration logging | Room-backed `HydrationEntryEntity`/DAO, drink type, volume validation and deletion. | IMPLEMENTED |
| 11 | Daily nutrition summaries | Daily totals and target-progress calculation; Today/Week selector and hydration totals. | IMPLEMENTED |
| 12 | Weekly nutrition insights | Seven-day food/hydration summary and consistency insights. | IMPLEMENTED; category insight quality improved by diary category support |
| 13 | Nutrition target calculations | User-controlled energy and macro targets feed daily consumed/remaining/percentage calculations. Under-18 mode suppresses calorie/macro targets. | IMPLEMENTED as target-progress calculations; target values remain optional and user-entered |
| 14 | Persistence | Room entities/DAOs/repositories; Meal Planner legacy preference migration; existing schema migration chain. | IMPLEMENTED; migration and process-death verification deferred to Phase 9 |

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

## Remaining implementation audit

Before closing Phase 4, inspect the full food catalogue seed and source attribution, photo import/recognition failure paths and file cleanup, barcode parsing and no-result/error states, Meal Planner legacy migration retry behaviour (the idempotent bulk-import correction is now in source), all destructive confirmation paths, date-boundary handling, summary empty states, target validation and backup/reset coverage. Resolve any actual source gaps found. Keep implementation status separate from verification status.

## Verification gate

All authored tests remain unexecuted. Phase 9 owns the first complete verification programme, including database migrations, nutrition workflows, age gates, persistence, photo cleanup, barcode/device behaviour, summaries, navigation and regression coverage. Phase 10 owns physical-device acceptance.
