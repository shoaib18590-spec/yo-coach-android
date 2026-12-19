package com.yocoach.android.domain.nutrition

data class FoodLogDraft(
    val description: String,
    val loggedAtEpochMillis: Long,
    val localDate: String,
    val energyKcal: Double,
    val proteinGrams: Double,
    val carbohydrateGrams: Double,
    val fatGrams: Double,
    /** Optional diary grouping for Breakfast, Lunch, Dinner or Snack. */
    val mealCategory: String? = null,
    val portionDescription: String? = null,
    val notes: String? = null,
    val source: String = "MANUAL",
    val photoPath: String? = null,
    /** Transient proof that an estimated recipe and eaten serving were checked by the user. */
    val mealEstimateConfirmed: Boolean = false
)

sealed interface FoodLogValidation {
    data object Valid : FoodLogValidation
    data class Invalid(val reason: String) : FoodLogValidation
}

object FoodLogValidator {
    private val validMealCategories = setOf("BREAKFAST", "LUNCH", "DINNER", "SNACK")

    private val validSources = setOf(
        "MANUAL",
        "USDA_FOOD_DATABASE",
        "MEAL_SUGGESTION_ESTIMATE",
        "PHOTO_RECOGNITION_CONFIRMED",
        "PHOTO_REVIEWED_MANUAL",
        "BARCODE_PRODUCT_LOOKUP"
    )

    fun validate(draft: FoodLogDraft): FoodLogValidation {
        if (draft.description.isBlank()) return FoodLogValidation.Invalid("Add a food or drink description.")
        if (draft.description.trim().length > 160) return FoodLogValidation.Invalid("Keep the food or drink description to 160 characters or fewer.")
        if (draft.loggedAtEpochMillis < 0L) return FoodLogValidation.Invalid("The log time is invalid.")
        val parsedDate = runCatching { java.time.LocalDate.parse(draft.localDate) }.getOrNull()
        if (parsedDate == null || parsedDate.toString() != draft.localDate) {
            return FoodLogValidation.Invalid("The log date must be a real calendar date in yyyy-MM-dd format.")
        }
        val values = listOf(draft.energyKcal, draft.proteinGrams, draft.carbohydrateGrams, draft.fatGrams)
        if (values.any { !it.isFinite() || it < 0.0 }) {
            return FoodLogValidation.Invalid("Nutrition values must be finite and cannot be negative.")
        }
        if (draft.mealCategory != null && draft.mealCategory !in validMealCategories) return FoodLogValidation.Invalid("Choose a recognised meal category.")
        if ((draft.portionDescription?.length ?: 0) > 120) return FoodLogValidation.Invalid("Keep the portion description to 120 characters or fewer.")
        if ((draft.notes?.length ?: 0) > 1000) return FoodLogValidation.Invalid("Keep food notes to 1,000 characters or fewer.")
        if (draft.source !in validSources) return FoodLogValidation.Invalid("The food log source is not recognised.")
        if (draft.source == "MEAL_SUGGESTION_ESTIMATE" && !draft.mealEstimateConfirmed) {
            return FoodLogValidation.Invalid("Confirm the recipe and serving before saving this estimate.")
        }
        if ((draft.photoPath?.length ?: 0) > 2048) return FoodLogValidation.Invalid("The food photo path is too long.")
        if (draft.energyKcal > 20000.0) return FoodLogValidation.Invalid("Check the energy value; it is unusually high for one entry.")
        if (listOf(draft.proteinGrams, draft.carbohydrateGrams, draft.fatGrams).any { it > 1000.0 }) {
            return FoodLogValidation.Invalid("Check the macro values; one entry is unusually large.")
        }
        return FoodLogValidation.Valid
    }
}
