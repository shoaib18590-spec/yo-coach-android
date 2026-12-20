package com.yocoach.android.domain.coach

/**
 * External AI stays disabled in release builds until provider terms, privacy,
 * safeguarding and cost controls have been reviewed.
 *
 * Google Gemini Developer API and ML Kit GenAI are not approved for this 14+
 * consumer app under Google's current age/consumer-use terms. Groq's services
 * agreement excludes consumer use. OpenRouter's dynamic model routing is not
 * approved for release until a fixed model and its model terms are reviewed.
 *
 * These providers remain available only in developer debug builds for adult,
 * internal evaluation. OpenAI is the only currently eligible external provider
 * for a future owner-approved adult-only release gate; under-18 profiles remain
 * blocked by Under18PrivacyGuard.
 */
object CoachAiReleasePolicy {
    private val NOT_APPROVED_FOR_CONSUMER_RELEASE = setOf(
        "gemini",
        ON_DEVICE_GEMINI_NANO_PROVIDER_ID,
        "groq",
        "openrouter"
    )

    fun isProviderAllowed(
        providerId: String,
        isDebugBuild: Boolean,
        externalAiEnabled: Boolean
    ): Boolean {
        if (providerId in NOT_APPROVED_FOR_CONSUMER_RELEASE) return isDebugBuild
        return isDebugBuild || externalAiEnabled
    }
}
