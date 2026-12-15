package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yocoach.android.data.local.entity.ExerciseMediaAssetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseMediaAssetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(asset: ExerciseMediaAssetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAll(assets: List<ExerciseMediaAssetEntity>)

    @Query("SELECT * FROM exercise_media_assets WHERE assetId = :assetId LIMIT 1")
    suspend fun getById(assetId: String): ExerciseMediaAssetEntity?

    /** Only assets with recorded provenance and an explicit review can be shown. */
    @Query("""
        SELECT * FROM exercise_media_assets
        WHERE assetId = :assetId AND isApproved = 1 AND isActive = 1
        LIMIT 1
    """)
    fun observeApprovedById(assetId: String): Flow<ExerciseMediaAssetEntity?>

    @Query("""
        SELECT * FROM exercise_media_assets
        WHERE isApproved = 1 AND isActive = 1
        ORDER BY sourceName COLLATE NOCASE, assetId
    """)
    fun observeApproved(): Flow<List<ExerciseMediaAssetEntity>>

    @Query("UPDATE exercise_media_assets SET isActive = 0 WHERE assetId = :assetId")
    suspend fun deactivate(assetId: String): Int
}
