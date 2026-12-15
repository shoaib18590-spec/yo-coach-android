package com.yocoach.android.domain.coach

/** Explicit category allow-list for information that may be shared with a connected AI backend. */
object CoachContextPolicy {
    /**
     * Returns only approved summary fields. An empty context is valid when the user approved
     * conversation messages but did not approve any personal-summary categories.
     */
    fun buildShareableContext(
        consent: CoachDataSharingConsent,
        localContext: CoachUserContext
    ): CoachUserContext = CoachUserContext(
        goal = localContext.goal?.takeIf { consent.allows(CoachContextCategory.GOAL) }?.take(120),
        trainingSummary = localContext.trainingSummary
            ?.takeIf { consent.allows(CoachContextCategory.TRAINING) }?.take(800),
        nutritionSummary = localContext.nutritionSummary
            ?.takeIf { consent.allows(CoachContextCategory.NUTRITION) }?.take(800),
        hydrationSummary = localContext.hydrationSummary
            ?.takeIf { consent.allows(CoachContextCategory.HYDRATION) }?.take(300),
        recoverySummary = localContext.recoverySummary
            ?.takeIf { consent.allows(CoachContextCategory.RECOVERY) }?.take(500),
        scheduleSummary = localContext.scheduleSummary
            ?.takeIf { consent.allows(CoachContextCategory.WORK_SCHEDULE) }?.take(400),
        routineSummary = localContext.routineSummary
            ?.takeIf { consent.allows(CoachContextCategory.ROUTINES) }?.take(500)
    )

    /** A provider call requires both explicit conversation permission and a configured provider. */
    fun canSendToProvider(consent: CoachDataSharingConsent, providerConfigured: Boolean): Boolean =
        consent.allowsChatMessages && providerConfigured
}
