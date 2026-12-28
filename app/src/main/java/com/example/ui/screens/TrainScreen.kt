package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.CustomTrainingModeEntity
import com.example.domain.ForgeFormatters
import com.example.domain.TrainingMode
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel

private data class ModeEntry(
    val mode: TrainingMode,
    val title: String,
    val desc: String,
    val icon: ImageVector,
    val tag: String
)

@Composable
fun TrainScreen(
    viewModel: ForgeViewModel,
    onOpenGpsMode: (TrainingMode) -> Unit,
    onOpenSkipping: () -> Unit,
    onOpenStrength: () -> Unit,
    onOpenCalisthenics: () -> Unit,
    onOpenNoEquipment: () -> Unit,
    onOpenStretching: () -> Unit,
    onOpenMobility: () -> Unit,
    onOpenFaceNeck: () -> Unit,
    onOpenCustomWorkout: (CustomTrainingModeEntity?) -> Unit,
    onOpenChallenges: () -> Unit
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val workouts by viewModel.allWorkouts.collectAsStateWithLifecycle()
    val customModes by viewModel.customModes.collectAsStateWithLifecycle()

    var showAddModeDialog by remember { mutableStateOf(false) }

    val coreModes = remember {
        listOf(
            ModeEntry(TrainingMode.RUNNING, "Running", "GPS route, auto run/walk, voice splits", Icons.AutoMirrored.Filled.DirectionsRun, "mode_running"),
            ModeEntry(TrainingMode.WALKING, "Walking", "Calibrated steps, distance & pace", Icons.AutoMirrored.Filled.DirectionsWalk, "mode_walking"),
            ModeEntry(TrainingMode.SKIPPING, "Skipping Rope", "Motion jump counter, sets & rest timer", Icons.Default.Bolt, "mode_skipping"),
            ModeEntry(TrainingMode.CYCLING, "Cycling", "Speed, max speed, route & elevation", Icons.Default.PedalBike, "mode_cycling"),
            ModeEntry(TrainingMode.HIKING, "Hiking", "Trail route, elevation gain & pace", Icons.Default.Terrain, "mode_hiking"),
            ModeEntry(TrainingMode.STRENGTH, "Strength Training", "Exercise library, sets, weight & rest", Icons.Default.FitnessCenter, "mode_strength"),
            ModeEntry(TrainingMode.CALISTHENICS, "Calisthenics", "Bodyweight push-ups, pull-ups, planks", Icons.Default.AccessibilityNew, "mode_calisthenics"),
            ModeEntry(TrainingMode.NO_EQUIPMENT, "No-Equipment", "Jumping jacks, lunges, sit-ups, leg raises", Icons.Default.SportsGymnastics, "mode_no_equipment"),
            ModeEntry(TrainingMode.STRETCHING, "Stretching", "Guided flexibility holds & recovery", Icons.Default.SelfImprovement, "mode_stretching"),
            ModeEntry(TrainingMode.MOBILITY, "Mobility Training", "Joint flow, spine, hips & shoulders", Icons.Default.AllInclusive, "mode_mobility"),
            ModeEntry(TrainingMode.FACE_NECK, "Face, Jaw & Neck", "Facial sculpt, jawline holds & neck care", Icons.Default.Face, "mode_face_neck"),
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ForgeHeroBanner(
                imageRes = R.drawable.img_train_banner,
                contentDescription = "Night running track banner",
                eyebrow = "FORGE TRAINING HUB",
                headline = "PICK YOUR WEAPON",
                subtext = if (profile.stepCalibrated) {
                    String.format(java.util.Locale.US, "Stride calibrated: %.2f m", profile.stepLengthMeters)
                } else {
                    "Step calibration recommended before first run"
                },
                height = 152.dp
            )
        }

        item {
            ForgeSectionHeader(
                title = "Training Modes",
                actionLabel = "+ Custom",
                onActionClick = { showAddModeDialog = true }
            )
        }

        items(coreModes, key = { it.mode.key }) { entry ->
            ForgeCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(entry.tag),
                onClick = {
                    when (entry.mode) {
                        TrainingMode.RUNNING, TrainingMode.WALKING, TrainingMode.CYCLING, TrainingMode.HIKING -> onOpenGpsMode(entry.mode)
                        TrainingMode.SKIPPING -> onOpenSkipping()
                        TrainingMode.STRENGTH -> onOpenStrength()
                        TrainingMode.CALISTHENICS -> onOpenCalisthenics()
                        TrainingMode.NO_EQUIPMENT -> onOpenNoEquipment()
                        TrainingMode.STRETCHING -> onOpenStretching()
                        TrainingMode.MOBILITY -> onOpenMobility()
                        TrainingMode.FACE_NECK -> onOpenFaceNeck()
                        TrainingMode.CUSTOM -> onOpenCustomWorkout(null)
                    }
                },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = ForgeRedContainer,
                        border = BorderStroke(1.dp, ForgeDarkRed)
                    ) {
                        Icon(
                            imageVector = entry.icon,
                            contentDescription = entry.title,
                            tint = ForgeRed,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.title.uppercase(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = ForgeWhite
                        )
                        Text(
                            text = entry.desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeGrey
                        )
                    }
                    if (entry.mode.isGps) {
                        ForgeBadgePill("GPS")
                        Spacer(Modifier.width(6.dp))
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = ForgeGrey)
                }
            }
        }

        if (customModes.isNotEmpty()) {
            item {
                ForgeSectionHeader(title = "Custom Modes")
            }
            items(customModes, key = { "custom_${it.id}" }) { cm ->
                ForgeCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onOpenCustomWorkout(cm) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Star, null, tint = ForgeRed)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cm.name.uppercase(), style = MaterialTheme.typography.titleMedium, color = ForgeWhite)
                            Text("${cm.category} · Goal: ${cm.goalValue.toInt()} ${cm.metricLabel}", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        }
                        IconButton(onClick = { viewModel.deleteCustomMode(cm) }) {
                            Icon(Icons.Default.DeleteOutline, "Delete mode", tint = ForgeGrey)
                        }
                    }
                }
            }
        }

        item {
            ForgeCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenChallenges,
                containerColor = ForgeRedContainer,
                borderColor = ForgeDarkRed
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Checklist, null, tint = ForgeRedBright)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("DAILY CHALLENGES & HABITS", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                            Text("Day 0 setup through 90-day discipline protocols", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = ForgeWhite)
                }
            }
        }

        item {
            ForgeSectionHeader(
                title = "Workout History",
                subtitle = "${workouts.size} recorded session${if (workouts.size == 1) "" else "s"}"
            )
        }

        if (workouts.isEmpty()) {
            item {
                ForgeEmptyState(
                    icon = Icons.AutoMirrored.Filled.DirectionsRun,
                    title = "No Workouts Logged Yet",
                    message = "Select Running, Skipping, Strength, or any mode above to record your first session."
                )
            }
        } else {
            items(workouts.take(20), key = { it.id }) { w ->
                ForgeCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(w.title.uppercase(), style = MaterialTheme.typography.titleMedium, color = ForgeWhite)
                                Spacer(Modifier.width(8.dp))
                                ForgeBadgePill(w.mode)
                            }
                            Spacer(Modifier.height(4.dp))
                            val metrics = buildString {
                                append(w.dateKey)
                                append(" · ${ForgeFormatters.formatDuration(w.durationSec.toLong())}")
                                if (w.distanceMeters > 0) append(" · ${ForgeFormatters.formatDistance(w.distanceMeters, profile.useMetric)}")
                                if (w.jumps > 0) append(" · ${w.jumps} jumps")
                                if (w.totalSets > 0) append(" · ${w.totalSets} sets")
                                append(" · ${w.caloriesBurned} kcal")
                            }
                            Text(metrics, style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        }
                        IconButton(onClick = { viewModel.deleteWorkout(w) }) {
                            Icon(Icons.Default.DeleteOutline, "Delete workout", tint = ForgeGreyDim)
                        }
                    }
                }
            }
        }
    }

    if (showAddModeDialog) {
        AddCustomModeDialog(
            onDismiss = { showAddModeDialog = false },
            onSave = { name, cat, unit, goal ->
                viewModel.addCustomMode(CustomTrainingModeEntity(name = name, category = cat, metricLabel = unit, goalValue = goal))
                showAddModeDialog = false
            }
        )
    }
}

@Composable
private fun AddCustomModeDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Conditioning") }
    var metric by remember { mutableStateOf("Minutes") }
    var goalText by remember { mutableStateOf("30") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("CREATE CUSTOM MODE", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Mode Name (e.g. Kettlebell, Rowing)") }, singleLine = true)
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(value = metric, onValueChange = { metric = it }, label = { Text("Target Metric (Minutes / Reps / km)") }, singleLine = true)
                OutlinedTextField(value = goalText, onValueChange = { goalText = it }, label = { Text("Goal Value") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), category.trim().ifBlank { "Custom" }, metric.trim().ifBlank { "Minutes" }, goalText.toDoubleOrNull() ?: 30.0)
                    }
                }
            ) {
                Text("CREATE", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) }
        }
    )
}
