package com.ctis487.onephoto.worker

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.ctis487.onephoto.db.PhotoDB
import com.ctis487.onephoto.util.DateUtil
import com.ctis487.onephoto.util.NotificationHelper
import com.ctis487.onephoto.util.StreakHelper

// WORKER requirement: runs once a day in the background (scheduled in MainActivity).
// If there is no photo for today yet, it shows a reminder notification.
class ReminderWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val db = PhotoDB.getInstance(applicationContext)
        val today = DateUtil.today()

        if (db.entryDAO().getEntry(today) == null) {
            val streak = StreakHelper.currentStreak(db.entryDAO().getAllDates(), today)
            NotificationHelper.showReminder(applicationContext, streak)
        }
        return Result.success()
    }
}
