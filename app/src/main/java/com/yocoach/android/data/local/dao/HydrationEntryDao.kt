package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import com.yocoach.android.data.local.entity.HydrationEntryEntity

@Dao
interface HydrationEntryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: HydrationEntryEntity)

    @Query("DELETE FROM hydration_entries WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM hydration_entries ORDER BY loggedAtEpochMillis DESC, id DESC")
    fun observeAll(): Flow<List<HydrationEntryEntity>>

    @Query("SELECT * FROM hydration_entries WHERE loggedAtEpochMillis >= :sinceEpochMillis ORDER BY loggedAtEpochMillis DESC")
    fun observeSince(sinceEpochMillis: Long): Flow<List<HydrationEntryEntity>>

    @Query("SELECT * FROM hydration_entries WHERE localDate = :date ORDER BY loggedAtEpochMillis ASC, id ASC")
    fun observeForDate(date: String): Flow<List<HydrationEntryEntity>>

    @Query("""
        SELECT COALESCE(SUM(volumeMillilitres), 0) FROM hydration_entries
        WHERE localDate = :date AND drinkType = 'WATER'
    """)
    fun observeWaterMillilitres(date: String): Flow<Long>
}
