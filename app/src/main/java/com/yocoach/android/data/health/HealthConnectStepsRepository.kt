package com.yocoach.android.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.DataOrigin
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.yocoach.android.domain.health.HealthConnectStepRules
import java.time.LocalDate
import java.time.ZoneId

/** Read-only bridge to Samsung Health steps shared through Health Connect. */
class HealthConnectStepsRepository(context: Context) {
    private val appContext = context.applicationContext

    fun availabilityStatus(): Int = HealthConnectClient.getSdkStatus(appContext)

    private fun client(): HealthConnectClient {
        check(availabilityStatus() == HealthConnectClient.SDK_AVAILABLE) {
            "Health Connect is unavailable or needs an update."
        }
        return HealthConnectClient.getOrCreate(appContext)
    }

    suspend fun hasStepsPermission(): Boolean {
        val granted = client().permissionController.getGrantedPermissions()
        return READ_STEPS_PERMISSION in granted
    }

    suspend fun readTodaySteps(): Long? {
        val healthClient = client()
        val granted = healthClient.permissionController.getGrantedPermissions()
        if (READ_STEPS_PERMISSION !in granted) return null

        val (start, end) = HealthConnectStepRules.localDayRange(
            LocalDate.now(),
            ZoneId.systemDefault()
        )
        val response = healthClient.aggregate(
            AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(start, end),
                dataOriginFilter = setOf(DataOrigin(HealthConnectStepRules.SAMSUNG_HEALTH_PACKAGE))
            )
        )
        return response[StepsRecord.COUNT_TOTAL] ?: 0L
    }

    companion object {
        val READ_STEPS_PERMISSION: String =
            HealthPermission.getReadPermission(StepsRecord::class)

        val REQUIRED_PERMISSIONS: Set<String> = setOf(READ_STEPS_PERMISSION)
    }
}
