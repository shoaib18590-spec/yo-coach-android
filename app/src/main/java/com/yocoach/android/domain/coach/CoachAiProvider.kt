package com.yocoach.android.domain.coach

/**
 * Provider boundary for a future secure backend integration.
 * Implementations must call an authenticated backend, never embed a provider API key in the APK.
 */
interface CoachAiProvider {
    suspend fun reply(request: CoachAiRequest): CoachAiReply
}

data class CoachAiRequest(
    val messages: List<CoachPromptMessage>,
    val context: CoachUserContext,
    /** True only when the user explicitly enabled context sharing for this request. */
    val userApprovedContextSharing: Boolean
)

data class CoachPromptMessage(
    val role: String,
    val content: String
)

data class CoachUserContext(
    val goal: String? = null,
    val trainingSummary: String? = null,
    val nutritionSummary: String? = null,
    val hydrationSummary: String? = null,
    val recoverySummary: String? = null,
    val scheduleSummary: String? = null,
    val routineSummary: String? = null
)

data class CoachAiReply(
    val content: String,
    /** Suggestions are proposals only. The app must require a separate user approval for every action. */
    val suggestions: List<CoachSuggestedAction> = emptyList()
)

data class CoachSuggestedAction(
    val type: String,
    val title: String,
    val explanation: String
)
