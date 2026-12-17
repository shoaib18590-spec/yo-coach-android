package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutAchievementRulesTest {
    @Test
    fun unlocksOnlyMilestonesCrossedByTheCompletedWorkoutCount() {
        val unlocked = WorkoutAchievementRules.newlyUnlocked(4, 10)

        assertEquals(listOf(5, 10), unlocked.map { it.completedWorkoutMilestone })
    }

    @Test
    fun doesNotAwardOldMilestonesOrOnAnUnchangedCount() {
        assertEquals(emptyList<WorkoutAchievement>(), WorkoutAchievementRules.newlyUnlocked(10, 10))
        assertEquals(emptyList<WorkoutAchievement>(), WorkoutAchievementRules.newlyUnlocked(20, 21))
        assertEquals(emptyList<WorkoutAchievement>(), WorkoutAchievementRules.newlyUnlocked(-1, 5))
    }
}
