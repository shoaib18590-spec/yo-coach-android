package com.yocoach.android.domain.coach

/**
 * Tries only providers the user explicitly selected and connected, in their saved priority order.
 * It never switches after consent, authentication, capability or invalid-request failures.
 */
class MultiProviderCoachAiProvider(
    private val providerOrder: () -> List<String>,
    private val credentialAvailable: (String) -> Boolean,
    private val automaticFallbackEnabled: () -> Boolean,
    private val providerFactory: (String) -> CoachAiProvider?
) : CoachAiProvider {
    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
        val eligible = providerOrder().distinct().filter { credentialAvailable(it) }
        if (eligible.isEmpty()) throw AiProviderRequestException(
            AiProviderFailure.AUTHENTICATION_REQUIRED,
            "Connect at least one AI provider in AI Connections."
        )
        var lastFailure: AiProviderRequestException? = null
        eligible.forEachIndexed { index, id ->
            val provider = providerFactory(id) ?: return@forEachIndexed
            try {
                return provider.reply(request)
            } catch (failure: AiProviderRequestException) {
                lastFailure = failure
                val hasNext = eligible.drop(index + 1).any { credentialAvailable(it) && providerFactory(it) != null }
                if (!hasNext || !AiProviderRoutingPolicy.shouldTryNextProvider(
                        automaticFallbackEnabled(), failure.failure
                    )
                ) throw failure
            }
        }
        throw lastFailure ?: AiProviderRequestException(
            AiProviderFailure.AUTHENTICATION_REQUIRED,
            "No connected AI provider is available."
        )
    }
}
