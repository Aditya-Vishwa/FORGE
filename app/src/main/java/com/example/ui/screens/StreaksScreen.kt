package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel

@Composable
fun StreaksScreen(
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val streaks by viewModel.streaks.collectAsStateWithLifecycle()
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()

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
                title = "Streaks & Badges",
                subtitle = "Consistent execution without punishing rest days",
                onBack = onBack
            )
        }

        item {
            ForgeCard(borderColor = ForgeRed, containerColor = ForgeRedContainer) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("CONSECUTIVE ACTIVE DAYS", style = MaterialTheme.typography.labelSmall, color = ForgeRedBright)
                        Text("${streaks.overallStreak} DAYS", style = MaterialTheme.typography.displayLarge, color = ForgeWhite)
                        Text("Total active days logged: ${streaks.totalActiveDays}", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                    }
                    Icon(Icons.Default.LocalFireDepartment, null, tint = ForgeRedBright, modifier = Modifier.size(56.dp))
                }
            }
        }

        item {
            ForgeCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Workout", "${streaks.workoutStreak}d", ForgeRed, Modifier.weight(1f))
                    ForgeStatBadge("Running", "${streaks.runningStreak}d", ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("Nutrition", "${streaks.nutritionStreak}d", ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("Fasting", "${streaks.fastingStreak}d", ForgeGrey, Modifier.weight(1f))
                }
            }
        }

        item {
            ForgeCard {
                ForgeSectionHeader(title = "Streak Rules")
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Protect Scheduled Rest Days", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                        Text("Rest days won't break your active streak", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                    }
                    Switch(
                        checked = profile.allowRestDaysInStreak,
                        onCheckedChange = { viewModel.saveProfile(profile.copy(allowRestDaysInStreak = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = ForgeWhite, checkedTrackColor = ForgeRed)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("WHAT COUNTS AS A COMPLETED DAY?", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(4.dp))
                listOf(
                    "workout_or_tasks" to "Any Workout, Meal, or Completed Fast",
                    "workout_only" to "Recorded Workout Only",
                    "nutrition_only" to "Logged Meals Only",
                    "both" to "Both Workout AND Nutrition Logged"
                ).forEach { (rule, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { viewModel.saveProfile(profile.copy(qualifiedDayRule = rule)) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = profile.qualifiedDayRule == rule, onClick = { viewModel.saveProfile(profile.copy(qualifiedDayRule = rule)) }, colors = RadioButtonDefaults.colors(selectedColor = ForgeRed))
                        Text(label, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
                    }
                }
            }
        }

        item {
            ForgeSectionHeader(
                title = "Achievements",
                subtitle = "${achievements.count { it.unlockedAtMs != null }} / ${achievements.size} unlocked"
            )
        }

        items(achievements, key = { it.id }) { ach ->
            val unlocked = ach.unlockedAtMs != null
            val ratio = (ach.currentValue.toFloat() / ach.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
            ForgeCard(
                borderColor = if (unlocked) ForgeRed else ForgeBorder,
                containerColor = if (unlocked) ForgeRedContainer else ForgeCharcoal
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = if (unlocked) ForgeRed else ForgeSurfaceHigh,
                        border = BorderStroke(1.dp, if (unlocked) ForgeRedBright else ForgeBorder),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (unlocked) Icons.Default.EmojiEvents else Icons.Default.Lock,
                                contentDescription = ach.title,
                                tint = if (unlocked) ForgeWhite else ForgeGreyDim
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ach.title.uppercase(), style = MaterialTheme.typography.titleSmall, color = if (unlocked) ForgeWhite else ForgeGrey)
                        Text(ach.subtitle, style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        Spacer(Modifier.height(6.dp))
                        ForgeProgressBar(
                            label = ach.category,
                            valueText = if (unlocked) "UNLOCKED" else "${ach.currentValue} / ${ach.targetValue}",
                            progress = ratio,
                            color = if (unlocked) ForgeRedBright else ForgeGrey
                        )
                    }
                }
            }
        }
    }
}
