package com.yocoach.android.domain.training

import com.yocoach.android.data.local.entity.ExerciseEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgrammeAutoGeneratorTest {
    private val catalogue = listOf(
        "CHEST", "CHEST", "CHEST", "BACK", "BACK", "BACK",
        "SHOULDERS", "SHOULDERS", "ARMS", "ARMS", "LEGS", "LEGS", "LEGS",
        "CORE", "CORE"
    ).mapIndexed { index, group ->
        ExerciseEntity(
            id = "exercise-$index",
            name = "Exercise $index",
            description = "Test exercise",
            primaryMuscleGroup = group,
            equipment = if (index % 2 == 0) "BODYWEIGHT" else "MACHINE",
            movementPattern = "TEST",
            difficulty = "BEGINNER",
            isPublished = true
        )
    }

    @Test
    fun generatesExactlyTheRequestedNumberOfDaysFromOneToSeven() {
        (1..7).forEach { days ->
            val generated = ProgrammeAutoGenerator.generate(catalogue, days, "GYM", "MUSCLE_BUILDING")
            assertEquals(days, ProgrammeDayRules.dayLabels(generated.map { it.dayLabel }).size)
            assertEquals((1..days).map { "Day $it" }, ProgrammeDayRules.dayLabels(generated.map { it.dayLabel }))
            assertTrue(generated.all { it.exerciseId.startsWith("exercise-") })
            assertTrue(generated.all { it.targetSets in 1..5 && it.minReps > 0 && it.maxReps >= it.minReps })
        }
    }

    @Test
    fun sevenDayPlanUsesLowerVolumeAndMarksTheFinalSessionForRecovery() {
        val generated = ProgrammeAutoGenerator.generate(catalogue, 7, "GYM", "MUSCLE_BUILDING")
        val finalDay = generated.filter { it.dayLabel == "Day 7" }
        assertTrue(finalDay.isNotEmpty())
        assertTrue(generated.all { it.targetSets == 2 })
        assertTrue(finalDay.all { it.notes?.contains("low-intensity") == true })
    }

    @Test
    fun homeGenerationNeverSelectsEquipmentBasedExercises() {
        val generated = ProgrammeAutoGenerator.generate(catalogue, 4, "Home", "GENERAL_FITNESS")
        val allowedIds = catalogue.filter { it.equipment == "BODYWEIGHT" }.map { it.id }.toSet()
        assertTrue(generated.isNotEmpty())
        assertTrue(generated.all { it.exerciseId in allowedIds })
    }

    @Test
    fun unpublishedExercisesAreNeverIncluded() {
        val generated = ProgrammeAutoGenerator.generate(
            catalogue + catalogue.first().copy(id = "unpublished", isPublished = false),
            3, "GYM", "STRENGTH"
        )
        assertFalse(generated.any { it.exerciseId == "unpublished" })
    }

    @Test
    fun youthProgrammeGenerationFailsClosedUntilProfessionalAllowlistExists() {
        assertTrue(YouthExerciseSafetyPolicy.filterApproved(catalogue).isEmpty())
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            ProgrammeAutoGenerator.generate(
                catalogue, 3, "HOME", "GENERAL_FITNESS", under18 = true
            )
        }
    }

    @Test
    fun adultProgrammeGenerationIsUnaffectedByYouthAllowlist() {
        val generated = ProgrammeAutoGenerator.generate(catalogue, 3, "HOME", "GENERAL_FITNESS")
        assertTrue(generated.isNotEmpty())
        assertTrue(generated.all { it.exerciseId in catalogue.map(ExerciseEntity::id) })
    }

    @Test
    fun canonicalisesGlutesAndArmAccessoriesIntoTheirTrainingSplits() {
        assertEquals("LEGS", ProgrammeAutoGenerator.canonicalGroup("GLUTES"))
        assertEquals("LEGS", ProgrammeAutoGenerator.canonicalGroup("HAMSTRINGS"))
        assertEquals("ARMS", ProgrammeAutoGenerator.canonicalGroup("TRICEPS"))
        assertEquals("CORE", ProgrammeAutoGenerator.canonicalGroup("ABS"))
    }

    @Test
    fun invalidFrequencyAndUnsafeYouthGoalsAreRejected() {
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            ProgrammeAutoGenerator.generate(catalogue, 0, "GYM", "STRENGTH")
        }
        org.junit.Assert.assertThrows(IllegalArgumentException::class.java) {
            ProgrammeAutoGenerator.generate(catalogue, 4, "GYM", "MUSCLE_BUILDING", under18 = true)
        }
    }
}
