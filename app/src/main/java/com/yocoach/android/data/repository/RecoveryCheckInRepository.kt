package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.RecoveryCheckInDao
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

class RecoveryCheckInRepository(private val dao: RecoveryCheckInDao) {
    fun observeLatest(): Flow<RecoveryCheckInEntity?> = dao.observeLatest()

    fun observeRecentDaily(): Flow<List<RecoveryCheckInEntity>> = dao.observeRecentDaily()

    suspend fun save(
        localDate: String,
        loggedAtEpochMillis: Long,
        readiness: String,
        energyLevel: Int?,
        sorenessLevel: Int?,
        painReported: Boolean,
        painNotes: String?,
        stressLevel: Int? = null
    ) {
        val parsedDate = runCatching { LocalDate.parse(localDate) }.getOrNull()
        require(parsedDate?.toString() == localDate) { "Use a valid calendar date in yyyy-MM-dd format." }
        require(loggedAtEpochMillis >= 0L)
        require(readiness in setOf("READY", "NOT_READY", "UNKNOWN"))
        require(energyLevel == null || energyLevel in 1..5)
        require(sorenessLevel == null || sorenessLevel in 1..5)
        require(stressLevel == null || stressLevel in 1..5)
        require((painNotes?.length ?: 0) <= 500) { "Keep recovery notes to 500 characters or fewer." }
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
                stressLevel = stressLevel,
                sleepHours = null
            )
        )
    }
}
