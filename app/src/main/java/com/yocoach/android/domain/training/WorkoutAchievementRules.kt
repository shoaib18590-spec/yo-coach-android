package com.yocoach.android.domain.training

data class WorkoutAchievement(
    val completedWorkoutMilestone: Int,
    val title: String,
    val description: String
)

/** Small consistency milestones based only on completed workouts, never weight or calories. */
object WorkoutAchievementRules {
    private val milestones = listOf(
        WorkoutAchievement(1, "First workout", "You completed your first recorded workout."),
        WorkoutAchievement(5, "Finding your rhythm", "Five workouts completed. Your routine is taking shape."),
        WorkoutAchievement(10, "Double digits", "Ten workouts completed. Keep building at a sustainable pace."),
        WorkoutAchievement(25, "Quarter century", "Twenty-five workouts completed. Consistency is adding up."),
        WorkoutAchievement(50, "Fifty sessions", "Fifty workouts completed. A substantial consistency milestone.")
    )

    fun newlyUnlocked(previousCompleted: Int, currentCompleted: Int): List<WorkoutAchievement> {
        if (previousCompleted < 0 || currentCompleted <= previousCompleted) return emptyList()
        return milestones.filter {
            it.completedWorkoutMilestone > previousCompleted &&
                it.completedWorkoutMilestone <= currentCompleted
        }
    }
}
