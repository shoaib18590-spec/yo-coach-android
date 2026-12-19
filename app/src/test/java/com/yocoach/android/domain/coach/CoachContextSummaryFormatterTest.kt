package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachContextSummaryFormatterTest {
    @Test
    fun formatsLocalFactsWithoutFreeFormNotesOrPrivateFields() {
        val context = CoachContextSummaryFormatter.format(CoachContextFacts(
            goal = "Build strength", targetWeightKilograms = 80.0, targetSessionsPerWeek = 4,
            completedWorkoutsLastSevenDays = 3, activeProgrammeNames = listOf("Gym programme"),
            todayCaloriesKcal = 2100.0, todayProteinGrams = 150.0, todayWaterMillilitres = 1800,
            latestWeightKilograms = 86.0, latestWeightDate = "2026-12-15",
            previousWeightKilograms = 87.0, previousWeightDate = "2026-12-08",
            recoveryDate = "2026-12-15", recoveryReadiness = "READY",
            energyLevel = 4, sorenessLevel = 2, painReported = false,
            workSituation = "Rotating shifts", shiftPattern = "Early / late / nights", nextShift = "Late"
        ))
        assertTrue(context.goal!!.contains("Build strength"))
        assertTrue(context.progressSummary!!.contains("Difference between these entries: -1.0 kg"))
        assertTrue(context.trainingSummary!!.contains("3 completed"))
        assertTrue(context.nutritionSummary!!.contains("150.0 g protein"))
        assertEquals("Water logged today: 1800 ml.", context.hydrationSummary)
        assertTrue(context.recoverySummary!!.contains("Readiness: ready"))
        assertTrue(!context.recoverySummary.contains("Sleep:"))
        assertTrue(context.scheduleSummary!!.contains("Rotating shifts"))
    }

    @Test
    fun includesOnlyBoundedRecoveryTrendContextWhenSupplied() {
        val context = CoachContextSummaryFormatter.format(CoachContextFacts(
            recoveryDate = "2026-12-15",
            recoveryReadiness = "NOT_READY",
            energyLevel = 2,
            recoveryTrendSummary = "Low energy was self-reported on 3 of 5 logged days."
        ))
        assertTrue(context.recoverySummary!!.contains("Readiness: not_ready"))
        assertTrue(context.recoverySummary!!.contains("3 of 5 logged days"))
    }

    @Test
    fun doesNotInventWorkScheduleWhenProfileIsUnsetOrNotWorking() {
        assertNull(CoachContextSummaryFormatter.format(
            CoachContextFacts(workSituation = "Not set", shiftPattern = "ignored")
        ).scheduleSummary)
        assertNull(CoachContextSummaryFormatter.format(
            CoachContextFacts(workSituation = "Not working")
        ).scheduleSummary)
    }

    @Test
    fun ignoresInvalidAndOutOfRangeValues() {
        val context = CoachContextSummaryFormatter.format(CoachContextFacts(
            targetWeightKilograms = Double.NaN, targetSessionsPerWeek = 99,
            todayCaloriesKcal = Double.NaN, todayWaterMillilitres = -10,
            energyLevel = 8
        ))
        assertNull(context.goal)
        assertNull(context.progressSummary)
        assertNull(context.nutritionSummary)
        assertNull(context.hydrationSummary)
        assertNull(context.recoverySummary)
    }

    @Test
    fun coachContextPolicyStillControlsWhatLeavesTheDevice() {
        val local = CoachContextSummaryFormatter.format(
            CoachContextFacts(goal = "Build strength", latestWeightKilograms = 86.0)
        )
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        assertEquals(CoachUserContext(), CoachContextPolicy.buildShareableContext(consent, local))
    }

    @Test
    fun homeTrainingContextRequiresBodyweightRecommendations() {
        val summary = CoachContextSummaryFormatter.format(
            CoachContextFacts(trainingLocation = "HOME")
        )
        assertTrue(summary.trainingSummary.orEmpty().contains("bodyweight movements only"))
        assertTrue(summary.trainingSummary.orEmpty().contains("no equipment assumed"))
    }

    @Test
    fun gymTrainingContextAllowsEquipmentBasedRecommendations() {
        val summary = CoachContextSummaryFormatter.format(
            CoachContextFacts(trainingLocation = "GYM")
        )
        assertTrue(summary.trainingSummary.orEmpty().contains("gym equipment is available"))
    }

    @Test
    fun includesSevenDayNutritionAndHydrationTotalsInWeeklyReviewContext() {
        val context = CoachContextSummaryFormatter.format(CoachContextFacts(
            todayCaloriesKcal = 2100.0,
            todayProteinGrams = 150.0,
            todayWaterMillilitres = 1800,
            lastSevenDaysCaloriesKcal = 13200.0,
            lastSevenDaysProteinGrams = 980.0,
            lastSevenDaysCarbohydrateGrams = 1050.0,
            lastSevenDaysFatGrams = 420.0,
            lastSevenDaysFoodDays = 6,
            lastSevenDaysWaterMillilitres = 14000L,
            lastSevenDaysHydrationDays = 7
        ))
        assertTrue(context.nutritionSummary.orEmpty().contains("Last 7 days across 6 logged day(s)"))
        assertTrue(context.nutritionSummary.orEmpty().contains("13200.0 kcal"))
        assertTrue(context.nutritionSummary.orEmpty().contains("980.0 g protein"))
        assertTrue(context.hydrationSummary.orEmpty().contains("Water logged today: 1800 ml."))
        assertTrue(context.hydrationSummary.orEmpty().contains("last 7 days across 7 logged day(s): 14000 ml"))
    }

    @Test
    fun retainsWeeklyNutritionWhenNoFoodWasLoggedToday() {
        val context = CoachContextSummaryFormatter.format(CoachContextFacts(
            lastSevenDaysCaloriesKcal = 8400.0,
            lastSevenDaysProteinGrams = 560.0,
            lastSevenDaysFoodDays = 4
        ))
        assertTrue(context.nutritionSummary.orEmpty().contains("No food logged today."))
        assertTrue(context.nutritionSummary.orEmpty().contains("Last 7 days across 4 logged day(s)"))
        assertTrue(context.nutritionSummary.orEmpty().contains("8400.0 kcal"))
    }
}
