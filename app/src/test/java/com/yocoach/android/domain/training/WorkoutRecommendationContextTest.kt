package com.yocoach.android.domain.training

import com.yocoach.android.domain.schedule.WorkContextRules
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutRecommendationContextTest {
    private fun context(situation: String?, availability: String? = null, nextShift: String? = null) =
        WorkContextRules.buildContext(situation, availability, "early/late/night", nextShift, "22:00", "06:00")

    @Test fun notWorkingNeverReceivesInventedShiftAssumptions() {
        val result = WorkoutRecommendationContextBuilder.build(context("Not working"))
        assertFalse(result.askAboutAvailability)
        assertTrue(result.coachingInstructions.contains("Do not assume employment"))
    }

    @Test fun selfEmployedUsesOnlySuppliedAvailability() {
        val result = WorkoutRecommendationContextBuilder.build(context("Self-employed", "After client visits"))
        assertTrue(result.scheduleSummary.contains("After client visits"))
        assertTrue(result.coachingInstructions.contains("Do not assume fixed working hours"))
    }

    @Test fun rotatingShiftsAreUsedWithoutJudgingFitnessOrEffort() {
        val result = WorkoutRecommendationContextBuilder.build(context("Rotating shifts", nextShift = "Night"))
        assertTrue(result.scheduleSummary.contains("Night"))
        assertTrue(result.coachingInstructions.contains("never treat shift timing alone"))
    }

    @Test fun flexibleHoursAreNotConvertedIntoFixedShifts() {
        val result = WorkoutRecommendationContextBuilder.build(context("Flexible / variable hours", "Varies daily"))
        assertTrue(result.scheduleSummary.contains("Varies daily"))
        assertTrue(result.coachingInstructions.contains("Do not turn a flexible schedule into invented fixed hours"))
    }

    @Test fun unspecifiedWorkStatusDoesNotTriggerUnnecessaryFollowUp() {
        val result = WorkoutRecommendationContextBuilder.build(context(null))
        assertFalse(result.askAboutAvailability)
        assertTrue(result.coachingInstructions.contains("Do not assume the user works"))
    }
}
