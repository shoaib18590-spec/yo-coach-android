package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachContextPolicyTest {
    @Test
    fun noContextOrMessagesAreSharedWhenNoCategoriesAreApproved() {
        val context = CoachUserContext(goal = "Build muscle", recoverySummary = "Ready")
        val consent = CoachDataSharingConsent()
        val shareable = CoachContextPolicy.buildShareableContext(consent, context)
        assertNull(shareable.goal)
        assertNull(shareable.recoverySummary)
        assertFalse(consent.allowsChatMessages)
        assertFalse(CoachContextPolicy.canSendToProvider(consent, true))
    }

    @Test
    fun summaryPermissionAloneNeverAllowsProviderCall() {
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.TRAINING))
        assertTrue(consent.allowsAnyContext)
        assertFalse(consent.allowsChatMessages)
        assertFalse(CoachContextPolicy.canSendToProvider(consent, true))
    }

    @Test
    fun onlyExplicitlyApprovedSummaryCategoriesAreIncludedAndBounded() {
        val consent = CoachDataSharingConsent(setOf(
            CoachContextCategory.TRAINING,
            CoachContextCategory.COACH_MESSAGES
        ))
        val context = CoachUserContext(
            goal = "Build muscle",
            trainingSummary = "x".repeat(900),
            recoverySummary = "Ready"
        )
        val shareable = CoachContextPolicy.buildShareableContext(consent, context)
        assertNull(shareable.goal)
        assertEquals(800, shareable.trainingSummary?.length)
        assertNull(shareable.recoverySummary)
        assertTrue(CoachContextPolicy.canSendToProvider(consent, true))
        assertFalse(CoachContextPolicy.canSendToProvider(consent, false))
    }

    @Test
    fun chatPermissionAloneProducesAnEmptyPersonalContext() {
        val consent = CoachDataSharingConsent(setOf(CoachContextCategory.COACH_MESSAGES))
        val shareable = CoachContextPolicy.buildShareableContext(
            consent,
            CoachUserContext(goal = "Private", trainingSummary = "Private")
        )
        assertEquals(CoachUserContext(), shareable)
        assertTrue(CoachContextPolicy.canSendToProvider(consent, true))
        assertFalse(consent.allowsAnyContext)
    }

    @Test
    fun eachSummaryCategoryMapsOnlyToItsMatchingContextField() {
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
            CoachContextCategory.WORK_SCHEDULE,
            CoachContextCategory.COACH_MESSAGES
        ))
        val shareable = CoachContextPolicy.buildShareableContext(consent, context)
        assertEquals("Goal", shareable.goal)
        assertEquals("Nutrition", shareable.nutritionSummary)
        assertEquals("Shifts", shareable.scheduleSummary)
        assertNull(shareable.trainingSummary)
        assertNull(shareable.hydrationSummary)
        assertNull(shareable.recoverySummary)
        assertNull(shareable.routineSummary)
    }

    @Test
    fun promptBuilderRechecksCategoryAllowListBeforeIncludingContext() {
        val request = CoachAiRequest(
            messages = listOf(
                CoachPromptMessage("user", "Help me plan"),
                CoachPromptMessage("assistant", "Let's review your training."),
                CoachPromptMessage("user", "Please use my approved training summary.")
            ),
            context = CoachUserContext(
                goal = "Private goal",
                trainingSummary = "Approved training",
                recoverySummary = "Private recovery"
            ),
            userApprovedContextSharing = true,
            sharedCategories = setOf(
                CoachContextCategory.TRAINING,
                CoachContextCategory.COACH_MESSAGES
            )
        )

        val prompt = CoachPromptBuilder.build(request)
        assertEquals("system", prompt.first().role)
        assertTrue(prompt.first().content.contains("Training: Approved training"))
        assertFalse(prompt.first().content.contains("Private goal"))
        assertFalse(prompt.first().content.contains("Private recovery"))
        assertEquals("Help me plan", prompt[1].content)
        assertEquals("Let's review your training.", prompt[2].content)
        assertEquals("Please use my approved training summary.", prompt[3].content)
    }
}
