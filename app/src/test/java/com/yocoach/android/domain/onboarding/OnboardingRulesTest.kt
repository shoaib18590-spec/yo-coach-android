package com.yocoach.android.domain.onboarding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingRulesTest {
    @Test fun ageMustBeProvided() {
        assertEquals(AgeEligibility.REQUIRED, OnboardingRules.ageEligibility(""))
        assertEquals(AgeEligibility.REQUIRED, OnboardingRules.ageEligibility("   "))
    }

    @Test fun underFourteenIsBlocked() {
        assertEquals(AgeEligibility.UNDER_14, OnboardingRules.ageEligibility("13"))
        assertEquals(AgeEligibility.UNDER_14, OnboardingRules.ageEligibility("0"))
    }

    @Test fun adultAgeIsAcceptedAndInvalidValuesAreRejected() {
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("14"))
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("17"))
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("18"))
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("36"))
        assertEquals(AgeEligibility.INVALID, OnboardingRules.ageEligibility("abc"))
        assertEquals(AgeEligibility.INVALID, OnboardingRules.ageEligibility("121"))
    }

    @Test fun metricAndImperialHeightAreStoredAsCentimetres() {
        assertEquals(180.0, OnboardingRules.heightCentimetres("180", "Metric (kg / cm)")!!, 0.001)
        assertEquals(180.34, OnboardingRules.heightCentimetres("71", "Imperial (lb / in)")!!, 0.01)
    }

    @Test fun invalidHeightIsRejectedButBlankHeightIsOptional() {
        assertNull(OnboardingRules.heightCentimetres("", "Metric (kg / cm)"))
        assertFalse(OnboardingRules.isHeightValid("20", "Metric (kg / cm)"))
        assertTrue(OnboardingRules.isHeightValid("", "Metric (kg / cm)"))
    }

    @Test fun profileAgeChangeToYouthRequiresARecordedGuardianReviewAgain() {
        assertFalse(com.yocoach.android.domain.eligibility.AgeEligibility.canEnterApp("17", false))
        assertTrue(com.yocoach.android.domain.eligibility.AgeEligibility.canEnterApp("17", true))
        assertTrue(com.yocoach.android.domain.eligibility.AgeEligibility.canEnterApp("18", false))
    }
}
