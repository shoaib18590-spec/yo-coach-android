package com.yocoach.android.domain.coach

/** A provider candidate discovered through an explicit, supported integration. */
data class AiProviderCandidate(
    val id: String,
    val enabledByUser: Boolean,
    val available: Boolean,
    val priority: Int
)

enum class AiProviderFailure {
    QUOTA_OR_RATE_LIMIT,
    CONTEXT_LIMIT,
    TEMPORARY_UNAVAILABLE,
    AUTHENTICATION_REQUIRED,
    PERMISSION_REVOKED,
    UNSUPPORTED_CAPABILITY,
    INVALID_REQUEST
}

/**
 * Deterministic fallback rules. Quota/rate-limit, context-window and temporary availability failures
 * may move to another user-selected provider. Authentication, consent and capability errors
 * must be surfaced rather than silently bypassed.
 */
object AiProviderRoutingPolicy {
    fun orderedCandidates(candidates: List<AiProviderCandidate>): List<AiProviderCandidate> =
        candidates
            .filter { it.enabledByUser && it.available }
            .sortedWith(compareBy<AiProviderCandidate> { it.priority }.thenBy { it.id })

    fun shouldTryNextProvider(
        automaticFallbackEnabled: Boolean,
        failure: AiProviderFailure
    ): Boolean = automaticFallbackEnabled && failure in setOf(
        AiProviderFailure.QUOTA_OR_RATE_LIMIT,
        AiProviderFailure.CONTEXT_LIMIT,
        AiProviderFailure.TEMPORARY_UNAVAILABLE
    )
}
