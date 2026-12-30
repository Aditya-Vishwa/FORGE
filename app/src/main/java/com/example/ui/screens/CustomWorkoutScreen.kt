package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CustomTrainingModeEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.EnergyBalanceCalculator
import com.example.domain.ForgeFormatters
import com.example.domain.TrainingMode
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun CustomWorkoutScreen(
    customMode: CustomTrainingModeEntity?,
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    var isRunning by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            elapsedSec += 1
        }
    }

    val modeTitle = customMode?.name ?: "Custom Workout"
    val cals = EnergyBalanceCalculator.estimateCardioCalories(TrainingMode.CUSTOM, elapsedSec, profile.currentWeightKg)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ForgeTopBar(
            title = modeTitle,
            subtitle = customMode?.let { "${it.category} · Goal ${it.goalValue.toInt()} ${it.metricLabel}" } ?: "Flexible session logger",
            onBack = onBack
        )
        ForgeCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(ForgeFormatters.formatDuration(elapsedSec.toLong()), style = MaterialTheme.typography.displayLarge, color = ForgeWhite)
                Text("ESTIMATED $cals KCAL", style = MaterialTheme.typography.labelMedium, color = ForgeRed)
            }
        }
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Session notes / reps / distance") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ForgeOutlinedButton(
                text = if (isRunning) "Pause" else "Start",
                icon = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                modifier = Modifier.weight(1f),
                onClick = { isRunning = !isRunning }
            )
            ForgePrimaryButton(
                text = "Save & Finish",
                icon = Icons.Default.Stop,
                modifier = Modifier.weight(1f),
                onClick = {
                    isRunning = false
                    if (elapsedSec > 0) {
                        viewModel.saveWorkout(
                            WorkoutSessionEntity(
                                mode = modeTitle.lowercase(Locale.US),
                                title = modeTitle,
                                dateKey = ForgeFormatters.todayKey(),
                                startTimeMs = System.currentTimeMillis() - elapsedSec * 1000L,
                                durationSec = elapsedSec,
                                caloriesBurned = cals,
                                notes = notes
                            )
                        )
                    }
                    onBack()
                }
            )
        }
    }
}
