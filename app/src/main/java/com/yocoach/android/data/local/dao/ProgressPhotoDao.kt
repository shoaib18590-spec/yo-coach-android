package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yocoach.android.data.local.entity.ProgressPhotoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressPhotoDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(photo: ProgressPhotoEntity)

    @Query("DELETE FROM progress_photos WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT COUNT(*) FROM progress_photos WHERE photoPath = :path")
    suspend fun countByPhotoPath(path: String): Int

    @Query("SELECT * FROM progress_photos ORDER BY takenAtEpochMillis DESC, id DESC")
    fun observeAll(): Flow<List<ProgressPhotoEntity>>
}
