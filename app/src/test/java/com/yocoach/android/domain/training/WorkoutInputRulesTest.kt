package com.yocoach.android.domain.training

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WorkoutInputRulesTest {
    @Test fun acceptsNormalExercisePrescription() {
        assertNull(WorkoutInputRules.validatePrescription(3, 8, 12, 90))
    }

    @Test fun rejectsInvalidPrescriptionRanges() {
        assertEquals("Sets must be between 1 and 20.", WorkoutInputRules.validatePrescription(0, 8, 12, 90))
        assertEquals("Check the target rep range.", WorkoutInputRules.validatePrescription(3, 12, 8, 90))
        assertEquals("Rest time must be between 0 and 60 minutes.", WorkoutInputRules.validatePrescription(3, 8, 12, 3601))
    }

    @Test fun youthResistanceLoadsRequireQualifiedAdultApproval() {
        assertNull(WorkoutInputRules.validateYouthResistanceLoad(null, under18 = true, qualifiedSupervisionConfirmed = false))
        assertEquals(
            "A qualified adult must approve the resistance load before it is recorded.",
            WorkoutInputRules.validateYouthResistanceLoad(20.0, under18 = true, qualifiedSupervisionConfirmed = false)
        )
        assertNull(WorkoutInputRules.validateYouthResistanceLoad(20.0, under18 = true, qualifiedSupervisionConfirmed = true))
        assertNull(WorkoutInputRules.validateYouthResistanceLoad(20.0, under18 = false, qualifiedSupervisionConfirmed = false))
    }

    @Test fun validatesCompletedSetInputs() {
        assertNull(WorkoutInputRules.validateCompletedSet(10, 40.0, 8, 1_800_000_000_000))
        assertEquals(
            "Weight must be a valid non-negative number.",
            WorkoutInputRules.validateCompletedSet(10, Double.NaN, null, 1L)
        )
        assertEquals(
            "Effort rating must be between 1 and 10.",
            WorkoutInputRules.validateCompletedSet(10, 40.0, 11, 1L)
        )
    }
}
