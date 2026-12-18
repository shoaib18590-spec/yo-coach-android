package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HalalFoodRulesTest {
    @Test
    fun filtersClearlyNamedPorkAndAlcoholProducts() {
        assertFalse(HalalFoodRules.isCatalogueItemCompatible("Pork belly", "Meat", null))
        assertFalse(HalalFoodRules.isCatalogueItemCompatible("Bacon rashers", "Meat", null))
        assertFalse(HalalFoodRules.isCatalogueItemCompatible("Chicken in wine sauce", "Ready meal", null))
        assertFalse(HalalFoodRules.isCatalogueItemCompatible("Vodka sauce", "Sauce", null))
    }

    @Test
    fun doesNotAssumeAllSausageOrGelatinProductsAreNonHalal() {
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Beef sausage", "Meat", "Halal-certified beef"))
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Gelatin dessert", "Dessert", "Halal-certified gelatin"))
    }

    @Test
    fun recognisesExplicitlyPorkFreeOrAlcoholFreeDescriptions() {
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Bean chilli", "Meal", "Pork-free and alcohol-free"))
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Chicken curry", "Meal", "No pork or alcohol"))
    }

    @Test
    fun genericMeatRemainsEligibleButIsNotCertifiedByThisRule() {
        assertTrue(HalalFoodRules.isCatalogueItemCompatible("Chicken breast", "Meat", "Generic nutrition reference"))
    }
}
