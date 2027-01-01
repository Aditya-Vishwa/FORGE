package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.*
import com.example.ui.theme.*

@Composable
fun GoalCoachDashboardCard(
    plan: WeeklyTrainingPlan,
    workoutStreak: Int,
    onEditPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("coach_dashboard_card"),
        shape = MaterialTheme.shapes.medium,
        color = ForgeCharcoal,
        border = BorderStroke(1.dp, ForgeDarkRed)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(ForgeRedContainer.copy(alpha = 0.55f), ForgeCharcoal)
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ForgeBadgePill(plan.goalProfile.shortTitle, ForgeRed)
                    ForgeBadgePill(plan.experience.label, ForgeGrey)
                }
                TextButton(
                    onClick = onEditPlan,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("configure_plan_button")
                ) {
                    Icon(Icons.Default.Tune, null, tint = ForgeRedBright, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("PLAN", color = ForgeRedBright, style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "GOAL: ${plan.goal.label.uppercase()}",
                style = MaterialTheme.typography.headlineSmall,
                color = ForgeWhite
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Main Focus: ${plan.goalProfile.mainFocus}",
                style = MaterialTheme.typography.bodySmall,
                color = ForgeRedBright,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = plan.goalProfile.coachSummary,
                style = MaterialTheme.typography.bodySmall,
                color = ForgeGrey
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ForgeProgressRing(
                    progress = plan.completionFraction,
                    centerValue = "${(plan.completionFraction * 100).toInt()}%",
                    centerLabel = "WEEK",
                    size = 92.dp,
                    strokeWidth = 8.dp,
                    accentColor = if (plan.remainingCount == 0 && plan.scheduledTrainingCount > 0) ForgeSuccessColor else ForgeRed
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ForgeStatBadge("Done", "${plan.completedCount}/${plan.scheduledTrainingCount}", ForgeWhite, Modifier.weight(1f))
                        ForgeStatBadge("Left", "${plan.remainingCount}", if (plan.remainingCount > 0) ForgeRedBright else ForgeSuccessColor, Modifier.weight(1f))
                        ForgeStatBadge("Streak", "${workoutStreak}d", ForgeWarningColor, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (plan.equipment == TrainingEquipment.GYM) Icons.Default.FitnessCenter else Icons.Default.Home,
                            null,
                            tint = ForgeGrey,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            "${plan.equipment.label} · ${plan.trainingDaysPerWeek}d/wk · ${plan.targetDurationMin} min",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeGrey,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = ForgeBorder)
            Spacer(Modifier.height(10.dp))
            CoachMetaRow(Icons.Default.CalendarMonth, "Split", plan.goalProfile.recommendedSplit)
            Spacer(Modifier.height(6.dp))
            CoachMetaRow(Icons.Default.DirectionsRun, "Cardio", plan.goalProfile.cardioGuideline)
            Spacer(Modifier.height(6.dp))
            CoachMetaRow(Icons.AutoMirrored.Filled.TrendingUp, "Progression", plan.goalProfile.progressionRule)
        }
    }
}

@Composable
private fun CoachMetaRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, null, tint = ForgeRed, modifier = Modifier.size(15.dp).padding(top = 1.dp))
        Text(
            text = "$label: $text",
            style = MaterialTheme.typography.bodySmall,
            color = ForgeGrey
        )
    }
}

