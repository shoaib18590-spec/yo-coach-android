package com.yocoach.android.domain.coach

import com.yocoach.android.data.repository.CoachConversationRepository
import kotlinx.coroutines.CancellationException

/** Coordinates local persistence, consent, and an optional secure AI provider. */
class CoachConversationService(
    private val conversationRepository: CoachConversationRepository,
    private val provider: CoachAiProvider?,
    private val loadLocalContext: suspend () -> CoachUserContext,
    private val hasContextSharingConsent: suspend () -> Boolean,
    private val clock: () -> Long = System::currentTimeMillis
) {
    suspend fun submitMessage(
        content: String,
        conversationId: String = CoachConversationRepository.DEFAULT_CONVERSATION_ID
    ): CoachTurnResult {
        val userMessage = try {
            conversationRepository.saveUserMessage(content, clock(), conversationId)
        } catch (error: IllegalArgumentException) {
            return CoachTurnResult.InvalidMessage(error.message ?: "This message is not valid.")
        }

        if (provider == null) return CoachTurnResult.ProviderUnavailable(userMessage.id)

        val approved = try {
            hasContextSharingConsent()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            false
        }
        if (!CoachContextPolicy.canSendToProvider(approved, providerConfigured = true)) {
            return CoachTurnResult.ConsentRequired(userMessage.id)
        }

        return try {
            val localContext = loadLocalContext()
            val shareableContext = CoachContextPolicy.buildShareableContext(
                approved = true,
                localContext = localContext
            ) ?: CoachUserContext()
            val messages = conversationRepository.recentContextMessages(conversationId).map {
                CoachPromptMessage(role = it.role, content = it.content)
            }
            val reply = CoachResponseRules.validate(
                provider.reply(
                    CoachAiRequest(
                        messages = messages,
                        context = shareableContext,
                        userApprovedContextSharing = true
                    )
                )
            )
            conversationRepository.saveAssistantMessage(reply.content, clock(), conversationId)
            CoachTurnResult.Completed(reply, userMessage.id)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            CoachTurnResult.ProviderFailure(userMessage.id)
        }
    }
}

sealed class CoachTurnResult {
    data class Completed(val reply: CoachAiReply, val userMessageId: String) : CoachTurnResult()
    data class InvalidMessage(val reason: String) : CoachTurnResult()
    data class ProviderUnavailable(val userMessageId: String) : CoachTurnResult()
    data class ConsentRequired(val userMessageId: String) : CoachTurnResult()
    data class ProviderFailure(val userMessageId: String) : CoachTurnResult()
}
