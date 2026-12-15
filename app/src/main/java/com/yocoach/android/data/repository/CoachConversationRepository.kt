package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.CoachMessageDao
import com.yocoach.android.data.local.entity.CoachMessageEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class CoachConversationRepository(private val dao: CoachMessageDao) {
    fun observeConversation(conversationId: String = DEFAULT_CONVERSATION_ID): Flow<List<CoachMessageEntity>> {
        requireValidConversationId(conversationId)
        return dao.observeConversation(conversationId)
    }

    suspend fun saveUserMessage(
        content: String,
        createdAtEpochMillis: Long,
        conversationId: String = DEFAULT_CONVERSATION_ID
    ): CoachMessageEntity = saveMessage("USER", content, createdAtEpochMillis, conversationId)

    suspend fun saveAssistantMessage(
        content: String,
        createdAtEpochMillis: Long,
        conversationId: String = DEFAULT_CONVERSATION_ID
    ): CoachMessageEntity = saveMessage("ASSISTANT", content, createdAtEpochMillis, conversationId)

    private suspend fun saveMessage(
        role: String,
        content: String,
        createdAtEpochMillis: Long,
        conversationId: String
    ): CoachMessageEntity {
        requireValidConversationId(conversationId)
        val clean = content.trim()
        require(clean.isNotEmpty()) { "A message cannot be empty." }
        require(clean.length <= MAX_MESSAGE_LENGTH) { "Messages must be 4,000 characters or fewer." }
        require(createdAtEpochMillis >= 0L) { "Message timestamp is invalid." }
        val message = CoachMessageEntity(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = role,
            content = clean,
            createdAtEpochMillis = createdAtEpochMillis
        )
        dao.insert(message)
        return message
    }

    suspend fun clearConversation(conversationId: String = DEFAULT_CONVERSATION_ID) {
        requireValidConversationId(conversationId)
        dao.clearConversation(conversationId)
    }

    suspend fun recentContextMessages(
        conversationId: String = DEFAULT_CONVERSATION_ID,
        limit: Int = DEFAULT_CONTEXT_MESSAGE_COUNT
    ): List<CoachMessageEntity> {
        requireValidConversationId(conversationId)
        require(limit in 1..MAX_CONTEXT_MESSAGE_COUNT)
        return dao.recentMessages(conversationId, limit).asReversed()
    }

    private fun requireValidConversationId(value: String) {
        require(value.isNotBlank() && value.length <= 80) { "Conversation identifier is invalid." }
    }

    companion object {
        const val DEFAULT_CONVERSATION_ID = "main"
        const val MAX_MESSAGE_LENGTH = 4_000
        const val DEFAULT_CONTEXT_MESSAGE_COUNT = 20
        const val MAX_CONTEXT_MESSAGE_COUNT = 40
    }
}
