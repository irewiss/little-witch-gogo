package com.littlewitch.gogo

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar
import kotlin.random.Random

/**
 * Gogo's one cute note a day (lore: she dislikes being ignored, but never nags).
 * Sent by the background sync between 11:00 and 20:00 when the app hasn't been opened for 5 hours,
 * at most once a day.
 */
object DailyNote {
    private const val CHANNEL = "gogo_daily"
    private const val ID = 7
    private const val QUIET_MS = 5 * 3_600_000L
    private const val FROM_HOUR = 11
    private const val TO_HOUR = 20

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("gogo_note", Context.MODE_PRIVATE)

    fun enabled(ctx: Context) = prefs(ctx).getBoolean("on", true)
    fun setEnabled(ctx: Context, on: Boolean) = prefs(ctx).edit().putBoolean("on", on).apply()

    fun permitted(ctx: Context): Boolean = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    /** Ask for the permission only once, after the welcome. */
    fun shouldAsk(ctx: Context) = Build.VERSION.SDK_INT >= 33 && !permitted(ctx) && !prefs(ctx).getBoolean("asked", false)
    fun markAsked(ctx: Context) = prefs(ctx).edit().putBoolean("asked", true).apply()

    fun maybeSend(ctx: Context, now: Long = System.currentTimeMillis()) {
        if (!enabled(ctx) || !permitted(ctx)) return
        val p = prefs(ctx)
        val today = dayKey(now)
        if (p.getString("sentDay", null) == today) return
        val hour = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.HOUR_OF_DAY)
        if (hour < FROM_HOUR || hour >= TO_HOUR) return
        val lastSeen = ctx.getSharedPreferences("gogo_ui", Context.MODE_PRIVATE).getLong("lastSeen", 0L)
        if (lastSeen == 0L || now - lastSeen < QUIET_MS) return
        send(ctx, line(ctx))
        p.edit().putString("sentDay", today).apply()
    }

    /** What she says depends on what is waiting for you. */
    fun line(ctx: Context): String {
        // During the tutorial: only the next step, nothing about chests or finds (they wait for its reward).
        if (Tutorial.paused(ctx)) return "I'm still in Kamouhnarimon, and there's a red crystal left to find. Will you come and help me?"

        val chests = GogoLog.pendingChests(ctx)
        val reds = GogoLog.redCrystals(ctx)
        val options = mutableListOf(
            "I made too much tea again. Come have a cup?",
            "Pouic and I found a funny-shaped rock. It looks like you. Kind of.",
            "I read three chapters today. Want to hear about crystal moods?",
            "The kettle's warm and the fog is thin. Good day for a walk!",
            "I can see you through my crystal eye... you look busy. Wave when you're free!",
            "I drew a map of the garden. It's mostly puddles I avoided.",
        )
        if (GogoLog.hasPouic(ctx).not()) options.removeAt(1)
        if (chests > 0) options += listOf(
            "I'm sitting on ${if (chests == 1) "a chest" else "$chests chests"} and I'm not allowed to open them without you!",
            "Something's buried right here. I can hear it hum. Come dig with me?",
        )
        if (reds > 0) options += "This red crystal keeps glaring at me. Help me calm it down?"
        return options[Random.nextInt(options.size)]
    }

    fun send(ctx: Context, text: String) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "A note from Gogo", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "At most one note a day."
            }
        )
        val open = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(R.drawable.ic_notif)
            .setContentTitle("Gogo")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        try { NotificationManagerCompat.from(ctx).notify(ID, n) } catch (e: SecurityException) {}
    }
}
