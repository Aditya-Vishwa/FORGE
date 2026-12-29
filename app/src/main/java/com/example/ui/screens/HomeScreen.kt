package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import java.util.Locale

private data class QuickAccessItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    viewModel: ForgeViewModel,
    onOpenDiet: () -> Unit,
    onOpenRunning: () -> Unit,
    onOpenSkipping: () -> Unit,
    onOpenStrength: () -> Unit,
    onOpenCycling: () -> Unit,
    onOpenHiking: () -> Unit,
    onOpenScanner: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenStreaks: () -> Unit,
    onOpenEnergyBalance: () -> Unit
) {
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val todayMeals by viewModel.todayMeals.collectAsStateWithLifecycle()
    val todayWorkouts by viewModel.todayWorkouts.collectAsStateWithLifecycle()
    val allWorkouts by viewModel.allWorkouts.collectAsStateWithLifecycle()
    val challengeTasks by viewModel.challengeTasks.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedChallengeDay.collectAsStateWithLifecycle()
    val currentDateKey by viewModel.currentDateKey.collectAsStateWithLifecycle()
    val streaks by viewModel.streaks.collectAsStateWithLifecycle()
    val energy by viewModel.energyBalance.collectAsStateWithLifecycle()
    val activePlan by viewModel.activeDietPlan.collectAsStateWithLifecycle()

    var showReorderDialog by remember { mutableStateOf(false) }

    val orderedSections = remember(profile.dashboardOrderCsv) {
        DashboardSection.parseOrder(profile.dashboardOrderCsv)
    }

    val caloriesIn = todayMeals.sumOf { it.calories }
    val proteinG = todayMeals.sumOf { it.proteinG }
    val carbsG = todayMeals.sumOf { it.carbsG }
    val fatG = todayMeals.sumOf { it.fatG }
    val durationSec = todayWorkouts.sumOf { it.durationSec }
    val distanceM = todayWorkouts.sumOf { it.distanceMeters }
    val stepsToday = todayWorkouts.sumOf { it.steps }

    val dayTasks = challengeTasks.filter { it.dayNumber == selectedDay }
    val tasksDone = dayTasks.count { it.isCompleted }
    val taskPct = if (dayTasks.isNotEmpty()) (tasksDone * 100) / dayTasks.size else 0

    val displayDate = remember(currentDateKey) {
        ForgeFormatters.displayDate(currentDateKey)
    }

    val weeklyPoints = remember(allWorkouts, currentDateKey) {
        (6 downTo 0).map { daysAgo ->
            val key = ForgeFormatters.dateKeyDaysAgo(daysAgo)
            val mins = allWorkouts.filter { it.dateKey == key }.sumOf { it.durationSec } / 60f
            ChartPoint(ForgeFormatters.shortDayLabel(daysAgo), mins)
        }
    }

    val quickCards = remember(selectedDay) {
        listOf(
            QuickAccessItem("Diet & Fasting", "Macros & timer", Icons.Default.Restaurant, "qa_diet", onOpenDiet),
            QuickAccessItem("Running", "GPS & pace", Icons.AutoMirrored.Filled.DirectionsRun, "qa_running", onOpenRunning),
            QuickAccessItem("Skipping", "Jump counter", Icons.Default.Bolt, "qa_skipping", onOpenSkipping),
            QuickAccessItem("Strength Training", "Sets & volume", Icons.Default.FitnessCenter, "qa_strength", onOpenStrength),
            QuickAccessItem("Cycling", "Speed & route", Icons.Default.PedalBike, "qa_cycling", onOpenCycling),
            QuickAccessItem("Hiking", "Elevation & trail", Icons.Default.Terrain, "qa_hiking", onOpenHiking),
            QuickAccessItem("Calorie Counter", "AI food scanner", Icons.Default.CameraAlt, "qa_scanner", onOpenScanner),
            QuickAccessItem("Daily Challenges", "Habits & Day $selectedDay", Icons.Default.Checklist, "qa_challenges", onOpenChallenges),
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Top Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(ForgeRed)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "FORGE",
                            style = MaterialTheme.typography.headlineLarge,
                            color = ForgeWhite
                        )
                    }
                    Text(
                        text = "BUILD YOURSELF. EVERY SINGLE DAY.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeGrey
                    )
                }
                Row {
                    IconButton(
                        onClick = onOpenStreaks,
                        modifier = Modifier.testTag("home_streaks_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streaks & Achievements",
                            tint = ForgeRed
                        )
                    }
                    IconButton(
                        onClick = { showReorderDialog = true },
                        modifier = Modifier.testTag("home_customize_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Customize Dashboard",
                            tint = ForgeWhite
                        )
                    }
                }
            }
        }

        items(orderedSections, key = { it.key }) { section ->
            when (section) {
                DashboardSection.HERO_STREAK -> {
                    ForgeHeroBanner(
                        imageRes = R.drawable.img_hero_forge,
                        contentDescription = "Forge strength training hero",
                        eyebrow = "$displayDate · DAY $selectedDay",
                        headline = if (profile.name.isBlank()) "EXECUTE TODAY" else profile.name,
                        subtext = profile.currentTrainingPlan,
                        trailing = {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = ForgeRed,
                                modifier = Modifier
                                    .clickable(onClick = onOpenStreaks)
                                    .testTag("streak_pill")
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${streaks.overallStreak}",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = ForgeWhite
                                    )
                                    Text(
                                        text = "STREAK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForgeWhite.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    )
                }

                DashboardSection.CALORIE_MACROS -> {
                    ForgeCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_calories_card"),
                        onClick = onOpenEnergyBalance
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ForgeSectionHeader(
                                title = "Energy & Macros",
                                subtitle = "Tap for BMR / TDEE breakdown",
                                modifier = Modifier.weight(1f)
                            )
                            ForgeBadgePill(
                                text = "${energy.netBalanceKcal} NET",
                                color = if (energy.netBalanceKcal <= 0) ForgeSuccessColor else ForgeRed
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ForgeStatBadge("Consumed", "$caloriesIn kcal", ForgeWhite, Modifier.weight(1f))
                            ForgeStatBadge("Burned", "${energy.recordedExerciseKcal} kcal", ForgeRed, Modifier.weight(1f))
                            ForgeStatBadge("Target", "${energy.targetCaloriesKcal} kcal", ForgeGrey, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(14.dp))
                        ForgeProgressBar(
                            label = "Protein",
                            valueText = String.format(Locale.US, "%.0f / %d g", proteinG, activePlan?.proteinTargetG ?: 170),
                            progress = proteinG.toFloat() / (activePlan?.proteinTargetG ?: 170).coerceAtLeast(1),
                            color = ForgeProteinColor
                        )
                        Spacer(Modifier.height(10.dp))
                        ForgeProgressBar(
                            label = "Carbohydrates",
                            valueText = String.format(Locale.US, "%.0f / %d g", carbsG, activePlan?.carbsTargetG ?: 200),
                            progress = carbsG.toFloat() / (activePlan?.carbsTargetG ?: 200).coerceAtLeast(1),
                            color = ForgeCarbColor
                        )
                        Spacer(Modifier.height(10.dp))
                        ForgeProgressBar(
                            label = "Fats",
                            valueText = String.format(Locale.US, "%.0f / %d g", fatG, activePlan?.fatTargetG ?: 65),
                            progress = fatG.toFloat() / (activePlan?.fatTargetG ?: 65).coerceAtLeast(1),
                            color = ForgeFatColor
                        )
                    }
                }

                DashboardSection.DAILY_ACTIVITY -> {
                    ForgeCard(modifier = Modifier.fillMaxWidth()) {
                        ForgeSectionHeader(title = "Today's Output")
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ForgeStatBadge(
                                label = "Duration",
                                value = "${durationSec / 60} min",
                                accent = ForgeWhite,
                                modifier = Modifier.weight(1f)
                            )
                            ForgeStatBadge(
                                label = "Distance",
                                value = ForgeFormatters.formatDistance(distanceM, profile.useMetric),
                                accent = ForgeRed,
                                modifier = Modifier.weight(1f)
                            )
                            ForgeStatBadge(
                                label = "Steps",
                                value = "$stepsToday",
                                accent = ForgeWhite,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        ForgeProgressBar(
                            label = "Daily Step Target",
                            valueText = "$stepsToday / ${profile.dailyStepsTarget}",
                            progress = stepsToday.toFloat() / profile.dailyStepsTarget.coerceAtLeast(1),
                            color = ForgeRed
                        )
                    }
                }

                DashboardSection.TASKS_WEEKLY -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ForgeCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_tasks_card"),
                            onClick = onOpenChallenges
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "DAY $selectedDay CHECKLIST",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = ForgeWhite
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "$tasksDone of ${dayTasks.size} tasks executed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForgeGrey
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "PLAN: ${profile.currentTrainingPlan}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ForgeRed,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                ForgeProgressRing(
                                    progress = taskPct / 100f,
                                    centerValue = "$taskPct%",
                                    centerLabel = "DONE",
                                    size = 84.dp,
                                    strokeWidth = 7.dp
                                )
                            }
                        }

                        ForgeInteractiveBarChart(
                            title = "Weekly Training Minutes",
                            unit = "min",
                            points = weeklyPoints,
                            accentColor = ForgeRed
                        )
                    }
                }

                DashboardSection.QUICK_ACCESS -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ForgeSectionHeader(
                            title = "Quick Access",
                            subtitle = "Jump straight into any FORGE module"
                        )
                        quickCards.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { item ->
                                    ForgeCard(
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag(item.tag),
                                        onClick = item.onClick,
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = MaterialTheme.shapes.small,
                                                color = ForgeRedContainer,
                                                border = BorderStroke(1.dp, ForgeDarkRed)
                                            ) {
                                                Icon(
                                                    imageVector = item.icon,
                                                    contentDescription = item.title,
                                                    tint = ForgeRed,
                                                    modifier = Modifier
                                                        .padding(8.dp)
                                                        .size(18.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = ForgeWhite,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = item.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = ForgeGrey,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReorderDialog) {
        DashboardReorderDialog(
            currentOrder = orderedSections,
            onDismiss = { showReorderDialog = false },
            onSave = { newOrder ->
                viewModel.updateDashboardOrder(newOrder)
                showReorderDialog = false
            }
        )
    }
}

@Composable
private fun DashboardReorderDialog(
    currentOrder: List<DashboardSection>,
    onDismiss: () -> Unit,
    onSave: (List<DashboardSection>) -> Unit
) {
    val items = remember { mutableStateListOf<DashboardSection>().apply { addAll(currentOrder) } }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = {
            Text(
                text = "CUSTOMIZE DASHBOARD",
                style = MaterialTheme.typography.headlineSmall,
                color = ForgeWhite
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Reorder home dashboard sections to prioritize what matters most.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
                items.forEachIndexed { idx, section ->
                    Surface(
                        color = ForgeSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, ForgeBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${idx + 1}. ${section.label}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForgeWhite,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Medium
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        if (idx > 0) {
                                            val tmp = items[idx - 1]
                                            items[idx - 1] = items[idx]
                                            items[idx] = tmp
                                        }
                                    },
                                    enabled = idx > 0
                                ) {
                                    Icon(Icons.Default.ArrowUpward, "Move up", tint = if (idx > 0) ForgeWhite else ForgeGreyDim)
                                }
                                IconButton(
                                    onClick = {
                                        if (idx < items.lastIndex) {
                                            val tmp = items[idx + 1]
                                            items[idx + 1] = items[idx]
                                            items[idx] = tmp
                                        }
                                    },
                                    enabled = idx < items.lastIndex
                                ) {
                                    Icon(Icons.Default.ArrowDownward, "Move down", tint = if (idx < items.lastIndex) ForgeWhite else ForgeGreyDim)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(items.toList()) }) {
                Text("SAVE ORDER", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = ForgeGrey)
            }
        }
    )
}
