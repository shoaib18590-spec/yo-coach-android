package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yocoach.android.data.local.entity.PlannedMealEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannedMealDao {
    @Query("SELECT * FROM planned_meals ORDER BY localDate, mealSlot, createdAtEpochMillis")
    fun observeAll(): Flow<List<PlannedMealEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(meal: PlannedMealEntity)

    /** Idempotent bulk import for legacy preference migration; existing IDs are preserved. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(meals: List<PlannedMealEntity>)

    @Update
    suspend fun update(meal: PlannedMealEntity)

    @Query("DELETE FROM planned_meals WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM planned_meals")
    suspend fun deleteAll()
}
