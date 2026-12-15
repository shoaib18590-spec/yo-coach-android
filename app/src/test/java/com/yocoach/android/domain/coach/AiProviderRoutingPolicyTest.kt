package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiProviderRoutingPolicyTest {
    @Test
    fun onlyEnabledAndAvailableProvidersAreOrderedByPriority() {
        val candidates = listOf(
            AiProviderCandidate("third", true, true, 3),
            AiProviderCandidate("disabled", false, true, 0),
            AiProviderCandidate("unavailable", true, false, 1),
            AiProviderCandidate("first", true, true, 1),
            AiProviderCandidate("second", true, true, 2)
        )

        assertEquals(
            listOf("first", "second", "third"),
            AiProviderRoutingPolicy.orderedCandidates(candidates).map { it.id }
        )
    }

    @Test
    fun automaticFallbackOnlyRetriesQuotaAndTemporaryAvailabilityFailures() {
        assertTrue(AiProviderRoutingPolicy.shouldTryNextProvider(true, AiProviderFailure.QUOTA_OR_RATE_LIMIT))
        assertTrue(AiProviderRoutingPolicy.shouldTryNextProvider(true, AiProviderFailure.TEMPORARY_UNAVAILABLE))
        assertTrue(AiProviderRoutingPolicy.shouldTryNextProvider(true, AiProviderFailure.CONTEXT_LIMIT))
        assertFalse(AiProviderRoutingPolicy.shouldTryNextProvider(false, AiProviderFailure.QUOTA_OR_RATE_LIMIT))
        assertFalse(AiProviderRoutingPolicy.shouldTryNextProvider(true, AiProviderFailure.AUTHENTICATION_REQUIRED))
        assertFalse(AiProviderRoutingPolicy.shouldTryNextProvider(true, AiProviderFailure.PERMISSION_REVOKED))
        assertFalse(AiProviderRoutingPolicy.shouldTryNextProvider(true, AiProviderFailure.UNSUPPORTED_CAPABILITY))
        assertFalse(AiProviderRoutingPolicy.shouldTryNextProvider(true, AiProviderFailure.INVALID_REQUEST))
    }
}
