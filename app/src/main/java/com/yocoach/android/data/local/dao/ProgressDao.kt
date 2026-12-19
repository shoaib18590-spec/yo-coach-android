package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertWeight(entry: BodyWeightEntryEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMeasurement(entry: BodyMeasurementEntity)

    @Update
    suspend fun updateWeight(entry: BodyWeightEntryEntity)

    @Update
    suspend fun updateMeasurement(entry: BodyMeasurementEntity)

    @Query("DELETE FROM body_weight_entries WHERE id = :id")
    suspend fun deleteWeight(id: String)

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun deleteMeasurement(id: String)

    @Query("SELECT * FROM body_weight_entries ORDER BY loggedAtEpochMillis DESC, id DESC")
    fun observeWeights(): Flow<List<BodyWeightEntryEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY loggedAtEpochMillis DESC, id DESC")
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements WHERE measurementType = :type ORDER BY loggedAtEpochMillis DESC, id DESC")
    fun observeMeasurementsOfType(type: String): Flow<List<BodyMeasurementEntity>>
}
