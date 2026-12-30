package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.local.NotificationPrefEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val TAG = "ForgeAlarmScheduler"

object ForgeAlarmScheduler {

    const val EXTRA_KEY = "extra_reminder_key"
    const val EXTRA_TITLE = "extra_reminder_title"
    const val EXTRA_MESSAGE = "extra_reminder_message"
    const val EXTRA_HOUR = "extra_reminder_hour"
    const val EXTRA_MINUTE = "extra_reminder_minute"
    const val EXTRA_DAYS_MASK = "extra_reminder_days_mask"
    const val EXTRA_VIBRATE = "extra_reminder_vibrate"
    const val EXTRA_SOUND = "extra_reminder_sound"
    const val EXTRA_HIGH_PRIORITY = "extra_reminder_high_priority"

    // Bitmask order: bit 0 = Sun, bit 1 = Mon, ..., bit 6 = Sat (matches Calendar.DAY_OF_WEEK - 1)
    const val ALL_DAYS_MASK = 0b1111111

    fun dayBit(calendarDayOfWeek: Int): Int = 1 shl (calendarDayOfWeek - Calendar.SUNDAY)

    fun isDayEnabled(mask: Int, calendarDayOfWeek: Int): Boolean =
        (mask and dayBit(calendarDayOfWeek)) != 0

    fun formatDaysSummary(mask: Int): String {
        if (mask == 0) return "No days"
        if (mask == ALL_DAYS_MASK) return "Daily"
        val weekdays = dayBit(Calendar.MONDAY) or dayBit(Calendar.TUESDAY) or
            dayBit(Calendar.WEDNESDAY) or dayBit(Calendar.THURSDAY) or dayBit(Calendar.FRIDAY)
        val weekends = dayBit(Calendar.SATURDAY) or dayBit(Calendar.SUNDAY)
        if (mask == weekdays) return "Weekdays"
        if (mask == weekends) return "Weekends"
        val ordered = listOf(
            Calendar.MONDAY to "Mon",
            Calendar.TUESDAY to "Tue",
            Calendar.WEDNESDAY to "Wed",
            Calendar.THURSDAY to "Thu",
            Calendar.FRIDAY to "Fri",
            Calendar.SATURDAY to "Sat",
            Calendar.SUNDAY to "Sun"
        )
        return ordered.filter { isDayEnabled(mask, it.first) }.joinToString(", ") { it.second }
    }

    fun computeNextTriggerMillis(
        hour: Int,
        minute: Int,
        daysMask: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long? {
        if (daysMask == 0) return null
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        for (offsetDays in 0..7) {
            val candidate = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, offsetDays)
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (candidate.timeInMillis <= now.timeInMillis + 1500L) continue
            if (isDayEnabled(daysMask, candidate.get(Calendar.DAY_OF_WEEK))) {
                return candidate.timeInMillis
            }
        }
        return null
    }

    fun canScheduleExact(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun buildPendingIntent(context: Context, pref: NotificationPrefEntity): PendingIntent {
        val intent = Intent(context, ForgeAlarmReceiver::class.java).apply {
            action = "com.example.forge.REMINDER_${pref.key}"
            putExtra(EXTRA_KEY, pref.key)
            putExtra(EXTRA_TITLE, pref.title)
            putExtra(EXTRA_MESSAGE, pref.description)
            putExtra(EXTRA_HOUR, pref.hour)
            putExtra(EXTRA_MINUTE, pref.minute)
            putExtra(EXTRA_DAYS_MASK, pref.daysMask)
            putExtra(EXTRA_VIBRATE, pref.vibrate)
            putExtra(EXTRA_SOUND, pref.soundEnabled)
            putExtra(EXTRA_HIGH_PRIORITY, pref.highPriority)
        }
        return PendingIntent.getBroadcast(
            context,
            pref.key.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Schedules the reminder using AlarmManager (exact when allowed, otherwise idle-safe inexact).
     * Returns a user-facing string describing the next scheduled time, or null if disabled.
     */
    fun scheduleReminder(context: Context, pref: NotificationPrefEntity): String? {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, pref)

        if (!pref.enabled || pref.daysMask == 0) {
            alarmManager.cancel(pendingIntent)
            // Also cancel any legacy WorkManager job for this key
            ForgeReminderWorker.cancelLegacy(context, pref.key)
            return null
        }

        // Cancel any legacy WorkManager job so reminders never fire twice
        ForgeReminderWorker.cancelLegacy(context, pref.key)

        val triggerAt = computeNextTriggerMillis(pref.hour, pref.minute, pref.daysMask) ?: return null
        val exactAllowed = canScheduleExact(context)

        try {
            if (exactAllowed) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            }
            val fmt = SimpleDateFormat("EEE h:mm a", Locale.US)
            val modeLabel = if (exactAllowed) "exact" else "approx"
            Log.d(TAG, "Scheduled ${pref.key} for ${fmt.format(Date(triggerAt))} ($modeLabel)")
            return "${fmt.format(Date(triggerAt))}"
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm denied, falling back to setAndAllowWhileIdle", e)
            return try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                val fmt = SimpleDateFormat("EEE h:mm a", Locale.US)
                "${fmt.format(Date(triggerAt))}"
            } catch (fallbackError: Exception) {
                Log.w(TAG, "Fallback alarm scheduling failed for ${pref.key}", fallbackError)
                null
            }
        }
    }

