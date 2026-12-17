package com.yocoach.android.domain.training

import com.yocoach.android.data.local.entity.WorkoutSetEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutSetSequenceRulesTest {
    private fun set(number: Int, completed: Boolean) = WorkoutSetEntity(
        id = "set-$number",
        sessionExerciseId = "exercise-1",
        setNumber = number,
        targetReps = 8,
        completedReps = if (completed) 8 else null,
        weightKilograms = 40.0,
        isCompleted = completed
    )

    @Test fun exposesOnlyTheNextIncompleteSetInSetNumberOrder() {
        val next = WorkoutSetSequenceRules.nextIncomplete(
            listOf(set(3, false), set(1, true), set(2, false))
        )
        assertEquals(2, next?.setNumber)
    }

    @Test fun returnsNoNextSetWhenExerciseIsComplete() {
        assertNull(WorkoutSetSequenceRules.nextIncomplete(listOf(set(1, true), set(2, true))))
    }
}
