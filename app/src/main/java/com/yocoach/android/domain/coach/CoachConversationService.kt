package com.yocoach.android.domain.coach

import com.yocoach.android.data.repository.CoachConversationRepository
import kotlinx.coroutines.CancellationException

sealed interface CoachSendResult {
    data class Replied(val reply: CoachAiReply) : CoachSendResult
    data object ProviderUnavailable : CoachSendResult
    data object UsageLimitReached : CoachSendResult
    data object RateLimited : CoachSendResult
    data object ContextSharingNotApproved : CoachSendResult
    data object ReplyRejected : CoachSendResult
    data object ProviderFailed : CoachSendResult
}

/**
 * Coordinates local persistence and optional AI requests.
 * Consent is read afresh for every send, so revoked permissions block the next provider call.
 * The user's message is always saved locally first.
 */
class CoachConversationService(
    private val repository: CoachConversationRepository,
    private val provider: CoachAiProvider?,
    private val currentConsent: () -> CoachDataSharingConsent = { CoachDataSharingConsent() },
    private val aiEnabled: () -> Boolean = { CoachAiReleasePolicy.ENABLED },
    private val isAiEligible: () -> Boolean = { false },
    private val usageLimiter: CoachAiUsageLimiter = CoachAiUsageLimiter { false }
) {
    suspend fun send(
        content: String,
        createdAtEpochMillis: Long,
        localContext: CoachUserContext = CoachUserContext(),
        conversationId: String = CoachConversationRepository.DEFAULT_CONVERSATION_ID
    ): CoachSendResult {
        repository.saveUserMessage(content, createdAtEpochMillis, conversationId)
        if (!aiEnabled() || !isAiEligible()) return CoachSendResult.ProviderUnavailable

        val consent = currentConsent()
        if (!consent.allowsChatMessages) return CoachSendResult.ContextSharingNotApproved
        val activeProvider = provider ?: return CoachSendResult.ProviderUnavailable

        val history = repository.recentContextMessages(conversationId)

        // Re-read immediately before constructing the provider request. Consent may have
        // been revoked while local conversation history was being loaded.
        val finalConsent = currentConsent()
        if (!finalConsent.allowsChatMessages) return CoachSendResult.ContextSharingNotApproved
        if (!usageLimiter.tryAcquire(createdAtEpochMillis)) return CoachSendResult.UsageLimitReached

        val request = CoachAiRequest(
            messages = history.map { CoachPromptMessage(it.role.lowercase(), it.content) },
            context = CoachContextPolicy.buildShareableContext(finalConsent, localContext),
            userApprovedContextSharing = finalConsent.allowsChatMessages,
            sharedCategories = finalConsent.enabledCategories.toSet()
        )

        return try {
            // The provider receives the complete, safety-checked instruction envelope.
            // Prompt construction re-applies the category allow-list as defence in depth.
            val providerRequest = request.copy(messages = CoachPromptBuilder.build(request))
            val validated = CoachResponseRules.validate(activeProvider.reply(providerRequest))
            repository.saveAssistantMessage(validated.content, createdAtEpochMillis, conversationId)
            CoachSendResult.Replied(validated)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: AiProviderNotConfiguredException) {
            CoachSendResult.ProviderUnavailable
        } catch (_: AiProviderRateLimitException) {
            CoachSendResult.RateLimited
        } catch (_: IllegalArgumentException) {
            CoachSendResult.ReplyRejected
        } catch (_: Exception) {
            CoachSendResult.ProviderFailed
        }
    }
}
