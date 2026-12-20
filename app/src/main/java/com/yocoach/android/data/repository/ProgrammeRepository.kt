package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.ProgrammeDao
import com.yocoach.android.data.local.dao.ExerciseCatalogDao
import com.yocoach.android.data.local.entity.ProgrammeEntity
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import com.yocoach.android.domain.training.WorkoutInputRules
import com.yocoach.android.domain.training.TrainingLocationRules
import com.yocoach.android.domain.training.ProgrammeGoalRules
import com.yocoach.android.domain.training.YouthExerciseSafetyPolicy
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ProgrammeRepository(
    private val dao: ProgrammeDao,
    private val exerciseCatalogDao: ExerciseCatalogDao
) {
    fun observeActive(): Flow<List<ProgrammeEntity>> = dao.observeActiveProgrammes()
    fun observeAll(): Flow<List<ProgrammeEntity>> = dao.observeAllProgrammes()

    suspend fun markCompleted(programmeId: String, completedAtEpochMillis: Long): Boolean {
        require(programmeId.isNotBlank() && completedAtEpochMillis > 0L)
        return dao.markCompleted(programmeId, completedAtEpochMillis) == 1
    }

    suspend fun reactivate(programmeId: String, updatedAtEpochMillis: Long): Boolean {
        require(programmeId.isNotBlank() && updatedAtEpochMillis > 0L)
        return dao.reactivate(programmeId, updatedAtEpochMillis) == 1
    }
    fun observeExercises(programmeId: String): Flow<List<ProgrammeExerciseEntity>> =
        dao.observeExercises(programmeId)
    suspend fun getExercises(programmeId: String): List<ProgrammeExerciseEntity> =
        dao.getExercises(programmeId)

    suspend fun create(
        name: String,
        description: String?,
        origin: String,
        trainingLocation: String,
        goal: String,
        prescriptions: List<ProgrammeExerciseEntity>,
        nowEpochMillis: Long,
        under18: Boolean = false
    ): String {
        require(name.isNotBlank()) { "A programme needs a name." }
        require(name.trim().length <= 80) { "Keep programme names to 80 characters or fewer." }
        require((description?.length ?: 0) <= 1000) { "Keep programme descriptions to 1,000 characters or fewer." }
        require(origin in setOf("USER_CREATED", "AI_GENERATED")) { "Unknown programme origin." }
        require(trainingLocation in setOf("GYM", "HOME", "OTHER")) { "Unknown training location." }
        require(ProgrammeGoalRules.isAllowed(goal, under18)) {
            if (under18) "Choose a youth-appropriate goal: general fitness, strength, endurance or healthy habits."
            else "Choose a training goal."
        }
        require(nowEpochMillis >= 0L) { "The creation time is invalid." }
        validateYouthExerciseSafety(under18, prescriptions)
        validateHomeEquipment(trainingLocation, prescriptions)
        if (under18) {
            require(prescriptions.all { it.targetWeightKilograms == null }) {
                "Under-18 programmes do not prescribe starting loads. Use qualified supervision to choose appropriate resistance."
            }
        }
        require(prescriptions.all {
            WorkoutInputRules.validatePrescription(
                it.targetSets, it.minReps, it.maxReps, it.restSeconds
            ) == null &&
                it.sortOrder >= 0 && it.dayLabel.isNotBlank() && it.dayLabel.length <= 40 &&
                (it.notes?.length ?: 0) <= 500 &&
                (it.targetWeightKilograms == null || (it.targetWeightKilograms.isFinite() && it.targetWeightKilograms > 0.0))
        }) { "One or more exercise prescriptions are invalid." }

        val id = UUID.randomUUID().toString()
        val programme = ProgrammeEntity(
            id = id,
            name = name.trim(),
            description = description,
            origin = origin,
            trainingLocation = trainingLocation,
            goal = goal,
            isActive = true,
            createdAtEpochMillis = nowEpochMillis,
            updatedAtEpochMillis = nowEpochMillis
        )
        val linked = prescriptions.map { it.copy(id = UUID.randomUUID().toString(), programmeId = id) }
        dao.createProgrammeWithExercises(programme, linked)
        return id
    }

    suspend fun update(
        programmeId: String,
        name: String,
        description: String?,
        trainingLocation: String,
        goal: String,
        prescriptions: List<ProgrammeExerciseEntity>,
        nowEpochMillis: Long,
        under18: Boolean = false
    ) {
        require(programmeId.isNotBlank()) { "Choose a programme to edit." }
        require(name.isNotBlank()) { "A programme needs a name." }
        require(name.trim().length <= 80) { "Keep programme names to 80 characters or fewer." }
        require((description?.length ?: 0) <= 1000) { "Keep programme descriptions to 1,000 characters or fewer." }
        require(trainingLocation in setOf("GYM", "HOME", "OTHER")) { "Unknown training location." }
        require(ProgrammeGoalRules.isAllowed(goal, under18)) {
            if (under18) "Choose a youth-appropriate goal: general fitness, strength, endurance or healthy habits."
            else "Choose a training goal."
        }
        require(nowEpochMillis >= 0L) { "The update time is invalid." }
        validateYouthExerciseSafety(under18, prescriptions)
        require(prescriptions.all {
            WorkoutInputRules.validatePrescription(
                it.targetSets, it.minReps, it.maxReps, it.restSeconds
            ) == null &&
                it.sortOrder >= 0 && it.dayLabel.isNotBlank() && it.dayLabel.length <= 40 &&
                (it.notes?.length ?: 0) <= 500 &&
                (it.targetWeightKilograms == null || (it.targetWeightKilograms.isFinite() && it.targetWeightKilograms > 0.0))
        }) { "One or more exercise prescriptions are invalid." }

        validateHomeEquipment(trainingLocation, prescriptions)
        if (under18) {
            require(prescriptions.all { it.targetWeightKilograms == null }) {
                "Under-18 programmes do not prescribe starting loads. Use qualified supervision to choose appropriate resistance."
            }
        }
        val existing = dao.getById(programmeId)
            ?: throw IllegalArgumentException("This programme no longer exists.")
        val existingPrescriptions = dao.getExercises(programmeId).associateBy { it.id }
        val updated = existing.copy(
            name = name.trim(),
            description = description ?: existing.description,
            trainingLocation = trainingLocation,
            goal = goal,
            updatedAtEpochMillis = nowEpochMillis
        )
        val linked = prescriptions.mapIndexed { index, exercise ->
            val previous = existingPrescriptions[exercise.id]
                ?.takeIf { it.exerciseId == exercise.exerciseId }
            exercise.copy(
                // Keep a prescription identity when the exercise itself is unchanged.
                // Historical sessions then retain their progression-evidence link.
                id = previous?.id ?: UUID.randomUUID().toString(),
                programmeId = programmeId,
                sortOrder = index
            )
        }
        dao.updateProgrammeWithExercises(updated, linked)
    }

    suspend fun setActive(programmeId: String, active: Boolean, nowEpochMillis: Long) {
        require(nowEpochMillis >= 0L) { "The update time is invalid." }
        dao.setActive(programmeId, active, nowEpochMillis)
    }


    /**
     * Enforces the professionally reviewed youth allowlist at the persistence boundary.
     * UI filtering alone is not a safety boundary because programmes can be edited or
     * created through other repository callers. The allowlist intentionally remains
     * empty until the qualified review is complete.
     */
    private suspend fun validateYouthExerciseSafety(
        under18: Boolean,
        prescriptions: List<ProgrammeExerciseEntity>
    ) {
        if (!under18) return
        require(prescriptions.isNotEmpty()) {
            "Youth programmes are unavailable until a qualified youth-exercise professional approves the exercise catalogue."
        }
        prescriptions.forEach { prescription ->
            val exercise = exerciseCatalogDao.getPublishedById(prescription.exerciseId)
                ?: throw IllegalArgumentException("A selected exercise is no longer available.")
            require(YouthExerciseSafetyPolicy.isApproved(exercise)) {
                "This exercise has not been professionally approved for under-18 use."
            }
        }
    }

    private suspend fun validateHomeEquipment(
        trainingLocation: String,
        prescriptions: List<ProgrammeExerciseEntity>
    ) {
        if (trainingLocation != TrainingLocationRules.HOME) return
        prescriptions.forEach { prescription ->
            val exercise = exerciseCatalogDao.getPublishedById(prescription.exerciseId)
                ?: throw IllegalArgumentException("A selected exercise is no longer available.")
            require(TrainingLocationRules.allowsExercise(trainingLocation, exercise.equipment)) {
                "Home programmes can only include exercises that need no equipment. Remove ${exercise.name} or change the programme location."
            }
        }
    }

    suspend fun delete(programmeId: String) = dao.deleteProgramme(programmeId)
}
