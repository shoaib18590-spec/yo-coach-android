package com.yocoach.android.domain.training

import com.yocoach.android.domain.schedule.WorkContextRules

/**
 * Schedule-aware context supplied to workout recommendation logic.
 * This provides coaching constraints only and never changes a workout.
 */
data class WorkoutRecommendationContext(
    val situation: WorkContextRules.Situation,
    val scheduleSummary: String,
    val coachingInstructions: String,
    val askAboutAvailability: Boolean
)

object WorkoutRecommendationContextBuilder {
    fun build(work: WorkContextRules.Context): WorkoutRecommendationContext {
        val guidance = WorkContextRules.guidance(work)
        val instruction = when (work.situation) {
            WorkContextRules.Situation.NOT_WORKING ->
                "Do not assume employment or shifts. Suggest training around the user's stated preferences and commitments."
            WorkContextRules.Situation.SELF_EMPLOYED ->
                "Do not assume fixed working hours. Use only the availability the user has supplied; ask about today's availability only if timing is essential."
            WorkContextRules.Situation.FIXED_HOURS ->
                "Fit timing suggestions around the supplied fixed hours. If exact hours are absent, ask one concise question only when needed. Do not infer fatigue or fitness from employment."
            WorkContextRules.Situation.ROTATING_SHIFTS ->
                "Use only the supplied current shift details. Consider possible fatigue when discussing session timing, but never treat shift timing alone as evidence of poor fitness, low effort or inadequate recovery. Ask which shift applies only when it changes today's recommendation."
            WorkContextRules.Situation.FLEXIBLE_HOURS ->
                "Use the user's stated availability or preferred training times. Do not turn a flexible schedule into invented fixed hours or shifts."
            WorkContextRules.Situation.UNSPECIFIED ->
                "Employment and availability are unknown. Do not assume the user works, has shifts or has particular free periods. Ask only if availability materially affects the recommendation."
        }
        val details = buildList {
            add(guidance.scheduleConstraint)
            work.shiftPattern?.let { add("Shift pattern supplied: $it.") }
            work.nextShift?.let { add("Next/current shift supplied: $it.") }
            if (work.startTime != null && work.endTime != null) {
                add("Working hours supplied: ${work.startTime} to ${work.endTime}.")
            }
            work.availabilityNote?.let { add("Availability supplied: $it.") }
        }.joinToString(" ")
        return WorkoutRecommendationContext(
            situation = work.situation,
            scheduleSummary = details,
            coachingInstructions = instruction,
            askAboutAvailability = guidance.followUpNeeded
        )
    }
}
