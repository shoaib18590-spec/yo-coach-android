package com.yocoach.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecoveryCheckInDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(checkIn: RecoveryCheckInEntity)

    @Query("SELECT * FROM recovery_check_ins ORDER BY loggedAtEpochMillis DESC LIMIT 1")
    fun observeLatest(): Flow<RecoveryCheckInEntity?>

    @Query("""
        SELECT current.* FROM recovery_check_ins AS current
        WHERE current.loggedAtEpochMillis = (
            SELECT MAX(previous.loggedAtEpochMillis)
            FROM recovery_check_ins AS previous
            WHERE previous.localDate = current.localDate
        )
        ORDER BY current.localDate DESC
        LIMIT 7
    """)
    fun observeRecentDaily(): Flow<List<RecoveryCheckInEntity>>

    @Query("SELECT * FROM recovery_check_ins ORDER BY loggedAtEpochMillis DESC LIMIT 1")
    suspend fun latest(): RecoveryCheckInEntity?

    @Query("SELECT * FROM recovery_check_ins WHERE localDate = :date ORDER BY loggedAtEpochMillis DESC LIMIT 1")
    suspend fun forDate(date: String): RecoveryCheckInEntity?
}
