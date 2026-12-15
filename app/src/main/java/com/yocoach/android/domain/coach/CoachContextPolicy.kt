package com.yocoach.android.domain.coach

/** Explicit allow-list policy for information that may be shared with a connected AI backend. */
object CoachContextPolicy {
    fun buildShareableContext(
        approved: Boolean,
        localContext: CoachUserContext
    ): CoachUserContext? {
        if (!approved) return null
        return localContext.copy(
            goal = localContext.goal?.take(120),
            trainingSummary = localContext.trainingSummary?.take(800),
            nutritionSummary = localContext.nutritionSummary?.take(800),
            hydrationSummary = localContext.hydrationSummary?.take(300),
            recoverySummary = localContext.recoverySummary?.take(500),
            scheduleSummary = localContext.scheduleSummary?.take(400),
            routineSummary = localContext.routineSummary?.take(500)
        )
    }

    fun canSendToProvider(approved: Boolean, providerConfigured: Boolean): Boolean =
        approved && providerConfigured
}
