package com.yocoach.android.domain.coach

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoachContextPolicyTest {
    @Test
    fun contextIsNotSharedWithoutExplicitApproval() {
        val context = CoachUserContext(goal = "Build muscle", recoverySummary = "Ready")
        assertNull(CoachContextPolicy.buildShareableContext(false, context))
        assertFalse(CoachContextPolicy.canSendToProvider(false, true))
    }

    @Test
    fun contextIsSharedOnlyAfterApprovalAndIsBounded() {
        val context = CoachUserContext(goal = "Build muscle", trainingSummary = "x".repeat(900))
        val shareable = requireNotNull(CoachContextPolicy.buildShareableContext(true, context))
        assertEquals("Build muscle", shareable.goal)
        assertEquals(800, shareable.trainingSummary?.length)
        assertTrue(CoachContextPolicy.canSendToProvider(true, true))
        assertFalse(CoachContextPolicy.canSendToProvider(true, false))
    }
}
