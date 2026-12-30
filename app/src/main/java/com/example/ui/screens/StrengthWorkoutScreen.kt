package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.StrengthSetEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import kotlinx.coroutines.delay

private data class ActiveSetEntry(
    val id: Long,
    val exerciseName: String,
    val reps: Int,
    val weightKg: Double,
    val restSec: Int
)

@Composable
fun StrengthWorkoutScreen(
    category: ExerciseCategory,
    viewModel: ForgeViewModel,
    onBack: () -> Unit,
    plannedDay: PlannedWorkoutDay? = null
) {
    BackHandler(onBack = onBack)
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val loggedSets = remember { mutableStateListOf<ActiveSetEntry>() }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var restCountdown by remember { mutableIntStateOf(0) }
    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var previewExercise by remember { mutableStateOf<ExerciseTemplate?>(null) }

    val usesWeight = if (plannedDay != null) {
        plannedDay.exercises.any { it.category.usesWeight }
    } else {
        category.usesWeight
    }
    val isStretchOrMobility = category == ExerciseCategory.STRETCHING ||
        category == ExerciseCategory.MOBILITY ||
        category == ExerciseCategory.FACE_NECK

    val customExerciseTemplates = remember { mutableStateListOf<ExerciseTemplate>() }
    val plannedMetaByName = remember(plannedDay) {
        plannedDay?.exercises?.associateBy { it.name }.orEmpty()
    }
    val library = remember(category, plannedDay, customExerciseTemplates.size) {
        val base = if (plannedDay != null && plannedDay.exercises.isNotEmpty()) {
            plannedDay.exercises.map { it.toTemplate() }
        } else {
            DEFAULT_EXERCISES.filter { it.category == category }
        }
        base + customExerciseTemplates
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSec += 1
            if (restCountdown > 0) restCountdown -= 1
        }
    }

    val totalVolume = loggedSets.sumOf { it.reps * it.weightKg }

    val librarySubtitle = when {
        plannedDay != null -> "${plannedDay.dayLabel} · ${plannedDay.intensityLabel} intensity · Tap demos for form cues"
        category == ExerciseCategory.ABS_CORE -> "Upper · Lower · Obliques · Deep Core"
        category == ExerciseCategory.STRETCHING -> "Hold calmly · Tap any demo for form cues"
        category == ExerciseCategory.MOBILITY -> "Controlled range · Tap any demo for cues"
        category == ExerciseCategory.NO_EQUIPMENT -> "Zero gear needed · Tap any demo for cues"
        category == ExerciseCategory.FACE_NECK -> "Move gently · Tap any face demo for form cues"
        else -> "Tap any demo for slow-mo & form cues"
    }

    val timerBannerPrefix = if (category == ExerciseCategory.STRETCHING) "NEXT HOLD IN" else "REST TIMER"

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
                title = plannedDay?.title ?: category.label,
                subtitle = "Timer ${ForgeFormatters.formatDuration(elapsedSec.toLong())} · ${loggedSets.size} sets",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showAddExerciseDialog = true }) {
                        Icon(Icons.Default.Add, "Custom exercise", tint = ForgeRed)
                    }
                }
            )
        }

        if (category == ExerciseCategory.ABS_CORE || plannedDay?.includesDedicatedCore == true) {
            item {
                ForgeCard(containerColor = ForgeRedContainer.copy(alpha = 0.65f), borderColor = ForgeDarkRed, contentPadding = PaddingValues(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Info, null, tint = ForgeWarningColor, modifier = Modifier.size(16.dp).padding(top = 1.dp))
                        Text(
                            text = TrainingCoachEngine.CORE_SPOT_REDUCTION_NOTE,
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeWhite.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        if (restCountdown > 0) {
            item {
                ForgeCard(containerColor = ForgeRedContainer, borderColor = ForgeRed) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Timer, null, tint = ForgeRedBright)
                            Spacer(Modifier.width(8.dp))
                            Text("$timerBannerPrefix: ${restCountdown}s", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
                        }
                        TextButton(onClick = { restCountdown = 0 }) {
                            Text("SKIP", color = ForgeRedBright, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            ForgeCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Sets Logged", "${loggedSets.size}", ForgeRed, Modifier.weight(1f))
                    ForgeStatBadge(
                        if (category == ExerciseCategory.STRETCHING) "Total Hold (s)" else "Total Reps",
                        "${loggedSets.sumOf { it.reps }}",
                        ForgeWhite,
                        Modifier.weight(1f)
                    )
                    if (usesWeight) {
                        ForgeStatBadge("Volume", "${totalVolume.toInt()} kg", ForgeWhite, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(12.dp))
                ForgePrimaryButton(
                    text = "Finish & Save Session",
                    icon = Icons.Default.Check,
                    enabled = loggedSets.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val mode = plannedDay?.recommendedMode ?: category.mode
                        val cals = EnergyBalanceCalculator.estimateCardioCalories(mode, elapsedSec, profile.currentWeightKg)
                        val entities = loggedSets.mapIndexed { idx, s ->
                            StrengthSetEntity(
                                workoutId = 0,
                                exerciseName = s.exerciseName,
                                setNumber = idx + 1,
                                reps = s.reps,
                                weightKg = s.weightKg,
                                restSec = s.restSec
                            )
                        }
                        viewModel.saveWorkout(
                            WorkoutSessionEntity(
                                mode = mode.key,
                                title = plannedDay?.title ?: "${category.label} Session",
                                dateKey = ForgeFormatters.todayKey(),
                                startTimeMs = System.currentTimeMillis() - elapsedSec * 1000L,
                                durationSec = elapsedSec.coerceAtLeast(1),
                                totalSets = loggedSets.size,
                                caloriesBurned = cals,
                                notes = if (usesWeight) "Volume: ${totalVolume.toInt()} kg" else "${loggedSets.size} sets logged"
                            ),
                            strengthSets = entities
                        )
                        if (plannedDay != null) {
                            viewModel.markPlanDayCompleted(plannedDay.dayIndex)
                        }
                        onBack()
                    }
                )
            }
        }

        item { ForgeSectionHeader(title = if (plannedDay != null) "Guided Plan Exercises" else "Exercise Library", subtitle = librarySubtitle) }

        itemsIndexed(library, key = { idx, it -> "${it.name}_${it.muscleGroup}_$idx" }) { _, ex ->
            val meta = plannedMetaByName[ex.name]
            val exUsesWeight = ex.category.usesWeight
            var repsText by remember(ex.name) { mutableStateOf(ex.defaultReps.toString()) }
            var weightText by remember(ex.name) {
                mutableStateOf(
                    meta?.suggestedWeightKg?.let { if (it % 1.0 == 0.0) it.toInt().toString() else it.toString() }
                        ?: if (exUsesWeight) "40" else "0"
                )
            }
            ForgeCard(contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExerciseThumbnailCard(
                        exerciseName = ex.name,
                        onClick = { previewExercise = ex }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.name.uppercase(), style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                        Text(
                            "${ex.muscleGroup} · ${if (isStretchOrMobility) "Switch" else "Rest"} ${ex.defaultRestSec}s",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeGrey
                        )
                        if (meta != null) {
                            Text(
                                "Target: ${meta.sets} × ${meta.repsOrDuration} · ${meta.difficulty.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeRedBright
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val doneSets = loggedSets.count { it.exerciseName == ex.name }
                            ForgeBadgePill(
                                if (meta != null) "$doneSets / ${meta.sets} SETS" else "$doneSets SETS",
                                if (meta != null && doneSets >= meta.sets) ForgeSuccessColor else ForgeRed
                            )
                            Text(
                                text = "VIEW FORM",
                                style = MaterialTheme.typography.labelSmall,
                                color = ForgeGrey
                            )
                        }
                    }
                }
                if (meta != null) {
                    if (meta.overloadSuggestion != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Coach Overload: ${meta.overloadSuggestion}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeWarningColor
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(meta.instructions, style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = repsText,
                        onValueChange = { repsText = it },
                        label = { Text(ex.category.unitLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    if (exUsesWeight) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("kg") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            loggedSets += ActiveSetEntry(
                                id = System.nanoTime(),
                                exerciseName = ex.name,
                                reps = repsText.toIntOrNull()?.coerceAtLeast(1) ?: ex.defaultReps,
                                weightKg = weightText.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0,
                                restSec = ex.defaultRestSec
                            )
                            restCountdown = ex.defaultRestSec
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForgeRed),
                        modifier = Modifier.heightIn(min = 50.dp)
                    ) {
                        Text("+ SET", style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                    }
                }
            }
        }

        if (loggedSets.isNotEmpty()) {
            item { ForgeSectionHeader(title = "Logged Sets") }
            items(loggedSets, key = { it.id }) { s ->
                val unitText = if (category == ExerciseCategory.STRETCHING) "sec" else "reps"
                Surface(
                    color = ForgeSurfaceElevated,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, ForgeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${s.exerciseName} — ${s.reps} $unitText" + if (usesWeight) " @ ${s.weightKg} kg" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeWhite
                        )
                        IconButton(onClick = { loggedSets.remove(s) }) {
                            Icon(Icons.Default.Close, "Remove set", tint = ForgeGreyDim)
                        }
                    }
                }
            }
        }
    }

    if (showAddExerciseDialog) {
        var name by remember { mutableStateOf("") }
        var group by remember { mutableStateOf("Full Body") }
        AlertDialog(
            onDismissRequest = { showAddExerciseDialog = false },
            containerColor = ForgeCharcoal,
            title = { Text("ADD CUSTOM EXERCISE", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Exercise Name") }, singleLine = true)
                    OutlinedTextField(value = group, onValueChange = { group = it }, label = { Text("Muscle Group") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        customExerciseTemplates += ExerciseTemplate(
                            name = name.trim(),
                            muscleGroup = group.ifBlank { "Custom" },
                            isCalisthenics = !usesWeight,
                            defaultSets = if (isStretchOrMobility) 2 else 3,
                            defaultReps = if (category == ExerciseCategory.STRETCHING) 40 else 10,
                            defaultRestSec = if (isStretchOrMobility) 15 else 60,
                            category = category
                        )
                        showAddExerciseDialog = false
                    }
                }) { Text("ADD", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showAddExerciseDialog = false }) { Text("CANCEL", color = ForgeGrey) }
            }
        )
    }

    previewExercise?.let { ex ->
        ExerciseFormDialog(
            exercise = ex,
            onDismiss = { previewExercise = null }
        )
    }
}
