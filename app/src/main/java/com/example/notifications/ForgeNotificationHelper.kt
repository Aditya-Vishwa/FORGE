package com.example.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.NotificationPrefEntity

private const val TAG = "ForgeNotifHelper"

object ForgeNotificationHelper {
    const val CHANNEL_TRACKING = "forge_tracking"
    const val CHANNEL_REMINDERS = "forge_reminders"
    const val CHANNEL_REMINDERS_URGENT = "forge_reminders_urgent"
    const val CHANNEL_REMINDERS_SILENT = "forge_reminders_silent"
    const val CHANNEL_REMINDERS_NOSOUND = "forge_reminders_nosound"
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
                description = "Standard workout, hydration, meal logging, and bedtime reminders"
                enableVibration(true)
            }

            val urgent = NotificationChannel(
                CHANNEL_REMINDERS_URGENT,
                "High-Priority Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Heads-up alerts with sound and vibration"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 280, 140, 280)
            }

            val vibrateOnly = NotificationChannel(
                CHANNEL_REMINDERS_NOSOUND,
                "Vibrate-Only Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders with vibration and no sound"
                setSound(null, null)
                enableVibration(true)
            }

            val silent = NotificationChannel(
                CHANNEL_REMINDERS_SILENT,
                "Silent Reminders",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Quiet tray-only reminders with no sound or vibration"
                setSound(null, null)
                enableVibration(false)
            }

            val fasting = NotificationChannel(
                CHANNEL_FASTING,
                "Fasting Milestones",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when fasting and eating windows start or end"
                enableVibration(true)
            }

            manager.createNotificationChannels(
                listOf(tracking, reminders, urgent, vibrateOnly, silent, fasting)
            )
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

    fun resolveChannelId(pref: NotificationPrefEntity): String = when {
        !pref.soundEnabled && !pref.vibrate -> CHANNEL_REMINDERS_SILENT
        !pref.soundEnabled && pref.vibrate -> CHANNEL_REMINDERS_NOSOUND
        pref.highPriority -> CHANNEL_REMINDERS_URGENT
        pref.key.contains("fasting") -> CHANNEL_FASTING
        else -> CHANNEL_REMINDERS
    }

    fun buildTrackingNotification(context: Context, title: String, content: String): Notification {
        return NotificationCompat.Builder(context, CHANNEL_TRACKING)
            .setSmallIcon(R.drawable.ic_notification_forge)
            .setColor(0xFFE50914.toInt())
            .setContentTitle(title)
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(mainIntent(context))
            .setCategory(NotificationCompat.CATEGORY_WORKOUT)
            .build()
    }

    fun showCustomReminder(context: Context, pref: NotificationPrefEntity): Boolean {
        createChannels(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = resolveChannelId(pref)
        val priority = when {
            !pref.soundEnabled && !pref.vibrate -> NotificationCompat.PRIORITY_LOW
            pref.highPriority -> NotificationCompat.PRIORITY_HIGH
            else -> NotificationCompat.PRIORITY_DEFAULT
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_forge)
            .setColor(0xFFE50914.toInt())
            .setContentTitle(pref.title.ifBlank { "FORGE Reminder" })
            .setContentText(pref.description.ifBlank { "Stay disciplined. Execute today's plan." })
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(pref.description.ifBlank { "Stay disciplined. Execute today's plan." })
            )
            .setAutoCancel(true)
            .setContentIntent(mainIntent(context))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(priority)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            if (pref.soundEnabled) {
                builder.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            }
            if (pref.vibrate) {
                builder.setVibrate(longArrayOf(0, 250, 120, 250))
            }
        }

        return try {
            manager.notify(pref.key.hashCode(), builder.build())
            true
        } catch (e: SecurityException) {
            Log.w(TAG, "POST_NOTIFICATIONS permission missing for ${pref.key}", e)
            false
        }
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
            .setSmallIcon(R.drawable.ic_notification_forge)
            .setColor(0xFFE50914.toInt())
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
