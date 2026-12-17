package com.yocoach.android.data.ai

import com.yocoach.android.domain.coach.AiProviderRateLimitException
import com.yocoach.android.domain.coach.CoachAiProvider
import com.yocoach.android.domain.coach.CoachAiReply
import com.yocoach.android.domain.coach.CoachAiRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FallbackCoachAiProviderTest {
    @Test
    fun triesNextProviderWhenPrimaryHitsRateLimit() = runBlocking {
        val primary = RecordingProvider { throw AiProviderRateLimitException() }
        val fallback = RecordingProvider { CoachAiReply("Fallback response") }

        val reply = FallbackCoachAiProvider(listOf(primary, fallback)).reply(emptyRequest())

        assertEquals("Fallback response", reply.content)
        assertEquals(1, primary.calls)
        assertEquals(1, fallback.calls)
    }

    @Test
    fun propagatesLastFailureWhenEveryProviderFails() = runBlocking {
        val first = RecordingProvider { throw AiProviderRateLimitException("first limit") }
        val second = RecordingProvider { throw AiProviderRateLimitException("second limit") }

        val failure = assertThrows(AiProviderRateLimitException::class.java) {
            runBlocking { FallbackCoachAiProvider(listOf(first, second)).reply(emptyRequest()) }
        }

        assertEquals("second limit", failure.message)
        assertEquals(1, first.calls)
        assertEquals(1, second.calls)
    }

    @Test
    fun cancellationIsNeverTreatedAsAProviderFailure() = runBlocking {
        val primary = RecordingProvider { throw CancellationException("cancelled") }
        val fallback = RecordingProvider { CoachAiReply("must not run") }

        assertThrows(CancellationException::class.java) {
            runBlocking { FallbackCoachAiProvider(listOf(primary, fallback)).reply(emptyRequest()) }
        }
        assertEquals(0, fallback.calls)
    }

    private fun emptyRequest() = CoachAiRequest(
        messages = emptyList(),
        context = com.yocoach.android.domain.coach.CoachUserContext(),
        userApprovedContextSharing = false
    )

    private class RecordingProvider(
        private val response: suspend () -> CoachAiReply
    ) : CoachAiProvider {
        var calls = 0
        override suspend fun reply(request: CoachAiRequest): CoachAiReply {
            calls++
            return response()
        }
    }
}
