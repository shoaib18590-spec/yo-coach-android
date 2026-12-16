package com.yocoach.android.domain.schedule

import java.util.Locale

/**
 * Converts optional profile work details into coaching context.
 * An empty or unrecognised work situation never creates an assumed shift.
 */
object WorkContextRules {
    enum class Situation {
        NOT_WORKING,
        SELF_EMPLOYED,
        FIXED_HOURS,
        ROTATING_SHIFTS,
        FLEXIBLE_HOURS,
        UNSPECIFIED
    }

    data class Context(
        val situation: Situation,
        val availabilityNote: String?,
        val shiftPattern: String?,
        val nextShift: String?,
        val startTime: String?,
        val endTime: String?
    )

    data class CoachingGuidance(
        val scheduleConstraint: String,
        val followUpNeeded: Boolean
    )

    fun buildContext(
        situationValue: String?,
        availability: String?,
        shiftPattern: String?,
        nextShift: String?,
        startTime: String?,
        endTime: String?
    ): Context {
        val situation = when (situationValue?.trim()?.lowercase(Locale.ROOT)) {
            "not working" -> Situation.NOT_WORKING
            "self-employed" -> Situation.SELF_EMPLOYED
            "fixed working hours" -> Situation.FIXED_HOURS
            "rotating shifts" -> Situation.ROTATING_SHIFTS
            "flexible / variable hours" -> Situation.FLEXIBLE_HOURS
            else -> Situation.UNSPECIFIED
        }
        val shiftBased = situation == Situation.FIXED_HOURS || situation == Situation.ROTATING_SHIFTS
        return Context(
            situation = situation,
            availabilityNote = availability.cleanOrNull(),
            shiftPattern = if (shiftBased) shiftPattern.cleanOrNull() else null,
            nextShift = if (shiftBased) nextShift.cleanOrNull() else null,
            startTime = if (shiftBased) startTime.cleanOrNull() else null,
            endTime = if (shiftBased) endTime.cleanOrNull() else null
        )
    }

    fun guidance(context: Context): CoachingGuidance = when (context.situation) {
        Situation.NOT_WORKING -> CoachingGuidance(
            "No work schedule supplied. Plan around the user's stated preferences and commitments, not an assumed shift.",
            false
        )
        Situation.SELF_EMPLOYED -> CoachingGuidance(
            context.availabilityNote?.let { "Self-employed availability: $it. Confirm day-to-day changes when relevant." }
                ?: "Self-employed; working hours are not assumed. Ask about availability only when it affects today's plan.",
            false
        )
        Situation.FIXED_HOURS -> CoachingGuidance(
            if (context.startTime != null && context.endTime != null)
                "Consider the stated working hours when suggesting training. Do not assume availability outside them."
            else "Fixed working hours reported, but exact times are not set. Ask only when timing matters.",
            context.startTime == null || context.endTime == null
        )
        Situation.ROTATING_SHIFTS -> CoachingGuidance(
            if (context.nextShift != null || (context.startTime != null && context.endTime != null))
                "Use the supplied current shift details and consider fatigue. Do not infer performance from shift timing alone."
            else "Rotating shifts reported, but the current shift is unknown. Ask for it only when it affects the recommendation.",
            context.nextShift == null && (context.startTime == null || context.endTime == null)
        )
        Situation.FLEXIBLE_HOURS -> CoachingGuidance(
            context.availabilityNote?.let { "Flexible schedule. Use the user's stated availability: $it." }
                ?: "Flexible hours reported; do not invent a work schedule. Use the user's preferred training times.",
            false
        )
        Situation.UNSPECIFIED -> CoachingGuidance(
            "No work situation supplied. Do not assume employment, working hours or shift patterns.",
            false
        )
    }

    private fun String?.cleanOrNull(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}
