package com.example.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters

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

        fun cancelLegacy(context: Context, uniqueKey: String) {
            WorkManager.getInstance(context).cancelUniqueWork("forge_reminder_$uniqueKey")
        }
    }
}
