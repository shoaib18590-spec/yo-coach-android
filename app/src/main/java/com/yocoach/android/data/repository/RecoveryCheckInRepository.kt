package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.RecoveryCheckInDao
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class RecoveryCheckInRepository(private val dao: RecoveryCheckInDao) {
    fun observeLatest(): Flow<RecoveryCheckInEntity?> = dao.observeLatest()

    suspend fun save(
        localDate: String,
        loggedAtEpochMillis: Long,
        readiness: String,
        energyLevel: Int?,
        sorenessLevel: Int?,
        painReported: Boolean,
        painNotes: String?,
        sleepHours: Double?
    ) {
        require(Regex("\\d{4}-\\d{2}-\\d{2}").matches(localDate)) { "Use a valid yyyy-MM-dd date." }
        require(loggedAtEpochMillis >= 0L)
        require(readiness in setOf("READY", "NOT_READY", "UNKNOWN"))
        require(energyLevel == null || energyLevel in 1..5)
        require(sorenessLevel == null || sorenessLevel in 1..5)
        require(sleepHours == null || (sleepHours.isFinite() && sleepHours in 0.0..24.0))
        require(!painReported || !painNotes.isNullOrBlank() || painReported) 
        dao.insert(
            RecoveryCheckInEntity(
                id = UUID.randomUUID().toString(),
                localDate = localDate,
                loggedAtEpochMillis = loggedAtEpochMillis,
                readiness = readiness,
                energyLevel = energyLevel,
                sorenessLevel = sorenessLevel,
                painReported = painReported,
                painNotes = painNotes?.trim()?.takeIf { it.isNotEmpty() },
                sleepHours = sleepHours
            )
        )
    }
}
