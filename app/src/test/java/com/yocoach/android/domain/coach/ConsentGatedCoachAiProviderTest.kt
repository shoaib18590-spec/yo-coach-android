package com.yocoach.android.domain.coach

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentGatedCoachAiProviderTest {
    @Test
    fun deniesRequestWhenPermissionHasBeenRevoked() = runBlocking {
        var called = false
        val delegate = object : CoachAiProvider {
            override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                called = true
                return CoachAiReply("should not be returned")
            }
        }
        val guarded = ConsentGatedCoachAiProvider(delegate) { false }

        val failure = runCatching {
            guarded.reply(CoachAiRequest(emptyList(), CoachUserContext(), true))
        }.exceptionOrNull()

        assertTrue(failure is AiProviderRequestException)
        assertEquals(AiProviderFailure.PERMISSION_REVOKED, (failure as AiProviderRequestException).failure)
        assertEquals(false, called)
    }

    @Test
    fun checksPermissionAgainForEveryProviderAttempt() = runBlocking {
        var allowed = true
        var calls = 0
        val delegate = object : CoachAiProvider {
            override suspend fun reply(request: CoachAiRequest): CoachAiReply {
                calls++
                return CoachAiReply("ok")
            }
        }
        val guarded = ConsentGatedCoachAiProvider(delegate) { allowed }
        val request = CoachAiRequest(emptyList(), CoachUserContext(), true)

        assertEquals("ok", guarded.reply(request).content)
        allowed = false
        val failure = runCatching { guarded.reply(request) }.exceptionOrNull()

        assertTrue(failure is AiProviderRequestException)
        assertEquals(AiProviderFailure.PERMISSION_REVOKED, (failure as AiProviderRequestException).failure)
        assertEquals(1, calls)
    }
}
