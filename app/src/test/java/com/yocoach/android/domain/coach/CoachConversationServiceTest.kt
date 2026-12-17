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
    fun releaseGatePreventsProviderRequestsEvenWhenConsentIsGranted() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(
            repository, provider, { consent }, aiEnabled = { false }
        ).send("Keep this local", 10L)

        assertEquals(CoachSendResult.ProviderUnavailable, result)
        assertEquals(0, provider.calls)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun youthEligibilityGateBlocksProviderEvenWhenReleaseAndConsentAreEnabled() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(
            repository, provider, { consent },
            aiEnabled = { true },
            isAiEligible = { false }
        ).send("Keep this local", 11L)

        assertEquals(CoachSendResult.ProviderUnavailable, result)
        assertEquals(0, provider.calls)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun missingAdultEligibilityCallbackFailsClosedByDefault() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(
            repository, provider, { consent }, aiEnabled = { true }
        ).send("Keep this local", 12L)

        assertEquals(CoachSendResult.ProviderUnavailable, result)
        assertEquals(0, provider.calls)
    }

    @Test
    fun localUsageLimitStopsProviderCallAndKeepsMessageLocal() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(
            repository, provider, { consent },
            aiEnabled = { true },
            isAiEligible = { true },
            usageLimiter = CoachAiUsageLimiter { false }
        ).send("Save this locally", 13L)

        assertEquals(CoachSendResult.UsageLimitReached, result)
        assertEquals(0, provider.calls)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun missingUsageLimiterFailsClosedEvenForAnEligibleAdult() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(
            repository, provider, { consent },
            aiEnabled = { true },
            isAiEligible = { true }
        ).send("Keep this local", 14L)

        assertEquals(CoachSendResult.UsageLimitReached, result)
        assertEquals(0, provider.calls)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun providerIsNeverCalledWithoutChatMessageConsent() = runBlocking {
        val provider = RecordingProvider()
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(
            repository, provider,
            { CoachDataSharingConsent(setOf(CoachContextCategory.TRAINING)) },
            aiEnabled = { true }, isAiEligible = { true }, usageLimiter = CoachAiUsageLimiter { true }
        ).send("How should I train?", 1L, localContext = CoachUserContext(goal = "Build muscle"))

        assertEquals(CoachSendResult.ContextSharingNotApproved, result)
        assertEquals(0, provider.calls)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun providerIsNeverCalledWhenNotConfigured() = runBlocking {
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, null, { consent }, aiEnabled = { true }, isAiEligible = { true }).send("Hello", 2L)
        assertEquals(CoachSendResult.ProviderUnavailable, result)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun chatPermissionAloneSendsMessagesButNoPersonalSummary() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, provider, { consent }, aiEnabled = { true }, isAiEligible = { true }, usageLimiter = CoachAiUsageLimiter { true }).send(
            "Help me plan", 3L,
            localContext = CoachUserContext(goal = "Private goal", trainingSummary = "Private training")
        )

        assertTrue(result is CoachSendResult.Replied)
        assertEquals(1, provider.calls)
        assertEquals("system", provider.lastRequest?.messages?.first()?.role)
        assertEquals("Help me plan", provider.lastRequest?.messages?.last()?.content)
        assertEquals(CoachUserContext(), provider.lastRequest?.context)
        assertEquals(setOf(CoachContextCategory.COACH_MESSAGES), provider.lastRequest?.sharedCategories)
        assertTrue(provider.lastRequest?.userApprovedContextSharing == true)
    }

    @Test
    fun trainingAndChatPermissionShareOnlyTrainingAndConversationMessages() = runBlocking {
        val provider = RecordingProvider()
        val consent = CoachDataSharingConsent(setOf(
            CoachContextCategory.TRAINING,
            CoachContextCategory.COACH_MESSAGES
        ))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, provider, { consent }, aiEnabled = { true }, isAiEligible = { true }, usageLimiter = CoachAiUsageLimiter { true }).send(
            "Help me plan", 30L,
            localContext = CoachUserContext(
                goal = "Private goal",
                trainingSummary = "x".repeat(900),
                recoverySummary = "Private recovery"
            )
        )

        assertTrue(result is CoachSendResult.Replied)
        assertEquals(1, provider.calls)
        assertEquals(800, provider.lastRequest?.context?.trainingSummary?.length)
        assertEquals(null, provider.lastRequest?.context?.goal)
        assertEquals(null, provider.lastRequest?.context?.recoverySummary)
        assertEquals(setOf(CoachContextCategory.TRAINING, CoachContextCategory.COACH_MESSAGES),
            provider.lastRequest?.sharedCategories)
        assertEquals(true, provider.lastRequest?.messages?.first()?.content?.contains("Training: " + "x".repeat(800)))
        assertEquals("Help me plan", provider.lastRequest?.messages?.last()?.content)
    }

    @Test
    fun revokingChatMessageConsentBetweenMessagesBlocksTheNextProviderCall() = runBlocking {
        var consent = CoachDataSharingConsent(setOf(CoachContextCategory.GOAL, CoachContextCategory.COACH_MESSAGES))
        val provider = RecordingProvider()
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val service = CoachConversationService(repository, provider, { consent }, aiEnabled = { true }, isAiEligible = { true }, usageLimiter = CoachAiUsageLimiter { true })

        assertTrue(service.send("First", 4L, CoachUserContext(goal = "Goal")) is CoachSendResult.Replied)
        consent = CoachDataSharingConsent(setOf(CoachContextCategory.GOAL))
        assertEquals(
            CoachSendResult.ContextSharingNotApproved,
            service.send("Second", 5L, CoachUserContext(goal = "Goal"))
        )
        assertEquals(1, provider.calls)
    }

    @Test
    fun revokingConsentWhileLocalHistoryLoadsBlocksProviderRequest() = runBlocking {
        var consent = CoachDataSharingConsent(setOf(
            CoachContextCategory.GOAL,
            CoachContextCategory.COACH_MESSAGES
        ))
        val dao = FakeCoachMessageDao {
            consent = CoachDataSharingConsent(setOf(CoachContextCategory.GOAL))
        }
        val provider = RecordingProvider()
        val repository = CoachConversationRepository(dao)
        val result = CoachConversationService(repository, provider, { consent }, aiEnabled = { true }, isAiEligible = { true }).send(
            "Please review my training.", 7L,
            localContext = CoachUserContext(goal = "Private goal")
        )

        assertEquals(CoachSendResult.ContextSharingNotApproved, result)
        assertEquals("The provider must not receive a request after consent is revoked.", 0, provider.calls)
        assertEquals(1, repository.recentContextMessages().size)
    }

    @Test
    fun invalidModelReplyIsNotPersisted() = runBlocking {
        val provider = RecordingProvider(reply = CoachAiReply(" "))
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val repository = CoachConversationRepository(FakeCoachMessageDao())
        val result = CoachConversationService(repository, provider, { consent }, aiEnabled = { true }, isAiEligible = { true }, usageLimiter = CoachAiUsageLimiter { true }).send("Question", 6L)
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

    private class FakeCoachMessageDao(
        private val onRecentMessages: (() -> Unit)? = null
    ) : CoachMessageDao {
        private val messages = MutableStateFlow<List<CoachMessageEntity>>(emptyList())

        override suspend fun insert(message: CoachMessageEntity) {
            messages.value = messages.value + message
        }

        override fun observeConversation(conversationId: String): Flow<List<CoachMessageEntity>> =
            MutableStateFlow(messages.value.filter { it.conversationId == conversationId })

        override suspend fun recentMessages(conversationId: String, limit: Int): List<CoachMessageEntity> {
            onRecentMessages?.invoke()
            return messages.value.filter { it.conversationId == conversationId }
                .sortedByDescending { it.createdAtEpochMillis }.take(limit)
        }

        override suspend fun clearConversation(conversationId: String) {
            messages.value = messages.value.filterNot { it.conversationId == conversationId }
        }

        override suspend fun countMessages(conversationId: String): Int =
            messages.value.count { it.conversationId == conversationId }
    }
}
