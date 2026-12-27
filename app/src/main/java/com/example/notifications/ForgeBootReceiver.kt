package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.data.local.ForgeDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private const val TAG = "ForgeBootReceiver"

class ForgeBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    ForgeNotificationHelper.createChannels(context)
                    val dao = ForgeDatabase.getInstance(context).forgeDao()
                    val allPrefs = dao.observeNotificationPrefs().first()
                    ForgeAlarmScheduler.scheduleAll(context, allPrefs)
                    val allTasks = dao.observeAllChallengeTasks().first()
                    ForgeAlarmScheduler.scheduleAllTaskReminders(context, allTasks)
                    Log.d(
                        TAG,
                        "Rescheduled ${allPrefs.count { it.enabled }} reminders & ${allTasks.count { it.reminderTime.isNotBlank() }} task alarms after $action"
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Failed rescheduling reminders on $action", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
