package com.yocoach.android.domain.coach

/**
 * External AI is available for debug testing but stays disabled in release builds until
 * provider terms, privacy, safeguarding and cost controls have been reviewed.
 * On-device inference is always allowed by this gate.
 */
object CoachAiReleasePolicy {
    fun isProviderAllowed(
        providerId: String,
        isDebugBuild: Boolean,
        externalAiEnabled: Boolean
    ): Boolean = providerId == ON_DEVICE_GEMINI_NANO_PROVIDER_ID ||
        isDebugBuild ||
        externalAiEnabled
}
