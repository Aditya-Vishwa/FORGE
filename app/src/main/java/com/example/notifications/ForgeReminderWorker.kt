package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ForgeReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(KEY_TITLE) ?: "FORGE Reminder"
        val message = inputData.getString(KEY_MESSAGE) ?: "Stay disciplined. Execute today's plan."
        val channel = inputData.getString(KEY_CHANNEL) ?: ForgeNotificationHelper.CHANNEL_REMINDERS
        val id = inputData.getInt(KEY_ID, 2001)
        ForgeNotificationHelper.showReminderNotification(applicationContext, id, channel, title, message)
        return Result.success()
    }

    companion object {
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"
        const val KEY_CHANNEL = "channel"
        const val KEY_ID = "id"

        fun scheduleDailyReminder(
            context: Context,
            uniqueKey: String,
            title: String,
            message: String,
            hour: Int,
            minute: Int,
            enabled: Boolean
        ) {
            val wm = WorkManager.getInstance(context)
            val workName = "forge_reminder_$uniqueKey"
            if (!enabled) {
                wm.cancelUniqueWork(workName)
                return
            }

            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
            }
            val initialDelayMin = ((target.timeInMillis - now.timeInMillis) / 60_000L).coerceAtLeast(1L)
            val channel = if (uniqueKey.contains("fasting")) {
                ForgeNotificationHelper.CHANNEL_FASTING
            } else {
                ForgeNotificationHelper.CHANNEL_REMINDERS
            }
            val intervalDays = if (uniqueKey == "weekly_report") 7L else 1L

            val request = PeriodicWorkRequestBuilder<ForgeReminderWorker>(intervalDays, TimeUnit.DAYS)
                .setInitialDelay(initialDelayMin, TimeUnit.MINUTES)
                .setInputData(
                    workDataOf(
                        KEY_TITLE to title,
                        KEY_MESSAGE to message,
                        KEY_CHANNEL to channel,
                        KEY_ID to uniqueKey.hashCode()
                    )
                )
                .build()

            wm.enqueueUniquePeriodicWork(
                workName,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
        }
    }
}
