package com.yocoach.android.domain.coach

/**
 * Provider boundary for a future secure backend integration.
 * Implementations must call an authenticated backend, never embed a provider API key in the APK.
 */
interface CoachAiProvider {
    suspend fun reply(request: CoachAiRequest): CoachAiReply
}

enum class CoachContextCategory(val title: String, val description: String) {
    GOAL("Goals", "Your main fitness goal and targets."),
    TRAINING("Training", "Workout summaries, programmes and session activity."),
    NUTRITION("Nutrition", "Food diary summaries and nutrition totals."),
    HYDRATION("Hydration", "Water intake summaries."),
    RECOVERY("Recovery", "Sleep, energy, soreness and readiness summaries."),
    WORK_SCHEDULE("Work schedule", "Your work pattern, including shift information."),
    ROUTINES("Habits and routines", "Recurring patterns inferred from your app activity.")
}

/** An empty category set means no personal context may leave this device. */
data class CoachDataSharingConsent(
    val enabledCategories: Set<CoachContextCategory> = emptySet()
) {
    fun allows(category: CoachContextCategory): Boolean = category in enabledCategories
    val allowsAnyContext: Boolean get() = enabledCategories.isNotEmpty()
}

data class CoachAiRequest(
    val messages: List<CoachPromptMessage>,
    val context: CoachUserContext,
    /** True only when the current saved consent allows at least one context category. */
    val userApprovedContextSharing: Boolean,
    val sharedCategories: Set<CoachContextCategory> = emptySet()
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
