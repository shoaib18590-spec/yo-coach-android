package com.yocoach.android.domain.nutrition

/** Keeps estimated recipe values behind an explicit user confirmation of the serving. */
object MealEstimateConfirmationRules {
    fun parseServings(input: String): Double? = input.trim().toDoubleOrNull()
        ?.takeIf { it.isFinite() && it in 0.1..10.0 }

    fun canSave(hasRecipeEstimate: Boolean, servingConfirmed: Boolean): Boolean =
        !hasRecipeEstimate || servingConfirmed
}
