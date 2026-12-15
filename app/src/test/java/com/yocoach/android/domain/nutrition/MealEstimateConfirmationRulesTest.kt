package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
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

    @Test
    fun parsesOnlyPracticalServingAmounts() {
        assertEquals(0.5, MealEstimateConfirmationRules.parseServings(" 0.5 ")!!, 0.0)
        assertEquals(10.0, MealEstimateConfirmationRules.parseServings("10")!!, 0.0)
        listOf("", "0", "-1", "10.1", "NaN", "Infinity", "one").forEach {
            assertEquals(null, MealEstimateConfirmationRules.parseServings(it))
        }
    }
}
