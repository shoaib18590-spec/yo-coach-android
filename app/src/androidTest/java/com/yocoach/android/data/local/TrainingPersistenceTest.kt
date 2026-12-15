package com.yocoach.android.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import com.yocoach.android.data.repository.ProgrammeRepository
import com.yocoach.android.data.repository.WorkoutExerciseRepository
import com.yocoach.android.data.repository.WorkoutSessionRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Exercises programme editing and independent same-day workout records against real Room. */
@RunWith(AndroidJUnit4::class)
class TrainingPersistenceTest {
    @Test
    fun editedProgrammeKeepsStablePrescriptionAndSameDaySessionsRemainIndependent() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder(context, YoCoachDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val catalogueDao = database.exerciseCatalogDao()
            ExerciseCatalogSeeder.seedCatalog(catalogueDao)
            val exercise = requireNotNull(catalogueDao.getPublishedById("chest_machine_press"))

            val programmeRepository = ProgrammeRepository(database.programmeDao())
            val sessionRepository = WorkoutSessionRepository(database.workoutSessionDao())
            val exerciseRepository = WorkoutExerciseRepository(catalogueDao, database.trainingSessionDao())
            val date = LocalDate.now().toString()
            val start = System.currentTimeMillis()

            val programmeId = programmeRepository.create(
                name = "Gym strength",
                description = null,
                origin = "USER_CREATED",
                trainingLocation = "GYM",
                goal = "MUSCLE_BUILDING",
                prescriptions = listOf(
                    ProgrammeExerciseEntity(
                        id = "",
                        programmeId = "",
                        exerciseId = exercise.id,
                        sortOrder = 0,
                        dayLabel = "Day 1",
                        targetSets = 2,
                        minReps = 8,
                        maxReps = 12,
                        restSeconds = 90
                    )
                ),
                nowEpochMillis = start
            )
            val originalPrescription = programmeRepository.getExercises(programmeId).single()

            val firstSessionId = sessionRepository.start(
                programmeId, "Gym strength", "Gym strength", start, date
            )
            val secondSessionId = sessionRepository.start(
                programmeId, "Gym strength", "Gym strength", start + 1_000L, date
            )
            assertNotEquals(firstSessionId, secondSessionId)

            val firstExerciseId = exerciseRepository.addProgrammePrescription(firstSessionId, originalPrescription)
            val secondExerciseId = exerciseRepository.addProgrammePrescription(secondSessionId, originalPrescription)
            assertNotEquals(firstExerciseId, secondExerciseId)

            val firstSet = database.trainingSessionDao().observeSets(firstExerciseId).first().first()
            exerciseRepository.recordSet(
                setId = firstSet.id,
                completedReps = 10,
                weightKilograms = 25.0,
                perceivedEffort = 7,
                completedAtEpochMillis = start + 2_000L
            )

            assertTrue(sessionRepository.finish(firstSessionId, start + 3_000L))
            assertTrue(sessionRepository.finish(secondSessionId, start + 4_000L))
            assertTrue(!sessionRepository.finish(firstSessionId, start + 5_000L))

            val updatedPrescription = originalPrescription.copy(targetSets = 3, maxReps = 10)
            programmeRepository.update(
                programmeId = programmeId,
                name = "Gym strength updated",
                description = null,
                trainingLocation = "GYM",
                goal = "MUSCLE_BUILDING",
                prescriptions = listOf(updatedPrescription),
                nowEpochMillis = start + 6_000L
            )
            val savedPrescription = programmeRepository.getExercises(programmeId).single()
            assertEquals(originalPrescription.id, savedPrescription.id)
            assertEquals(3, savedPrescription.targetSets)

            val sessionsForDate = sessionRepository.observeForDate(date).first()
            assertEquals(2, sessionsForDate.size)
            assertEquals(2, sessionsForDate.map { it.id }.distinct().size)
            assertTrue(sessionsForDate.all { it.status == "COMPLETED" })

            val history = sessionRepository.observeAll().first()
            assertEquals(2, history.size)
            assertEquals(2, history.map { it.id }.distinct().size)

            val historicalSets = database.trainingSessionDao().observeSets(firstExerciseId).first()
            assertEquals(2, historicalSets.size)
            assertTrue(historicalSets.first { it.setNumber == 1 }.isCompleted)
            assertTrue(!historicalSets.first { it.setNumber == 2 }.isCompleted)
        } finally {
            database.close()
        }
    }
}
