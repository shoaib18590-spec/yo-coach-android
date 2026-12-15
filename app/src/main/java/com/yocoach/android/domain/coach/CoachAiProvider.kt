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
    ROUTINES("Habits and routines", "Recurring patterns inferred from your app activity."),
    COACH_MESSAGES(
        "Coach messages",
        "The questions and notes you type in this conversation. This must be enabled separately for AI to receive your messages and reply."
    )
}

/**
 * Summary categories and conversation content are separate permissions.
 * Enabling a summary never grants permission to send free-form coach messages.
 */
data class CoachDataSharingConsent(
    val enabledCategories: Set<CoachContextCategory> = emptySet()
) {
    fun allows(category: CoachContextCategory): Boolean = category in enabledCategories

    val allowsChatMessages: Boolean
        get() = allows(CoachContextCategory.COACH_MESSAGES)

    val allowsAnyContext: Boolean
        get() = enabledCategories.any { it != CoachContextCategory.COACH_MESSAGES }
}

data class CoachAiRequest(
    val messages: List<CoachPromptMessage>,
    val context: CoachUserContext,
    /** True only when coach-message sharing was explicitly approved. */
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
