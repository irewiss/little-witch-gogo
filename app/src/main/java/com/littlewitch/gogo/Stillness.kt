package com.littlewitch.gogo

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.SystemClock
import kotlin.math.sqrt

/**
 * Is the phone lying still? Read from the accelerometer, which needs no permission on Android (only the step
 * counter asks for "physical activity"). Nothing is stored or sent: the game only keeps the time of the last
 * movement. Listening runs only while the game is on screen and could start a Study (GameScreen starts and stops it).
 *
 * Method: a slow average follows gravity; a reading that strays from it by more than [MOVE_MS2] counts as
 * movement. A phone on a table stays well under it; a phone held in a hand usually does not.
 */
object Stillness {
    /** m/s² away from gravity that counts as moving. Hand tremor is roughly 0.1-0.5; a table is under 0.05. */
    private const val MOVE_MS2 = 0.15f
    /** A real movement (the phone picked up or bumped), well above hand tremor: this one shows a warning. */
    private const val JOLT_MS2 = 1.2f

    @Volatile private var lastMove = SystemClock.uptimeMillis()
    @Volatile private var lastJolt = 0L
    @Volatile private var listening = false
    private val g = FloatArray(3)
    private var primed = false

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(e: SensorEvent) {
            val x = e.values[0]; val y = e.values[1]; val z = e.values[2]
            if (!primed) { g[0] = x; g[1] = y; g[2] = z; primed = true; return }
            val k = 0.1f
            g[0] += k * (x - g[0]); g[1] += k * (y - g[1]); g[2] += k * (z - g[2])
            val dx = x - g[0]; val dy = y - g[1]; val dz = z - g[2]
            val d = sqrt(dx * dx + dy * dy + dz * dz)
            if (d > MOVE_MS2) lastMove = SystemClock.uptimeMillis()
            if (d > JOLT_MS2) lastJolt = SystemClock.uptimeMillis()
        }
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    /** False when the phone has no accelerometer: then only "no touch" counts. */
    fun available(ctx: Context): Boolean =
        (ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager).getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null

    fun start(ctx: Context) {
        if (listening) return
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val s = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        primed = false
        lastJolt = 0L
        lastMove = SystemClock.uptimeMillis()  // nobody is "still" the instant listening starts
        // ~50 readings a second: a movement is seen within about 20 ms.
        listening = sm.registerListener(listener, s, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop(ctx: Context) {
        if (!listening) return
        (ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager).unregisterListener(listener)
        listening = false
    }

    /** How long the phone has been still, in ms (0 when not listening). */
    fun stillMs(): Long = if (listening) SystemClock.uptimeMillis() - lastMove else 0L

    /** How long since the phone was really moved (picked up, bumped), in ms; very large if never. */
    fun sinceJoltMs(): Long = if (listening && lastJolt > 0L) SystemClock.uptimeMillis() - lastJolt else Long.MAX_VALUE
}
