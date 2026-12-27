package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.DailyChallengeTaskEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel

@Composable
fun ChallengesScreen(
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val tasks by viewModel.challengeTasks.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedChallengeDay.collectAsStateWithLifecycle()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<DailyChallengeTaskEntity?>(null) }
    var showCreateChallengeDialog by remember { mutableStateOf(false) }

    val availableDays = remember(tasks) {
        tasks.map { it.dayNumber }.distinct().sorted().ifEmpty { listOf(0, 1, 2, 3) }
    }
    val dayTasks = remember(tasks, selectedDay) { tasks.filter { it.dayNumber == selectedDay } }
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
                subtitle = "Day $selectedDay Protocol · Customizable habits",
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

        // Day selector strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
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

        items(dayTasks, key = { it.id }) { task ->
            ForgeCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (task.isCompleted) ForgeDarkRed else ForgeBorder,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                        if (task.reminderTime.isNotBlank() || task.frequency != "Daily") {
                            Text(
                                text = listOf(task.frequency, task.reminderTime.takeIf { it.isNotBlank() }?.let { "Reminder $it" })
                                    .filterNotNull().joinToString(" · "),
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeRedBright
                            )
                        }
                    }
                    IconButton(onClick = { editingTask = task }) {
                        Icon(Icons.Default.Edit, "Edit task", tint = ForgeGrey)
                    }
                    IconButton(onClick = { viewModel.deleteChallengeTask(task) }) {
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
                onClick = { showAddTaskDialog = true }
            )
        }
    }

    if (showAddTaskDialog) {
        var title by remember { mutableStateOf("") }
        var freq by remember { mutableStateOf("Daily") }
        var reminder by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            containerColor = ForgeCharcoal,
            title = { Text("ADD CHALLENGE TASK", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, singleLine = true)
                    OutlinedTextField(value = freq, onValueChange = { freq = it }, label = { Text("Frequency (Daily / Weekly)") }, singleLine = true)
                    OutlinedTextField(value = reminder, onValueChange = { reminder = it }, label = { Text("Reminder Time (e.g. 07:00)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addChallengeTask(selectedDay, title, freq.ifBlank { "Daily" }, reminder)
                        showAddTaskDialog = false
                    }
                }) { Text("ADD", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = { TextButton(onClick = { showAddTaskDialog = false }) { Text("CANCEL", color = ForgeGrey) } }
        )
    }

    editingTask?.let { t ->
        var title by remember(t.id) { mutableStateOf(t.title) }
        var freq by remember(t.id) { mutableStateOf(t.frequency) }
        var reminder by remember(t.id) { mutableStateOf(t.reminderTime) }
        AlertDialog(
            onDismissRequest = { editingTask = null },
            containerColor = ForgeCharcoal,
            title = { Text("EDIT TASK", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, singleLine = true)
                    OutlinedTextField(value = freq, onValueChange = { freq = it }, label = { Text("Frequency") }, singleLine = true)
                    OutlinedTextField(value = reminder, onValueChange = { reminder = it }, label = { Text("Reminder Time") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.updateChallengeTask(t.copy(title = title.trim(), frequency = freq.ifBlank { "Daily" }, reminderTime = reminder.trim()))
                        editingTask = null
                    }
                }) { Text("SAVE", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = { TextButton(onClick = { editingTask = null }) { Text("CANCEL", color = ForgeGrey) } }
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
