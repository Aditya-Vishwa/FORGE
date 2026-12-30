package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.NotificationPrefEntity
import com.example.domain.ActivityLevel
import com.example.domain.FitnessGoal
import com.example.domain.ForgeFormatters
import com.example.notifications.ForgeAlarmScheduler
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: ForgeViewModel,
    onOpenEnergyBalance: () -> Unit,
    onOpenStreaks: () -> Unit
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationPrefs.collectAsStateWithLifecycle()
    val localPrivacyOnly by viewModel.localPrivacyOnly.collectAsStateWithLifecycle()
    val exportJson by viewModel.exportJson.collectAsStateWithLifecycle()
    val pendingImportBackup by viewModel.pendingImportBackup.collectAsStateWithLifecycle()

    val saveBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = exportJson
        if (uri != null && json != null) {
            viewModel.saveExportToUri(context, uri, json)
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.loadBackupFromUri(context, uri)
        }
    }

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    var sex by remember(profile.sex) { mutableStateOf(profile.sex) }
    var heightText by remember(profile.heightCm) { mutableStateOf(String.format(Locale.US, "%.0f", profile.heightCm)) }
    var weightText by remember(profile.currentWeightKg) { mutableStateOf(String.format(Locale.US, "%.1f", profile.currentWeightKg)) }
    var targetWeightText by remember(profile.targetWeightKg) { mutableStateOf(String.format(Locale.US, "%.1f", profile.targetWeightKg)) }
    var waistText by remember(profile.waistCm) { mutableStateOf(String.format(Locale.US, "%.1f", profile.waistCm)) }
    var activityLevel by remember(profile.activityLevel) { mutableStateOf(ActivityLevel.fromKey(profile.activityLevel)) }
    var goal by remember(profile.fitnessGoal) { mutableStateOf(FitnessGoal.fromKey(profile.fitnessGoal)) }
    var useMetric by remember(profile.useMetric) { mutableStateOf(profile.useMetric) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var editingReminder by remember { mutableStateOf<NotificationPrefEntity?>(null) }
    var isCreatingReminder by remember { mutableStateOf(false) }

    var hasNotif by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    var canExactAlarm by remember {
        mutableStateOf(ForgeAlarmScheduler.canScheduleExact(context))
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                hasNotif = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                val nowExact = ForgeAlarmScheduler.canScheduleExact(context)
                if (nowExact != canExactAlarm) {
                    canExactAlarm = nowExact
                    if (nowExact) viewModel.rescheduleAllReminders(context)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotif = granted
        if (granted) {
            viewModel.rescheduleAllReminders(context)
        } else {
            viewModel.postMessage("Notifications denied — enable in App Permissions to get alerts.")
        }
    }

    val hasCamera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ForgeTopBar(
                title = "Profile & Settings",
                subtitle = "Targets, reminders, units & data control"
            )
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(
                    title = "Athlete Profile",
                    actionLabel = "BMR/TDEE",
                    onActionClick = onOpenEnergyBalance
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("profile_name_input"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ageText, onValueChange = { ageText = it }, label = { Text("Age") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = heightText, onValueChange = { heightText = it }, label = { Text("Height (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Weight (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = targetWeightText, onValueChange = { targetWeightText = it }, label = { Text("Target (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = waistText, onValueChange = { waistText = it }, label = { Text("Waist (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Text("SEX", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { option ->
                        val sel = sex.equals(option, ignoreCase = true)
                        Surface(
                            color = if (sel) ForgeRed else ForgeSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { sex = option }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(option.uppercase(), style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("PREFERRED UNITS", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "Metric (kg / km)", false to "Imperial (lb / mi)").forEach { (metric, label) ->
                        val sel = useMetric == metric
                        Surface(
                            color = if (sel) ForgeRed else ForgeSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { useMetric = metric }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = ForgeWhite)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("ACTIVITY LEVEL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(4.dp))
                ActivityLevel.entries.forEach { lvl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable {
                                activityLevel = lvl
                                viewModel.applyActivityLevelImmediately(lvl)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = activityLevel == lvl,
                            onClick = {
                                activityLevel = lvl
                                viewModel.applyActivityLevelImmediately(lvl)
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = ForgeRed)
                        )
                        Text(lvl.label, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("FITNESS GOAL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(4.dp))
                FitnessGoal.entries.forEach { g ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clickable {
                                goal = g
                                viewModel.applyFitnessGoalImmediately(g)
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = goal == g,
                            onClick = {
                                goal = g
                                viewModel.applyFitnessGoalImmediately(g)
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = ForgeRed)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(g.label, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
                            Text(
                                com.example.domain.TrainingCoachEngine.goalProfile(g).mainFocus,
                                style = MaterialTheme.typography.bodySmall,
                                color = ForgeGrey
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                ForgePrimaryButton(
                    text = "Save Profile",
                    icon = Icons.Default.Save,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_profile_button",
                    onClick = {
                        viewModel.saveProfile(
                            profile.copy(
                                name = name.trim().ifBlank { "Athlete" },
                                age = (ageText.toIntOrNull() ?: profile.age).coerceIn(13, 100),
                                sex = sex,
                                heightCm = (heightText.toDoubleOrNull()?.takeIf { it.isFinite() } ?: profile.heightCm).coerceIn(100.0, 250.0),
                                currentWeightKg = (weightText.toDoubleOrNull()?.takeIf { it.isFinite() } ?: profile.currentWeightKg).coerceIn(30.0, 250.0),
                                targetWeightKg = (targetWeightText.toDoubleOrNull()?.takeIf { it.isFinite() } ?: profile.targetWeightKg).coerceIn(30.0, 250.0),
                                waistCm = (waistText.toDoubleOrNull()?.takeIf { it.isFinite() } ?: profile.waistCm).coerceIn(40.0, 200.0),
                                activityLevel = activityLevel.key,
                                fitnessGoal = goal.key,
                                currentTrainingPlan = com.example.domain.TrainingCoachEngine.goalProfile(goal).recommendedSplit,
                                useMetric = useMetric,
                                profileConfigured = true
                            )
                        )
                    }
                )
            }
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenStreaks) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, null, tint = ForgeRed)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("STREAK RULES & ACHIEVEMENTS", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                            Text("Define completed day & rest day protection", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = ForgeGrey)
                }
            }
        }

        item {
            ForgeSectionHeader(
                title = "Notifications & Reminders",
                subtitle = "Exact AlarmManager scheduling · Tap any reminder to customize",
                actionLabel = "+ New",
                onActionClick = {
                    isCreatingReminder = true
                    editingReminder = NotificationPrefEntity(
                        key = "custom_${System.currentTimeMillis()}",
                        title = "Custom Reminder",
                        description = "Stay locked in on your goal.",
                        enabled = true,
                        hour = 9,
                        minute = 0
                    )
                }
            )
        }

        if (!hasNotif || !canExactAlarm) {
            item {
                ForgeCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ForgeRedContainer,
                    borderColor = ForgeWarningColor
                ) {
                    if (!hasNotif && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Text(
                            "Notification permission is off — reminders cannot appear until allowed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeWhite
                        )
                        Spacer(Modifier.height(8.dp))
                        ForgePrimaryButton(
                            text = "Allow Notifications",
                            icon = Icons.Default.NotificationsActive,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                        )
                    }
                    if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (!hasNotif) Spacer(Modifier.height(10.dp))
                        Text(
                            "Exact alarms are restricted — Android may delay reminders unless enabled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeWhite
                        )
                        Spacer(Modifier.height(8.dp))
                        ForgeOutlinedButton(
                            text = "Enable Exact Alarms",
                            icon = Icons.Default.Alarm,
                            borderColor = ForgeWarningColor,
                            contentColor = ForgeWarningColor,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                runCatching { context.startActivity(intent) }
                                    .onFailure { viewModel.postMessage("Could not open alarm settings on this device.") }
                            }
                        )
                    }
                }
            }
        }

        items(notifications, key = { it.key }) { pref ->
            val timeStr = String.format(Locale.US, "%02d:%02d", pref.hour, pref.minute)
            val daysStr = ForgeAlarmScheduler.formatDaysSummary(pref.daysMask)
            ForgeCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reminder_card_${pref.key}"),
                onClick = {
                    isCreatingReminder = false
                    editingReminder = pref
                },
                borderColor = if (pref.enabled) ForgeBorderStrong else ForgeBorder,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = pref.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (pref.enabled) ForgeWhite else ForgeGrey
                            )
                            if (pref.highPriority) {
                                Spacer(Modifier.width(6.dp))
                                ForgeBadgePill("HIGH", ForgeRed)
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = pref.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeGrey,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$timeStr · $daysStr",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (pref.enabled) ForgeRedBright else ForgeGreyDim
                            )
                            if (!pref.soundEnabled && !pref.vibrate) {
                                Text("SILENT", style = MaterialTheme.typography.labelSmall, color = ForgeGreyDim)
                            } else if (!pref.soundEnabled) {
                                Text("VIBRATE", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            isCreatingReminder = false
                            editingReminder = pref
                        }
                    ) {
                        Icon(Icons.Default.Edit, "Customize ${pref.title}", tint = ForgeGrey)
                    }
                    Switch(
                        checked = pref.enabled,
                        onCheckedChange = { checked ->
                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            viewModel.updateNotificationPref(context, pref.copy(enabled = checked))
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = ForgeWhite, checkedTrackColor = ForgeRed)
                    )
                }
            }
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(title = "Privacy & Permissions")
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Offline-First Local Storage", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                        Text("All logs stay inside local Room database on device", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                    }
                    Switch(
                        checked = localPrivacyOnly,
                        onCheckedChange = { viewModel.setLocalPrivacyOnly(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = ForgeWhite, checkedTrackColor = ForgeRed)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Location GPS: ${if (hasLocation) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall, color = if (hasLocation) ForgeSuccessColor else ForgeGrey)
                Text("Camera (Scanner): ${if (hasCamera) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall, color = if (hasCamera) ForgeSuccessColor else ForgeGrey)
                Text("Notifications: ${if (hasNotif) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall, color = if (hasNotif) ForgeSuccessColor else ForgeGrey)
                Spacer(Modifier.height(10.dp))
                ForgeOutlinedButton(
                    text = "Open App Permissions",
                    icon = Icons.Default.Security,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        runCatching { context.startActivity(intent) }
                            .onFailure { viewModel.postMessage("Could not open app settings on this device.") }
                    }
                )
            }
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(title = "Data Backup & Reset")
                Spacer(Modifier.height(10.dp))
                ForgePrimaryButton(
                    text = "Export Backup (JSON)",
                    icon = Icons.Default.Download,
                    modifier = Modifier.fillMaxWidth().testTag("export_backup_button"),
                    onClick = { viewModel.generateExportBackup() }
                )
                Spacer(Modifier.height(10.dp))
                ForgeOutlinedButton(
                    text = "Import Backup (JSON)",
                    icon = Icons.Default.Upload,
                    modifier = Modifier.fillMaxWidth().testTag("import_backup_button"),
                    onClick = {
                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                    }
                )
                Spacer(Modifier.height(10.dp))
                ForgeOutlinedButton(
                    text = "Reset All Progress",
                    icon = Icons.Default.DeleteForever,
                    borderColor = ForgeRed,
                    contentColor = ForgeRedBright,
                    modifier = Modifier.fillMaxWidth().testTag("reset_progress_button"),
                    onClick = { showResetConfirm = true }
                )
            }
        }
    }

    exportJson?.let { json ->
        AlertDialog(
            onDismissRequest = { viewModel.clearExportPreview() },
            containerColor = ForgeCharcoal,
            title = { Text("FORGE BACKUP JSON", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Text(
                    text = "Save as a .json file so you can restore it anytime later.\n\n" +
                        json.take(1000) + if (json.length > 1000) "\n..." else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeGrey
                )
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "application/json"
                            putExtra(Intent.EXTRA_SUBJECT, "FORGE Backup ${ForgeFormatters.todayKey()}")
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(share, "Share FORGE Backup"))
                        }.onFailure {
                            viewModel.postMessage("No app available to share backup file.")
                        }
                        viewModel.clearExportPreview()
                    }) { Text("SHARE", color = ForgeGrey, style = MaterialTheme.typography.labelLarge) }
                    TextButton(onClick = {
                        saveBackupLauncher.launch("forge-backup-${ForgeFormatters.todayKey()}.json")
                    }) { Text("SAVE FILE", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearExportPreview() }) { Text("CLOSE", color = ForgeGrey) }
            }
        )
    }

    pendingImportBackup?.let { preview ->
        AlertDialog(
            onDismissRequest = { viewModel.clearPendingImport() },
            containerColor = ForgeCharcoal,
            title = { Text("RESTORE BACKUP?", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                val summary = buildString {
                    appendLine("Backup version: v${preview.backupVersion}")
                    appendLine("Profile: ${if (preview.hasProfile) "Included" else "Not included"}")
                    appendLine("Workouts: ${preview.workoutCount}")
                    appendLine("Meals: ${preview.mealCount}")
                    appendLine("Body measurements: ${preview.measurementCount}")
                    if (preview.backupVersion >= 2) {
                        appendLine("Water entries: ${preview.waterCount}")
                        appendLine("Fasting sessions: ${preview.fastingCount}")
                        appendLine("Diet plans: ${preview.dietPlanCount}")
                        appendLine("Custom foods: ${preview.customFoodCount}")
                        appendLine("Challenge tasks: ${preview.taskCount}")
                    }
                    appendLine()
                    append("Matching sections currently on this device will be replaced.")
                }
                Text(summary, style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.confirmBackupImport(context) },
                    modifier = Modifier.testTag("confirm_restore_backup_button")
                ) { Text("RESTORE", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearPendingImport() }) { Text("CANCEL", color = ForgeGrey) }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ForgeCharcoal,
            title = { Text("RESET ALL PROGRESS?", style = MaterialTheme.typography.headlineSmall, color = ForgeRedBright) },
            text = { Text("This deletes all recorded workouts, meal logs, fasting history, water entries, body measurements, and resets tasks and achievements.", style = MaterialTheme.typography.bodySmall, color = ForgeGrey) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAllProgress()
                    showResetConfirm = false
                }) { Text("RESET", color = ForgeRedBright, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("CANCEL", color = ForgeGrey) }
            }
        )
    }

    editingReminder?.let { reminder ->
        ReminderCustomizeDialog(
            initial = reminder,
            isNew = isCreatingReminder,
            onDismiss = { editingReminder = null },
            onTestNow = { preview ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.sendTestNotification(context, preview)
                }
            },
            onDelete = if (!isCreatingReminder && reminder.key.startsWith("custom_")) {
                {
                    viewModel.deleteNotificationPref(context, reminder)
                    editingReminder = null
                }
            } else null,
            onSave = { updated ->
                if (updated.enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                viewModel.updateNotificationPref(context, updated)
                editingReminder = null
            }
        )
    }
}
