package com.yocoach.android.domain.coach

import com.yocoach.android.data.local.dao.CoachMessageDao
import com.yocoach.android.data.local.entity.CoachMessageEntity
import com.yocoach.android.data.repository.CoachConversationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachConversationServiceTest {
    @Test
    fun doesNotCallProviderOrLoadContextWithoutConsent() = runBlocking {
        val dao = InMemoryCoachMessageDao()
        var providerCalled = false
        var contextLoaded = false
        val service = CoachConversationService(
            CoachConversationRepository(dao),
            provider = CoachAiProvider { providerCalled = true; CoachAiReply("Unexpected") },
            loadLocalContext = { contextLoaded = true; CoachUserContext(goal = "Build muscle") },
            hasContextSharingConsent = { false },
            clock = { 10L }
        )

        val result = service.submitMessage("Help with training")

        assertTrue(result is CoachTurnResult.ConsentRequired)
        assertFalse(providerCalled)
        assertFalse(contextLoaded)
        assertEquals(listOf("USER"), dao.messages.value.map { it.role })
    }

    @Test
    fun providerIsCalledOnlyAfterConsentAndReplyIsPersisted() = runBlocking {
        val dao = InMemoryCoachMessageDao()
        var request: CoachAiRequest? = null
        val service = CoachConversationService(
            CoachConversationRepository(dao),
            provider = CoachAiProvider {
                request = it
                CoachAiReply("Keep today's session moderate.")
            },
            loadLocalContext = { CoachUserContext(goal = "Build muscle") },
            hasContextSharingConsent = { true },
            clock = { 20L }
        )

        val result = service.submitMessage("How hard should I train?")

        assertTrue(result is CoachTurnResult.Completed)
        assertEquals(true, request?.userApprovedContextSharing)
        assertEquals("Build muscle", request?.context?.goal)
        assertEquals(listOf("USER", "ASSISTANT"), dao.messages.value.map { it.role })
    }

    @Test
    fun providerFailureKeepsUserMessageAndDoesNotInventAssistantReply() = runBlocking {
        val dao = InMemoryCoachMessageDao()
        val service = CoachConversationService(
            CoachConversationRepository(dao),
            provider = CoachAiProvider { throw IllegalStateException("backend detail") },
            loadLocalContext = { CoachUserContext() },
            hasContextSharingConsent = { true },
            clock = { 30L }
        )

        val result = service.submitMessage("My question")

        assertTrue(result is CoachTurnResult.ProviderFailure)
        assertEquals(listOf("USER"), dao.messages.value.map { it.role })
    }

    @Test
    fun storesNoteLocallyWhenProviderIsNotConfigured() = runBlocking {
        val dao = InMemoryCoachMessageDao()
        val service = CoachConversationService(
            CoachConversationRepository(dao),
            provider = null,
            loadLocalContext = { error("Must not load context") },
            hasContextSharingConsent = { error("Must not check consent") },
            clock = { 40L }
        )

        val result = service.submitMessage("Save this for later")

        assertTrue(result is CoachTurnResult.ProviderUnavailable)
        assertEquals(1, dao.messages.value.size)
    }

    private class InMemoryCoachMessageDao : CoachMessageDao {
        val messages = MutableStateFlow<List<CoachMessageEntity>>(emptyList())

        override suspend fun insert(message: CoachMessageEntity) {
            messages.value = messages.value + message
        }

        override fun observeConversation(conversationId: String): Flow<List<CoachMessageEntity>> =
            messages.map { all -> all.filter { it.conversationId == conversationId }.sortedBy { it.createdAtEpochMillis } }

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
