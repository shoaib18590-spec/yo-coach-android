package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import com.yocoach.android.data.local.entity.FoodLogEntity

@Dao
interface FoodLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: FoodLogEntity)

    @Update
    suspend fun update(entry: FoodLogEntity): Int

    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT COUNT(*) FROM food_logs WHERE photoPath = :photoPath")
    suspend fun countByPhotoPath(photoPath: String): Int

    @Query("SELECT * FROM food_logs WHERE localDate = :date ORDER BY loggedAtEpochMillis ASC, id ASC")
    fun observeForDate(date: String): Flow<List<FoodLogEntity>>

    @Query("SELECT COUNT(*) FROM food_logs WHERE localDate = :date")
    fun observeCountForDate(date: String): Flow<Int>

    /** ISO-8601 dates sort lexicographically, so this safely retrieves a local-date range. */
    @Query("SELECT * FROM food_logs WHERE localDate BETWEEN :startDate AND :endDate ORDER BY loggedAtEpochMillis ASC")
    fun observeBetweenDates(startDate: String, endDate: String): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs ORDER BY loggedAtEpochMillis DESC, id DESC")
    fun observeAll(): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_logs WHERE loggedAtEpochMillis >= :sinceEpochMillis ORDER BY loggedAtEpochMillis DESC")
    fun observeSince(sinceEpochMillis: Long): Flow<List<FoodLogEntity>>

    @Query("""
        SELECT COALESCE(SUM(energyKcal), 0.0) FROM food_logs
        WHERE localDate = :date
    """)
    fun observeEnergyKcal(date: String): Flow<Double>
}
