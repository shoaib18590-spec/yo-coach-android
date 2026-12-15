package com.yocoach.android.domain.coach

import com.yocoach.android.data.local.dao.CoachMessageDao
import com.yocoach.android.data.local.entity.CoachMessageEntity
import com.yocoach.android.data.repository.CoachConversationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachConversationServiceTest {
    @Test
    fun providerIsNeverCalledWithoutSavedConsent() = runBlocking {
        val provider = RecordingProvider()
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, provider).send(
            "How should I train?", 1L,
            localContext = CoachUserContext(goal = "Build muscle")
        )
        assertEquals(CoachSendResult.ContextSharingNotApproved, result)
        assertEquals(0, provider.calls)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun providerIsNeverCalledWhenNotConfigured() = runBlocking {
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.GOAL))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, null, { consent })
            .send("Hello", 2L)
        assertEquals(CoachSendResult.ProviderUnavailable, result)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun approvedRequestSendsOnlyAllowedBoundedContextAndPersistsReply() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.TRAINING))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, provider, { consent }).send(
            "Help me plan", 3L,
            localContext = CoachUserContext(
                goal = "Build muscle",
                trainingSummary = "x".repeat(900),
                recoverySummary = "Private unless separately approved"
            )
        )
        assertTrue(result is CoachSendResult.Replied)
        assertEquals(1, provider.calls)
        assertTrue(provider.lastRequest?.userApprovedContextSharing == true)
        assertEquals(setOf(CoachContextCategory.TRAINING), provider.lastRequest?.sharedCategories)
        assertEquals(800, provider.lastRequest?.context?.trainingSummary?.length)
        assertEquals(null, provider.lastRequest?.context?.goal)
        assertEquals(null, provider.lastRequest?.context?.recoverySummary)
        val persistedRoles = repository.recentContextMessages().map { it.role }
        assertEquals(2, persistedRoles.size)
        assertEquals(setOf("USER", "ASSISTANT"), persistedRoles.toSet())
    }

    @Test
    fun revokingConsentBetweenMessagesBlocksTheNextProviderCall() = runBlocking {
        var consent = CoachDataSharingConsent(setOf(CoachContextCategory.GOAL))
        val provider = RecordingProvider()
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val service = CoachConversationService(repository, provider, { consent })

        assertTrue(service.send("First", 4L, CoachUserContext(goal = "Goal")) is CoachSendResult.Replied)
        consent = CoachDataSharingConsent()
        assertEquals(CoachSendResult.ContextSharingNotApproved,
            service.send("Second", 5L, CoachUserContext(goal = "Goal")))
        assertEquals(1, provider.calls)
    }

    @Test
    fun invalidModelReplyIsNotPersisted() = runBlocking {
        val provider = RecordingProvider(reply = CoachAiReply(" "))
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.GOAL))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, provider, { consent })
            .send("Question", 6L)
        assertEquals(CoachSendResult.ReplyRejected, result)
        assertEquals(listOf("USER"), repository.recentContextMessages().map { it.role })
    }

    private class RecordingProvider(
        private val reply: CoachAiReply = CoachAiReply("A considered response.")
    ) : CoachAiProvider {
        var calls = 0
        var lastRequest: CoachAiRequest? = null
        override suspend fun reply(request: CoachAiRequest): CoachAiReply {
            calls++
            lastRequest = request
            return reply
        }
    }

    private class FakeCoachMessageDao : CoachMessageDao {
        private val messages = MutableStateFlow<List<CoachMessageEntity>>(emptyList())

        override suspend fun insert(message: CoachMessageEntity) {
            messages.value = messages.value + message
        }

        override fun observeConversation(conversationId: String): Flow<List<CoachMessageEntity>> =
            MutableStateFlow(messages.value.filter { it.conversationId == conversationId })

        override suspend fun recentMessages(conversationId: String, limit: Int): List<CoachMessageEntity> =
            messages.value.filter { it.conversationId == conversationId }
                .sortedByDescending { it.createdAtEpochMillis }.take(limit)

        override suspend fun clearConversation(conversationId: String) {
            messages.value = messages.value.filterNot { it.conversationId == conversationId }
        }

        override suspend fun countMessages(conversationId: String): Int =
            messages.value.count { it.conversationId == conversationId }
    }
}
