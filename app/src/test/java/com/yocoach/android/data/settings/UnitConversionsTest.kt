package com.yocoach.android.data.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class UnitConversionsTest {
    @Test
    fun convertsCanonicalWeightToPoundsAndBack() {
        assertEquals(220.46, UnitConversions.kilogramsToPounds(100.0), 0.01)
        assertEquals(100.0, UnitConversions.poundsToKilograms(220.46226218), 0.000001)
    }

    @Test
    fun convertsCanonicalMeasurementsToInchesAndBack() {
        assertEquals(10.0, UnitConversions.centimetresToInches(25.4), 0.000001)
        assertEquals(25.4, UnitConversions.inchesToCentimetres(10.0), 0.000001)
    }

    @Test
    fun conversionsRoundTripWithoutChangingStoredUnits() {
        val kilograms = 86.1
        val centimetres = 92.5
        assertEquals(kilograms, UnitConversions.poundsToKilograms(UnitConversions.kilogramsToPounds(kilograms)), 0.000001)
        assertEquals(centimetres, UnitConversions.inchesToCentimetres(UnitConversions.centimetresToInches(centimetres)), 0.000001)
    }
}
