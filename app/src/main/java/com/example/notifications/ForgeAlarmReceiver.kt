package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.local.ForgeDatabase
import com.example.data.local.NotificationPrefEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val TAG = "ForgeAlarmReceiver"

class ForgeAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val key = intent.getStringExtra(ForgeAlarmScheduler.EXTRA_KEY) ?: return
        val fallbackTitle = intent.getStringExtra(ForgeAlarmScheduler.EXTRA_TITLE) ?: "FORGE Reminder"
        val fallbackMsg = intent.getStringExtra(ForgeAlarmScheduler.EXTRA_MESSAGE) ?: "Execute today's plan."
        val fallbackHour = intent.getIntExtra(ForgeAlarmScheduler.EXTRA_HOUR, 8)
        val fallbackMinute = intent.getIntExtra(ForgeAlarmScheduler.EXTRA_MINUTE, 0)
        val fallbackDaysMask = intent.getIntExtra(ForgeAlarmScheduler.EXTRA_DAYS_MASK, ForgeAlarmScheduler.ALL_DAYS_MASK)
        val fallbackVibrate = intent.getBooleanExtra(ForgeAlarmScheduler.EXTRA_VIBRATE, true)
        val fallbackSound = intent.getBooleanExtra(ForgeAlarmScheduler.EXTRA_SOUND, true)
        val fallbackHighPriority = intent.getBooleanExtra(ForgeAlarmScheduler.EXTRA_HIGH_PRIORITY, false)

        val isTask = intent.getBooleanExtra(ForgeAlarmScheduler.EXTRA_IS_TASK, false)
        val taskId = intent.getIntExtra(ForgeAlarmScheduler.EXTRA_TASK_ID, -1)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ForgeNotificationHelper.createChannels(context)
                val dao = ForgeDatabase.getInstance(context).forgeDao()

                if (isTask && taskId > 0) {
                    val task = dao.getChallengeTaskById(taskId)
                    if (task != null && task.reminderTime.isNotBlank()) {
                        val notifModel = NotificationPrefEntity(
                            key = "task_${task.id}",
                            title = "FORGE · Day ${task.dayNumber} Challenge",
                            description = task.title,
                            enabled = true,
                            hour = fallbackHour,
                            minute = fallbackMinute,
                            daysMask = fallbackDaysMask,
                            vibrate = true,
                            soundEnabled = true,
                            highPriority = true
                        )
                        val isOneTimeDone = task.frequency.equals("Once", ignoreCase = true) && task.isCompleted
                        if (!isOneTimeDone) {
                            ForgeNotificationHelper.showCustomReminder(context, notifModel)
                            if (!task.frequency.equals("Once", ignoreCase = true)) {
                                ForgeAlarmScheduler.scheduleTaskReminder(context, task)
                            }
                        }
                    }
                    return@launch
                }

                val latest = dao.getNotificationPrefByKey(key) ?: NotificationPrefEntity(
                    key = key,
                    title = fallbackTitle,
                    description = fallbackMsg,
                    enabled = true,
                    hour = fallbackHour,
                    minute = fallbackMinute,
                    daysMask = fallbackDaysMask,
                    vibrate = fallbackVibrate,
                    soundEnabled = fallbackSound,
                    highPriority = fallbackHighPriority
                )

                if (latest.enabled) {
                    ForgeNotificationHelper.showCustomReminder(context, latest)
                    // Chain the next occurrence
                    ForgeAlarmScheduler.scheduleReminder(context, latest)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed handling reminder alarm for $key", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