@Composable
fun WeeklyScheduleStrip(
    days: List<PlannedWorkoutDay>,
    selectedDayIndex: Int,
    todayDayIndex: Int,
    onSelectDay: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        days.forEach { day ->
            val isSelected = day.dayIndex == selectedDayIndex
            val isToday = day.dayIndex == todayDayIndex
            val bg = when {
                isSelected -> ForgeRed
                day.isCompletedThisWeek -> ForgeSuccessColor.copy(alpha = 0.16f)
                day.isRestDay -> ForgeBlack
                else -> ForgeCharcoal
            }
            val border = when {
                isSelected -> ForgeRed
                isToday -> ForgeRedBright
                day.isCompletedThisWeek -> ForgeSuccessColor
                else -> ForgeBorder
            }
            Surface(
                color = bg,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(if (isToday && !isSelected) 1.5.dp else 1.dp, border),
                modifier = Modifier
                    .widthIn(min = 64.dp)
                    .heightIn(min = 68.dp)
                    .clickable { onSelectDay(day.dayIndex) }
                    .testTag("plan_day_${day.dayIndex}")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (isToday) "${day.dayLabel}•" else day.dayLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected || day.isCompletedThisWeek) ForgeWhite else ForgeGrey
                    )
                    Spacer(Modifier.height(4.dp))
                    when {
                        day.isCompletedThisWeek -> Icon(
                            Icons.Default.CheckCircle,
                            "Completed",
                            tint = if (isSelected) ForgeWhite else ForgeSuccessColor,
                            modifier = Modifier.size(16.dp)
                        )
                        day.isRestDay -> Text(
                            "REST",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) ForgeWhite else ForgeGreyDim
                        )
                        day.includesDedicatedCore -> Text(
                            "CORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) ForgeWhite else ForgeRedBright
                        )
                        else -> Text(
                            day.focusTag.take(5),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) ForgeWhite else ForgeGrey
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlannedDayDetailCard(
    day: PlannedWorkoutDay,
    isToday: Boolean,
    isNextRecommended: Boolean,
    onStartWorkout: () -> Unit,
    onToggleComplete: () -> Unit,
    onPreviewExercise: (PlannedExercise) -> Unit,
    onSwapExercise: (PlannedExercise) -> Unit,
    estimatedKcal: Int = 0
) {
    var expanded by remember(day.dayIndex, day.title) { mutableStateOf(true) }

    ForgeCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("planned_day_detail_card"),
        borderColor = if (isToday || isNextRecommended) ForgeRed else ForgeBorder,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ForgeBadgePill(
                        text = when {
                            isToday -> "TODAY · ${day.focusTag}"
                            isNextRecommended -> "UP NEXT · ${day.focusTag}"
                            else -> "${day.dayLabel} · ${day.focusTag}"
                        },
                        color = if (day.isRestDay) ForgeGrey else ForgeRed
                    )
                    if (!day.isRestDay) {
                        ForgeBadgePill(
                            text = day.intensityLabel,
                            color = when (day.intensityLabel) {
                                "HIGH" -> ForgeRedBright
                                "MODERATE" -> ForgeWarningColor
                                else -> ForgeSuccessColor
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = day.title.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ForgeWhite
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (day.estimatedMinutes > 0) {
                        val restSuffix = if (day.exercises.isNotEmpty()) " (incl. rest)" else ""
                        val base = "~${day.estimatedMinutes} min$restSuffix · ${day.exercises.size} exercise${if (day.exercises.size == 1) "" else "s"}"
                        if (estimatedKcal > 0) "$base · ~$estimatedKcal kcal" else base
                    } else {
                        "Recovery & sleep priority"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
            }
            if (day.exercises.isNotEmpty()) {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        if (expanded) "Collapse exercises" else "Expand exercises",
                        tint = ForgeGrey
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = day.coachNote,
            style = MaterialTheme.typography.bodySmall,
            color = ForgeGrey
        )

        if (day.exercises.isNotEmpty()) {
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    day.exercises.forEach { ex ->
                        PlannedExerciseRow(
                            exercise = ex,
                            onPreview = { onPreviewExercise(ex) },
                            onSwap = { onSwapExercise(ex) }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!day.isRestDay || day.exercises.isNotEmpty()) {
                ForgePrimaryButton(
                    text = if (day.isRestDay) "Start Mobility" else "Start Workout",
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier.weight(1.35f),
                    testTag = "start_planned_workout_btn",
                    onClick = onStartWorkout
                )
            }
            ForgeOutlinedButton(
                text = if (day.isCompletedThisWeek) "Done ✓" else "Mark Done",
                icon = if (day.isCompletedThisWeek) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                borderColor = if (day.isCompletedThisWeek) ForgeSuccessColor else ForgeBorderStrong,
                contentColor = if (day.isCompletedThisWeek) ForgeSuccessColor else ForgeWhite,
                modifier = Modifier
                    .weight(1f)
                    .testTag("toggle_plan_done_btn"),
                onClick = onToggleComplete
            )
        }
    }
}

@Composable
private fun PlannedExerciseRow(
    exercise: PlannedExercise,
    onPreview: () -> Unit,
    onSwap: () -> Unit
) {
    Surface(
        color = ForgeSurfaceElevated,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, if (exercise.overloadSuggestion != null) ForgeWarningColor.copy(alpha = 0.6f) else ForgeBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExerciseThumbnailCard(
                    exerciseName = exercise.name,
                    onClick = onPreview
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = exercise.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = ForgeWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (exercise.isReplaced) {
                            ForgeBadgePill("SWAP", ForgeWarningColor)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${exercise.targetMuscle} · ${exercise.sets} × ${exercise.repsOrDuration} · Rest ${exercise.defaultRestSec}s",
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeRedBright,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${exercise.difficulty.label}${exercise.absSubGroup?.let { " · ${it.label}" } ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeGrey
                    )
                }
                IconButton(
                    onClick = onSwap,
                    modifier = Modifier.testTag("swap_ex_${exercise.id}")
                ) {
                    Icon(Icons.Default.SwapHoriz, "Replace exercise", tint = ForgeGrey)
                }
            }
            if (exercise.overloadSuggestion != null) {
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = ForgeWarningColor, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Overload: ${exercise.overloadSuggestion}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeWarningColor
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = exercise.instructions,
                style = MaterialTheme.typography.bodySmall,
                color = ForgeGrey
            )
        }
    }
}

@Composable
fun AbsCoreSpotlightCard(
    goal: FitnessGoal,
    coreSessionsPerWeek: Int,
    coreRecoveryNote: String,
    onOpenAbsCore: () -> Unit
) {
    val isCutPriority = goal == FitnessGoal.FAT_LOSS
    ForgeCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("abs_core_spotlight_card"),
        containerColor = if (isCutPriority) ForgeRedContainer.copy(alpha = 0.7f) else ForgeCharcoal,
        borderColor = if (isCutPriority) ForgeRed else ForgeBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    ForgeBadgePill(if (isCutPriority) "CUT PRIORITY" else "CORE FOCUS", ForgeRed)
                    ForgeBadgePill("$coreSessionsPerWeek× / WK", ForgeGrey)
                }
                Spacer(Modifier.height(6.dp))
                Text("DEDICATED ABS & CORE", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
            }
            Icon(Icons.Default.Bolt, null, tint = ForgeRedBright, modifier = Modifier.size(28.dp))
        }

        Spacer(Modifier.height(8.dp))
        Text(coreRecoveryNote, style = MaterialTheme.typography.bodySmall, color = ForgeWhite.copy(alpha = 0.9f))

        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TrainingCoachEngine.ABS_CORE_GUIDE_GROUPS.forEach { (group, list) ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(ForgeRedBright)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${group.label}: ",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForgeWhite
                    )
                    Text(
                        text = list.take(3).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Surface(
            color = ForgeBlack.copy(alpha = 0.55f),
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, ForgeBorder)
        ) {
            Row(
                modifier = Modifier.padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Info, null, tint = ForgeWarningColor, modifier = Modifier.size(16.dp).padding(top = 1.dp))
                Text(
                    text = TrainingCoachEngine.CORE_SPOT_REDUCTION_NOTE,
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        ForgePrimaryButton(
            text = "Open Abs & Core Workout",
            icon = Icons.Default.FitnessCenter,
            modifier = Modifier.fillMaxWidth(),
            testTag = "open_abs_core_btn",
            onClick = onOpenAbsCore
        )
    }
}

@Composable
fun OverloadHighlightsCard(tips: List<OverloadTip>) {
    ForgeCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = ForgeWarningColor)
            Text("COACH PROGRESSION INSIGHTS", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
        }
        Spacer(Modifier.height(8.dp))
        if (tips.isEmpty()) {
            Text(
                "Log 2+ working sets per exercise to unlock automatic progressive overload weight and rep suggestions.",
                style = MaterialTheme.typography.bodySmall,
                color = ForgeGrey
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tips.forEach { tip ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tip.exerciseName, style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                            Text("Last: ${tip.lastPerformance}", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        }
                        ForgeBadgePill(tip.recommendation, ForgeWarningColor)
                    }
                }
            }
        }
    }
}

