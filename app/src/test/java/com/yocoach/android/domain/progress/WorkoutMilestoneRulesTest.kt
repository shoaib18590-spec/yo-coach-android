package com.yocoach.android.domain.progress

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutMilestoneRulesTest {
    @Test fun noMilestoneIsUnlockedBeforeFirstCompletedWorkout() {
        assertEquals(emptyList<WorkoutMilestone>(), WorkoutMilestoneRules.unlocked(0))
        assertEquals(1, WorkoutMilestoneRules.next(0)?.completedWorkoutCount)
    }

    @Test fun unlocksEveryMilestoneReachedAndKeepsTheNextOne() {
        assertEquals(listOf(1, 5, 10), WorkoutMilestoneRules.unlocked(12).map { it.completedWorkoutCount })
        assertEquals(25, WorkoutMilestoneRules.next(12)?.completedWorkoutCount)
    }

    @Test fun allMilestonesRemainUnlockedAfterTheCentury() {
        assertEquals(6, WorkoutMilestoneRules.unlocked(120).size)
        assertNull(WorkoutMilestoneRules.next(120))
    }
}