    fun cancelReminder(context: Context, key: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ForgeAlarmReceiver::class.java).apply {
            action = "com.example.forge.REMINDER_$key"
        }
        val pi = PendingIntent.getBroadcast(
            context,
            key.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
        ForgeReminderWorker.cancelLegacy(context, key)
    }

    fun scheduleAll(context: Context, prefs: List<NotificationPrefEntity>) {
        prefs.forEach { scheduleReminder(context, it) }
    }

    const val EXTRA_IS_TASK = "extra_is_challenge_task"
    const val EXTRA_TASK_ID = "extra_challenge_task_id"

    /**
     * Parses HH:mm (24-hour) or h:mm AM/PM into (hour24, minute). Returns null if blank/invalid.
     */
    fun parseTimeHHmm(raw: String): Pair<Int, Int>? {
        val cleaned = raw.trim().uppercase(Locale.US)
        if (cleaned.isEmpty()) return null
        val isPm = cleaned.endsWith("PM")
        val isAm = cleaned.endsWith("AM")
        val digitsOnly = cleaned.removeSuffix("PM").removeSuffix("AM").trim()
        val parts = digitsOnly.split(":")
        if (parts.size != 2) return null
        val hRaw = parts[0].trim().toIntOrNull() ?: return null
        val mRaw = parts[1].trim().toIntOrNull() ?: return null
        if (mRaw !in 0..59) return null
        val h24 = when {
            isPm -> if (hRaw in 1..11) hRaw + 12 else if (hRaw == 12) 12 else return null
            isAm -> if (hRaw == 12) 0 else if (hRaw in 1..11) hRaw else return null
            else -> if (hRaw in 0..23) hRaw else return null
        }
        return h24 to mRaw
    }

    private fun taskDaysMask(frequency: String): Int = when (frequency.trim().lowercase(Locale.US)) {
        "weekdays" -> dayBit(Calendar.MONDAY) or dayBit(Calendar.TUESDAY) or
            dayBit(Calendar.WEDNESDAY) or dayBit(Calendar.THURSDAY) or dayBit(Calendar.FRIDAY)
        "weekends" -> dayBit(Calendar.SATURDAY) or dayBit(Calendar.SUNDAY)
        else -> ALL_DAYS_MASK
    }

    private fun taskRequestCode(taskId: Int): Int = 100_000 + taskId

    private fun buildTaskPendingIntent(
        context: Context,
        task: com.example.data.local.DailyChallengeTaskEntity,
        hour: Int,
        minute: Int
    ): PendingIntent {
        val intent = Intent(context, ForgeAlarmReceiver::class.java).apply {
            action = "com.example.forge.TASK_REMINDER_${task.id}"
            putExtra(EXTRA_IS_TASK, true)
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_KEY, "task_${task.id}")
            putExtra(EXTRA_TITLE, "Day ${task.dayNumber} Challenge")
            putExtra(EXTRA_MESSAGE, task.title)
            putExtra(EXTRA_HOUR, hour)
            putExtra(EXTRA_MINUTE, minute)
            putExtra(EXTRA_DAYS_MASK, taskDaysMask(task.frequency))
            putExtra(EXTRA_VIBRATE, true)
            putExtra(EXTRA_SOUND, true)
            putExtra(EXTRA_HIGH_PRIORITY, true)
        }
        return PendingIntent.getBroadcast(
            context,
            taskRequestCode(task.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleTaskReminder(
        context: Context,
        task: com.example.data.local.DailyChallengeTaskEntity
    ): String? {
        if (task.id <= 0) return null
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val parsed = parseTimeHHmm(task.reminderTime)
        val isOneTimeDone = task.frequency.equals("Once", ignoreCase = true) && task.isCompleted
        if (parsed == null || isOneTimeDone) {
            cancelTaskReminder(context, task.id)
            return null
        }

        val (hour, minute) = parsed
        val mask = taskDaysMask(task.frequency)
        val triggerAt = computeNextTriggerMillis(hour, minute, mask) ?: return null
        val pendingIntent = buildTaskPendingIntent(context, task, hour, minute)
        val exactAllowed = canScheduleExact(context)

        try {
            if (exactAllowed) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            }
            val fmt = SimpleDateFormat("EEE h:mm a", Locale.US)
            Log.d(TAG, "Scheduled task #${task.id} (${task.title}) for ${fmt.format(Date(triggerAt))}")
            return fmt.format(Date(triggerAt))
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm denied for task #${task.id}, using fallback", e)
            return try {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                val fmt = SimpleDateFormat("EEE h:mm a", Locale.US)
                fmt.format(Date(triggerAt))
            } catch (fallbackError: Exception) {
                Log.w(TAG, "Fallback alarm scheduling failed for task #${task.id}", fallbackError)
                null
            }
        }
    }

    fun cancelTaskReminder(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ForgeAlarmReceiver::class.java).apply {
            action = "com.example.forge.TASK_REMINDER_$taskId"
        }
        val pi = PendingIntent.getBroadcast(
            context,
            taskRequestCode(taskId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    fun scheduleAllTaskReminders(
        context: Context,
        tasks: List<com.example.data.local.DailyChallengeTaskEntity>
    ) {
        tasks.forEach { if (it.reminderTime.isNotBlank()) scheduleTaskReminder(context, it) }
    }
}
