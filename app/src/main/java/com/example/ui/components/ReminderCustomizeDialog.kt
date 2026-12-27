package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.NotificationPrefEntity
import com.example.notifications.ForgeAlarmScheduler
import com.example.ui.theme.*
import java.util.Calendar
import java.util.Locale

private val DAY_OPTIONS = listOf(
    Calendar.MONDAY to "M",
    Calendar.TUESDAY to "T",
    Calendar.WEDNESDAY to "W",
    Calendar.THURSDAY to "T",
    Calendar.FRIDAY to "F",
    Calendar.SATURDAY to "S",
    Calendar.SUNDAY to "S",
)

@Composable
fun ReminderCustomizeDialog(
    initial: NotificationPrefEntity,
    isNew: Boolean = false,
    onDismiss: () -> Unit,
    onTestNow: (NotificationPrefEntity) -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (NotificationPrefEntity) -> Unit
) {
    var title by remember(initial.key) { mutableStateOf(initial.title) }
    var message by remember(initial.key) { mutableStateOf(initial.description) }
    var hour by remember(initial.key) { mutableIntStateOf(initial.hour) }
    var minute by remember(initial.key) { mutableIntStateOf(initial.minute) }
    var daysMask by remember(initial.key) { mutableIntStateOf(initial.daysMask) }
    var soundEnabled by remember(initial.key) { mutableStateOf(initial.soundEnabled) }
    var vibrate by remember(initial.key) { mutableStateOf(initial.vibrate) }
    var highPriority by remember(initial.key) { mutableStateOf(initial.highPriority) }

    fun buildCurrent(): NotificationPrefEntity = initial.copy(
        title = title.trim().ifBlank { "FORGE Reminder" },
        description = message.trim().ifBlank { "Stay disciplined. Execute today's plan." },
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
        daysMask = daysMask,
        soundEnabled = soundEnabled,
        vibrate = vibrate,
        highPriority = highPriority,
        enabled = if (isNew) true else initial.enabled
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isNew) "NEW REMINDER" else "CUSTOMIZE REMINDER",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ForgeWhite
                )
                if (!isNew && onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.DeleteOutline, "Delete reminder", tint = ForgeRedBright)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notification Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reminder_title_input")
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Notification Message") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("reminder_message_input")
                )

                // Time selector
                Surface(
                    color = ForgeSurfaceElevated,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, ForgeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("REMINDER TIME (24H)", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(onClick = { hour = (hour + 1) % 24 }) {
                                    Icon(Icons.Default.KeyboardArrowUp, "Increase hour", tint = ForgeWhite)
                                }
                                Text(
                                    text = String.format(Locale.US, "%02d", hour),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = ForgeRed
                                )
                                IconButton(onClick = { hour = (hour + 23) % 24 }) {
                                    Icon(Icons.Default.KeyboardArrowDown, "Decrease hour", tint = ForgeWhite)
                                }
                            }
                            Text(":", style = MaterialTheme.typography.displaySmall, color = ForgeWhite)
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(onClick = { minute = (minute + 5) % 60 }) {
                                    Icon(Icons.Default.KeyboardArrowUp, "Increase minute", tint = ForgeWhite)
                                }
                                Text(
                                    text = String.format(Locale.US, "%02d", minute),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = ForgeWhite
                                )
                                IconButton(onClick = { minute = (minute + 55) % 60 }) {
                                    Icon(Icons.Default.KeyboardArrowDown, "Decrease minute", tint = ForgeWhite)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(-1 to "-1 min", 1 to "+1 min").forEach { (delta, lbl) ->
                                OutlinedButton(
                                    onClick = {
                                        val total = (hour * 60 + minute + delta + 1440) % 1440
                                        hour = total / 60
                                        minute = total % 60
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                                }
                            }
                        }
                    }
                }

                // Repeat days
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("REPEAT DAYS", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                        Text(
                            ForgeAlarmScheduler.formatDaysSummary(daysMask),
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeRedBright
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        DAY_OPTIONS.forEach { (calDay, label) ->
                            val bit = ForgeAlarmScheduler.dayBit(calDay)
                            val active = (daysMask and bit) != 0
                            Surface(
                                color = if (active) ForgeRed else ForgeSurfaceElevated,
                                shape = MaterialTheme.shapes.extraSmall,
                                border = BorderStroke(1.dp, if (active) ForgeRed else ForgeBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        daysMask = if (active) daysMask and bit.inv() else daysMask or bit
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) ForgeWhite else ForgeGrey,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Alert style toggles
                ToggleOptionRow(
                    title = "Sound",
                    subtitle = "Play notification chime",
                    checked = soundEnabled,
                    onCheckedChange = { soundEnabled = it }
                )
                ToggleOptionRow(
                    title = "Vibration",
                    subtitle = "Vibrate when reminder triggers",
                    checked = vibrate,
                    onCheckedChange = { vibrate = it }
                )
                ToggleOptionRow(
                    title = "High Priority Alert",
                    subtitle = "Show heads-up banner over other apps",
                    checked = highPriority,
                    onCheckedChange = { highPriority = it }
                )

                ForgeOutlinedButton(
                    text = "Send Test Notification",
                    icon = Icons.Default.NotificationsActive,
                    borderColor = ForgeRed,
                    contentColor = ForgeRedBright,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onTestNow(buildCurrent()) }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(buildCurrent()) },
                modifier = Modifier.testTag("save_reminder_button")
            ) {
                Text("SAVE & SCHEDULE", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = ForgeGrey)
            }
        }
    )
}

@Composable
private fun ToggleOptionRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ForgeWhite, checkedTrackColor = ForgeRed)
        )
    }
}
