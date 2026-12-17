package com.yocoach.android.domain.training

/** Keeps programme goals age-appropriate at the repository boundary. */
object ProgrammeGoalRules {
    private val youthGoals = setOf(
        "GENERAL_FITNESS",
        "STRENGTH",
        "CARDIO_FITNESS",
        "HEALTHY_HABITS",
        "BUILD_HEALTHY_HABITS",
        "MAINTAIN"
    )

    fun isAllowed(goal: String, under18: Boolean): Boolean =
        goal.isNotBlank() && (!under18 || goal in youthGoals)

    fun youthOptions(): List<Pair<String, String>> = listOf(
        "GENERAL_FITNESS" to "General fitness",
        "STRENGTH" to "Build strength",
        "CARDIO_FITNESS" to "Improve endurance",
        "HEALTHY_HABITS" to "Build healthy habits"
    )
}
