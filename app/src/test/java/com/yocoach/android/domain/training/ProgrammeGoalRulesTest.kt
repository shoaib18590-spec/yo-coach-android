package com.yocoach.android.domain.training

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgrammeGoalRulesTest {
    @Test
    fun youthGoalsAllowFitnessStrengthEnduranceAndHealthyHabits() {
        listOf("GENERAL_FITNESS", "STRENGTH", "CARDIO_FITNESS", "HEALTHY_HABITS")
            .forEach { assertTrue(ProgrammeGoalRules.isAllowed(it, under18 = true)) }
    }

    @Test
    fun youthGoalsRejectAdultBodyCompositionTargets() {
        listOf("FAT_LOSS", "MUSCLE_BUILDING", "RECOMPOSITION")
            .forEach { assertFalse(ProgrammeGoalRules.isAllowed(it, under18 = true)) }
    }

    @Test
    fun adultGoalsRemainAvailable() {
        assertTrue(ProgrammeGoalRules.isAllowed("FAT_LOSS", under18 = false))
        assertTrue(ProgrammeGoalRules.isAllowed("MUSCLE_BUILDING", under18 = false))
        assertFalse(ProgrammeGoalRules.isAllowed("", under18 = false))
    }
}
