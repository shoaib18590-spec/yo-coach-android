package com.yocoach.android.domain.coach

import com.yocoach.android.data.repository.CoachConversationRepository
import kotlinx.coroutines.CancellationException

sealed interface CoachSendResult {
    data class Replied(val reply: CoachAiReply) : CoachSendResult
    data object ProviderUnavailable : CoachSendResult
    data object ContextSharingNotApproved : CoachSendResult
    data object ReplyRejected : CoachSendResult
    data object ProviderFailed : CoachSendResult
}

/**
 * Coordinates local persistence and optional AI requests.
 * The user's message is always saved locally first. No provider call is possible without
 * both an installed provider and explicit context-sharing approval.
 */
class CoachConversationService(
    private val repository: CoachConversationRepository,
    private val provider: CoachAiProvider?
) {
    suspend fun send(
        content: String,
        createdAtEpochMillis: Long,
        localContext: CoachUserContext = CoachUserContext(),
        contextSharingApproved: Boolean,
        conversationId: String = CoachConversationRepository.DEFAULT_CONVERSATION_ID
    ): CoachSendResult {
        repository.saveUserMessage(content, createdAtEpochMillis, conversationId)

        val activeProvider = provider ?: return CoachSendResult.ProviderUnavailable
        if (!contextSharingApproved) return CoachSendResult.ContextSharingNotApproved

        val shareableContext = CoachContextPolicy.buildShareableContext(true, localContext)
            ?: return CoachSendResult.ContextSharingNotApproved
        val history = repository.recentContextMessages(conversationId)
        val request = CoachAiRequest(
            messages = history.map { CoachPromptMessage(it.role.lowercase(), it.content) },
            context = shareableContext,
            userApprovedContextSharing = true
        )

        return try {
            val validated = CoachResponseRules.validate(activeProvider.reply(request))
            repository.saveAssistantMessage(validated.content, createdAtEpochMillis, conversationId)
            CoachSendResult.Replied(validated)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: IllegalArgumentException) {
            CoachSendResult.ReplyRejected
        } catch (_: Exception) {
            CoachSendResult.ProviderFailed
        }
    }
}
