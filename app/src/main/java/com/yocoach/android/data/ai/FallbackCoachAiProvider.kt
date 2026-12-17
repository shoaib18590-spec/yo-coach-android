package com.yocoach.android.data.ai

import com.yocoach.android.domain.coach.AiProviderNotConfiguredException
import com.yocoach.android.domain.coach.AiProviderRateLimitException
import com.yocoach.android.domain.coach.AiProviderTransientException
import com.yocoach.android.domain.coach.CoachAiProvider
import com.yocoach.android.domain.coach.CoachAiReply
import com.yocoach.android.domain.coach.CoachAiRequest
import kotlinx.coroutines.CancellationException

/**
 * Tries configured provider adapters in priority order. A quota or transient provider failure
 * advances to the next configured adapter; cancellation is never swallowed.
 */
class FallbackCoachAiProvider(
    private val providers: List<CoachAiProvider>
) : CoachAiProvider {
    init {
        require(providers.isNotEmpty()) { "At least one AI provider must be configured." }
    }

    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
        var lastFailure: Exception? = null
        providers.forEach { provider ->
            try {
                return provider.reply(request)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: AiProviderRateLimitException) {
                lastFailure = failure
            } catch (failure: AiProviderTransientException) {
                lastFailure = failure
            }
        }
        throw lastFailure ?: AiProviderNotConfiguredException()
    }
}
