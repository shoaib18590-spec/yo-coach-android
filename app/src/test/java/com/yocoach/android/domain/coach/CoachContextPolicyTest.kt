package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachContextPolicyTest {
    @Test
    fun noContextIsSharedWhenNoCategoriesAreApproved() {
        val context = CoachUserContext(goal = "Build muscle", recoverySummary = "Ready")
        assertNull(CoachContextPolicy.buildShareableContext(CoachDataSharingConsent(), context))
        assertFalse(CoachContextPolicy.canSendToProvider(CoachDataSharingConsent(), true))
    }

    @Test
    fun onlyExplicitlyApprovedCategoriesAreIncludedAndBounded() {
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.TRAINING))
        val context = CoachUserContext(
            goal = "Build muscle",
            trainingSummary = "x".repeat(900),
            recoverySummary = "Ready"
        )
        val shareable = requireNotNull(CoachContextPolicy.buildShareableContext(consent, context))
        assertNull(shareable.goal)
        assertEquals(800, shareable.trainingSummary?.length)
        assertNull(shareable.recoverySummary)
        assertTrue(CoachContextPolicy.canSendToProvider(consent, true))
        assertFalse(CoachContextPolicy.canSendToProvider(consent, false))
    }

    @Test
    fun eachCategoryMapsOnlyToItsMatchingContextField() {
        val context = CoachUserContext(
            goal = "Goal",
            trainingSummary = "Training",
            nutritionSummary = "Nutrition",
            hydrationSummary = "Water",
            recoverySummary = "Recovery",
            scheduleSummary = "Shifts",
            routineSummary = "Habits"
        )
        val consent = CoachDataSharingConsent(setOf(
            CoachContextCategory.GOAL,
            CoachContextCategory.NUTRITION,
            CoachContextCategory.WORK_SCHEDULE
        ))
        val shareable = requireNotNull(CoachContextPolicy.buildShareableContext(consent, context))
        assertEquals("Goal", shareable.goal)
        assertEquals("Nutrition", shareable.nutritionSummary)
        assertEquals("Shifts", shareable.scheduleSummary)
        assertNull(shareable.trainingSummary)
        assertNull(shareable.hydrationSummary)
        assertNull(shareable.recoverySummary)
        assertNull(shareable.routineSummary)
    }
}
