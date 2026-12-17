package com.yocoach.android.data.repository

import com.yocoach.android.data.local.YoCoachDatabase
import com.yocoach.android.data.local.entity.BodyMeasurementEntity
import com.yocoach.android.data.local.entity.BodyWeightEntryEntity
import com.yocoach.android.data.local.entity.FoodLogEntity
import com.yocoach.android.data.local.entity.RecoveryCheckInEntity
import com.yocoach.android.data.local.dao.WorkoutDayStatusRow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf

/**
 * Single read model for the Home dashboard. All values are observed from persisted
 * Room records so the dashboard cannot silently drift into maintaining its own totals.
 */
data class DashboardSummary(
    val foodEntries: List<FoodLogEntity>,
    val foodEntryCount: Int,
    val workoutSessions: List<WorkoutDayStatusRow>,
    val waterMillilitres: Long,
    val latestWeight: BodyWeightEntryEntity?,
    val latestMeasurement: BodyMeasurementEntity?,
    val latestRecovery: RecoveryCheckInEntity?
) {
    companion object {
        fun empty() = DashboardSummary(
            foodEntries = emptyList(),
            foodEntryCount = 0,
            workoutSessions = emptyList(),
            waterMillilitres = 0L,
            latestWeight = null,
            latestMeasurement = null,
            latestRecovery = null
        )
    }
}

private data class PersonalMetrics(
    val latestWeight: BodyWeightEntryEntity?,
    val latestMeasurement: BodyMeasurementEntity?,
    val latestRecovery: RecoveryCheckInEntity?
)

class DashboardRepository(private val database: YoCoachDatabase) {
    fun observe(date: String, includePersonalMetrics: Boolean = true): Flow<DashboardSummary> {
        val personalMetrics = if (includePersonalMetrics) combine(
            database.progressDao().observeWeights(),
            database.progressDao().observeMeasurements(),
            database.recoveryCheckInDao().observeLatest()
        ) { weights, measurements, recovery ->
            PersonalMetrics(
                latestWeight = weights.firstOrNull(),
                latestMeasurement = measurements.firstOrNull(),
                latestRecovery = recovery
            )
        } else {
            flowOf(PersonalMetrics(null, null, null))
        }

        return combine(
            if (includePersonalMetrics) database.foodLogDao().observeForDate(date) else flowOf(emptyList<FoodLogEntity>()),
            database.foodLogDao().observeCountForDate(date),
            database.workoutSessionDao().observeDayStatuses(date, date),
            database.hydrationEntryDao().observeWaterMillilitres(date),
            personalMetrics
        ) { foodEntries, foodEntryCount, sessions, waterMillilitres, personal ->
            DashboardSummary(
                foodEntries = foodEntries,
                foodEntryCount = foodEntryCount,
                workoutSessions = sessions,
                waterMillilitres = waterMillilitres,
                latestWeight = personal.latestWeight,
                latestMeasurement = personal.latestMeasurement,
                latestRecovery = personal.latestRecovery
            )
        }
    }
}
