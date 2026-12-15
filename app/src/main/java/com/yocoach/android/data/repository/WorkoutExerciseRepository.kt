package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.dao.TrainingSessionDao
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSetEntity
import com.yocoach.android.domain.training.WorkoutInputRules
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class WorkoutExerciseRepository(
    private val catalogDao: ExerciseCatalogDao,
    private val sessionDao: TrainingSessionDao
) {
    fun observeExercises(sessionId: String): Flow<List<WorkoutSessionExerciseEntity>> =
        sessionDao.observeSessionExercises(sessionId)

    fun observeSets(sessionExerciseId: String): Flow<List<WorkoutSetEntity>> =
        sessionDao.observeSets(sessionExerciseId)

    fun observeRecentPerformance(exerciseId: String) =
        sessionDao.observeRecentExercisePerformance(exerciseId, 2)

    suspend fun addExercise(
        sessionId: String,
        exerciseId: String,
        targetSets: Int,
        minReps: Int,
        maxReps: Int,
        restSeconds: Int
    ): String {
        require(sessionId.isNotBlank()) { "A workout session is required." }
        WorkoutInputRules.validatePrescription(targetSets, minReps, maxReps, restSeconds)?.let {
            throw IllegalArgumentException(it)
        }

        val exercise = catalogDao.getPublishedById(exerciseId)
            ?: throw IllegalArgumentException("This exercise is not available in the reviewed catalogue.")
        val exerciseSessionId = UUID.randomUUID().toString()
        val order = sessionDao.exerciseCount(sessionId)
        val sessionExercise = WorkoutSessionExerciseEntity(
            id = exerciseSessionId,
            sessionId = sessionId,
            exerciseId = exercise.id,
            sortOrder = order,
            exerciseNameSnapshot = exercise.name,
            targetSets = targetSets,
            targetMinReps = minReps,
            targetMaxReps = maxReps,
            restSeconds = restSeconds
        )
        val sets = (1..targetSets).map { setNumber ->
            WorkoutSetEntity(
                id = UUID.randomUUID().toString(),
                sessionExerciseId = exerciseSessionId,
                setNumber = setNumber,
                targetReps = maxReps
            )
        }
        sessionDao.addExerciseWithSets(sessionId, sessionExercise, sets)
        return exerciseSessionId
    }

    suspend fun recordSet(
        setId: String,
        completedReps: Int,
        weightKilograms: Double?,
        perceivedEffort: Int?,
        completedAtEpochMillis: Long
    ) {
        WorkoutInputRules.validateCompletedSet(
            completedReps, weightKilograms, perceivedEffort, completedAtEpochMillis
        )?.let { throw IllegalArgumentException(it) }

        val set = sessionDao.getSetById(setId)
            ?: throw IllegalArgumentException("This set could not be found.")
        sessionDao.saveSetForActiveSession(
            set.copy(
                completedReps = completedReps,
                weightKilograms = weightKilograms,
                isCompleted = true,
                completedAtEpochMillis = completedAtEpochMillis,
                perceivedEffort = perceivedEffort
            )
        )
    }
}
