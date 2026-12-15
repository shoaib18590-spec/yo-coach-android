package com.yocoach.android.domain.coach

/**
 * Provider boundary for a future secure backend integration.
 * Implementations must call an authenticated backend, never embed a provider API key in the APK.
 */
fun interface CoachAiProvider {
    suspend fun reply(request: CoachAiRequest): CoachAiReply
}

data class CoachAiRequest(
    val messages: List<CoachPromptMessage>,
    val context: CoachUserContext,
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
    /** Optional structured suggestions. These are proposals only and must never be auto-applied. */
    val suggestions: List<CoachSuggestedAction> = emptyList()
)

/**
 * A proposal only. Every suggested action must be shown for user review and explicit
 * confirmation by the app; the model cannot mark an action as pre-approved.
 */
data class CoachSuggestedAction(
    val type: String,
    val title: String,
    val explanation: String
)
