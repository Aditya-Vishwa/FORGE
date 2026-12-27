package com.example.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

object ForgeNotificationHelper {
    const val CHANNEL_TRACKING = "forge_tracking"
    const val CHANNEL_REMINDERS = "forge_reminders"
    const val CHANNEL_FASTING = "forge_fasting"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val tracking = NotificationChannel(
                CHANNEL_TRACKING,
                "Active Workout Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ongoing GPS distance, pace, and elapsed timer"
            }

            val reminders = NotificationChannel(
                CHANNEL_REMINDERS,
                "Training & Habit Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Daily workout, hydration, meal logging, and bedtime reminders"
            }

            val fasting = NotificationChannel(
                CHANNEL_FASTING,
                "Fasting Milestones",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Alerts when fasting and eating windows start or end"
            }

            manager.createNotificationChannels(listOf(tracking, reminders, fasting))
        }
    }

    private fun mainIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildTrackingNotification(context: Context, title: String, content: String): Notification {
        return NotificationCompat.Builder(context, CHANNEL_TRACKING)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(mainIntent(context))
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .build()
    }

    fun showReminderNotification(
        context: Context,
        notificationId: Int,
        channelId: String,
        title: String,
        message: String
    ) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setContentIntent(mainIntent(context))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        try {
            manager.notify(notificationId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted
        }
    }
}
