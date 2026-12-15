package com.yocoach.android.data.repository

import com.yocoach.android.data.local.dao.WorkoutSessionDao
import com.yocoach.android.data.local.entity.WorkoutSessionEntity
import kotlinx.coroutines.flow.Flow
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
        require(startedAtEpochMillis >= 0L) { "The start time is invalid." }
        require(Regex("\\d{4}-\\d{2}-\\d{2}").matches(localDate)) {
            "The session date must use yyyy-MM-dd."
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
        if (session.status != "IN_PROGRESS") return false
        dao.update(
            session.copy(
                completedAtEpochMillis = completedAtEpochMillis,
                status = "COMPLETED"
            )
        )
        return true
    }

    suspend fun cancel(sessionId: String): Boolean {
        val session = dao.getById(sessionId) ?: return false
        if (session.status != "IN_PROGRESS") return false
        dao.update(session.copy(status = "CANCELLED"))
        return true
    }
}
