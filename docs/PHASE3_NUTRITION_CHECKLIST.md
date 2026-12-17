# Phase 3: Nutrition

Status: source implementation prepared for consolidated verification. This is not a build, test, lint, emulator or release-verification report.

## Scope and source review

- [x] Local-first food diary with manual entry, edit and delete.
- [x] Food catalogue seeded from the bundled 461-item USDA-derived reference dataset; search is offline.
- [x] Per-100 g reference values scale to user-entered portions. Portion validation accepts finite values above 0 g through 5,000 g.
- [x] Fractional portions preserve calculation precision; displayed values use one decimal place.
- [x] Manual nutrition values reject negative, non-finite and unusually large entries.
- [x] Diary dates are checked as real canonical ISO calendar dates.
- [x] Source attribution is retained for manual, catalogue, recipe-estimate and photo-reviewed entries.
- [x] Thirty meal ideas include ingredients, preparation estimates, illustrative photos and estimated one-serving nutrition.
- [x] Recipe estimates scale from 0.1 to 10 servings and the UI asks the user to confirm the recipe and portion.
- [x] Recipe-estimate confirmation is now also enforced by the domain validator, not just the Compose screen. Editing a previously confirmed recipe estimate retains its confirmed status. A unit test covers both rejection and acceptance paths.
- [x] Photo-assisted dish recognition is on-device and requires the user to confirm/correct the dish. It does not infer ingredients, allergens, portion size or nutrition.
- [x] Food-photo imports are privately stored, orientation corrected, downscaled, previewed off the main thread and cleaned up only when no diary entry references them.
- [x] Hydration entries support water, milk, juice and other drink types; only water contributes to the water total. Volume is limited to 1–5,000 ml per entry.
- [x] Adult daily and rolling seven-calendar-day nutrition summaries are available.
- [x] Under-18 mode suppresses calorie/macro entry and totals and uses a meal journal. Historical nutrition values are not displayed in youth mode.
- [x] Food reference data, meal imagery, classifier model and attribution/licensing notes are bundled for offline use.

## Phase 3 correction made

The recipe-estimate confirmation check previously lived only in the Nutrition screen. FoodLogDraft validation now rejects MEAL_SUGGESTION_ESTIMATE records unless the caller supplies the transient confirmation flag. The flag is not persisted as personal data; it is re-checked whenever a draft is added or updated. Editing an existing estimate marks the already-confirmed estimate as confirmed so an ordinary edit remains possible.

## Known limitations and release gates

- USDA-derived catalogue values are generic reference values per 100 g, not brand- or recipe-specific guarantees. Package labels and actual preparation may differ.
- Meal nutrition values are estimates. Users must verify the ingredients, cooking method and serving. Illustrative photos are not exact recipe or portion representations.
- Halal-friendly meal suggestions and the catalogue filter do not certify ingredients or meat supply. Users must verify meat certification, sauces, seasonings, additives and packaged ingredients.
- The food classifier is a dish-label suggestion only; it is not reliable for allergens, ingredients or nutrition and may be biased toward its training data.
- Under-18 nutrition uses a meal journal, but the broader app remains blocked on a dedicated UK child-privacy, safeguarding, retention and age-appropriate nutrition review. The age is self-declared.
- Food-photo storage and deletion, date rollover, time-zone behavior, accessibility, locale/RTL behavior and real-device camera/photo-picker flows still require runtime verification.
- Existing historical records may contain legacy data that is hidden in youth mode; retention and deletion policy still needs a product/legal decision.

## Verification status

Source and test files were reviewed/updated. Tests were written but deliberately not executed. No Gradle build, unit tests, lint, emulator, instrumentation, APK installation, or GitHub Actions run was started. Existing Actions runs were left untouched. Phase 3 is not marked as passed until the final consolidated verification phase.

## Next phase

Proceed to Phase 4: Recovery, readiness and adaptive coaching context. Keep AI provider requests disabled and preserve user approval for any proposed training changes.
