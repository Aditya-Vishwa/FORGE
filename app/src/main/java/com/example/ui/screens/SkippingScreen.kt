package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.EnergyBalanceCalculator
import com.example.domain.ForgeFormatters
import com.example.domain.TrainingMode
import com.example.sensors.SkippingSensorManager
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import kotlinx.coroutines.delay

@Composable
fun SkippingScreen(
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val cfgSets by viewModel.skipTargetSets.collectAsStateWithLifecycle()
    val cfgJumpsPerSet by viewModel.skipJumpsPerSet.collectAsStateWithLifecycle()
    val cfgRestSec by viewModel.skipRestSec.collectAsStateWithLifecycle()

    var isRunning by remember { mutableStateOf(false) }
    var isPaused by remember { mutableStateOf(false) }
    var isResting by remember { mutableStateOf(false) }
    var restRemainingSec by remember { mutableIntStateOf(0) }
    var totalRestSec by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var totalJumps by remember { mutableIntStateOf(0) }
    var currentSetJumps by remember { mutableIntStateOf(0) }
    var completedSets by remember { mutableIntStateOf(0) }

    val latestSets by rememberUpdatedState(cfgSets)
    val latestJumpsPerSet by rememberUpdatedState(cfgJumpsPerSet)
    val latestRestSec by rememberUpdatedState(cfgRestSec)

    val sensorManager = remember {
        SkippingSensorManager(context) {
            if (isRunning && !isPaused && !isResting) {
                totalJumps += 1
                currentSetJumps += 1
                if (currentSetJumps >= latestJumpsPerSet) {
                    completedSets += 1
                    currentSetJumps = 0
                    if (completedSets < latestSets) {
                        isResting = true
                        restRemainingSec = latestRestSec
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { sensorManager.stop() }
    }

    LaunchedEffect(isRunning, isPaused) {
        if (isRunning && !isPaused) sensorManager.start() else sensorManager.stop()
    }

    LaunchedEffect(isRunning, isPaused, isResting) {
        while (isRunning && !isPaused) {
            delay(1000L)
            elapsedSec += 1
            if (isResting) {
                totalRestSec += 1
                restRemainingSec = (restRemainingSec - 1).coerceAtLeast(0)
                if (restRemainingSec == 0) {
                    isResting = false
                }
            }
        }
    }

    val jpm = if (elapsedSec - totalRestSec > 0) ((totalJumps * 60) / (elapsedSec - totalRestSec).coerceAtLeast(1)) else 0
    val calories = EnergyBalanceCalculator.estimateCardioCalories(TrainingMode.SKIPPING, elapsedSec, profile.currentWeightKg)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ForgeTopBar(
                title = "Skipping Rope",
                subtitle = if (sensorManager.hasMotionSensors) "Motion sensors ready (accel + gyro)" else "Manual jump counter mode",
                onBack = onBack
            )
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth(), borderColor = if (isResting) ForgeWarningColor else if (isRunning) ForgeRed else ForgeBorder) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ForgeBadgePill(
                        text = when {
                            !isRunning -> "READY"
                            isPaused -> "PAUSED"
                            isResting -> "REST ${restRemainingSec}s"
                            else -> "JUMPING · SET ${(completedSets + 1).coerceAtMost(cfgSets)}/$cfgSets"
                        },
                        color = if (isResting) ForgeWarningColor else ForgeRed
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("$totalJumps", style = MaterialTheme.typography.displayLarge, color = ForgeWhite)
                    Text("TOTAL JUMPS", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                    Spacer(Modifier.height(12.dp))
                    ForgeProgressBar(
                        label = if (isResting) "Rest Countdown" else "Current Set",
                        valueText = if (isResting) "${restRemainingSec}s" else "$currentSetJumps / $cfgJumpsPerSet",
                        progress = if (isResting) restRemainingSec.toFloat() / cfgRestSec.coerceAtLeast(1) else currentSetJumps.toFloat() / cfgJumpsPerSet.coerceAtLeast(1),
                        color = if (isResting) ForgeWarningColor else ForgeRed
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Jumps/Min", "$jpm", ForgeRed, Modifier.weight(1f))
                    ForgeStatBadge("Time", ForgeFormatters.formatDuration(elapsedSec.toLong()), ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("Sets", "$completedSets/$cfgSets", ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("kcal", "$calories", ForgeGrey, Modifier.weight(1f))
                }
            }
        }

        // Manual correction buttons
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Text("MANUAL JUMP CORRECTION", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(-10, -1, 1, 10).forEach { delta ->
                        OutlinedButton(
                            onClick = {
                                totalJumps = (totalJumps + delta).coerceAtLeast(0)
                                currentSetJumps = (currentSetJumps + delta).coerceAtLeast(0)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(if (delta > 0) "+$delta" else "$delta", color = if (delta > 0) ForgeRed else ForgeWhite)
                        }
                    }
                }
            }
        }

        // Configuration
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(title = "Session Configuration")
                Spacer(Modifier.height(10.dp))
                ConfigStepperRow("Target Sets", cfgSets, { viewModel.setSkippingConfig((cfgSets - 1).coerceAtLeast(1), cfgJumpsPerSet, cfgRestSec) }, { viewModel.setSkippingConfig(cfgSets + 1, cfgJumpsPerSet, cfgRestSec) })
                ConfigStepperRow("Jumps / Set", cfgJumpsPerSet, { viewModel.setSkippingConfig(cfgSets, (cfgJumpsPerSet - 10).coerceAtLeast(10), cfgRestSec) }, { viewModel.setSkippingConfig(cfgSets, cfgJumpsPerSet + 10, cfgRestSec) })
                ConfigStepperRow("Rest (sec)", cfgRestSec, { viewModel.setSkippingConfig(cfgSets, cfgJumpsPerSet, (cfgRestSec - 5).coerceAtLeast(10)) }, { viewModel.setSkippingConfig(cfgSets, cfgJumpsPerSet, cfgRestSec + 5) })
            }
        }

        item {
            if (!isRunning) {
                ForgePrimaryButton(
                    text = "Start Skipping",
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "skipping_start_button",
                    onClick = {
                        totalJumps = 0
                        currentSetJumps = 0
                        completedSets = 0
                        elapsedSec = 0
                        totalRestSec = 0
                        isResting = false
                        isPaused = false
                        isRunning = true
                    }
                )
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ForgeOutlinedButton(
                        text = if (isPaused) "Resume" else "Pause",
                        icon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        modifier = Modifier.weight(1f),
                        onClick = { isPaused = !isPaused }
                    )
                    ForgePrimaryButton(
                        text = "Finish & Save",
                        icon = Icons.Default.Stop,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            sensorManager.stop()
                            isRunning = false
                            isPaused = false
                            if (elapsedSec >= 3 || totalJumps > 0) {
                                viewModel.saveWorkout(
                                    WorkoutSessionEntity(
                                        mode = TrainingMode.SKIPPING.key,
                                        title = "Skipping Rope Session",
                                        dateKey = ForgeFormatters.todayKey(),
                                        startTimeMs = System.currentTimeMillis() - elapsedSec * 1000L,
                                        durationSec = elapsedSec.coerceAtLeast(1),
                                        jumps = totalJumps,
                                        restSec = totalRestSec,
                                        totalSets = completedSets.coerceAtLeast(if (totalJumps > 0) 1 else 0),
                                        caloriesBurned = calories
                                    )
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfigStepperRow(label: String, value: Int, onDec: () -> Unit, onInc: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDec) { Icon(Icons.Default.RemoveCircleOutline, "Decrease $label", tint = ForgeGrey) }
            Text("$value", style = MaterialTheme.typography.labelLarge, color = ForgeRed)
            IconButton(onClick = onInc) { Icon(Icons.Default.AddCircleOutline, "Increase $label", tint = ForgeWhite) }
        }
    }
}
