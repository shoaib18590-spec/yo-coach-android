package com.yocoach.android.domain.coach

/**
 * Provider boundary shared by on-device inference and user-authorised developer APIs.
 *
 * Implementations receive the complete safety-first system prompt and bounded conversation
 * history. They must not append unfiltered local context or bypass the category allow-list.
 * Cloud adapters may use only user-supplied credentials stored securely on-device or a future
 * authenticated backend with explicit user consent. Shared secrets must never be embedded in
 * the APK. The app remains fully usable with no provider configured.
 */
interface CoachAiProvider {
    suspend fun reply(request: CoachAiRequest): CoachAiReply
}

enum class CoachContextCategory(val title: String, val description: String) {
    GOAL("Goals", "Your main fitness goal and targets."),
    PROGRESS("Weight and progress", "Your logged body weight and progress trend."),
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

data class CoachDataSharingConsent(val enabledCategories: Set<CoachContextCategory> = emptySet()) {
    fun allows(category: CoachContextCategory): Boolean = category in enabledCategories
    val allowsChatMessages: Boolean get() = allows(CoachContextCategory.COACH_MESSAGES)
    val allowsAnyContext: Boolean
        get() = enabledCategories.any { it != CoachContextCategory.COACH_MESSAGES }
}

data class CoachAiRequest(
    val messages: List<CoachPromptMessage>,
    val context: CoachUserContext,
    val userApprovedContextSharing: Boolean,
    val sharedCategories: Set<CoachContextCategory> = emptySet()
)

data class CoachPromptMessage(val role: String, val content: String)

data class CoachUserContext(
    val goal: String? = null,
    val progressSummary: String? = null,
    val trainingSummary: String? = null,
    val nutritionSummary: String? = null,
    val hydrationSummary: String? = null,
    val recoverySummary: String? = null,
    val scheduleSummary: String? = null,
    val routineSummary: String? = null
)

data class CoachAiReply(
    val content: String,
    /** Suggestions are proposals only. The app must require separate user approval for every action. */
    val suggestions: List<CoachSuggestedAction> = emptyList()
)

data class CoachSuggestedAction(val type: String, val title: String, val explanation: String)
