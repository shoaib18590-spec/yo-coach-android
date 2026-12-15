package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.yocoach.android.data.local.entity.ProgrammeEntity
import com.yocoach.android.data.local.entity.ProgrammeExerciseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgrammeDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProgramme(programme: ProgrammeEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProgrammeExercises(exercises: List<ProgrammeExerciseEntity>)

    @Transaction
    suspend fun createProgrammeWithExercises(
        programme: ProgrammeEntity,
        exercises: List<ProgrammeExerciseEntity>
    ) {
        insertProgramme(programme)
        if (exercises.isNotEmpty()) insertProgrammeExercises(exercises)
    }

    @Query("UPDATE programmes SET isActive = :active, updatedAtEpochMillis = :updatedAt WHERE id = :programmeId")
    suspend fun setActive(programmeId: String, active: Boolean, updatedAt: Long)

    @Query("SELECT * FROM programmes WHERE id = :programmeId LIMIT 1")
    suspend fun getById(programmeId: String): ProgrammeEntity?

    @Update
    suspend fun updateProgramme(programme: ProgrammeEntity)

    @Query("DELETE FROM programme_exercises WHERE programmeId = :programmeId")
    suspend fun deleteProgrammeExercises(programmeId: String)

    @Transaction
    suspend fun updateProgrammeWithExercises(
        programme: ProgrammeEntity,
        exercises: List<ProgrammeExerciseEntity>
    ) {
        updateProgramme(programme)
        deleteProgrammeExercises(programme.id)
        if (exercises.isNotEmpty()) insertProgrammeExercises(exercises)
    }

    @Query("SELECT * FROM programmes WHERE isActive = 1 ORDER BY createdAtEpochMillis ASC")
    fun observeActiveProgrammes(): Flow<List<ProgrammeEntity>>

    @Query("SELECT * FROM programmes ORDER BY updatedAtEpochMillis DESC")
    fun observeAllProgrammes(): Flow<List<ProgrammeEntity>>

    @Query("SELECT * FROM programme_exercises WHERE programmeId = :programmeId ORDER BY sortOrder ASC")
    fun observeExercises(programmeId: String): Flow<List<ProgrammeExerciseEntity>>

    @Query("SELECT * FROM programme_exercises WHERE programmeId = :programmeId ORDER BY sortOrder ASC")
    suspend fun getExercises(programmeId: String): List<ProgrammeExerciseEntity>

    @Query("DELETE FROM programmes WHERE id = :programmeId")
    suspend fun deleteProgramme(programmeId: String)
}
