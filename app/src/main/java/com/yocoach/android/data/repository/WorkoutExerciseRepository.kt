package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.dao.TrainingSessionDao
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSetEntity
import com.yocoach.android.domain.training.WorkoutInputRules
import com.yocoach.android.domain.training.TrainingLocationRules
import com.yocoach.android.domain.training.YouthExerciseSafetyPolicy
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class WorkoutExerciseRepository(
    private val catalogDao: ExerciseCatalogDao,
    private val sessionDao: TrainingSessionDao
) {
    fun observeExercises(sessionId: String): Flow<List<WorkoutSessionExerciseEntity>> =
        sessionDao.observeSessionExercises(sessionId)

    fun observeExerciseDetails(exerciseId: String) =
        catalogDao.observePublishedById(exerciseId)

    fun observeSets(sessionExerciseId: String): Flow<List<WorkoutSetEntity>> =
        sessionDao.observeSets(sessionExerciseId)

    fun observeRecentPerformance(exerciseId: String) =
        sessionDao.observeRecentExercisePerformance(exerciseId, 2)

    fun observeRecentProgrammePerformance(programmeExerciseId: String) =
        sessionDao.observeRecentProgrammeExercisePerformance(programmeExerciseId, 2)

    suspend fun addProgrammePrescription(
        sessionId: String,
        prescription: ProgrammeExerciseEntity,
        trainingLocation: String? = null,
        under18: Boolean = false
    ): String = addExercise(
        sessionId = sessionId,
        exerciseId = prescription.exerciseId,
        targetSets = prescription.targetSets,
        minReps = prescription.minReps,
        maxReps = prescription.maxReps,
        restSeconds = prescription.restSeconds,
        programmeExerciseId = prescription.id,
        targetWeightKilograms = prescription.targetWeightKilograms,
        trainingLocation = trainingLocation,
        under18 = under18
    )

    suspend fun addExercise(
        sessionId: String,
        exerciseId: String,
        targetSets: Int,
        minReps: Int,
        maxReps: Int,
        restSeconds: Int,
        programmeExerciseId: String? = null,
        targetWeightKilograms: Double? = null,
        trainingLocation: String? = null,
        under18: Boolean = false
    ): String {
        require(sessionId.isNotBlank()) { "A workout session is required." }
        require(targetWeightKilograms == null || (targetWeightKilograms.isFinite() && targetWeightKilograms > 0.0)) {
            "The target load must be a valid value greater than zero."
        }
        WorkoutInputRules.validatePrescription(targetSets, minReps, maxReps, restSeconds)?.let {
            throw IllegalArgumentException(it)
        }

        val exercise = catalogDao.getPublishedById(exerciseId)
            ?: throw IllegalArgumentException("This exercise is not available in the reviewed catalogue.")
        if (trainingLocation != null) {
            require(TrainingLocationRules.allowsExercise(trainingLocation, exercise.equipment)) {
                "This exercise requires equipment and cannot be added to a no-equipment home workout."
            }
        }
        if (under18) {
            require(YouthExerciseSafetyPolicy.isApproved(exercise)) {
                "This exercise has not been professionally approved for under-18 use."
            }
            require(targetWeightKilograms == null) {
                "Under-18 workouts do not use programme-prescribed starting loads. Choose resistance with qualified supervision."
            }
        }
        val exerciseSessionId = UUID.randomUUID().toString()
        val sessionExercise = WorkoutSessionExerciseEntity(
            id = exerciseSessionId,
            sessionId = sessionId,
            exerciseId = exercise.id,
            // The DAO assigns the next order atomically inside its insert transaction.
            sortOrder = 0,
            exerciseNameSnapshot = exercise.name,
            targetSets = targetSets,
            targetMinReps = minReps,
            targetMaxReps = maxReps,
            restSeconds = restSeconds,
            programmeExerciseId = programmeExerciseId,
            targetWeightKilograms = targetWeightKilograms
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
        completedAtEpochMillis: Long,
        under18: Boolean = false,
        qualifiedSupervisionConfirmed: Boolean = false
    ) {
        WorkoutInputRules.validateYouthResistanceLoad(
            weightKilograms, under18, qualifiedSupervisionConfirmed
        )?.let { throw IllegalArgumentException(it) }
        WorkoutInputRules.validateCompletedSet(
            completedReps, weightKilograms, perceivedEffort, completedAtEpochMillis
        )?.let { throw IllegalArgumentException(it) }

        val set = sessionDao.getSetById(setId)
            ?: throw IllegalArgumentException("This set could not be found.")
        if (under18) {
            val sessionExercise = sessionDao.getSessionExerciseForSet(setId)
                ?: throw IllegalArgumentException("This workout exercise could not be found.")
            val exercise = catalogDao.getPublishedById(sessionExercise.exerciseId)
                ?: throw IllegalArgumentException("This exercise is no longer available in the reviewed catalogue.")
            require(YouthExerciseSafetyPolicy.isApproved(exercise)) {
                "This exercise has not been professionally approved for under-18 use. Set logging is unavailable."
            }
        }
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
