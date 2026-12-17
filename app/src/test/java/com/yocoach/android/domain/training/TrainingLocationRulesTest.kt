package com.yocoach.android.domain.training

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingLocationRulesTest {
    @Test
    fun homeAllowsOnlyNoEquipmentBodyweightExercises() {
        assertTrue(TrainingLocationRules.allowsExercise("HOME", "BODYWEIGHT"))
        listOf("DUMBBELL", "BARBELL", "MACHINE", "CABLE", "BOX", "PULL_UP_BAR", "TREADMILL", "BIKE")
            .forEach { assertFalse(TrainingLocationRules.allowsExercise("HOME", it)) }
    }

    @Test
    fun gymAndBothLocationsKeepTheFullExerciseCatalogue() {
        listOf("GYM", "OTHER", "BOTH").forEach { location ->
            assertTrue(TrainingLocationRules.allowsExercise(location, "BODYWEIGHT"))
            assertTrue(TrainingLocationRules.allowsExercise(location, "DUMBBELL"))
            assertTrue(TrainingLocationRules.allowsExercise(location, "MACHINE"))
        }
    }
}
