package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.yocoach.android.data.local.entity.WorkoutSessionExerciseEntity
import com.yocoach.android.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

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

    @Query("SELECT status FROM workout_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSessionStatus(sessionId: String): String?

    @Query("SELECT COUNT(*) FROM workout_session_exercises WHERE sessionId = :sessionId")
    suspend fun exerciseCount(sessionId: String): Int

    @Query("""
        SELECT workout_sessions.status FROM workout_sessions
        INNER JOIN workout_session_exercises ON workout_session_exercises.sessionId = workout_sessions.id
        WHERE workout_session_exercises.id = :sessionExerciseId LIMIT 1
    """)
    suspend fun getSessionStatusForExercise(sessionExerciseId: String): String?

    @Transaction
    suspend fun addExerciseWithSets(
        sessionId: String,
        exercise: WorkoutSessionExerciseEntity,
        sets: List<WorkoutSetEntity>
    ) {
        check(getSessionStatus(sessionId) == "IN_PROGRESS") {
            "This workout is no longer in progress."
        }
        insertSessionExercise(exercise)
        if (sets.isNotEmpty()) saveSets(sets)
    }

    @Transaction
    suspend fun saveSetForActiveSession(set: WorkoutSetEntity) {
        check(getSessionStatusForExercise(set.sessionExerciseId) == "IN_PROGRESS") {
            "Sets can only be changed while the workout is in progress."
        }
        saveSet(set)
    }

    @Query("SELECT COUNT(*) FROM workout_sets WHERE sessionExerciseId = :sessionExerciseId AND isCompleted = 1")
    suspend fun completedSetCount(sessionExerciseId: String): Int
}
