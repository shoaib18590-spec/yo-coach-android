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

    @Query("SELECT * FROM recovery_check_ins ORDER BY loggedAtEpochMillis DESC, id DESC LIMIT 1")
    fun observeLatest(): Flow<RecoveryCheckInEntity?>

    @Query("""
        SELECT checkIn.* FROM recovery_check_ins AS checkIn
        WHERE NOT EXISTS (
            SELECT 1 FROM recovery_check_ins AS laterCheckIn
            WHERE laterCheckIn.localDate = checkIn.localDate
              AND (
                  laterCheckIn.loggedAtEpochMillis > checkIn.loggedAtEpochMillis
                  OR (
                      laterCheckIn.loggedAtEpochMillis = checkIn.loggedAtEpochMillis
                      AND laterCheckIn.id > checkIn.id
                  )
              )
        )
        ORDER BY checkIn.localDate DESC
        LIMIT 7
    """)
    fun observeRecentDaily(): Flow<List<RecoveryCheckInEntity>>

    @Query("SELECT * FROM recovery_check_ins ORDER BY loggedAtEpochMillis DESC, id DESC LIMIT 1")
    suspend fun latest(): RecoveryCheckInEntity?

    @Query("SELECT * FROM recovery_check_ins WHERE localDate = :date ORDER BY loggedAtEpochMillis DESC LIMIT 1")
    suspend fun forDate(date: String): RecoveryCheckInEntity?
}
