package com.yocoach.android.domain.eligibility

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeEligibilityTest {
    @Test
    fun acceptsMinimumAgeAndUpperBoundary() {
        assertTrue(AgeEligibility.isEligible("14"))
        assertTrue(AgeEligibility.isEligible("120"))
    }

    @Test
    fun rejectsUnderageMissingMalformedAndOutOfRangeValues() {
        listOf(null, "", "abc", "13", "121", "-1").forEach {
            assertFalse("Expected $it to be ineligible", AgeEligibility.isEligible(it))
        }
        assertNull(AgeEligibility.parse("13"))
    }

    @Test
    fun distinguishesTeenAndAdultSafeguardBands() {
        assertTrue(AgeEligibility.isUnder18("14"))
        assertTrue(AgeEligibility.isUnder18("17"))
        assertFalse(AgeEligibility.isAdult("17"))
        assertTrue(AgeEligibility.isAdult("18"))
        assertFalse(AgeEligibility.isUnder18("18"))
    }
    @Test
    fun minorsNeedGuardianReviewButAdultsDoNot() {
        assertFalse(AgeEligibility.canEnterApp("14", false))
        assertTrue(AgeEligibility.canEnterApp("14", true))
        assertFalse(AgeEligibility.canEnterApp("17", false))
        assertTrue(AgeEligibility.canEnterApp("17", true))
        assertTrue(AgeEligibility.canEnterApp("18", false))
        assertTrue(AgeEligibility.canEnterApp("36", false))
        assertFalse(AgeEligibility.canEnterApp(null, true))
    }
}
