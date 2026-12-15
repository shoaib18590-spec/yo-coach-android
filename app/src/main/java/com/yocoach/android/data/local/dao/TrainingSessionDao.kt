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

    @Query("SELECT COUNT(*) FROM workout_sets WHERE sessionExerciseId = :sessionExerciseId AND isCompleted = 1")
    suspend fun completedSetCount(sessionExerciseId: String): Int

    @Query("UPDATE workout_sessions SET status = :status WHERE id = :sessionId")
    suspend fun updateSessionStatus(sessionId: String, status: String)
}