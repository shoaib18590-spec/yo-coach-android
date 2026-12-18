package com.yocoach.android.domain.coach

import com.yocoach.android.BuildConfig

/**
 * Tries only providers the user explicitly selected and connected, in their saved priority order.
 * It never switches after consent, authentication, capability or invalid-request failures.
 */
class AiProviderNotConfiguredException(message: String = "No AI provider is connected.") : IllegalStateException(message)

class MultiProviderCoachAiProvider(
    private val providerOrder: () -> List<String>,
    private val credentialAvailable: (String) -> Boolean,
    private val automaticFallbackEnabled: () -> Boolean,
    private val providerFactory: (String) -> CoachAiProvider?
) : CoachAiProvider {
    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
        val selected = providerOrder().distinct()
        if (selected.isEmpty()) throw AiProviderNotConfiguredException()
        val ordered = selected.filter { id ->
            CoachAiReleasePolicy.isProviderAllowed(
                providerId = id,
                isDebugBuild = BuildConfig.DEBUG,
                externalAiEnabled = BuildConfig.EXTERNAL_AI_ENABLED
            )
        }
        if (ordered.isEmpty()) {
            throw AiProviderNotConfiguredException(
                "External AI is disabled in this release until provider, privacy, safeguarding and cost reviews are complete. On-device coaching remains available."
            )
        }

        if (!automaticFallbackEnabled()) {
            val primaryId = ordered.first()
            if (!credentialAvailable(primaryId)) {
                throw AiProviderNotConfiguredException(
                    "Your first selected AI provider is not ready. Reconnect it or enable automatic fallback."
                )
            }
            val primary = providerFactory(primaryId) ?: throw AiProviderNotConfiguredException(
                "Your first selected AI provider is unavailable."
            )
            return primary.reply(request)
        }

        val eligible = ordered.filter { credentialAvailable(it) }
        if (eligible.isEmpty()) throw AiProviderNotConfiguredException()
        var lastFailure: AiProviderRequestException? = null
        eligible.forEachIndexed { index, id ->
            val provider = providerFactory(id) ?: return@forEachIndexed
            try {
                return provider.reply(request)
            } catch (failure: AiProviderRequestException) {
                lastFailure = failure
                val hasNext = eligible.drop(index + 1).any { credentialAvailable(it) }
                if (!hasNext || !AiProviderRoutingPolicy.shouldTryNextProvider(
                        automaticFallbackEnabled = true,
                        failure = failure.failure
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
