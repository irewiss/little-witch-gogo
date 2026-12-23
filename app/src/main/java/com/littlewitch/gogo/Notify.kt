package com.littlewitch.gogo

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Gogo's daily note (loop fix 4, Raphael 2026-12-15; lore: she dislikes being ignored, at most one cute note a day).
 * Opt-in, asked after the first Walk. A worker looks every 3 hours; once the day's steps have counted (the player's
 * hour, Steps.due) it sends one note a day, only when 1,000+ steps wait for their check-in. Not after 23:00.
 * The lines are placeholders for Raphael.
 */
object Notify {
    private const val CHANNEL = "gogo_daily"
    private const val WORK = "gogo_daily_note"
    const val MIN_STEPS = 1_000L

    /** Raphael's lines go here (plain text, no brackets: they show in the phone's notification shade). */
    val LINES = listOf(
        "Gogo is back from her walk. She found things to show you!",
        "Gogo came home with full pockets. Come and see!",
        "Gogo has a story from her walk for you.",
    )

    fun schedule(ctx: Context) {
        val req = PeriodicWorkRequestBuilder<NoteWorker>(3, TimeUnit.HOURS).build()
        WorkManager.getInstance(ctx).enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    fun cancel(ctx: Context) = WorkManager.getInstance(ctx).cancelUniqueWork(WORK)

    fun allowed(ctx: Context) = Build.VERSION.SDK_INT < 33 ||
        ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Sends the note if everything says yes. Returns true when it was sent. */
    fun maybeSend(ctx: Context): Boolean {
        val save = Save(ctx)
        if (save.notify != 1 || !allowed(ctx)) return false
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (h < 9 || h >= 23) return false
        if (!Steps.due(ctx, save)) return false
        if (save.p.getString("notifiedDay", null) == dayKey()) return false
        if (Steps.pending(ctx) < MIN_STEPS) return false
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Gogo's daily note", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "At most one note a day, when your steps have counted."
        })
        val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Little Witch Gogo")
            .setContentText(LINES.random())
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try { NotificationManagerCompat.from(ctx).notify(1, n) } catch (_: SecurityException) { return false }
        save.p.edit().putString("notifiedDay", dayKey()).apply()
        return true
    }
}

/** Reads the steps (the step counter, and Health Connect when connected), then maybe sends the daily note. */
class NoteWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        runCatching {
            val save = Save(ctx)
            val counter = Sensors.readStepCounter(ctx)
            val hc = if (Health.status(ctx) == Health.Status.CONNECTED) Health.dailySteps(ctx) else null
            Steps.sync(ctx, save, counter, hc)
            Notify.maybeSend(ctx)
        }
        return Result.success()
    }
}
