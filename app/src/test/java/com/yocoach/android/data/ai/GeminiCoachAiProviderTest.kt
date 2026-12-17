package com.yocoach.android.data.ai

import com.yocoach.android.domain.coach.AiProviderNotConfiguredException
import com.yocoach.android.domain.coach.AiProviderRateLimitException
import com.yocoach.android.domain.coach.AiProviderTransientException
import com.yocoach.android.domain.coach.CoachAiRequest
import com.yocoach.android.domain.coach.CoachPromptMessage
import com.yocoach.android.domain.coach.CoachUserContext
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class GeminiCoachAiProviderTest {
    @Test
    fun onlyQuotaAndTemporaryServerFailuresAreFallbackEligible() {
        assertEquals(null, GeminiCoachAiProvider.classifyHttpStatus(200))
        assertTrue(GeminiCoachAiProvider.classifyHttpStatus(429) is AiProviderRateLimitException)
        assertTrue(GeminiCoachAiProvider.classifyHttpStatus(503) is AiProviderTransientException)
        assertTrue(GeminiCoachAiProvider.classifyHttpStatus(408) is AiProviderTransientException)
        assertTrue(GeminiCoachAiProvider.classifyHttpStatus(401) is AiProviderNotConfiguredException)
        assertTrue(GeminiCoachAiProvider.classifyHttpStatus(400) is IllegalStateException)
    }

    @Test
    fun responseBodyReaderRejectsOversizedPayloads() {
        val valid = ByteArrayInputStream("small response".toByteArray())
        assertEquals("small response", GeminiCoachAiProvider.readBoundedResponse(valid, 32))

        val oversized = ByteArrayInputStream(ByteArray(33) { 65 })
        val failure = runCatching {
            GeminiCoachAiProvider.readBoundedResponse(oversized, 32)
        }.exceptionOrNull()
        assertTrue(failure is IllegalArgumentException)
    }

    @Test
    fun releaseGateBlocksDirectProviderCallsBeforeNetworkAccess() = runBlocking {
        try {
            GeminiCoachAiProvider(apiKey = "test-key").reply(
                CoachAiRequest(
                    messages = listOf(CoachPromptMessage("user", "This must remain local.")),
                    context = CoachUserContext(),
                    userApprovedContextSharing = true
                )
            )
            fail("Expected the disabled AI release gate to block the provider.")
        } catch (failure: AiProviderNotConfiguredException) {
            assertEquals("AI requests are disabled in this build.", failure.message)
        }
    }
}
