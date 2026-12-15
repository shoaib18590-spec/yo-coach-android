package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MealEstimateConfirmationRulesTest {
    @Test
    fun manualAndCatalogueEntriesDoNotRequireRecipeConfirmation() {
        assertTrue(MealEstimateConfirmationRules.canSave(hasRecipeEstimate = false, servingConfirmed = false))
    }

    @Test
    fun recipeEstimateRequiresExplicitServingConfirmation() {
        assertFalse(MealEstimateConfirmationRules.canSave(hasRecipeEstimate = true, servingConfirmed = false))
        assertTrue(MealEstimateConfirmationRules.canSave(hasRecipeEstimate = true, servingConfirmed = true))
    }
}
