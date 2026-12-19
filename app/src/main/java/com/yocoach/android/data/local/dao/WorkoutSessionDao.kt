package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.yocoach.android.data.local.entity.WorkoutSessionEntity

data class WorkoutDayStatusRow(val localDate: String, val status: String)

@Dao
interface WorkoutSessionDao {
    /** New sessions are insert-only so a duplicate ID cannot silently replace history. */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: WorkoutSessionEntity)

    /** Updating an existing session is explicit and does not create a replacement row. */
    @Update
    suspend fun update(session: WorkoutSessionEntity)

    @Query("SELECT * FROM workout_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getById(sessionId: String): WorkoutSessionEntity?

    @Query("""
        SELECT COUNT(*)
        FROM workout_sets
        WHERE isCompleted = 1
          AND sessionExerciseId IN (
              SELECT id FROM workout_session_exercises WHERE sessionId = :sessionId
          )
    """)
    suspend fun completedSetCount(sessionId: String): Int

    /** Atomic state transitions prevent two rapid finish/cancel actions overwriting each other. */
    @Query("""
        UPDATE workout_sessions
        SET completedAtEpochMillis = :completedAtEpochMillis, status = 'COMPLETED'
        WHERE id = :sessionId AND status = 'IN_PROGRESS'
          AND completedAtEpochMillis IS NULL AND pausedAtEpochMillis IS NULL
          AND :completedAtEpochMillis >= startedAtEpochMillis
    """)
    suspend fun completeIfInProgress(sessionId: String, completedAtEpochMillis: Long): Int

    /** Finishing while paused closes and accounts for the final pause atomically. */
    @Query("""
        UPDATE workout_sessions
        SET completedAtEpochMillis = :completedAtEpochMillis,
            status = 'COMPLETED',
            totalPausedDurationMillis = totalPausedDurationMillis +
                (:completedAtEpochMillis - pausedAtEpochMillis),
            pausedAtEpochMillis = NULL
        WHERE id = :sessionId AND status = 'PAUSED'
          AND completedAtEpochMillis IS NULL AND pausedAtEpochMillis IS NOT NULL
          AND :completedAtEpochMillis >= pausedAtEpochMillis
    """)
    suspend fun completeIfPaused(sessionId: String, completedAtEpochMillis: Long): Int

    @Query("""
        UPDATE workout_sessions
        SET status = 'CANCELLED'
        WHERE id = :sessionId AND status = 'IN_PROGRESS'
          AND completedAtEpochMillis IS NULL
    """)
    suspend fun cancelIfInProgress(sessionId: String): Int

    @Query("""
        UPDATE workout_sessions
        SET status = 'PAUSED', pausedAtEpochMillis = :pausedAtEpochMillis
        WHERE id = :sessionId AND status = 'IN_PROGRESS'
          AND completedAtEpochMillis IS NULL AND pausedAtEpochMillis IS NULL
          AND :pausedAtEpochMillis >= startedAtEpochMillis
    """)
    suspend fun pauseIfInProgress(sessionId: String, pausedAtEpochMillis: Long): Int

    @Query("""
        UPDATE workout_sessions
        SET status = 'IN_PROGRESS',
            totalPausedDurationMillis = totalPausedDurationMillis +
                MAX(0, :resumedAtEpochMillis - pausedAtEpochMillis),
            pausedAtEpochMillis = NULL
        WHERE id = :sessionId AND status = 'PAUSED'
          AND completedAtEpochMillis IS NULL AND pausedAtEpochMillis IS NOT NULL
          AND :resumedAtEpochMillis >= pausedAtEpochMillis
    """)
    suspend fun resumeIfPaused(sessionId: String, resumedAtEpochMillis: Long): Int

    @Query("UPDATE workout_sessions SET status = 'CANCELLED' WHERE id = :sessionId AND status = 'PAUSED' AND completedAtEpochMillis IS NULL")
    suspend fun cancelIfPaused(sessionId: String): Int

    @Query("SELECT * FROM workout_sessions WHERE localDate = :date ORDER BY startedAtEpochMillis ASC")
    fun observeForDate(date: String): Flow<List<WorkoutSessionEntity>>

    /** Full session records for the weekly checklist, including each workout session. */
    @Query("SELECT * FROM workout_sessions WHERE localDate BETWEEN :startDate AND :endDate ORDER BY startedAtEpochMillis ASC")
    fun observeBetweenDates(startDate: String, endDate: String): Flow<List<WorkoutSessionEntity>>

    /** Minimal projection for the Home weekly tracker; avoids loading names, notes or timestamps. */
    @Query("SELECT localDate, status FROM workout_sessions WHERE localDate BETWEEN :startDate AND :endDate")
    fun observeDayStatuses(startDate: String, endDate: String): Flow<List<WorkoutDayStatusRow>>

    /** Active sessions remain resumable even when they cross midnight. */
    @Query("SELECT * FROM workout_sessions WHERE status IN ('IN_PROGRESS', 'PAUSED') ORDER BY startedAtEpochMillis DESC")
    fun observeInProgress(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE programmeId = :programmeId ORDER BY startedAtEpochMillis DESC")
    fun observeForProgramme(programmeId: String): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY startedAtEpochMillis DESC")
    fun observeAll(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT COUNT(*) FROM workout_sessions WHERE status = 'COMPLETED'")
    fun observeCompletedCount(): Flow<Int>
}
