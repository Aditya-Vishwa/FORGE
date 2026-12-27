package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.DietPlanEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.MealLogEntity
import com.example.domain.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class DietTab(val label: String) {
    DIARY("DIARY"),
    FASTING("FASTING"),
    FOODS("FOOD DB"),
    PLANS("PLANS")
}

@Composable
fun DietScreen(
    viewModel: ForgeViewModel,
    onOpenScanner: () -> Unit,
    onOpenEnergyBalance: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(DietTab.DIARY) }
    val todayMeals by viewModel.todayMeals.collectAsStateWithLifecycle()
    val waterMl by viewModel.todayWaterMl.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val activePlan by viewModel.activeDietPlan.collectAsStateWithLifecycle()
    val dietPlans by viewModel.dietPlans.collectAsStateWithLifecycle()
    val allFoods by viewModel.allFoods.collectAsStateWithLifecycle()
    val activeFast by viewModel.activeFast.collectAsStateWithLifecycle()
    val allFasts by viewModel.allFasts.collectAsStateWithLifecycle()
    val customFastH by viewModel.customFastingHours.collectAsStateWithLifecycle()
    val customEatH by viewModel.customEatingHours.collectAsStateWithLifecycle()
    val streaks by viewModel.streaks.collectAsStateWithLifecycle()

    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var showCreatePlanDialog by remember { mutableStateOf(false) }
    var logFoodTarget by remember { mutableStateOf<FoodItemEntity?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSchedule by remember { mutableStateOf(FastingSchedule.F_16_8) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeFast != null) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val totalCals = todayMeals.sumOf { it.calories }
    val totalProtein = todayMeals.sumOf { it.proteinG }
    val totalCarbs = todayMeals.sumOf { it.carbsG }
    val totalFat = todayMeals.sumOf { it.fatG }
    val totalFibre = todayMeals.sumOf { it.fibreG }
    val totalSugar = todayMeals.sumOf { it.sugarG }
    val totalSodium = todayMeals.sumOf { it.sodiumMg }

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
                imageRes = R.drawable.img_nutrition_banner,
                contentDescription = "High protein meal nutrition banner",
                eyebrow = activePlan?.name ?: "NUTRITION & FASTING",
                headline = "$totalCals / ${activePlan?.calorieTarget ?: 2100} KCAL",
                subtext = "Tap AI Scan to analyze any meal photograph",
                height = 148.dp,
                trailing = {
                    ForgePrimaryButton(
                        text = "AI SCAN",
                        icon = Icons.Default.CameraAlt,
                        onClick = onOpenScanner,
                        testTag = "diet_ai_scan_button"
                    )
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DietTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clickable { selectedTab = tab }
                            .testTag("diet_tab_${tab.name.lowercase()}"),
                        color = if (selected) ForgeRed else ForgeCharcoal,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, if (selected) ForgeRed else ForgeBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ForgeWhite else ForgeGrey
                            )
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            DietTab.DIARY -> {
                item {
                    ForgeCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenEnergyBalance
                    ) {
                        ForgeSectionHeader(
                            title = "Daily Breakdown",
                            actionLabel = "Energy Balance",
                            onActionClick = onOpenEnergyBalance
                        )
                        Spacer(Modifier.height(10.dp))
                        ForgeProgressBar("Protein", String.format(Locale.US, "%.0f / %d g", totalProtein, activePlan?.proteinTargetG ?: 175), totalProtein.toFloat() / (activePlan?.proteinTargetG ?: 175).coerceAtLeast(1), ForgeProteinColor)
                        Spacer(Modifier.height(8.dp))
                        ForgeProgressBar("Carbs", String.format(Locale.US, "%.0f / %d g", totalCarbs, activePlan?.carbsTargetG ?: 190), totalCarbs.toFloat() / (activePlan?.carbsTargetG ?: 190).coerceAtLeast(1), ForgeCarbColor)
                        Spacer(Modifier.height(8.dp))
                        ForgeProgressBar("Fat", String.format(Locale.US, "%.0f / %d g", totalFat, activePlan?.fatTargetG ?: 65), totalFat.toFloat() / (activePlan?.fatTargetG ?: 65).coerceAtLeast(1), ForgeFatColor)
                        Spacer(Modifier.height(8.dp))
                        ForgeProgressBar("Fibre", String.format(Locale.US, "%.0f / %d g", totalFibre, activePlan?.fibreTargetG ?: 32), totalFibre.toFloat() / (activePlan?.fibreTargetG ?: 32).coerceAtLeast(1), ForgeFibreColor)
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(String.format(Locale.US, "Sugar: %.1fg", totalSugar), style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                            Text(String.format(Locale.US, "Sodium: %.0fmg", totalSodium), style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                        }
                    }
                }

                item {
                    ForgeCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("HYDRATION", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
                                Text("$waterMl / ${profile.waterTargetMl} ml", style = MaterialTheme.typography.labelMedium, color = ForgeWaterColor)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { viewModel.addWater(250) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text("+250", color = ForgeWhite, style = MaterialTheme.typography.labelLarge)
                                }
                                OutlinedButton(onClick = { viewModel.addWater(500) }, modifier = Modifier.heightIn(min = 48.dp)) {
                                    Text("+500", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        ForgeProgressBar("Water Target", "${((waterMl * 100) / profile.waterTargetMl.coerceAtLeast(1)).coerceAtMost(100)}%", waterMl.toFloat() / profile.waterTargetMl.coerceAtLeast(1), ForgeWaterColor)
                    }
                }

                item {
                    ForgeSectionHeader(
                        title = "Today's Meals",
                        actionLabel = "+ Add Food",
                        onActionClick = { selectedTab = DietTab.FOODS }
                    )
                }

                if (todayMeals.isEmpty()) {
                    item {
                        ForgeEmptyState(
                            icon = Icons.Default.Restaurant,
                            title = "No Meals Logged Today",
                            message = "Scan a meal with AI camera or pick from the Food Database.",
                            actionLabel = "Scan Food",
                            onAction = onOpenScanner
                        )
                    }
                } else {
                    items(todayMeals, key = { it.id }) { meal ->
                        ForgeCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(meal.foodName, style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                                        Spacer(Modifier.width(6.dp))
                                        ForgeBadgePill(meal.mealType, if (meal.source == "ai_scan") ForgeRed else ForgeGrey)
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        String.format(Locale.US, "%d kcal · P %.0fg · C %.0fg · F %.0fg · %s", meal.calories, meal.proteinG, meal.carbsG, meal.fatG, meal.portionDesc),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ForgeGrey
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteMeal(meal) }) {
                                    Icon(Icons.Default.DeleteOutline, "Delete meal", tint = ForgeGreyDim)
                                }
                            }
                        }
                    }
                }
            }

            DietTab.FASTING -> {
                item {
                    ForgeCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ForgeSectionHeader(title = "Intermittent Fasting", modifier = Modifier.weight(1f))
                            ForgeBadgePill("${streaks.fastingStreak}D STREAK", ForgeRed)
                        }
                        Spacer(Modifier.height(12.dp))

                        val fast = activeFast
                        if (fast != null) {
                            val elapsedMs = (nowMs - fast.startTimeMs).coerceAtLeast(0L)
                            val totalMs = (fast.targetEndTimeMs - fast.startTimeMs).coerceAtLeast(1L)
                            val remainingMs = (fast.targetEndTimeMs - nowMs).coerceAtLeast(0L)
                            val progress = (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ForgeProgressRing(
                                    progress = progress,
                                    centerValue = ForgeFormatters.formatDuration(elapsedMs / 1000L),
                                    centerLabel = if (remainingMs == 0L) "TARGET HIT" else "FASTING",
                                    size = 164.dp,
                                    strokeWidth = 12.dp,
                                    accentColor = if (remainingMs == 0L) ForgeSuccessColor else ForgeRed
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "${fast.scheduleLabel} · Remaining: ${ForgeFormatters.formatDuration(remainingMs / 1000L)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForgeGrey
                                )
                                val fmt = remember { SimpleDateFormat("EEE h:mm a", Locale.US) }
                                Text(
                                    text = "Ends ${fmt.format(Date(fast.targetEndTimeMs))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeWhite
                                )
                                Spacer(Modifier.height(14.dp))
                                ForgePrimaryButton(
                                    text = if (remainingMs == 0L) "Complete Fast" else "End Fast Early",
                                    onClick = { viewModel.endFast(fast) },
                                    containerColor = if (remainingMs == 0L) ForgeSuccessColor else ForgeDarkRed,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FastingSchedule.entries.forEach { sched ->
                                    val sel = sched == selectedSchedule
                                    Surface(
                                        color = if (sel) ForgeRed else ForgeSurfaceElevated,
                                        shape = MaterialTheme.shapes.small,
                                        border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .clickable { selectedSchedule = sched }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Text(sched.id.uppercase(), style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(selectedSchedule.label, style = MaterialTheme.typography.titleMedium, color = ForgeWhite)
                            val effFast = if (selectedSchedule == FastingSchedule.CUSTOM) customFastH else selectedSchedule.fastingHours
                            val effEat = if (selectedSchedule == FastingSchedule.CUSTOM) customEatH else selectedSchedule.eatingHours
                            Text("$effFast hours fasting · $effEat hours eating window", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)

                            if (selectedSchedule == FastingSchedule.CUSTOM) {
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = { viewModel.saveCustomFastingWindow((customFastH - 1).coerceAtLeast(10), 24 - (customFastH - 1).coerceAtLeast(10)) }) {
                                        Text("-1h", color = ForgeWhite)
                                    }
                                    Text("${customFastH}h : ${24 - customFastH}h", style = MaterialTheme.typography.labelMedium, color = ForgeRed)
                                    OutlinedButton(onClick = { viewModel.saveCustomFastingWindow((customFastH + 1).coerceAtMost(20), 24 - (customFastH + 1).coerceAtMost(20)) }) {
                                        Text("+1h", color = ForgeWhite)
                                    }
                                }
                            }

                            selectedSchedule.warning?.let { warning ->
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    color = ForgeRedContainer,
                                    shape = MaterialTheme.shapes.small,
                                    border = BorderStroke(1.dp, ForgeWarningColor)
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                                        Icon(Icons.Default.Warning, null, tint = ForgeWarningColor, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(warning, style = MaterialTheme.typography.bodySmall, color = ForgeWhite)
                                    }
                                }
                            }

                            Spacer(Modifier.height(14.dp))
                            ForgePrimaryButton(
                                text = "Start ${effFast}H Fast",
                                icon = Icons.Default.Timer,
                                onClick = { viewModel.startFast(selectedSchedule, effFast) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "start_fast_button"
                            )
                        }
                    }
                }

                // Weekly fasting calendar
                item {
                    ForgeCard(modifier = Modifier.fillMaxWidth()) {
                        ForgeSectionHeader(title = "Weekly Calendar")
                        Spacer(Modifier.height(10.dp))
                        val completedDates = allFasts.filter { it.isCompleted }.map {
                            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it.endTimeMs ?: it.startTimeMs))
                        }.toSet()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            (6 downTo 0).forEach { ago ->
                                val key = ForgeFormatters.dateKeyDaysAgo(ago)
                                val hit = key in completedDates
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(ForgeFormatters.shortDayLabel(ago), style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                                    Spacer(Modifier.height(4.dp))
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = if (hit) ForgeRed else ForgeSurfaceElevated,
                                        border = BorderStroke(1.dp, if (hit) ForgeRed else ForgeBorder),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (hit) Icon(Icons.Default.Check, null, tint = ForgeWhite, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (allFasts.isNotEmpty()) {
                    item { ForgeSectionHeader(title = "Fasting History") }
                    items(allFasts.take(10), key = { it.id }) { f ->
                        val fmt = SimpleDateFormat("MMM d, h:mm a", Locale.US)
                        ForgeCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(f.scheduleLabel, style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                                    Text("Started ${fmt.format(Date(f.startTimeMs))}", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                                }
                                ForgeBadgePill(if (f.isCompleted) "DONE" else if (f.endTimeMs == null) "LIVE" else "EARLY", if (f.isCompleted) ForgeSuccessColor else ForgeRed)
                            }
                        }
                    }
                }
            }

            DietTab.FOODS -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search food database...") },
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = ForgeGrey) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showCustomFoodDialog = true }) {
                            Icon(Icons.Default.AddCircle, "Add custom food", tint = ForgeRed)
                        }
                    }
                }
                val filtered = allFoods.filter {
                    searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true) || it.brand.contains(searchQuery, ignoreCase = true)
                }
                items(filtered, key = { it.id }) { food ->
                    ForgeCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { logFoodTarget = food },
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(food.name, style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                                    if (food.isCustom) {
                                        Spacer(Modifier.width(6.dp))
                                        ForgeBadgePill("CUSTOM", ForgeRed)
                                    }
                                }
                                Text(
                                    String.format(Locale.US, "%s · %d kcal · P %.1fg · C %.1fg · F %.1fg · Fib %.1fg", food.servingDesc, food.calories, food.proteinG, food.carbsG, food.fatG, food.fibreG),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeGrey
                                )
                            }
                            Icon(Icons.Default.Add, "Log food", tint = ForgeRed)
                        }
                    }
                }
            }

            DietTab.PLANS -> {
                item {
                    ForgeSectionHeader(
                        title = "Diet Plans",
                        actionLabel = "+ New Plan",
                        onActionClick = { showCreatePlanDialog = true }
                    )
                }
                items(dietPlans, key = { it.id }) { plan ->
                    ForgeCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { viewModel.selectDietPlan(plan.id) },
                        borderColor = if (plan.isActive) ForgeRed else ForgeBorder
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(plan.name.uppercase(), style = MaterialTheme.typography.titleMedium, color = ForgeWhite)
                                    if (plan.isActive) {
                                        Spacer(Modifier.width(8.dp))
                                        ForgeBadgePill("ACTIVE", ForgeRed)
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(plan.description, style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "${plan.calorieTarget} kcal · P ${plan.proteinTargetG}g · C ${plan.carbsTargetG}g · F ${plan.fatTargetG}g · ${plan.fastingHours}:${plan.eatingHours}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeRedBright
                                )
                            }
                            if (!plan.isActive) {
                                IconButton(onClick = { viewModel.deleteDietPlan(plan) }) {
                                    Icon(Icons.Default.DeleteOutline, "Delete plan", tint = ForgeGreyDim)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    logFoodTarget?.let { food ->
        LogFoodPortionDialog(
            food = food,
            onDismiss = { logFoodTarget = null },
            onConfirm = { mealType, multiplier ->
                viewModel.logMeal(
                    MealLogEntity(
                        dateKey = ForgeFormatters.todayKey(),
                        mealType = mealType.label,
                        foodName = food.name,
                        portionDesc = String.format(Locale.US, "%.1f× %s", multiplier, food.servingDesc),
                        portionMultiplier = multiplier,
                        calories = (food.calories * multiplier).toInt(),
                        proteinG = food.proteinG * multiplier,
                        carbsG = food.carbsG * multiplier,
                        fatG = food.fatG * multiplier,
                        fibreG = food.fibreG * multiplier,
                        sugarG = food.sugarG * multiplier,
                        sodiumMg = food.sodiumMg * multiplier,
                        source = "database"
                    )
                )
                logFoodTarget = null
            }
        )
    }

    if (showCustomFoodDialog) {
        AddCustomFoodDialog(
            onDismiss = { showCustomFoodDialog = false },
            onSave = { food ->
                viewModel.addFoodToDb(food)
                showCustomFoodDialog = false
            }
        )
    }

    if (showCreatePlanDialog) {
        CreateDietPlanDialog(
            onDismiss = { showCreatePlanDialog = false },
            onSave = { plan ->
                viewModel.saveDietPlan(plan, activate = true)
                showCreatePlanDialog = false
            }
        )
    }
}

@Composable
private fun LogFoodPortionDialog(
    food: FoodItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (MealType, Double) -> Unit
) {
    var mealType by remember { mutableStateOf(MealType.LUNCH) }
    var multText by remember { mutableStateOf("1.0") }
    val mult = multText.toDoubleOrNull()?.coerceIn(0.1, 20.0) ?: 1.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("LOG ${food.name.uppercase()}", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${(food.calories * mult).toInt()} kcal · P ${String.format(Locale.US, "%.1f", food.proteinG * mult)}g · C ${String.format(Locale.US, "%.1f", food.carbsG * mult)}g · F ${String.format(Locale.US, "%.1f", food.fatG * mult)}g", color = ForgeRedBright, style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(value = multText, onValueChange = { multText = it }, label = { Text("Portion multiplier (× ${food.servingDesc})") }, singleLine = true)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MealType.entries.forEach { mt ->
                        val sel = mt == mealType
                        Surface(
                            color = if (sel) ForgeRed else ForgeSurfaceElevated,
                            shape = MaterialTheme.shapes.extraSmall,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { mealType = mt }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(mt.label.take(5).uppercase(), style = MaterialTheme.typography.labelSmall, color = ForgeWhite)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(mealType, mult) }) {
                Text("LOG MEAL", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) }
        }
    )
}

@Composable
private fun AddCustomFoodDialog(
    onDismiss: () -> Unit,
    onSave: (FoodItemEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var serving by remember { mutableStateOf("100 g") }
    var cals by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var fibre by remember { mutableStateOf("0") }
    var sugar by remember { mutableStateOf("0") }
    var sodium by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("ADD CUSTOM FOOD / RECIPE", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food / Recipe Name") }, singleLine = true)
                OutlinedTextField(value = serving, onValueChange = { serving = it }, label = { Text("Serving Size") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cals, onValueChange = { cals = it }, label = { Text("kcal") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Prot (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it }, label = { Text("Carbs (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fibre, onValueChange = { fibre = it }, label = { Text("Fibre (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = sugar, onValueChange = { sugar = it }, label = { Text("Sugar (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = sodium, onValueChange = { sodium = it }, label = { Text("Na (mg)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && (cals.toIntOrNull() ?: 0) >= 0) {
                    onSave(
                        FoodItemEntity(
                            name = name.trim(),
                            brand = "Custom",
                            servingDesc = serving.ifBlank { "1 serving" },
                            calories = cals.toIntOrNull() ?: 0,
                            proteinG = protein.toDoubleOrNull() ?: 0.0,
                            carbsG = carbs.toDoubleOrNull() ?: 0.0,
                            fatG = fat.toDoubleOrNull() ?: 0.0,
                            fibreG = fibre.toDoubleOrNull() ?: 0.0,
                            sugarG = sugar.toDoubleOrNull() ?: 0.0,
                            sodiumMg = sodium.toDoubleOrNull() ?: 0.0,
                            isCustom = true
                        )
                    )
                }
            }) { Text("SAVE FOOD", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) }
        }
    )
}

@Composable
private fun CreateDietPlanDialog(
    onDismiss: () -> Unit,
    onSave: (DietPlanEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("2200") }
    var protein by remember { mutableStateOf("180") }
    var carbs by remember { mutableStateOf("210") }
    var fat by remember { mutableStateOf("70") }
    var fibre by remember { mutableStateOf("32") }
    var fastHours by remember { mutableStateOf("16") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("CREATE DIET PLAN", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Plan Name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = calories, onValueChange = { calories = it }, label = { Text("Calories") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fastHours, onValueChange = { fastHours = it }, label = { Text("Fast hrs") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = protein, onValueChange = { protein = it }, label = { Text("Prot (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it }, label = { Text("Carbs (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it }, label = { Text("Fat (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = fibre, onValueChange = { fibre = it }, label = { Text("Fibre Target (g)") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank()) {
                    val fh = fastHours.toIntOrNull()?.coerceIn(10, 20) ?: 16
                    onSave(
                        DietPlanEntity(
                            name = name.trim(),
                            scheduleId = "$fh:${24 - fh}",
                            fastingHours = fh,
                            eatingHours = 24 - fh,
                            calorieTarget = (calories.toIntOrNull() ?: 2200).coerceAtLeast(1200),
                            proteinTargetG = protein.toIntOrNull() ?: 160,
                            carbsTargetG = carbs.toIntOrNull() ?: 200,
                            fatTargetG = fat.toIntOrNull() ?: 65,
                            fibreTargetG = fibre.toIntOrNull() ?: 30,
                            description = "Custom FORGE nutrition protocol",
                            isActive = true
                        )
                    )
                }
            }) { Text("SAVE PLAN", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) }
        }
    )
}
