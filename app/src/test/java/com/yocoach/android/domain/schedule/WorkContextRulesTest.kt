package com.yocoach.android.domain.schedule

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class WorkContextRulesTest {
    @Test fun unspecifiedSituationDoesNotInventAWorkSchedule() {
        val context = WorkContextRules.buildContext(null, null, "nights", null, "22:00", "06:00")
        assertEquals(WorkContextRules.Situation.UNSPECIFIED, context.situation)
        assertEquals(null, context.startTime)
        assertTrue(WorkContextRules.guidance(context).scheduleConstraint.contains("Do not assume"))
    }

    @Test fun notWorkingDoesNotRequireShiftDetails() {
        val context = WorkContextRules.buildContext("Not working", null, null, null, null, null)
        val guidance = WorkContextRules.guidance(context)
        assertEquals(WorkContextRules.Situation.NOT_WORKING, context.situation)
        assertFalse(guidance.followUpNeeded)
    }

    @Test fun selfEmployedUsesOnlyOptionalAvailability() {
        val context = WorkContextRules.buildContext("Self-employed", "School hours", "ignored", "ignored", "09:00", "17:00")
        assertEquals("School hours", context.availabilityNote)
        assertEquals(null, context.startTime)
        assertTrue(WorkContextRules.guidance(context).scheduleConstraint.contains("School hours"))
    }

    @Test fun rotatingShiftCanAskForCurrentShiftOnlyWhenNeeded() {
        val missing = WorkContextRules.buildContext("Rotating shifts", null, "early / late / nights", null, null, null)
        assertTrue(WorkContextRules.guidance(missing).followUpNeeded)
        val known = WorkContextRules.buildContext("Rotating shifts", null, "early / late / nights", "Late", "14:00", "22:00")
        assertFalse(WorkContextRules.guidance(known).followUpNeeded)
        assertTrue(WorkContextRules.guidance(known).scheduleConstraint.contains("fatigue"))
    }

    @Test fun flexibleHoursDoNotBecomeFixedShifts() {
        val context = WorkContextRules.buildContext("Flexible / variable hours", "Varies day to day", null, null, "08:00", "16:00")
        assertEquals(null, context.startTime)
        assertTrue(WorkContextRules.guidance(context).scheduleConstraint.contains("Varies day to day"))
    }
    @Test fun situationMatchingIsStableUnderTurkishDefaultLocale() {
        val previous = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"))
            val context = WorkContextRules.buildContext("ROTATING SHIFTS", null, null, "Late", null, null)
            assertEquals(WorkContextRules.Situation.ROTATING_SHIFTS, context.situation)
        } finally {
            Locale.setDefault(previous)
        }
    }
}
