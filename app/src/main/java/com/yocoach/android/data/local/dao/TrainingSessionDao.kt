package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSetEntity
import com.yocoach.android.domain.training.WorkoutInputRules
import kotlinx.coroutines.flow.Flow

/** Aggregated, completed exercise performance for the progress timeline. */
data class WorkoutStrengthHistoryRow(
    val sessionId: String,
    val sessionName: String,
    val localDate: String,
    val completedAtEpochMillis: Long?,
    val exerciseName: String,
    val completedSets: Int,
    val plannedSets: Int,
    val minimumCompletedReps: Int?,
    val maximumCompletedReps: Int?,
    val minimumLoadKilograms: Double?,
    val maximumLoadKilograms: Double?
)

/** One exercise's completed performance within one workout session. */
data class ExerciseStrengthTrendRow(
    val exerciseId: String,
    val exerciseName: String,
    val sessionId: String,
    val localDate: String,
    val completedAtEpochMillis: Long?,
    val completedSets: Int,
    val maximumCompletedReps: Int?,
    val maximumLoadKilograms: Double?
)

/** Completed set counts grouped by each exercise's primary muscle group. */
data class MuscleGroupWorkloadRow(
    val muscleGroup: String,
    val completedSets: Int
)

/** Daily completed-set volume; weighted volume includes only sets with a logged external load. */
data class WorkoutVolumeDayRow(
    val localDate: String,
    val weightedVolumeKilograms: Double,
    val completedSets: Int,
    val completedSessions: Int
)

