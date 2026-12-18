package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertEquals
import org.junit.Test

class FoodLogValidatorTest {
    private fun draft(
        description: String = "Chicken karahi",
        kcal: Double = 540.0,
        protein: Double = 42.0,
        carbs: Double = 18.0,
        fat: Double = 30.0
    ) = FoodLogDraft(
        description = description,
        loggedAtEpochMillis = 1_800_000_000_000,
        localDate = "2026-12-15",
        energyKcal = kcal,
        proteinGrams = protein,
        carbohydrateGrams = carbs,
        fatGrams = fat
    )

    @Test fun acceptsNormalEntryWithoutMealCategory() {
        assertEquals(FoodLogValidation.Valid, FoodLogValidator.validate(draft()))
    }

    @Test fun rejectsBlankDescription() {
        assertEquals(
            FoodLogValidation.Invalid("Add a food or drink description."),
            FoodLogValidator.validate(draft(description = " "))
        )
    }

    @Test fun rejectsNegativeAndNonFiniteNutritionValues() {
        assertEquals(
            FoodLogValidation.Invalid("Nutrition values must be finite and cannot be negative."),
            FoodLogValidator.validate(draft(kcal = -1.0))
        )
        assertEquals(
            FoodLogValidation.Invalid("Nutrition values must be finite and cannot be negative."),
            FoodLogValidator.validate(draft(protein = Double.NaN))
        )
    }

    @Test fun rejectsOverlongPortionAndNotes() {
        assertEquals(
            FoodLogValidation.Invalid("Keep the portion description to 120 characters or fewer."),
            FoodLogValidator.validate(draft().copy(portionDescription = "x".repeat(121)))
        )
        assertEquals(
            FoodLogValidation.Invalid("Keep food notes to 1,000 characters or fewer."),
            FoodLogValidator.validate(draft().copy(notes = "x".repeat(1001)))
        )
    }

    @Test fun rejectsOverlongFoodDescription() {
        assertEquals(
            FoodLogValidation.Invalid("Keep the food or drink description to 160 characters or fewer."),
            FoodLogValidator.validate(draft(description = "x".repeat(161)))
        )
    }

    @Test fun rejectsNonCanonicalIsoDate() {
        assertEquals(
            FoodLogValidation.Invalid("The log date must be a real calendar date in yyyy-MM-dd format."),
            FoodLogValidator.validate(draft().copy(localDate = "2026-2-05"))
        )
    }

    @Test fun rejectsUnknownFoodLogSources() {
        assertEquals(
            FoodLogValidation.Invalid("The food log source is not recognised."),
            FoodLogValidator.validate(draft().copy(source = "UNTRUSTED_SOURCE"))
        )
    }

    @Test fun requiresExplicitConfirmationForMealSuggestionEstimates() {
        assertEquals(
            FoodLogValidation.Invalid("Confirm the recipe and serving before saving this estimate."),
            FoodLogValidator.validate(draft().copy(source = "MEAL_SUGGESTION_ESTIMATE"))
        )
        assertEquals(
            FoodLogValidation.Valid,
            FoodLogValidator.validate(
                draft().copy(source = "MEAL_SUGGESTION_ESTIMATE", mealEstimateConfirmed = true)
            )
        )
    }

    @Test fun acceptsExplicitlySelectedBarcodeProductLookupSource() {
        assertEquals(
            FoodLogValidation.Valid,
            FoodLogValidator.validate(draft().copy(source = "BARCODE_PRODUCT_LOOKUP"))
        )
    }

    @Test fun rejectsOverlongPhotoPathMetadata() {
        assertEquals(
            FoodLogValidation.Invalid("The food photo path is too long."),
            FoodLogValidator.validate(draft().copy(photoPath = "p".repeat(2049)))
        )
    }

    @Test fun rejectsMalformedLocalDate() {
        val malformed = draft().copy(localDate = "15/12/2026")
        assertEquals(
            FoodLogValidation.Invalid("The log date must be a real calendar date in yyyy-MM-dd format."),
            FoodLogValidator.validate(malformed)
        )
    }

    @Test fun rejectsImpossibleCalendarDatesAndAcceptsLeapDay() {
        val impossible = draft().copy(localDate = "2026-02-30")
        assertEquals(
            FoodLogValidation.Invalid("The log date must be a real calendar date in yyyy-MM-dd format."),
            FoodLogValidator.validate(impossible)
        )
        assertEquals(
            FoodLogValidation.Valid,
            FoodLogValidator.validate(draft().copy(localDate = "2024-02-29"))
        )
    }
}
