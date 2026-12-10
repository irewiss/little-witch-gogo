package com.littlewitch.gogo

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * Wakes up about every 15 minutes to note phone time and charging in the log.
 * Android holds the step sensor back while the app is in the background, so steps come
 * from Health Connect here when it's linked; otherwise they're counted when the app opens.
 */
class SyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        GameClock.init(applicationContext)
        val counter = Signals.readStepCounter(applicationContext, timeoutMs = 3000)
        // Works in the background only with Health Connect's background permission (Android 15+); null otherwise.
        val hc = Health.dailySteps(applicationContext)
        GogoLog.sync(applicationContext, counter, hcDays = hc)
        DailyNote.maybeSend(applicationContext)
        return Result.success()
    }

    companion object {
        fun schedule(ctx: Context) {
            val req = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(ctx)
                .enqueueUniquePeriodicWork("gogo-sync", ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}
