package com.yocoach.android.domain.training

import com.yocoach.android.domain.schedule.WorkContextRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class WorkoutCoachingEngineTest {
    private val ready = WorkContextRules.buildContext("Rotating shifts", null, "days/nights", "Night", "22:00", "06:00")
    private val notWorking = WorkContextRules.buildContext("Not working", null, null, null, null, null)
    private val successful = SessionPerformanceEvidence(3, 3, true, false)

    @Test fun combinesGoalShiftContextAndProgressionWithoutAutoApplyingChanges() {
        val brief = WorkoutCoachingEngine.buildBrief(
            "Muscle building", ready, listOf(successful, successful), RecoveryReadiness.READY
        )
        assertEquals(CoachingGoal.MUSCLE_BUILDING, brief.goal)
        assertEquals(LoadDecision.CONSIDER_INCREASE, brief.progressionDecision)
        assertTrue(brief.scheduleContext.coachingInstructions.contains("never treat shift timing alone"))
        assertTrue(brief.requiresUserApproval)
        assertTrue(brief.recommendationGuidance.contains("explicit user approval"))
    }

    @Test fun notWorkingDoesNotInventShiftConstraints() {
        val brief = WorkoutCoachingEngine.buildBrief("General fitness", notWorking, emptyList(), RecoveryReadiness.UNKNOWN)
        assertEquals(CoachingGoal.GENERAL_FITNESS, brief.goal)
        assertFalse(brief.scheduleContext.askAboutAvailability)
        assertFalse(brief.recommendationGuidance.contains("assumed shift"))
        assertEquals(LoadDecision.HOLD, brief.progressionDecision)
        assertFalse(brief.requiresUserApproval)
    }

    @Test fun painAndPoorRecoveryOverrideGoalProgression() {
        val brief = WorkoutCoachingEngine.buildBrief(
            "Strength", notWorking,
            listOf(successful, successful.copy(painReported = true)),
            RecoveryReadiness.READY
        )
        assertEquals(LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE, brief.progressionDecision)
        assertFalse(brief.requiresUserApproval)
    }


    @Test fun currentPainReportBlocksProgressionEvenWithoutRecentHistory() {
        val brief = WorkoutCoachingEngine.buildBrief(
            "Muscle building", notWorking, emptyList(), RecoveryReadiness.READY,
            currentPainReported = true
        )
        assertEquals(LoadDecision.REVIEW_RECOVERY_OR_TECHNIQUE, brief.progressionDecision)
        assertFalse(brief.requiresUserApproval)
    }

    @Test fun lowEnergyHoldsLoadProgressionWithoutAssumingIllness() {
        val brief = WorkoutCoachingEngine.buildBrief(
            "Muscle building", notWorking, listOf(successful, successful), RecoveryReadiness.READY,
            currentEnergyLevel = 2
        )
        assertEquals(LoadDecision.HOLD, brief.progressionDecision)
        assertFalse(brief.requiresUserApproval)
        assertTrue(brief.recommendationGuidance.contains("low energy or high soreness"))
        assertTrue(brief.recommendationGuidance.contains("Do not diagnose"))
    }

    @Test fun highSorenessHoldsLoadProgressionEvenWhenUserFeelsReady() {
        val brief = WorkoutCoachingEngine.buildBrief(
            "Strength", notWorking, listOf(successful, successful), RecoveryReadiness.READY,
            currentSorenessLevel = 4
        )
        assertEquals(LoadDecision.HOLD, brief.progressionDecision)
        assertFalse(brief.requiresUserApproval)
    }

    @Test fun onboardingGoalsMapToSupportedCoachingCategories() {
        assertEquals(CoachingGoal.STRENGTH, WorkoutCoachingEngine.buildBrief(
            "Build strength", notWorking, emptyList(), RecoveryReadiness.UNKNOWN
        ).goal)
        assertEquals(CoachingGoal.CARDIO_FITNESS, WorkoutCoachingEngine.buildBrief(
            "Improve endurance", notWorking, emptyList(), RecoveryReadiness.UNKNOWN
        ).goal)
        assertEquals(CoachingGoal.GENERAL_FITNESS, WorkoutCoachingEngine.buildBrief(
            "Build healthy habits", notWorking, emptyList(), RecoveryReadiness.UNKNOWN
        ).goal)
        assertEquals(CoachingGoal.MUSCLE_BUILDING, WorkoutCoachingEngine.buildBrief(
            "Recomposition", notWorking, emptyList(), RecoveryReadiness.UNKNOWN
        ).goal)
    }

    @Test fun explicitBodyGoalGuidesCoachingWhenPrimaryGoalIsOnlyGeneral() {
        val brief = WorkoutCoachingEngine.buildBrief(
            goalValue = "General fitness", bodyGoalValue = "Build muscle",
            workContext = notWorking, recentSessions = emptyList(), recoveryReadiness = RecoveryReadiness.UNKNOWN
        )
        assertEquals(CoachingGoal.MUSCLE_BUILDING, brief.goal)
    }

    @Test fun specificPrimaryTrainingGoalTakesPriorityOverConflictingBodyGoal() {
        val brief = WorkoutCoachingEngine.buildBrief(
            goalValue = "Build strength", bodyGoalValue = "Lose weight",
            workContext = notWorking, recentSessions = emptyList(), recoveryReadiness = RecoveryReadiness.UNKNOWN
        )
        assertEquals(CoachingGoal.STRENGTH, brief.goal)
    }

    @Test fun explicitWeightLossBodyGoalMapsToFatLoss() {
        val brief = WorkoutCoachingEngine.buildBrief(
            goalValue = "General fitness", bodyGoalValue = "Lose weight",
            workContext = notWorking, recentSessions = emptyList(), recoveryReadiness = RecoveryReadiness.UNKNOWN
        )
        assertEquals(CoachingGoal.FAT_LOSS, brief.goal)
    }

    @Test fun primaryGoalRemainsFallbackWhenBodyGoalIsNotSet() {
        val brief = WorkoutCoachingEngine.buildBrief(
            goalValue = "Build strength", bodyGoalValue = "Not set",
            workContext = notWorking, recentSessions = emptyList(), recoveryReadiness = RecoveryReadiness.UNKNOWN
        )
        assertEquals(CoachingGoal.STRENGTH, brief.goal)
    }

    @Test fun goalRecognitionIsIndependentOfDefaultLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            val brief = WorkoutCoachingEngine.buildBrief(
                "Muscle building", notWorking, emptyList(), RecoveryReadiness.UNKNOWN
            )
            assertEquals(CoachingGoal.MUSCLE_BUILDING, brief.goal)
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test fun unknownGoalIsNotInvented() {
        val brief = WorkoutCoachingEngine.buildBrief("Something else", notWorking, emptyList(), RecoveryReadiness.UNKNOWN)
        assertEquals(CoachingGoal.UNSPECIFIED, brief.goal)
        assertTrue(brief.goalGuidance.contains("not clear"))
    }
}
