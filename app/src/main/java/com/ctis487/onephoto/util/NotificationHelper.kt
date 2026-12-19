package com.ctis487.onephoto.util

/* BUNA DA Bİ DAHA BAKALIM ÇIKARABİİLRİZ
 * Shows the daily reminder notification (used by ReminderWorker).
 * Where it comes from: Android developer docs "Create a notification" (NotificationChannel for Android 8+,
 * NotificationCompat.Builder, PendingIntent to open the app, POST_NOTIFICATIONS check for Android 13+).
 */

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
import com.ctis487.onephoto.MainActivity
import com.ctis487.onephoto.R
import com.ctis487.onephoto.retrofit.Constants

object NotificationHelper {
    //every notification has to belong to a channel
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                Constants.CHANNEL_ID,
                context.getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            channel.description = context.getString(R.string.channel_description)
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun showReminder(context: Context, streak: Int) {
        // Android 13+ needs the POST_NOTIFICATIONS permission (asked in MainActivity)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            return
        }
        createChannel(context)

        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val text = if (streak > 0)
            context.getString(R.string.reminder_text_streak, streak)
        else
            context.getString(R.string.reminder_text)

        val notification = NotificationCompat.Builder(context, Constants.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_camera)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(1, notification)
    }
}
