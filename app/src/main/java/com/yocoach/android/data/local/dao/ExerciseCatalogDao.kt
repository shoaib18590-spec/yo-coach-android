package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import com.yocoach.android.data.local.entity.ExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseCatalogDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(exercises: List<ExerciseEntity>)

    @Update
    suspend fun updateAll(exercises: List<ExerciseEntity>)

    @Transaction
    suspend fun upsertAll(exercises: List<ExerciseEntity>) {
        insertAll(exercises)
        updateAll(exercises)
    }

    @Query("SELECT * FROM exercises WHERE isPublished = 1 ORDER BY name COLLATE NOCASE ASC")
    fun observePublished(): Flow<List<ExerciseEntity>>

    @Query("""
        SELECT * FROM exercises
        WHERE isPublished = 1
          AND (:query = '' OR name LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun searchPublished(query: String): Flow<List<ExerciseEntity>>

    @Query("""
        SELECT * FROM exercises
        WHERE isPublished = 1 AND primaryMuscleGroup = :muscleGroup
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun observeByMuscleGroup(muscleGroup: String): Flow<List<ExerciseEntity>>

    @Query("""
        SELECT * FROM exercises
        WHERE isPublished = 1 AND equipment = :equipment
        ORDER BY name COLLATE NOCASE ASC
    """)
    fun observeByEquipment(equipment: String): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :exerciseId AND isPublished = 1 LIMIT 1")
    suspend fun getPublishedById(exerciseId: String): ExerciseEntity?

    @Query("SELECT * FROM exercises WHERE id = :exerciseId AND isPublished = 1 LIMIT 1")
    fun observePublishedById(exerciseId: String): Flow<ExerciseEntity?>

    @Query("UPDATE exercises SET demonstrationMediaAssetId = :assetId WHERE id = :exerciseId")
    suspend fun setDemonstrationMediaAsset(exerciseId: String, assetId: String?): Int

    @Query("SELECT COUNT(*) FROM exercises WHERE isPublished = 1")
    suspend fun publishedCount(): Int
}
