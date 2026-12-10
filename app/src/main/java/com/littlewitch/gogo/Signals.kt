package com.littlewitch.gogo

import android.Manifest
import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Process
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Calendar
import kotlin.coroutines.resume

/**
 * Everything Gogo can sense about the player's day. Only counters:
 * steps, screen-on time, unlocks and charging. Never app names or content.
 */
object Signals {

    fun hasStepPermission(ctx: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ctx.checkSelfPermission(Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED

    fun hasStepSensor(ctx: Context): Boolean =
        (ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager)
            .getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null

    fun hasUsageAccess(ctx: Context): Boolean {
        val ops = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        } else {
            @Suppress("DEPRECATION")
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    /** Reads the step counter once (steps since the phone booted). Null if unavailable. */
    suspend fun readStepCounter(ctx: Context, timeoutMs: Long = 4000): Long? {
        if (!hasStepPermission(ctx)) return null
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER) ?: return null
        return withTimeoutOrNull(timeoutMs) {
            suspendCancellableCoroutine { cont ->
                val listener = object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent) {
                        sm.unregisterListener(this)
                        if (cont.isActive) cont.resume(event.values[0].toLong())
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }
                sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                cont.invokeOnCancellation { sm.unregisterListener(listener) }
            }
        }
    }

    fun isCharging(ctx: Context): Boolean {
        val i = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return false
        val status = i.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
        return plugged != 0 || status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
    }

    data class ScreenDay(val onMillis: Long, val unlocks: Int, val firstUnlockAt: Long?)

    /** Screen-on time and unlocks between [from] and [to], from system events only. */
    fun screenDay(ctx: Context, from: Long, to: Long = System.currentTimeMillis()): ScreenDay? {
        if (!hasUsageAccess(ctx)) return null
        val usm = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val events = usm.queryEvents(from, to) ?: return null
        val e = UsageEvents.Event()
        var onSince: Long? = null
        var sawAny = false
        var total = 0L
        var unlocks = 0
        var firstUnlock: Long? = null
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            when (e.eventType) {
                UsageEvents.Event.SCREEN_INTERACTIVE -> {
                    if (onSince == null) onSince = e.timeStamp
                    sawAny = true
                }
                UsageEvents.Event.SCREEN_NON_INTERACTIVE -> {
                    val start = onSince ?: if (!sawAny) from else null
                    if (start != null) total += (e.timeStamp - start).coerceAtLeast(0)
                    onSince = null
                    sawAny = true
                }
                UsageEvents.Event.KEYGUARD_HIDDEN -> {
                    unlocks++
                    if (firstUnlock == null) firstUnlock = e.timeStamp
                }
            }
        }
        onSince?.let { total += (to - it).coerceAtLeast(0) }
        return ScreenDay(total, unlocks, firstUnlock)
    }
}

fun startOfDay(t: Long = System.currentTimeMillis()): Long = Calendar.getInstance().apply {
    timeInMillis = t
    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
}.timeInMillis

fun dayKey(t: Long = System.currentTimeMillis()): String = Calendar.getInstance().let {
    it.timeInMillis = t
    // Locale.US: the key is data. Some languages (Arabic, Persian, Hindi...) write other digits, and the key must not
    // change, or fail to parse, when the phone's language does.
    String.format(java.util.Locale.US, "%04d-%02d-%02d", it.get(Calendar.YEAR), it.get(Calendar.MONTH) + 1, it.get(Calendar.DAY_OF_MONTH))
}
