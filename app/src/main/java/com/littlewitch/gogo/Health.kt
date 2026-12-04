package com.littlewitch.gogo

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateGroupByPeriodRequest
import androidx.health.connect.client.time.TimeRangeFilter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period

/**
 * Steps from Health Connect (on Samsung phones, Samsung Health writes them there).
 * Health Connect keeps steps per time slot even while Gogo is closed, so every step
 * lands on the right day. Only the step count is read, nothing else.
 */
object Health {
    private const val TAG = "GogoHealth"
    /** How many days back Gogo looks when the app has been closed for a while. */
    const val DAYS_BACK = 8

    val READ_STEPS: String = HealthPermission.getReadPermission(StepsRecord::class)

    /** Steps, plus background reading where the phone supports it (Android 15+). */
    val permissions: Set<String> =
        if (Build.VERSION.SDK_INT >= 35) setOf(READ_STEPS, HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND)
        else setOf(READ_STEPS)

    enum class Status(val label: String) {
        UNAVAILABLE("not on this phone"),
        NEEDS_UPDATE("needs an update from the Play Store"),
        NOT_GRANTED("not connected"),
        CONNECTED("connected"),
    }

    fun sdkStatus(ctx: Context): Int = try {
        HealthConnectClient.getSdkStatus(ctx)
    } catch (e: Exception) {
        HealthConnectClient.SDK_UNAVAILABLE
    }

    private fun client(ctx: Context): HealthConnectClient? =
        if (sdkStatus(ctx) == HealthConnectClient.SDK_AVAILABLE) {
            try { HealthConnectClient.getOrCreate(ctx) } catch (e: Exception) { null }
        } else null

    suspend fun status(ctx: Context): Status {
        when (sdkStatus(ctx)) {
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> return Status.NEEDS_UPDATE
            HealthConnectClient.SDK_AVAILABLE -> {}
            else -> return Status.UNAVAILABLE
        }
        val c = client(ctx) ?: return Status.UNAVAILABLE
        val granted = try { c.permissionController.getGrantedPermissions() } catch (e: Exception) { emptySet() }
        return if (READ_STEPS in granted) Status.CONNECTED else Status.NOT_GRANTED
    }

    /**
     * Step totals per day (key "yyyy-MM-dd") for the last [DAYS_BACK] days including today,
     * or null when Health Connect can't be read (missing, not allowed, or the app is in the
     * background without background permission). Days with no data are 0.
     */
    suspend fun dailySteps(ctx: Context): Map<String, Long>? {
        val c = client(ctx) ?: return null
        return try {
            val today = LocalDate.now()
            val start = today.minusDays((DAYS_BACK - 1).toLong()).atStartOfDay()
            val groups = c.aggregateGroupByPeriod(
                AggregateGroupByPeriodRequest(
                    metrics = setOf(StepsRecord.COUNT_TOTAL),
                    timeRangeFilter = TimeRangeFilter.between(start, LocalDateTime.now()),
                    timeRangeSlicer = Period.ofDays(1),
                )
            )
            val out = HashMap<String, Long>()
            for (i in 0 until DAYS_BACK) out[today.minusDays(i.toLong()).toString()] = 0L
            for (g in groups) out[g.startTime.toLocalDate().toString()] = g.result[StepsRecord.COUNT_TOTAL] ?: 0L
            out
        } catch (e: Exception) {
            // SecurityException when not allowed (or in the background without that permission).
            Log.w(TAG, "Health Connect read failed: ${e.javaClass.simpleName}")
            null
        }
    }
}
