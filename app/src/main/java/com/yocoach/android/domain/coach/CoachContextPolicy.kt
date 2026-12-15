package com.yocoach.android.domain.coach

/** Explicit category allow-list for information that may be shared with a connected AI backend. */
object CoachContextPolicy {
    fun buildShareableContext(
        consent: CoachDataSharingConsent,
        localContext: CoachUserContext
    ): CoachUserContext? {
        if (!consent.allowsAnyContext) return null
        return CoachUserContext(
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
    }

    fun canSendToProvider(consent: CoachDataSharingConsent, providerConfigured: Boolean): Boolean =
        consent.allowsAnyContext && providerConfigured
}
