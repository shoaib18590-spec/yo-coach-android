package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.dao.TrainingSessionDao
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSetEntity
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

    suspend fun addExercise(
        sessionId: String,
        exerciseId: String,
        targetSets: Int,
        minReps: Int,
        maxReps: Int,
        restSeconds: Int
    ): String {
        require(sessionId.isNotBlank()) { "A workout session is required." }
        require(targetSets in 1..20) { "Sets must be between 1 and 20." }
        require(minReps in 1..100 && maxReps in minReps..100) { "Check the target rep range." }
        require(restSeconds in 0..3600) { "Rest time must be between 0 and 60 minutes." }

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
        require(completedReps in 0..100) { "Completed reps must be between 0 and 100." }
        require(weightKilograms == null || (weightKilograms.isFinite() && weightKilograms >= 0.0)) {
            "Weight must be a valid non-negative number."
        }
        require(perceivedEffort == null || perceivedEffort in 1..10) {
            "Effort rating must be between 1 and 10."
        }
        require(completedAtEpochMillis >= 0L) { "The completion time is invalid." }

        val set = sessionDao.getSetById(setId)
            ?: throw IllegalArgumentException("This set could not be found.")
        check(sessionDao.getSessionStatusForExercise(set.sessionExerciseId) == "IN_PROGRESS") {
            "Sets can only be changed while the workout is in progress."
        }
        sessionDao.saveSet(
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
