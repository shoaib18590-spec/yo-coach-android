package com.yocoach.android.domain.coach

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachAiReleasePolicyTest {
    @Test
    fun allowsGoogleGenAiOnlyInDeveloperDebugBuilds() {
        assertTrue(CoachAiReleasePolicy.isProviderAllowed("gemini", true, false))
        assertTrue(CoachAiReleasePolicy.isProviderAllowed(ON_DEVICE_GEMINI_NANO_PROVIDER_ID, true, false))
        assertFalse(CoachAiReleasePolicy.isProviderAllowed("gemini", false, true))
        assertFalse(CoachAiReleasePolicy.isProviderAllowed(ON_DEVICE_GEMINI_NANO_PROVIDER_ID, false, true))
    }

    @Test
    fun blocksGroqAndDynamicOpenRouterRoutingFromConsumerReleases() {
        assertTrue(CoachAiReleasePolicy.isProviderAllowed("groq", true, false))
        assertTrue(CoachAiReleasePolicy.isProviderAllowed("openrouter", true, false))
        assertFalse(CoachAiReleasePolicy.isProviderAllowed("groq", false, true))
        assertFalse(CoachAiReleasePolicy.isProviderAllowed("openrouter", false, true))
    }

    @Test
    fun blocksOpenAiInReleaseByDefault() {
        assertFalse(CoachAiReleasePolicy.isProviderAllowed("openai", false, false))
    }

    @Test
    fun allowsOpenAiInReleaseOnlyWhenOwnerEnablesTheGate() {
        assertTrue(CoachAiReleasePolicy.isProviderAllowed("openai", false, true))
    }

    @Test
    fun blocksUnknownFutureProvidersFromConsumerReleases() {
        assertFalse(CoachAiReleasePolicy.isProviderAllowed("new-provider", false, true))
    }
}
