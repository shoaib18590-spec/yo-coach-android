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
 * OpenAI is the only provider currently retained on the candidate allowlist for
 * a future owner-approved adult-only release gate; its terms, age assurance,
 * provider privacy and semantic response-safety controls still require final review. Under-18 profiles remain blocked by AgeEligibility and
 * Under18PrivacyGuard. Unknown future providers fail closed.
 */
object CoachAiReleasePolicy {
    private val APPROVED_FOR_CONSUMER_RELEASE = setOf("openai")

    fun isProviderAllowed(
        providerId: String,
        isDebugBuild: Boolean,
        externalAiEnabled: Boolean
    ): Boolean = isDebugBuild ||
        (externalAiEnabled && providerId in APPROVED_FOR_CONSUMER_RELEASE)
}
