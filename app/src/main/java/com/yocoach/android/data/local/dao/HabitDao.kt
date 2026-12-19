package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yocoach.android.data.local.entity.HabitCompletionEntity
import com.yocoach.android.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY createdAtEpochMillis, name")
    fun observeActive(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_completions WHERE localDate = :localDate")
    fun observeCompletions(localDate: String): Flow<List<HabitCompletionEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHabit(habit: HabitEntity)

    @Update
    suspend fun updateHabit(habit: HabitEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markComplete(completion: HabitCompletionEntity)

    @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND localDate = :localDate")
    suspend fun unmarkComplete(habitId: String, localDate: String)

    @Query("SELECT COUNT(*) FROM habit_completions WHERE habitId = :habitId AND localDate >= :fromDate AND localDate <= :toDate")
    suspend fun countCompletions(habitId: String, fromDate: String, toDate: String): Int
}
