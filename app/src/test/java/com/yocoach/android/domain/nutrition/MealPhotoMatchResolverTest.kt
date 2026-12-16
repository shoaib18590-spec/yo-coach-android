package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class MealPhotoMatchResolverTest {
    private val meals = listOf(
        MealSuggestion(
            id = "chicken-karahi",
            name = "Chicken karahi",
            description = "Chicken curry",
            portionDescription = "1 bowl",
            energyKcal = 430.0,
            proteinGrams = 48.0,
            carbohydrateGrams = 18.0,
            fatGrams = 18.0,
            preparationMinutes = 30,
            ingredients = listOf("Chicken", "Tomato"),
            tags = listOf("High protein")
        ),
        MealSuggestion(
            id = "lamb-bhuna",
            name = "Lamb bhuna",
            description = "Lamb curry",
            portionDescription = "1 bowl",
            energyKcal = 590.0,
            proteinGrams = 39.0,
            carbohydrateGrams = 43.0,
            fatGrams = 27.0,
            preparationMinutes = 55,
            ingredients = listOf("Lamb", "Onion"),
            tags = listOf("High protein")
        )
    )

    @Test
    fun matchesOnlyNormalizedExactMealNames() {
        assertEquals("chicken-karahi", MealPhotoMatchResolver.resolve("  CHICKEN---KARAHI!! ", meals)?.id)
        assertEquals("lamb-bhuna", MealPhotoMatchResolver.resolve("Lamb Bhuna", meals)?.id)
    }

    @Test
    fun doesNotSubstituteSimilarOrBroadDishLabels() {
        listOf("Chicken curry", "Chicken tikka", "Karahi", "Lamb curry", "Beef bhuna").forEach { label ->
            assertNull(MealPhotoMatchResolver.resolve(label, meals))
        }
    }

    @Test
    fun rejectsBlankAndAmbiguousMatches() {
        assertNull(MealPhotoMatchResolver.resolve("  ", meals))
        val duplicateNames = meals + meals.first().copy(id = "duplicate-id")
        assertNull(MealPhotoMatchResolver.resolve("Chicken karahi", duplicateNames))
    }
    @Test
    fun matchingIsStableUnderTurkishDefaultLocale() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertEquals("chicken-karahi", MealPhotoMatchResolver.resolve("CHICKEN KARAHI", meals)?.id)
        } finally {
            Locale.setDefault(previous)
        }
    }
}
