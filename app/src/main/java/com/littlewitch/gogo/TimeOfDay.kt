package com.littlewitch.gogo

import androidx.compose.ui.graphics.ColorMatrix
import java.util.Calendar

enum class TimeOfDay(val label: String) { DAY("Day"), TWILIGHT("Twilight"), NIGHT("Night") }

fun timeOfDayNow(cal: Calendar = Calendar.getInstance()): TimeOfDay {
    val h = cal.get(Calendar.HOUR_OF_DAY)
    return when (h) {
        in 7..16 -> TimeOfDay.DAY
        in 5..6, in 17..19 -> TimeOfDay.TWILIGHT
        else -> TimeOfDay.NIGHT
    }
}

private fun matrix(r: Float, g: Float, b: Float, ro: Float, go: Float, bo: Float, sat: Float = 1f): ColorMatrix {
    // saturation first, then per-channel scale and offset (offsets are 0..255)
    val m = ColorMatrix().apply { setToSaturation(sat) }
    val scale = ColorMatrix(
        floatArrayOf(
            r, 0f, 0f, 0f, ro,
            0f, g, 0f, 0f, go,
            0f, 0f, b, 0f, bo,
            0f, 0f, 0f, 1f, 0f,
        )
    )
    m.timesAssign(scale)
    return m
}

/** Colour grade for the background painting. */
fun sceneMatrix(t: TimeOfDay, paintedAtNight: Boolean = false): ColorMatrix = if (paintedAtNight) {
    when (t) {
        TimeOfDay.DAY -> matrix(1.12f, 1.12f, 1.08f, 10f, 10f, 10f)
        TimeOfDay.TWILIGHT -> matrix(1.06f, 1.0f, 1.04f, 6f, 2f, 6f)
        TimeOfDay.NIGHT -> matrix(0.9f, 0.92f, 1.0f, 0f, 0f, 0f)
    }
} else when (t) {
    TimeOfDay.DAY -> matrix(1.10f, 1.08f, 1.00f, 22f, 18f, 10f, sat = 1.05f)
    TimeOfDay.TWILIGHT -> matrix(1.02f, 0.84f, 0.92f, 8f, 0f, 10f)
    TimeOfDay.NIGHT -> matrix(0.50f, 0.56f, 0.82f, 0f, 0f, 6f, sat = 0.85f)
}

/** Milder grade for Gogo, so she sits in the scene but stays readable. */
fun spriteMatrix(t: TimeOfDay): ColorMatrix = when (t) {
    TimeOfDay.DAY -> matrix(1.02f, 1.0f, 0.97f, 4f, 2f, 0f)
    TimeOfDay.TWILIGHT -> matrix(1.0f, 0.90f, 0.94f, 4f, 0f, 6f)
    TimeOfDay.NIGHT -> matrix(0.70f, 0.72f, 0.92f, 0f, 0f, 8f, sat = 0.9f)
}
