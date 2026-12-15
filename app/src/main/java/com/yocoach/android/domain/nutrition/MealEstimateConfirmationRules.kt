package com.yocoach.android.domain.nutrition

/** Keeps estimated recipe values behind an explicit user confirmation of the serving. */
object MealEstimateConfirmationRules {
    fun canSave(hasRecipeEstimate: Boolean, servingConfirmed: Boolean): Boolean =
        !hasRecipeEstimate || servingConfirmed
}
