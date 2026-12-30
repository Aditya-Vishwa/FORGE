package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DailyChallengeTaskEntity
import com.example.notifications.ForgeAlarmScheduler
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import java.util.Locale

@Composable
fun ChallengesScreen(
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tasks by viewModel.challengeTasks.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedChallengeDay.collectAsStateWithLifecycle()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DailyChallengeTaskEntity?>(null) }
    var showCreateChallengeDialog by remember { mutableStateOf(false) }

    var hasNotif by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    var canExactAlarm by remember {
        mutableStateOf(ForgeAlarmScheduler.canScheduleExact(context))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotif = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                val nowExact = ForgeAlarmScheduler.canScheduleExact(context)
                if (nowExact != canExactAlarm) {
                    canExactAlarm = nowExact
                    if (nowExact) viewModel.rescheduleAllTaskReminders(context)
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
            viewModel.rescheduleAllTaskReminders(context)
            viewModel.postMessage("Notifications enabled — task reminders scheduled")
        } else {
            viewModel.postMessage("Notifications denied — enable in App Permissions for task alerts")
        }
    }

    val availableDays = remember(tasks) {
        tasks.map { it.dayNumber }.distinct().sorted().ifEmpty { listOf(0, 1, 2, 3) }
    }
    val dayTasks = remember(tasks, selectedDay) {
        tasks.filter { it.dayNumber == selectedDay }.sortedWith(compareBy({ it.sortOrder }, { it.id }))
    }
    val localOrder = remember { mutableStateListOf<DailyChallengeTaskEntity>() }
    var draggingTaskId by remember { mutableStateOf<Int?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    var itemHeightPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val itemSpacingPx = with(density) { 12.dp.toPx() }
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(dayTasks) {
        if (draggingTaskId == null) {
            localOrder.clear()
            localOrder.addAll(dayTasks)
        }
    }

    val doneCount = dayTasks.count { it.isCompleted }
    val pct = if (dayTasks.isNotEmpty()) (doneCount * 100) / dayTasks.size else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ForgeTopBar(
                title = "Daily Challenges",
                subtitle = "Day $selectedDay Protocol · Drag handle to reorder",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showCreateChallengeDialog = true }) {
                        Icon(Icons.Default.Flag, "New multi-day challenge", tint = ForgeRed)
                    }
                    IconButton(onClick = { showAddTaskDialog = true }) {
                        Icon(Icons.Default.Add, "Add task", tint = ForgeWhite)
                    }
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
                            "Allow notifications so your Daily Challenge task reminders pop up at your scheduled time.",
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
                            "Enable Exact Alarms so task reminders trigger right on the minute.",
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

        // Day selector strip
        item {
            val dayScrollState = rememberScrollState()
            val selectedIndex = availableDays.indexOf(selectedDay).coerceAtLeast(0)
            LaunchedEffect(selectedIndex, availableDays.size) {
                if (selectedIndex > 2) {
                    dayScrollState.animateScrollTo(dayScrollState.maxValue)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(dayScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                availableDays.forEach { day ->
                    val sel = day == selectedDay
                    Surface(
                        color = if (sel) ForgeRed else ForgeCharcoal,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable { viewModel.setSelectedChallengeDay(day) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                            Text(if (day == 0) "DAY 0 PREP" else "DAY $day", style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                        }
                    }
                }
                Surface(
                    color = ForgeRedContainer,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, ForgeDarkRed),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable {
                            val nextDay = (availableDays.maxOrNull() ?: 3) + 1
                            viewModel.generateNextDay(nextDay)
                        }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text("+ NEXT DAY", style = MaterialTheme.typography.labelLarge, color = ForgeRedBright)
                    }
                }
            }
        }

        // Completion ring
        item {
            ForgeCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (selectedDay) {
                                0 -> "DAY 0 — PREPARATION"
                                1 -> "DAY 1 — START"
                                2 -> "DAY 2 — CONSISTENCY"
                                else -> "DAY $selectedDay — EXECUTION"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = ForgeWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("$doneCount of ${dayTasks.size} tasks completed", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                    }
                    ForgeProgressRing(progress = pct / 100f, centerValue = "$pct%", centerLabel = "DONE", size = 84.dp, strokeWidth = 7.dp)
                }
            }
        }

        itemsIndexed(localOrder, key = { _, t -> t.id }) { _, task ->
            val isDragging = draggingTaskId == task.id
            val cardModifier = Modifier
                .fillMaxWidth()
                .testTag("challenge_task_${task.id}")
                .onSizeChanged { size ->
                    if (size.height > 0 && itemHeightPx <= 0f) {
                        itemHeightPx = size.height.toFloat()
                    }
                }
                .zIndex(if (isDragging) 10f else 0f)
                .graphicsLayer {
                    translationY = if (isDragging) dragOffsetY else 0f
                    scaleX = if (isDragging) 1.02f else 1f
                    scaleY = if (isDragging) 1.02f else 1f
                }

            ForgeCard(
                modifier = cardModifier,
                onClick = { if (draggingTaskId == null) editingTask = task },
                borderColor = when {
                    isDragging -> ForgeRed
                    task.isCompleted -> ForgeDarkRed
                    else -> ForgeBorder
                },
                containerColor = if (isDragging) ForgeSurfaceElevated else ForgeCharcoal,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(width = 40.dp, height = 48.dp)
                            .testTag("drag_handle_${task.id}")
                            .pointerInput(task.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        draggingTaskId = task.id
                                        dragOffsetY = 0f
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY += dragAmount.y
                                        val step = (if (itemHeightPx > 0f) itemHeightPx else 180f) + itemSpacingPx
                                        val currentIdx = localOrder.indexOfFirst { it.id == task.id }
                                        if (currentIdx != -1) {
                                            if (dragOffsetY > step * 0.55f && currentIdx < localOrder.lastIndex) {
                                                val moved = localOrder.removeAt(currentIdx)
                                                localOrder.add(currentIdx + 1, moved)
                                                dragOffsetY -= step
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            } else if (dragOffsetY < -step * 0.55f && currentIdx > 0) {
                                                val moved = localOrder.removeAt(currentIdx)
                                                localOrder.add(currentIdx - 1, moved)
                                                dragOffsetY += step
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        val finalOrder = localOrder.toList()
                                        draggingTaskId = null
                                        dragOffsetY = 0f
                                        viewModel.reorderChallengeTasks(finalOrder)
                                    },
                                    onDragCancel = {
                                        draggingTaskId = null
                                        dragOffsetY = 0f
                                        localOrder.clear()
                                        localOrder.addAll(dayTasks)
                                    }
                                )
                            }
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragIndicator,
                            contentDescription = "Drag to reorder task",
                            tint = if (isDragging) ForgeRed else ForgeGreyDim,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { viewModel.toggleChallengeTask(task) },
                        colors = CheckboxDefaults.colors(checkedColor = ForgeRed, uncheckedColor = ForgeGrey)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (task.isCompleted) ForgeGrey else ForgeWhite,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (task.reminderTime.isNotBlank()) {
                                Icon(
                                    Icons.Default.NotificationsActive,
                                    contentDescription = "Reminder set",
                                    tint = ForgeRedBright,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${task.reminderTime} · ${task.frequency}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeRedBright
                                )
                            } else {
                                Text(
                                    text = "${task.frequency} · Tap to set reminder",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeGreyDim
                                )
                            }
                        }
                    }
                    IconButton(onClick = { editingTask = task }) {
                        Icon(
                            imageVector = if (task.reminderTime.isNotBlank()) Icons.Default.Alarm else Icons.Default.Edit,
                            contentDescription = "Edit task & reminder",
                            tint = if (task.reminderTime.isNotBlank()) ForgeRedBright else ForgeGrey
                        )
                    }
                    IconButton(onClick = { viewModel.deleteChallengeTask(context, task) }) {
                        Icon(Icons.Default.DeleteOutline, "Delete task", tint = ForgeGreyDim)
                    }
                }
            }
        }

        item {
            ForgePrimaryButton(
                text = "Add Task to Day $selectedDay",
                icon = Icons.Default.Add,
                modifier = Modifier.fillMaxWidth(),
                testTag = "add_challenge_task_button",
                onClick = { showAddTaskDialog = true }
            )
        }
    }

    if (showAddTaskDialog) {
        ChallengeTaskEditorDialog(
            dialogTitle = "ADD CHALLENGE TASK",
            initialTitle = "",
            initialFrequency = "Daily",
            initialReminderTime = "",
            onDismiss = { showAddTaskDialog = false },
            onTest = { testTitle ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.sendTaskTestNotification(context, selectedDay, testTitle)
                }
            },
            onSave = { title, freq, reminder ->
                if (reminder.isNotBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                viewModel.addChallengeTask(context, selectedDay, title, freq, reminder)
                showAddTaskDialog = false
            }
        )
    }

    editingTask?.let { t ->
        ChallengeTaskEditorDialog(
            dialogTitle = "EDIT TASK & REMINDER",
            initialTitle = t.title,
            initialFrequency = t.frequency,
            initialReminderTime = t.reminderTime,
            onDismiss = { editingTask = null },
            onTest = { testTitle ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.sendTaskTestNotification(context, t.dayNumber, testTitle)
                }
            },
            onSave = { title, freq, reminder ->
                if (reminder.isNotBlank() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                viewModel.updateChallengeTask(
                    context,
                    t.copy(title = title, frequency = freq, reminderTime = reminder)
                )
                editingTask = null
            }
        )
    }

    if (showCreateChallengeDialog) {
        var name by remember { mutableStateOf("FORGE 30-Day Lock-In") }
        var selectedDays by remember { mutableIntStateOf(30) }
        AlertDialog(
            onDismissRequest = { showCreateChallengeDialog = false },
            containerColor = ForgeCharcoal,
            title = { Text("CREATE MULTI-DAY CHALLENGE", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Challenge Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(7, 30, 60, 90).forEach { d ->
                            val sel = d == selectedDays
                            Surface(
                                color = if (sel) ForgeRed else ForgeSurfaceElevated,
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable { selectedDays = d }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${d}D", style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.createChallengePlan(name.ifBlank { "FORGE Challenge" }, selectedDays)
                    showCreateChallengeDialog = false
                }) { Text("CREATE", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = { TextButton(onClick = { showCreateChallengeDialog = false }) { Text("CANCEL", color = ForgeGrey) } }
        )
    }
}

@Composable
private fun ChallengeTaskEditorDialog(
    dialogTitle: String,
    initialTitle: String,
    initialFrequency: String,
    initialReminderTime: String,
    onDismiss: () -> Unit,
    onTest: (String) -> Unit,
    onSave: (title: String, frequency: String, reminderTime: String) -> Unit
) {
    val parsedInitial = remember(initialReminderTime) {
        ForgeAlarmScheduler.parseTimeHHmm(initialReminderTime)
    }
    var title by remember { mutableStateOf(initialTitle) }
    var freq by remember { mutableStateOf(initialFrequency.ifBlank { "Daily" }) }
    var reminderEnabled by remember { mutableStateOf(parsedInitial != null) }
    var hour by remember { mutableIntStateOf(parsedInitial?.first ?: 7) }
    var minute by remember { mutableIntStateOf(parsedInitial?.second ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text(dialogTitle, style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("REPEAT SCHEDULE", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Daily", "Weekdays", "Once").forEach { option ->
                        val sel = freq.equals(option, ignoreCase = true)
                        Surface(
                            color = if (sel) ForgeRed else ForgeSurfaceElevated,
                            shape = MaterialTheme.shapes.extraSmall,
                            border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { freq = option }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(option.uppercase(), style = MaterialTheme.typography.labelSmall, color = ForgeWhite)
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Notification Reminder", style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
                        Text("Notify me with an app alert at set time", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                    }
                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = { reminderEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = ForgeWhite, checkedTrackColor = ForgeRed)
                    )
                }

                if (reminderEnabled) {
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
                            Text("ALARM TIME (24H)", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(onClick = { hour = (hour + 1) % 24 }) {
                                        Icon(Icons.Default.KeyboardArrowUp, "Increase hour", tint = ForgeWhite)
                                    }
                                    Text(String.format(Locale.US, "%02d", hour), style = MaterialTheme.typography.displaySmall, color = ForgeRed)
                                    IconButton(onClick = { hour = (hour + 23) % 24 }) {
                                        Icon(Icons.Default.KeyboardArrowDown, "Decrease hour", tint = ForgeWhite)
                                    }
                                }
                                Text(":", style = MaterialTheme.typography.displaySmall, color = ForgeWhite)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(onClick = { minute = (minute + 5) % 60 }) {
                                        Icon(Icons.Default.KeyboardArrowUp, "Increase minute", tint = ForgeWhite)
                                    }
                                    Text(String.format(Locale.US, "%02d", minute), style = MaterialTheme.typography.displaySmall, color = ForgeWhite)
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

                    ForgeOutlinedButton(
                        text = "Send Test Notification",
                        icon = Icons.Default.NotificationsActive,
                        borderColor = ForgeRed,
                        contentColor = ForgeRedBright,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onTest(title) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank()) {
                    val timeStr = if (reminderEnabled) {
                        String.format(Locale.US, "%02d:%02d", hour, minute)
                    } else ""
                    onSave(title.trim(), freq, timeStr)
                }
            }) { Text("SAVE TASK", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) }
        }
    )
}
