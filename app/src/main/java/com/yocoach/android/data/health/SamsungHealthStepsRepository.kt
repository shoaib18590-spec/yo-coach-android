package com.yocoach.android.data.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.DataOrigin
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate
import java.time.ZoneId

/**
 * Reads only Samsung Health-originated steps from Health Connect.
 *
 * Samsung Health must first be connected to Health Connect on the device and granted
 * permission to write steps there. Yo! Coach only requests READ_STEPS and never writes
 * or modifies health records.
 */
class SamsungHealthStepsRepository(private val context: Context) {
    companion object {
        const val SAMSUNG_HEALTH_PACKAGE = "com.sec.android.app.shealth"
        val READ_STEPS_PERMISSION: String =
            HealthPermission.getReadPermission(StepsRecord::class)
    }

    fun availability(): Int = HealthConnectClient.getSdkStatus(
        context,
        HealthConnectClient.DEFAULT_PROVIDER_PACKAGE_NAME
    )

    fun client(): HealthConnectClient = HealthConnectClient.getOrCreate(context)

    suspend fun hasReadPermission(): Boolean =
        client().permissionController.getGrantedPermissions().contains(READ_STEPS_PERMISSION)

    suspend fun readStepsForDate(date: LocalDate, zoneId: ZoneId = ZoneId.systemDefault()): Long {
        val start = date.atStartOfDay(zoneId).toInstant()
        val end = date.plusDays(1).atStartOfDay(zoneId).toInstant()
        val response = client().aggregate(
            AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(start, end),
                dataOriginFilter = setOf(DataOrigin(SAMSUNG_HEALTH_PACKAGE))
            )
        )
        return (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceAtLeast(0L)
    }
}
