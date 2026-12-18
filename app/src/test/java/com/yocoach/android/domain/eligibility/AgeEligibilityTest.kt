package com.yocoach.android.domain.eligibility

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AgeEligibilityTest {
    @Test
    fun acceptsFourteenAndRejectsYoungerOrInvalidAges() {
        assertTrue(AgeEligibility.isEligible("14"))
        listOf(null, "", "abc", "13", "121", "-1").forEach {
            assertFalse("Expected $it to be ineligible", AgeEligibility.isEligible(it))
        }
        assertNull(AgeEligibility.parse("13"))
    }

    @Test
    fun externalAiIsRestrictedToAdults() {
        assertTrue(AgeEligibility.isUnder18("14"))
        assertTrue(AgeEligibility.isUnder18("17"))
        assertFalse(AgeEligibility.isAdult("17"))
        assertTrue(AgeEligibility.isAdult("18"))
        assertTrue(AgeEligibility.isAdult("36"))
        assertFalse(AgeEligibility.isAdult(null))
    }

    @Test
    fun minorAccessRequiresGuardianReviewButAdultsDoNot() {
        assertFalse(AgeEligibility.canEnterApp(null, true))
        assertFalse(AgeEligibility.canEnterApp("13", true))
        assertFalse(AgeEligibility.canEnterApp("14", false))
        assertFalse(AgeEligibility.canEnterApp("17", false))
        assertTrue(AgeEligibility.canEnterApp("14", true))
        assertTrue(AgeEligibility.canEnterApp("17", true))
        assertTrue(AgeEligibility.canEnterApp("18", false))
        assertTrue(AgeEligibility.canEnterApp("36", false))
    }

    @Test
    fun underEighteenProfilesCanSelectOnlyOnDeviceAi() {
        val configured = listOf("provider-a", "gemini-nano", "provider-b")
        assertTrue(
            AgeEligibility.allowedProviderIds("17", configured, "gemini-nano") ==
                listOf("gemini-nano")
        )
        assertTrue(
            AgeEligibility.allowedProviderIds("18", configured, "gemini-nano") == configured
        )
        assertTrue(
            AgeEligibility.allowedProviderIds(null, configured, "gemini-nano").isEmpty()
        )
    }
}
