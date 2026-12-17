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

    @Test fun fourteenAndOlderAreEligibleForTheAgeGate() {
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("14"))
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("17"))
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("18"))
        assertEquals(AgeEligibility.ELIGIBLE, OnboardingRules.ageEligibility("36"))
    }

    @Test fun invalidAgeValuesAreRejected() {
        assertEquals(AgeEligibility.INVALID, OnboardingRules.ageEligibility("abc"))
        assertEquals(AgeEligibility.INVALID, OnboardingRules.ageEligibility("-1"))
        assertEquals(AgeEligibility.INVALID, OnboardingRules.ageEligibility("121"))
        assertEquals(AgeEligibility.INVALID, OnboardingRules.ageEligibility("14.5"))
    }

    @Test fun agesFourteenToSeventeenRequireAdditionalSafeguards() {
        assertTrue(OnboardingRules.requiresMinorSafeguards("14"))
        assertTrue(OnboardingRules.requiresMinorSafeguards("17"))
        assertFalse(OnboardingRules.requiresMinorSafeguards("13"))
        assertFalse(OnboardingRules.requiresMinorSafeguards("18"))
        assertFalse(OnboardingRules.requiresMinorSafeguards(""))
        assertFalse(OnboardingRules.requiresMinorSafeguards("unknown"))
    }

    @Test fun onlineAndExternalAiFeaturesRequireAdultEligibility() {
        assertFalse(OnboardingRules.canUseCloudFeatures("14"))
        assertFalse(OnboardingRules.canUseCloudFeatures("17"))
        assertTrue(OnboardingRules.canUseCloudFeatures("18"))
        assertFalse(OnboardingRules.canUseExternalAi("16"))
        assertTrue(OnboardingRules.canUseExternalAi("36"))
        assertTrue(OnboardingRules.canUseOnDeviceAi("14"))
        assertTrue(OnboardingRules.canUseOnDeviceAi("17"))
        assertTrue(OnboardingRules.canUseOnDeviceAi("18"))
        assertFalse(OnboardingRules.canUseOnDeviceAi("13"))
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
}
