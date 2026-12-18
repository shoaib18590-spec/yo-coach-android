package com.yocoach.android.domain.coach

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachAiReleasePolicyTest {
    @Test
    fun alwaysAllowsOnDeviceProvider() {
        assertTrue(CoachAiReleasePolicy.isProviderAllowed(ON_DEVICE_GEMINI_NANO_PROVIDER_ID, false, false))
    }

    @Test
    fun allowsExternalProvidersInDebugBuildsForControlledTesting() {
        assertTrue(CoachAiReleasePolicy.isProviderAllowed("gemini", true, false))
    }

    @Test
    fun blocksExternalProvidersInReleaseByDefault() {
        assertFalse(CoachAiReleasePolicy.isProviderAllowed("openai", false, false))
    }

    @Test
    fun allowsExternalProvidersInReleaseOnlyWhenOwnerEnablesTheGate() {
        assertTrue(CoachAiReleasePolicy.isProviderAllowed("openrouter", false, true))
    }
}