@Dao
interface TrainingSessionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSessionExercise(exercise: WorkoutSessionExerciseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSet(set: WorkoutSetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSets(sets: List<WorkoutSetEntity>)

    @Query("SELECT * FROM workout_session_exercises WHERE sessionId = :sessionId ORDER BY sortOrder ASC")
    fun observeSessionExercises(sessionId: String): Flow<List<WorkoutSessionExerciseEntity>>

    @Query("SELECT * FROM workout_sets WHERE sessionExerciseId = :sessionExerciseId ORDER BY setNumber ASC")
    fun observeSets(sessionExerciseId: String): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE id = :setId LIMIT 1")
    suspend fun getSetById(setId: String): WorkoutSetEntity?

    @Query("""
        SELECT workout_session_exercises.* FROM workout_session_exercises
        INNER JOIN workout_sets ON workout_sets.sessionExerciseId = workout_session_exercises.id
        WHERE workout_sets.id = :setId
        LIMIT 1
    """)
    suspend fun getSessionExerciseForSet(setId: String): WorkoutSessionExerciseEntity?

    @Query("SELECT status FROM workout_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionStatus(sessionId: String): String?

    @Query("SELECT COALESCE(MAX(sortOrder), -1) + 1 FROM workout_session_exercises WHERE sessionId = :sessionId")
    suspend fun nextExerciseSortOrder(sessionId: String): Int

    @Query("""
        SELECT COUNT(*) FROM programme_exercises AS pe
        INNER JOIN workout_sessions AS ws ON ws.programmeId = pe.programmeId
        WHERE ws.id = :sessionId
          AND pe.id = :programmeExerciseId
          AND pe.exerciseId = :exerciseId
          AND pe.targetWeightKilograms IS :targetWeightKilograms
    """)
    suspend fun isProgrammePrescriptionForSession(
        sessionId: String,
        programmeExerciseId: String,
        exerciseId: String,
        targetWeightKilograms: Double?
    ): Int

    @Query("""
        SELECT workout_sessions.status FROM workout_sessions
        INNER JOIN workout_session_exercises ON workout_session_exercises.sessionId = workout_sessions.id
        WHERE workout_session_exercises.id = :sessionExerciseId LIMIT 1
    """)
    suspend fun getSessionStatusForExercise(sessionExerciseId: String): String?

    @Query("""
        SELECT workout_sessions.startedAtEpochMillis FROM workout_sessions
        INNER JOIN workout_session_exercises ON workout_session_exercises.sessionId = workout_sessions.id
        WHERE workout_session_exercises.id = :sessionExerciseId LIMIT 1
    """)
    suspend fun getSessionStartTimeForExercise(sessionExerciseId: String): Long?

    @Transaction
    suspend fun addExerciseWithSets(
        sessionId: String,
        exercise: WorkoutSessionExerciseEntity,
        sets: List<WorkoutSetEntity>
    ) {
        check(getSessionStatus(sessionId) == "IN_PROGRESS") {
            "This workout is no longer in progress."
        }
        exercise.programmeExerciseId?.let { programmeExerciseId ->
            check(isProgrammePrescriptionForSession(
                sessionId, programmeExerciseId, exercise.exerciseId, exercise.targetWeightKilograms
            ) == 1) {
                "This exercise does not match the programme prescription for this workout."
            }
        }
        val nextSortOrder = nextExerciseSortOrder(sessionId)
        insertSessionExercise(exercise.copy(sortOrder = nextSortOrder))
        if (sets.isNotEmpty()) saveSets(sets)
    }

    @Transaction
    suspend fun saveSetForActiveSession(set: WorkoutSetEntity) {
        check(getSessionStatusForExercise(set.sessionExerciseId) == "IN_PROGRESS") {
            "Sets can only be changed while the workout is in progress."
        }
        val existingSet = getSetById(set.id)
            ?: error("This workout set could not be found.")
        check(existingSet.sessionExerciseId == set.sessionExerciseId &&
            existingSet.setNumber == set.setNumber) {
            "A workout set cannot be moved to a different exercise or set position."
        }
        check(set.isCompleted) { "A saved workout result must be marked as completed." }
        val completedReps = set.completedReps
            ?: error("Completed repetitions are required.")
        val completedAt = set.completedAtEpochMillis
            ?: error("A completion time is required.")
        WorkoutInputRules.validateCompletedSet(
            completedReps,
            set.weightKilograms,
            set.perceivedEffort,
            completedAt
        )?.let { throw IllegalArgumentException(it) }

        val sessionStartedAt = getSessionStartTimeForExercise(set.sessionExerciseId)
            ?: error("This workout exercise could not be found.")
        check(completedAt >= sessionStartedAt) {
            "A set cannot be recorded before its workout started."
        }
        saveSet(set)
    }

    @Query("SELECT COUNT(*) FROM workout_sets WHERE sessionExerciseId = :sessionExerciseId AND isCompleted = 1")
    suspend fun completedSetCount(sessionExerciseId: String): Int

    /** Most recent completed performances for one exercise, never mixed with other exercises. */
    @Query("""
        SELECT wse.exerciseId AS exerciseId,
               ws.id AS sessionId,
               wse.targetSets AS plannedSets,
               SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END) AS completedSets,
               CASE WHEN SUM(CASE WHEN wset.isCompleted = 1 AND wset.completedReps >= wse.targetMinReps THEN 1 ELSE 0 END) = wse.targetSets
                    THEN 1 ELSE 0 END AS repTargetsMet
        FROM workout_session_exercises AS wse
        INNER JOIN workout_sessions AS ws ON ws.id = wse.sessionId
        LEFT JOIN workout_sets AS wset ON wset.sessionExerciseId = wse.id
        WHERE wse.exerciseId = :exerciseId AND ws.status = 'COMPLETED'
        GROUP BY wse.id
        ORDER BY ws.completedAtEpochMillis DESC
        LIMIT :limit
    """)
    fun observeRecentExercisePerformance(
        exerciseId: String,
        limit: Int = 2
    ): Flow<List<ExerciseSessionPerformanceRow>>

    /** Recent strength work is grouped by exercise within each completed session. */
    @Query("""
        SELECT ws.id AS sessionId,
               ws.sessionName AS sessionName,
               ws.localDate AS localDate,
               ws.completedAtEpochMillis AS completedAtEpochMillis,
               wse.exerciseNameSnapshot AS exerciseName,
               COALESCE(SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END), 0) AS completedSets,
               wse.targetSets AS plannedSets,
               MIN(CASE WHEN wset.isCompleted = 1 THEN wset.completedReps ELSE NULL END) AS minimumCompletedReps,
               MAX(CASE WHEN wset.isCompleted = 1 THEN wset.completedReps ELSE NULL END) AS maximumCompletedReps,
               MIN(CASE WHEN wset.isCompleted = 1 THEN wset.weightKilograms ELSE NULL END) AS minimumLoadKilograms,
               MAX(CASE WHEN wset.isCompleted = 1 THEN wset.weightKilograms ELSE NULL END) AS maximumLoadKilograms
        FROM workout_session_exercises AS wse
        INNER JOIN workout_sessions AS ws ON ws.id = wse.sessionId
        LEFT JOIN workout_sets AS wset ON wset.sessionExerciseId = wse.id
        WHERE ws.status = 'COMPLETED'
          AND EXISTS (
              SELECT 1 FROM workout_sets AS completed_set
              WHERE completed_set.sessionExerciseId = wse.id AND completed_set.isCompleted = 1
          )
        GROUP BY wse.id
        ORDER BY ws.completedAtEpochMillis DESC
    """)
    fun observeStrengthHistory(): Flow<List<WorkoutStrengthHistoryRow>>

    /** Completed sets by primary muscle group within a rolling time window. */
    @Query("""
        SELECT exercise.primaryMuscleGroup AS muscleGroup,
               COALESCE(SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END), 0) AS completedSets
        FROM workout_session_exercises AS wse
        INNER JOIN exercises AS exercise ON exercise.id = wse.exerciseId
        INNER JOIN workout_sessions AS ws ON ws.id = wse.sessionId
        LEFT JOIN workout_sets AS wset ON wset.sessionExerciseId = wse.id
        WHERE ws.status = 'COMPLETED'
          AND ws.completedAtEpochMillis >= :sinceEpochMillis
        GROUP BY exercise.primaryMuscleGroup
        HAVING SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END) > 0
        ORDER BY completedSets DESC, muscleGroup ASC
    """)
    fun observeMuscleGroupWorkloadSince(sinceEpochMillis: Long): Flow<List<MuscleGroupWorkloadRow>>

    /** Full per-exercise performance timeline, retaining separate sessions on the same day. */
    @Query("""
        SELECT wse.exerciseId AS exerciseId,
               wse.exerciseNameSnapshot AS exerciseName,
               ws.id AS sessionId,
               ws.localDate AS localDate,
               ws.completedAtEpochMillis AS completedAtEpochMillis,
               COALESCE(SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END), 0) AS completedSets,
               MAX(CASE WHEN wset.isCompleted = 1 THEN wset.completedReps ELSE NULL END) AS maximumCompletedReps,
               MAX(CASE WHEN wset.isCompleted = 1 THEN wset.weightKilograms ELSE NULL END) AS maximumLoadKilograms
        FROM workout_session_exercises AS wse
        INNER JOIN workout_sessions AS ws ON ws.id = wse.sessionId
        LEFT JOIN workout_sets AS wset ON wset.sessionExerciseId = wse.id
        WHERE ws.status = 'COMPLETED'
          AND EXISTS (
              SELECT 1 FROM workout_sets AS completed_set
              WHERE completed_set.sessionExerciseId = wse.id AND completed_set.isCompleted = 1
          )
        GROUP BY wse.id
        ORDER BY ws.completedAtEpochMillis ASC
    """)
    fun observeExerciseStrengthTrends(): Flow<List<ExerciseStrengthTrendRow>>

    /** Counts only completed workouts containing at least one completed set. */
    @Query("""
        SELECT COUNT(DISTINCT ws.id)
        FROM workout_sessions AS ws
        INNER JOIN workout_session_exercises AS wse ON wse.sessionId = ws.id
        INNER JOIN workout_sets AS wset ON wset.sessionExerciseId = wse.id
        WHERE ws.status = 'COMPLETED' AND wset.isCompleted = 1
    """)
    suspend fun completedWorkoutCountWithSets(): Int

    /** Completed training volume by local date, with bodyweight sets counted separately. */
    @Query("""
        SELECT ws.localDate AS localDate,
               COALESCE(SUM(
                   CASE WHEN wset.isCompleted = 1
                              AND wset.weightKilograms IS NOT NULL
                              AND wset.completedReps IS NOT NULL
                        THEN wset.weightKilograms * wset.completedReps
                        ELSE 0 END
               ), 0.0) AS weightedVolumeKilograms,
               COALESCE(SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END), 0) AS completedSets,
               COUNT(DISTINCT CASE WHEN wset.isCompleted = 1 THEN ws.id ELSE NULL END) AS completedSessions
        FROM workout_sessions AS ws
        INNER JOIN workout_session_exercises AS wse ON wse.sessionId = ws.id
        LEFT JOIN workout_sets AS wset ON wset.sessionExerciseId = wse.id
        WHERE ws.status = 'COMPLETED'
        GROUP BY ws.localDate
        HAVING SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END) > 0
        ORDER BY ws.localDate DESC
    """)
    fun observeDailyWorkoutVolume(): Flow<List<WorkoutVolumeDayRow>>

    /** Evidence is scoped to one saved programme prescription, not just a matching exercise. */
    @Query("""
        SELECT wse.programmeExerciseId AS programmeExerciseId,
               wse.exerciseId AS exerciseId,
               ws.id AS sessionId,
               wse.targetSets AS plannedSets,
               COALESCE(SUM(CASE WHEN wset.isCompleted = 1 THEN 1 ELSE 0 END), 0) AS completedSets,
               CASE WHEN COUNT(wset.id) = wse.targetSets
                          AND SUM(CASE WHEN wset.isCompleted = 1 AND wset.completedReps >= wse.targetMinReps THEN 1 ELSE 0 END) = wse.targetSets
                    THEN 1 ELSE 0 END AS repTargetsMet,
               SUM(CASE WHEN wset.isCompleted = 1 AND wset.weightKilograms IS NOT NULL THEN 1 ELSE 0 END) AS loggedLoadSetCount,
               MIN(CASE WHEN wset.isCompleted = 1 THEN wset.weightKilograms ELSE NULL END) AS minLoggedLoadKilograms,
               MAX(CASE WHEN wset.isCompleted = 1 THEN wset.weightKilograms ELSE NULL END) AS maxLoggedLoadKilograms
        FROM workout_session_exercises AS wse
        INNER JOIN workout_sessions AS ws ON ws.id = wse.sessionId
        LEFT JOIN workout_sets AS wset ON wset.sessionExerciseId = wse.id
        WHERE wse.programmeExerciseId = :programmeExerciseId
          AND ws.status = 'COMPLETED'
        GROUP BY wse.id
        ORDER BY ws.completedAtEpochMillis DESC
        LIMIT :limit
    """)
    fun observeRecentProgrammeExercisePerformance(
        programmeExerciseId: String,
        limit: Int = 2
    ): Flow<List<ProgrammeExercisePerformanceRow>>
}
