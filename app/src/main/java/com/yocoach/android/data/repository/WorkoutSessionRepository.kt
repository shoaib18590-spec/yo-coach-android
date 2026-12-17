package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.WorkoutSessionDao
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

class WorkoutSessionRepository(private val dao: WorkoutSessionDao) {
    fun observeForDate(localDate: String): Flow<List<WorkoutSessionEntity>> =
        dao.observeForDate(localDate)

    fun observeForProgramme(programmeId: String): Flow<List<WorkoutSessionEntity>> =
        dao.observeForProgramme(programmeId)

    fun observeAll(): Flow<List<WorkoutSessionEntity>> = dao.observeAll()

    fun observeInProgress(): Flow<List<WorkoutSessionEntity>> = dao.observeInProgress()

    suspend fun start(
        programmeId: String?,
        programmeName: String?,
        sessionName: String,
        startedAtEpochMillis: Long,
        localDate: String
    ): String {
        require(sessionName.isNotBlank()) { "A workout needs a name." }
        require(sessionName.trim().length <= 100) { "Keep workout names to 100 characters or fewer." }
        require((programmeName?.length ?: 0) <= 80) { "Keep programme names to 80 characters or fewer." }
        require(startedAtEpochMillis >= 0L) { "The start time is invalid." }
        require(runCatching { LocalDate.parse(localDate).toString() == localDate }.getOrDefault(false)) {
            "The session date must be a valid calendar date in yyyy-MM-dd format."
        }
        val id = UUID.randomUUID().toString()
        dao.insert(
            WorkoutSessionEntity(
                id = id,
                programmeId = programmeId,
                programmeName = programmeName,
                sessionName = sessionName.trim(),
                startedAtEpochMillis = startedAtEpochMillis,
                completedAtEpochMillis = null,
                localDate = localDate,
                status = "IN_PROGRESS"
            )
        )
        return id
    }

    suspend fun resume(sessionId: String): WorkoutSessionEntity? =
        dao.getById(sessionId)?.takeIf { it.status == "IN_PROGRESS" }

    suspend fun finish(sessionId: String, completedAtEpochMillis: Long): Boolean {
        require(completedAtEpochMillis >= 0L) { "The completion time is invalid." }
        val session = dao.getById(sessionId) ?: return false
        require(completedAtEpochMillis >= session.startedAtEpochMillis) {
            "A workout cannot finish before its start time."
        }
        require(dao.completedSetCount(sessionId) > 0) {
            "Complete at least one set before finishing this workout. Cancel it if you didn't train."
        }
        return dao.completeIfInProgress(sessionId, completedAtEpochMillis) == 1
    }

    suspend fun cancel(sessionId: String): Boolean =
        dao.cancelIfInProgress(sessionId) == 1
}
