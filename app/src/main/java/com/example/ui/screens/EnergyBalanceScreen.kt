package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import java.util.Locale

@Composable
fun EnergyBalanceScreen(
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val energy by viewModel.energyBalance.collectAsStateWithLifecycle()
    var weightInput by remember(profile.currentWeightKg) { mutableStateOf(String.format(Locale.US, "%.1f", profile.currentWeightKg)) }
    var waistInput by remember(profile.waistCm) { mutableStateOf(String.format(Locale.US, "%.1f", profile.waistCm)) }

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
                title = "Energy Balance",
                subtitle = "Mifflin-St Jeor BMR & non-double-counted TDEE",
                onBack = onBack
            )
        }

        item {
            ForgeCard(borderColor = ForgeRed) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NET CALORIE BALANCE", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${if (energy.netBalanceKcal > 0) "+" else ""}${energy.netBalanceKcal} kcal",
                        style = MaterialTheme.typography.displayLarge,
                        color = if (energy.netBalanceKcal <= 0) ForgeSuccessColor else ForgeRed
                    )
                    Text(
                        text = if (energy.netBalanceKcal <= 0) "Daily energy deficit" else "Daily energy surplus",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeGrey
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Consumed", "${energy.caloriesConsumedKcal}", ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("Expenditure", "${energy.totalEstimatedExpenditureKcal}", ForgeRed, Modifier.weight(1f))
                    ForgeStatBadge("Target", "${energy.targetCaloriesKcal}", ForgeGrey, Modifier.weight(1f))
                }
            }
        }

        item {
            ForgeCard {
                ForgeSectionHeader(title = "Expenditure Breakdown")
                Spacer(Modifier.height(12.dp))
                BreakdownRow("Resting Energy (BMR)", "${energy.bmrKcal} kcal", ForgeWhite)
                BreakdownRow("Daily Activity (NEAT)", "${energy.dailyBaselineActivityKcal} kcal", ForgeGrey)
                BreakdownRow("Recorded Exercise", "${energy.recordedExerciseKcal} kcal", ForgeRed)
                HorizontalDivider(color = ForgeBorder, modifier = Modifier.padding(vertical = 8.dp))
                BreakdownRow("Total Estimated Expenditure", "${energy.totalEstimatedExpenditureKcal} kcal", ForgeRedBright)
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = ForgeSurfaceElevated,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, ForgeBorder)
                ) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Default.Info, null, tint = ForgeRed, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(energy.note, style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                    }
                }
            }
        }

        item {
            ForgeCard {
                ForgeSectionHeader(title = "Quick Weight & Waist Check-In")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightInput, onValueChange = { weightInput = it }, label = { Text("Weight (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = waistInput, onValueChange = { waistInput = it }, label = { Text("Waist (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                ForgePrimaryButton(
                    text = "Update Metrics",
                    icon = Icons.Default.Scale,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val w = weightInput.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(25.0, 350.0) ?: profile.currentWeightKg
                        val wa = waistInput.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(40.0, 220.0) ?: profile.waistCm
                        viewModel.recordBodyMeasurement(w, wa)
                    }
                )
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = ForgeGrey)
        Text(value, style = MaterialTheme.typography.labelMedium, color = valueColor)
    }
}
