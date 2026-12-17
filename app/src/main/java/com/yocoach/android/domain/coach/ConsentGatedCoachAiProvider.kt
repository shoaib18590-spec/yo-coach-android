package com.yocoach.android.domain.coach

/**
 * Rechecks permission immediately before every external provider request.
 * This also protects fallback attempts: each provider receives its own fresh gate check.
 */
class ConsentGatedCoachAiProvider(
    private val delegate: CoachAiProvider,
    private val requestStillAllowed: () -> Boolean
) : CoachAiProvider {
    override suspend fun reply(request: CoachAiRequest): CoachAiReply {
        if (!requestStillAllowed()) {
            throw AiProviderRequestException(
                AiProviderFailure.PERMISSION_REVOKED,
                "External AI sharing is no longer authorised. Your message remains saved on this device."
            )
        }
        return delegate.reply(request)
    }
}
