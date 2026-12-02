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
 * Android may hold back the step counter while the app is in the background;
 * the steps are then counted the next time the app opens.
 */
class SyncWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val counter = Signals.readStepCounter(applicationContext, timeoutMs = 3000)
        GogoLog.sync(applicationContext, counter)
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
