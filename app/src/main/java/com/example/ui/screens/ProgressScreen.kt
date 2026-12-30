package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.ForgeFormatters
import com.example.domain.TimeFilter
import com.example.domain.TrainingMode
import com.example.sensors.WorkoutTrackingService
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import java.util.Locale

@Composable
fun ProgressScreen(
    viewModel: ForgeViewModel,
    onOpenStreaks: () -> Unit
) {
    var timeFilter by remember { mutableStateOf(TimeFilter.WEEK) }
    var showLogBodyDialog by remember { mutableStateOf(false) }
    var selectedRouteSession by remember { mutableStateOf<WorkoutSessionEntity?>(null) }

    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val workouts by viewModel.allWorkouts.collectAsStateWithLifecycle()
    val meals by viewModel.allMeals.collectAsStateWithLifecycle()
    val measurements by viewModel.bodyMeasurements.collectAsStateWithLifecycle()
    val currentDateKey by viewModel.currentDateKey.collectAsStateWithLifecycle()
    val streaks by viewModel.streaks.collectAsStateWithLifecycle()

    val validKeys = remember(timeFilter, currentDateKey) {
        (0 until timeFilter.days).map { ForgeFormatters.dateKeyDaysAgo(it) }.toSet()
    }
    val filteredWorkouts = remember(workouts, validKeys) { workouts.filter { it.dateKey in validKeys } }
    val filteredMeals = remember(meals, validKeys) { meals.filter { it.dateKey in validKeys } }

    val weightPoints = remember(measurements, profile.useMetric) {
        measurements.reversed().takeLast(20).map {
            val v = if (profile.useMetric) it.weightKg else it.weightKg * 2.20462
            ChartPoint(it.dateKey.takeLast(5), v.toFloat())
        }
    }
    val waistPoints = remember(measurements) {
        measurements.reversed().takeLast(20).map { ChartPoint(it.dateKey.takeLast(5), it.waistCm.toFloat()) }
    }

    val bucketCount = if (timeFilter == TimeFilter.WEEK) 7 else if (timeFilter == TimeFilter.MONTH) 10 else 12
    val caloriePoints = remember(filteredMeals, timeFilter) {
        val grouped = filteredMeals.groupBy { it.dateKey }
        if (grouped.isEmpty()) emptyList()
        else grouped.entries.sortedBy { it.key }.takeLast(bucketCount).map {
            ChartPoint(it.key.takeLast(5), it.value.sumOf { m -> m.calories }.toFloat())
        }
    }
    val proteinPoints = remember(filteredMeals, timeFilter) {
        val grouped = filteredMeals.groupBy { it.dateKey }
        if (grouped.isEmpty()) emptyList()
        else grouped.entries.sortedBy { it.key }.takeLast(bucketCount).map {
            ChartPoint(it.key.takeLast(5), it.value.sumOf { m -> m.proteinG }.toFloat())
        }
    }
    val durationPoints = remember(filteredWorkouts, timeFilter, currentDateKey) {
        when (timeFilter) {
            TimeFilter.WEEK -> (6 downTo 0).map { ago ->
                val key = ForgeFormatters.dateKeyDaysAgo(ago)
                val mins = filteredWorkouts.filter { it.dateKey == key }.sumOf { it.durationSec } / 60f
                ChartPoint(ForgeFormatters.shortDayLabel(ago), mins)
            }
            TimeFilter.MONTH -> {
                val buckets = 10
                val span = 3
                (buckets - 1 downTo 0).map { bucket ->
                    val startAgo = bucket * span
                    val keys = (startAgo until (startAgo + span)).map { ForgeFormatters.dateKeyDaysAgo(it) }.toSet()
                    val mins = filteredWorkouts.filter { it.dateKey in keys }.sumOf { it.durationSec } / 60f
                    ChartPoint(ForgeFormatters.dateKeyDaysAgo(startAgo).takeLast(5), mins)
                }
            }
            TimeFilter.YEAR -> {
                val grouped = filteredWorkouts.groupBy { it.dateKey.take(7) }
                if (grouped.isEmpty()) emptyList()
                else grouped.entries.sortedBy { it.key }.takeLast(12).map { (ym, list) ->
                    ChartPoint(ym.takeLast(2), list.sumOf { it.durationSec } / 60f)
                }
            }
        }
    }
    val runDistancePoints = remember(filteredWorkouts, profile.useMetric) {
        filteredWorkouts.filter { it.mode == "running" }.reversed().takeLast(12).map {
            val d = if (profile.useMetric) it.distanceMeters / 1000.0 else it.distanceMeters / 1609.344
            ChartPoint(it.dateKey.takeLast(5), d.toFloat())
        }
    }
    val runPacePoints = remember(filteredWorkouts, profile.useMetric) {
        filteredWorkouts.filter { it.mode == "running" && it.avgPaceSecPerKm > 0 }.reversed().takeLast(12).map {
            val p = if (profile.useMetric) it.avgPaceSecPerKm / 60f else (it.avgPaceSecPerKm * 1.60934f) / 60f
            ChartPoint(it.dateKey.takeLast(5), p)
        }
    }

    val totalDistM = filteredWorkouts.sumOf { it.distanceMeters }
    val longestRunM = workouts.filter { it.mode == "running" }.maxOfOrNull { it.distanceMeters } ?: 0.0
    val bestPace = workouts.filter { it.mode == "running" && it.avgPaceSecPerKm > 0 }.minOfOrNull { it.avgPaceSecPerKm } ?: 0
    val maxJumps = workouts.filter { it.mode == "skipping" }.maxOfOrNull { it.jumps } ?: 0
    val routeWorkouts = remember(workouts) {
        workouts.filter { it.routeJson.length > 10 }.take(6)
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
            ForgeTopBar(
                title = "Progress",
                subtitle = "Analytics, trends & personal records",
                actions = {
                    IconButton(onClick = { showLogBodyDialog = true }) {
                        Icon(Icons.Default.Add, "Log weight & waist", tint = ForgeRed)
                    }
                    IconButton(onClick = onOpenStreaks) {
                        Icon(Icons.Default.EmojiEvents, "Streaks & Badges", tint = ForgeWhite)
                    }
                }
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimeFilter.entries.forEach { tf ->
                    val sel = tf == timeFilter
                    Surface(
                        color = if (sel) ForgeRed else ForgeCharcoal,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { timeFilter = tf }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(tf.label, style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                        }
                    }
                }
            }
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(title = "${timeFilter.label} Activity Report")
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Sessions", "${filteredWorkouts.size}", ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("Time", "${filteredWorkouts.sumOf { it.durationSec } / 60}m", ForgeRed, Modifier.weight(1f))
                    ForgeStatBadge("Distance", ForgeFormatters.formatDistance(totalDistM, profile.useMetric), ForgeWhite, Modifier.weight(1f))
                }
            }
        }

        item {
            ForgeCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onOpenStreaks,
                borderColor = ForgeDarkRed,
                containerColor = ForgeRedContainer
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, null, tint = ForgeRedBright)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("STREAK: ${streaks.overallStreak} DAYS", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
                            Text("Workout ${streaks.workoutStreak}d · Run ${streaks.runningStreak}d · Diet ${streaks.nutritionStreak}d · Fast ${streaks.fastingStreak}d", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        }
                    }
                    Text("VIEW", style = MaterialTheme.typography.labelLarge, color = ForgeRedBright)
                }
            }
        }

        item {
            ForgeInteractiveLineChart(
                title = "Weight History",
                unit = if (profile.useMetric) "kg" else "lb",
                points = weightPoints,
                accentColor = ForgeRed
            )
        }

        item {
            ForgeInteractiveLineChart(
                title = "Waist Measurement",
                unit = "cm",
                points = waistPoints,
                accentColor = ForgeWhite
            )
        }

        item {
            ForgeInteractiveBarChart(
                title = "Workout Duration",
                unit = "min",
                points = durationPoints,
                accentColor = ForgeRed
            )
        }

        item {
            ForgeInteractiveLineChart(
                title = "Calorie Intake",
                unit = "kcal",
                points = caloriePoints,
                accentColor = ForgeWarningColor
            )
        }

        item {
            ForgeInteractiveLineChart(
                title = "Protein Intake",
                unit = "g",
                points = proteinPoints,
                accentColor = ForgeProteinColor
            )
        }

        item {
            ForgeInteractiveLineChart(
                title = "Running Distance",
                unit = if (profile.useMetric) "km" else "mi",
                points = runDistancePoints,
                accentColor = ForgeRedBright
            )
        }

        item {
            ForgeInteractiveLineChart(
                title = "Running Pace",
                unit = if (profile.useMetric) "min/km" else "min/mi",
                points = runPacePoints,
                accentColor = ForgeWhite
            )
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(title = "Personal Records")
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Longest Run", ForgeFormatters.formatDistance(longestRunM, profile.useMetric), ForgeRed, Modifier.weight(1f))
                    ForgeStatBadge("Best Pace", ForgeFormatters.formatPace(bestPace, profile.useMetric), ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("Top Skip", "$maxJumps", ForgeWhite, Modifier.weight(1f))
                }
            }
        }

        if (routeWorkouts.isNotEmpty()) {
            item {
                ForgeCard(modifier = Modifier.fillMaxWidth()) {
                    ForgeSectionHeader(title = "Saved Outdoor Routes")
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        routeWorkouts.forEach { session ->
                            Surface(
                                color = ForgeSurfaceElevated,
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, ForgeBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clickable { selectedRouteSession = session }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Default.Map, contentDescription = null, tint = ForgeRed, modifier = Modifier.size(20.dp))
                                        Column {
                                            Text(session.title, style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                                            Text(
                                                "${session.dateKey} · ${ForgeFormatters.formatDistance(session.distanceMeters, profile.useMetric)} · ${ForgeFormatters.formatDuration(session.durationSec.toLong())}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = ForgeGrey
                                            )
                                        }
                                    }
                                    Text("MAP", style = MaterialTheme.typography.labelLarge, color = ForgeRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedRouteSession?.let { session ->
        val pts = remember(session.routeJson) { WorkoutTrackingService.parseRoute(session.routeJson) }
        ForgeFullscreenRouteMapDialog(
            title = session.title,
            points = pts,
            currentLocation = pts.lastOrNull()?.let { org.osmdroid.util.GeoPoint(it.lat, it.lng) },
            isActive = false,
            mode = TrainingMode.fromKey(session.mode),
            distanceMeters = session.distanceMeters,
            useMetric = profile.useMetric,
            isSavedRoute = true,
            onDismiss = { selectedRouteSession = null }
        )
    }

    if (showLogBodyDialog) {
        var weightInput by remember { mutableStateOf(String.format(Locale.US, "%.1f", profile.currentWeightKg)) }
        var waistInput by remember { mutableStateOf(String.format(Locale.US, "%.1f", profile.waistCm)) }
        AlertDialog(
            onDismissRequest = { showLogBodyDialog = false },
            containerColor = ForgeCharcoal,
            title = { Text("LOG BODY MEASUREMENTS", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = weightInput, onValueChange = { weightInput = it }, label = { Text("Weight (kg)") }, singleLine = true)
                    OutlinedTextField(value = waistInput, onValueChange = { waistInput = it }, label = { Text("Waist (cm)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val w = weightInput.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(25.0, 350.0) ?: profile.currentWeightKg
                    val wa = waistInput.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(40.0, 220.0) ?: profile.waistCm
                    viewModel.recordBodyMeasurement(w, wa)
                    showLogBodyDialog = false
                }) { Text("RECORD", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showLogBodyDialog = false }) { Text("CANCEL", color = ForgeGrey) }
            }
        )
    }
}
