package com.yocoach.android.domain.progress

data class WorkoutMilestone(
    val completedWorkoutCount: Int,
    val title: String,
    val description: String
)

object WorkoutMilestoneRules {
    val milestones = listOf(
        WorkoutMilestone(1, "First workout", "Your first completed session is in the books."),
        WorkoutMilestone(5, "Finding your rhythm", "Five completed workouts."),
        WorkoutMilestone(10, "Double digits", "Ten completed workouts."),
        WorkoutMilestone(25, "Quarter century", "Twenty-five completed workouts."),
        WorkoutMilestone(50, "Half century", "Fifty completed workouts."),
        WorkoutMilestone(100, "Century club", "One hundred completed workouts.")
    )

    fun unlocked(completedWorkouts: Int): List<WorkoutMilestone> =
        milestones.filter { completedWorkouts.coerceAtLeast(0) >= it.completedWorkoutCount }

    fun next(completedWorkouts: Int): WorkoutMilestone? =
        milestones.firstOrNull { completedWorkouts.coerceAtLeast(0) < it.completedWorkoutCount }
}
