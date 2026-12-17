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
        SELECT candidate.* FROM recovery_check_ins AS candidate
        WHERE NOT EXISTS (
            SELECT 1 FROM recovery_check_ins AS newer
            WHERE newer.localDate = candidate.localDate
              AND (
                  newer.loggedAtEpochMillis > candidate.loggedAtEpochMillis
                  OR (
                      newer.loggedAtEpochMillis = candidate.loggedAtEpochMillis
                      AND newer.id > candidate.id
                  )
              )
        )
        ORDER BY candidate.localDate DESC
        LIMIT 7
    """)
    fun observeRecentDaily(): Flow<List<RecoveryCheckInEntity>>

    @Query("SELECT * FROM recovery_check_ins ORDER BY loggedAtEpochMillis DESC, id DESC LIMIT 1")
    suspend fun latest(): RecoveryCheckInEntity?

    @Query("SELECT * FROM recovery_check_ins WHERE localDate = :date ORDER BY loggedAtEpochMillis DESC LIMIT 1")
    suspend fun forDate(date: String): RecoveryCheckInEntity?
}
