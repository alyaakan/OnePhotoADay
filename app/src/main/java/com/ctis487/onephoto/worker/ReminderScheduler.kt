package com.ctis487.onephoto.worker

/*
 * Schedules ReminderWorker once a day at 20:00.
 * Where it comes from: Android developer docs on WorkManager (PeriodicWorkRequestBuilder, setInitialDelay,
 * enqueueUniquePeriodicWork with KEEP so it is only scheduled once).
 */

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ctis487.onephoto.retrofit.Constants
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    // Schedules ReminderWorker every 24 hours, first run at REMINDER_HOUR (20:00).
    // KEEP = if it is already scheduled, do not schedule it again.
    fun schedule(context: Context) {
        val now = Calendar.getInstance()
        val firstRun = Calendar.getInstance()
        firstRun.set(Calendar.HOUR_OF_DAY, Constants.REMINDER_HOUR)
        firstRun.set(Calendar.MINUTE, 0)
        firstRun.set(Calendar.SECOND, 0)
        if (firstRun.before(now)) firstRun.add(Calendar.DAY_OF_MONTH, 1)
        val delay = firstRun.timeInMillis - now.timeInMillis

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            Constants.REMINDER_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