@Composable
fun CoachSetupDialog(
    currentGoal: FitnessGoal,
    currentConfig: TrainingCoachConfig,
    onDismiss: () -> Unit,
    onSave: (FitnessGoal, ExperienceLevel, TrainingEquipment, Int, Int) -> Unit
) {
    var goal by remember { mutableStateOf(currentGoal) }
    var experience by remember { mutableStateOf(currentConfig.experience) }
    var equipment by remember { mutableStateOf(currentConfig.equipment) }
    var daysPerWeek by remember { mutableIntStateOf(currentConfig.daysPerWeek) }
    var durationMin by remember { mutableIntStateOf(currentConfig.durationMin) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = {
            Text("PERSONALIZE TRAINING PLAN", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("FITNESS GOAL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                FitnessGoal.entries.forEach { g ->
                    val sel = g == goal
                    Surface(
                        color = if (sel) ForgeRedContainer else ForgeSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { goal = g }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(g.label, style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                                Text(
                                    TrainingCoachEngine.goalProfile(g).mainFocus,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (sel) ForgeRedBright else ForgeGrey,
                                    maxLines = 2
                                )
                            }
                            if (sel) Icon(Icons.Default.CheckCircle, null, tint = ForgeRedBright)
                        }
                    }
                }

                Text("EXPERIENCE LEVEL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    ExperienceLevel.entries.forEach { exp ->
                        SelectableChip(
                            label = exp.label,
                            selected = exp == experience,
                            onClick = { experience = exp },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("AVAILABLE EQUIPMENT", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    TrainingEquipment.entries.forEach { eq ->
                        SelectableChip(
                            label = if (eq == TrainingEquipment.HOME) "Home" else "Full Gym",
                            selected = eq == equipment,
                            onClick = { equipment = eq },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("TRAINING DAYS PER WEEK: $daysPerWeek", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(3, 4, 5, 6).forEach { d ->
                        SelectableChip(
                            label = "${d}d",
                            selected = d == daysPerWeek,
                            onClick = { daysPerWeek = d },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text("TARGET DURATION: $durationMin MIN", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(25, 35, 45, 60, 75).forEach { m ->
                        SelectableChip(
                            label = "${m}m",
                            selected = m == durationMin,
                            onClick = { durationMin = m },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(goal, experience, equipment, daysPerWeek, durationMin) }) {
                Text("APPLY PLAN", color = ForgeRedBright, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = ForgeGrey)
            }
        }
    )
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) ForgeRed else ForgeSurfaceElevated,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, if (selected) ForgeRed else ForgeBorder),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = ForgeWhite, maxLines = 1)
        }
    }
}

@Composable
fun ReplaceExerciseDialog(
    exercise: PlannedExercise,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
    onResetOriginal: () -> Unit
) {
    val sameCategory = remember(exercise) {
        DEFAULT_EXERCISES
            .filter { it.category == exercise.category && !it.name.equals(exercise.name, ignoreCase = true) }
            .map { it.name }
    }
    val options = remember(exercise) {
        (exercise.alternatives + sameCategory)
            .distinct()
            .filter { !it.equals(exercise.name, ignoreCase = true) }
            .take(8)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("REPLACE EXERCISE", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Current: ${exercise.name} (${exercise.targetMuscle})",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
                options.forEach { alt ->
                    val isRecommended = alt in exercise.alternatives
                    Surface(
                        color = ForgeSurfaceElevated,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (isRecommended) ForgeDarkRed else ForgeBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { onSelect(alt) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(alt, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite, modifier = Modifier.weight(1f))
                            if (isRecommended) ForgeBadgePill("BEST FIT", ForgeRed)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (exercise.isReplaced) {
                TextButton(onClick = onResetOriginal) {
                    Text("RESTORE DEFAULT", color = ForgeWarningColor, style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CLOSE", color = ForgeGrey) }
        }
    )
}
