package com.yocoach.android.domain.nutrition

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class HydrationEntryRulesTest {
    @Test
    fun acceptsOnlyPracticalPositiveDrinkVolumes() {
        assertEquals(250, HydrationEntryRules.parseVolumeMillilitres(" 250 "))
        assertEquals(5000, HydrationEntryRules.parseVolumeMillilitres("5000"))
        listOf("", "0", "-1", "5001", "1.5", "abc").forEach {
            assertNull(HydrationEntryRules.parseVolumeMillilitres(it))
        }
    }

    @Test
    fun normalizesOnlySupportedDrinkTypes() {
        assertEquals("WATER", HydrationEntryRules.normalizeDrinkType(" water "))
        assertEquals("MILK", HydrationEntryRules.normalizeDrinkType("Milk"))
        assertNull(HydrationEntryRules.normalizeDrinkType("energy drink"))
    }

    @Test
    fun drinkTypeNormalizationDoesNotDependOnDeviceLocale() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            assertEquals("MILK", HydrationEntryRules.normalizeDrinkType("milk"))
            assertEquals("WATER", HydrationEntryRules.normalizeDrinkType("water"))
        } finally {
            Locale.setDefault(previous)
        }
    }
}
