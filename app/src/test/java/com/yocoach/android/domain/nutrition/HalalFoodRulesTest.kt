package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HalalFoodRulesTest {
    @Test
    fun excludesPorkAlcoholAndUncertainGelatinItems() {
        listOf("Bacon" to "Pork, cured bacon", "Deli Ham" to "Ham, sliced",
            "Pepperoni Pizza" to "Pizza with pepperoni", "Gelatin Dessert" to "Gelatin desserts")
            .forEach { (name, description) ->
                assertFalse(HalalFoodRules.isCatalogueItemCompatible(name, "meat-poultry", description))
            }
        assertFalse(HalalFoodRules.isCatalogueItemCompatible("Beer", "alcoholic-drinks", "Beer"))
    }

    @Test
    fun keepsClearlyBeefChickenAndVegetarianEntriesVisible() {
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Lean Beef Mince", "meat-poultry", "Beef, ground"))
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Chicken Breast", "meat-poultry", "Chicken, roasted"))
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Lentils", "legumes", "Cooked lentils"))
    }

    @Test
    fun doesNotMistakeHamburgerForHam() {
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Hamburger Bun", "bread-bakery", "Plain bread roll"))
    }
}
