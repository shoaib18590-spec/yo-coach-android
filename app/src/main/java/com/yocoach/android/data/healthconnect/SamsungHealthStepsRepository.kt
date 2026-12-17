package com.yocoach.android.data.healthconnect

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.metadata.DataOrigin
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate
import java.time.ZoneId

/** Read-only Samsung Health step access through Health Connect. */
object SamsungHealthStepsRepository {
    const val SAMSUNG_HEALTH_PACKAGE = "com.sec.android.app.shealth"

    val readStepsPermission: String =
        HealthPermission.getReadPermission(StepsRecord::class)

    fun sdkStatus(context: Context): Int =
        HealthConnectClient.getSdkStatus(context.applicationContext)

    fun client(context: Context): HealthConnectClient? =
        if (sdkStatus(context) == HealthConnectClient.SDK_AVAILABLE) {
            HealthConnectClient.getOrCreate(context.applicationContext)
        } else {
            null
        }

    suspend fun hasPermission(client: HealthConnectClient): Boolean =
        readStepsPermission in client.permissionController.getGrantedPermissions()

    /**
     * Aggregate only Samsung Health-origin steps for the current local calendar day.
     * Aggregation avoids summing overlapping records from multiple providers.
     */
    internal fun samsungHealthOriginFilter(): Set<DataOrigin> =
        setOf(DataOrigin(SAMSUNG_HEALTH_PACKAGE))

    internal fun localDayBounds(date: LocalDate, zoneId: ZoneId): Pair<java.time.Instant, java.time.Instant> =
        date.atStartOfDay(zoneId).toInstant() to date.plusDays(1).atStartOfDay(zoneId).toInstant()

    suspend fun readTodaySteps(
        client: HealthConnectClient,
        date: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val (start, end) = localDayBounds(date, zoneId)
        val response = client.aggregate(
            AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(start, end),
                dataOriginFilter = samsungHealthOriginFilter()
            )
        )
        return (response[StepsRecord.COUNT_TOTAL] ?: 0L).coerceAtLeast(0L)
    }
}
