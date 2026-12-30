package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.BodyMeasurementEntity
import com.example.data.local.DietPlanEntity
import com.example.data.local.FoodItemEntity
import com.example.data.local.MealLogEntity
import com.example.domain.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import kotlinx.coroutines.delay
import java.util.Locale

private enum class DietSectionTab(val label: String) {
    TODAY("TODAY"),
    FAST("FAST"),
    FOODS("FOODS"),
    PLANS("PLANS")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietScreen(
    viewModel: ForgeViewModel,
    onOpenScanner: () -> Unit,
    onOpenEnergyBalance: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(DietSectionTab.TODAY) }

    val todayMeals by viewModel.todayMeals.collectAsStateWithLifecycle()
    val waterMl by viewModel.todayWaterMl.collectAsStateWithLifecycle()
    val waterLogs by viewModel.todayWaterLogs.collectAsStateWithLifecycle()
    val waterQuickAmounts by viewModel.waterQuickAmountsMl.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val activePlan by viewModel.activeDietPlan.collectAsStateWithLifecycle()
    val allPlans by viewModel.dietPlans.collectAsStateWithLifecycle()
    val allFoods by viewModel.allFoods.collectAsStateWithLifecycle()
    val activeFast by viewModel.activeFast.collectAsStateWithLifecycle()
    val allFasts by viewModel.allFasts.collectAsStateWithLifecycle()
    val customFastH by viewModel.customFastingHours.collectAsStateWithLifecycle()
    val customEatH by viewModel.customEatingHours.collectAsStateWithLifecycle()
    val measurements by viewModel.bodyMeasurements.collectAsStateWithLifecycle()

    var selectedSchedule by remember { mutableStateOf(FastingSchedule.F_16_8) }
    var searchQuery by remember { mutableStateOf("") }
    var showCustomFoodDialog by remember { mutableStateOf(false) }
    var logFoodTarget by remember { mutableStateOf<FoodItemEntity?>(null) }
    var showWeightDialog by remember { mutableStateOf(false) }
    var showNewPlanDialog by remember { mutableStateOf(false) }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeFast != null) {
        while (activeFast != null) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val targetCals = activePlan?.calorieTarget ?: 2100
    val targetProtein = activePlan?.proteinTargetG ?: 150
    val targetCarbs = activePlan?.carbsTargetG ?: 210
    val targetFat = activePlan?.fatTargetG ?: 65
    val targetFibre = activePlan?.fibreTargetG ?: 30

    val totalCals = todayMeals.sumOf { it.calories }
    val totalProtein = todayMeals.sumOf { it.proteinG }
    val totalCarbs = todayMeals.sumOf { it.carbsG }
    val totalFat = todayMeals.sumOf { it.fatG }
    val totalFibre = todayMeals.sumOf { it.fibreG }
    val remainingCals = (targetCals - totalCals).coerceAtLeast(0)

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
                contentDescription = "Nutrition header banner",
                eyebrow = "NUTRITION · ${activePlan?.name ?: "BALANCED"}",
                headline = "$totalCals / $targetCals KCAL",
                subtext = "$remainingCals kcal remaining today",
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
                DietSectionTab.entries.forEach { tab ->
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
            DietSectionTab.TODAY -> {
                item {
                    ForgeCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenEnergyBalance) {
                        ForgeSectionHeader(
                            title = "Daily Macros & Balance",
                            actionLabel = "Energy Balance",
                            onActionClick = onOpenEnergyBalance
                        )
                        Spacer(Modifier.height(10.dp))
                        ForgeProgressBar("Protein", String.format(Locale.US, "%.0f / %d g", totalProtein, targetProtein), totalProtein.toFloat() / targetProtein.coerceAtLeast(1), ForgeProteinColor)
                        Spacer(Modifier.height(8.dp))
                        ForgeProgressBar("Carbs", String.format(Locale.US, "%.0f / %d g", totalCarbs, targetCarbs), totalCarbs.toFloat() / targetCarbs.coerceAtLeast(1), ForgeCarbColor)
                        Spacer(Modifier.height(8.dp))
                        ForgeProgressBar("Fat", String.format(Locale.US, "%.0f / %d g", totalFat, targetFat), totalFat.toFloat() / targetFat.coerceAtLeast(1), ForgeFatColor)
                        Spacer(Modifier.height(8.dp))
                        ForgeProgressBar("Fibre", String.format(Locale.US, "%.0f / %d g", totalFibre, targetFibre), totalFibre.toFloat() / targetFibre.coerceAtLeast(1), ForgeFibreColor)
                    }
                }

                item {
                    HydrationCard(
                        waterMl = waterMl,
                        targetMl = profile.waterTargetMl,
                        quickAmountsMl = waterQuickAmounts,
                        logs = waterLogs,
                        onAddWater = { viewModel.addWater(it) },
                        onUndoLast = { viewModel.undoLastWater() },
                        onDeleteLog = { viewModel.deleteWaterLog(it) },
                        onResetToday = { viewModel.resetTodayWater() },
                        onSaveSettings = { target, p1, p2, p3 ->
                            viewModel.updateHydrationSettings(target, p1, p2, p3)
                        }
                    )
                }

                item {
                    DietWeightTrendCard(
                        currentWeightKg = profile.currentWeightKg,
                        targetWeightKg = profile.targetWeightKg,
                        measurements = measurements,
                        onQuickLogWeight = { showWeightDialog = true }
                    )
                }

                item {
                    ForgeSectionHeader(
                        title = "Today's Meals",
                        actionLabel = "+ Add Food",
                        onActionClick = { selectedTab = DietSectionTab.FOODS }
                    )
                }

                if (todayMeals.isEmpty()) {
                    item {
                        ForgeEmptyState(
                            icon = Icons.Default.Restaurant,
                            title = "No Meals Logged Today",
                            message = "Scan a meal with AI or search the Food DB to log your intake.",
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
                                        ForgeBadgePill(
                                            text = meal.mealType,
                                            color = if (meal.source.contains("scan")) ForgeRed else ForgeGrey
                                        )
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

            DietSectionTab.FAST -> {
                item {
                    ForgeCard(modifier = Modifier.fillMaxWidth(), borderColor = if (activeFast != null) ForgeRed else ForgeBorder) {
                        val current = activeFast
                        if (current != null) {
                            val totalMs = (current.targetEndTimeMs - current.startTimeMs).coerceAtLeast(1L)
                            val elapsedMs = (nowMs - current.startTimeMs).coerceAtLeast(0L)
                            val remainingMs = (current.targetEndTimeMs - nowMs).coerceAtLeast(0L)
                            val progress = (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)

                            Text(current.scheduleLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = ForgeRedBright)
                            Spacer(Modifier.height(6.dp))
                            Text(ForgeFormatters.formatDuration(elapsedMs / 1000L), style = MaterialTheme.typography.displaySmall, color = ForgeWhite)
                            Text("Remaining: ${ForgeFormatters.formatDuration(remainingMs / 1000L)}", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                color = ForgeRed,
                                trackColor = ForgeSurfaceElevated,
                                modifier = Modifier.fillMaxWidth().height(8.dp)
                            )
                            Spacer(Modifier.height(14.dp))
                            ForgePrimaryButton(
                                text = "End Fast",
                                icon = Icons.Default.Stop,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { viewModel.endFast(current) }
                            )
                        } else {
                            Text("SELECT FASTING PROTOCOL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FastingSchedule.entries.forEach { sched ->
                                    val sel = sched == selectedSchedule
                                    Surface(
                                        color = if (sel) ForgeRed else ForgeSurfaceElevated,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .widthIn(min = 68.dp)
                                            .clickable { selectedSchedule = sched }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            Text(
                                                text = sched.id.uppercase(Locale.US),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ForgeWhite,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            if (selectedSchedule == FastingSchedule.CUSTOM) {
                                Spacer(Modifier.height(10.dp))
                                Text("Custom window: ${customFastH}h fast / ${customEatH}h eat", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                                Slider(
                                    value = customFastH.toFloat(),
                                    onValueChange = {
                                        val f = it.toInt().coerceIn(8, 22)
                                        viewModel.saveCustomFastingWindow(f, 24 - f)
                                    },
                                    valueRange = 8f..22f,
                                    colors = SliderDefaults.colors(thumbColor = ForgeRed, activeTrackColor = ForgeRed)
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            ForgePrimaryButton(
                                text = "Start ${if (selectedSchedule == FastingSchedule.CUSTOM) "${customFastH}h" else selectedSchedule.id} Fast",
                                icon = Icons.Default.PlayArrow,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { viewModel.startFast(selectedSchedule, customFastH) }
                            )
                        }
                    }
                }

                item {
                    ForgeSectionHeader(title = "Fasting History (${allFasts.count { it.endTimeMs != null }})")
                }

                items(allFasts.filter { it.endTimeMs != null }.take(10), key = { it.id }) { fast ->
                    val mins = (((fast.endTimeMs ?: fast.startTimeMs) - fast.startTimeMs).coerceAtLeast(0L) / 60_000L).toInt()
                    ForgeCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(fast.scheduleLabel, style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                                Text("${mins / 60}h ${mins % 60}m completed", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                            }
                            ForgeBadgePill(
                                text = if (fast.isCompleted) "TARGET HIT" else "ENDED EARLY",
                                color = if (fast.isCompleted) ForgeSuccessColor else ForgeWarningColor
                            )
                        }
                    }
                }
            }

            DietSectionTab.FOODS -> {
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

            DietSectionTab.PLANS -> {
                item {
                    ForgePrimaryButton(
                        text = "Create Diet Plan",
                        icon = Icons.Default.Add,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showNewPlanDialog = true }
                    )
                }
                items(allPlans, key = { it.id }) { plan ->
                    ForgeCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = if (plan.isActive) ForgeRed else ForgeBorder,
                        onClick = { viewModel.selectDietPlan(plan.id) }
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(plan.name, style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                                    if (plan.isActive) ForgeBadgePill("ACTIVE", ForgeRed)
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "${plan.calorieTarget} kcal · P ${plan.proteinTargetG}g · C ${plan.carbsTargetG}g · F ${plan.fatTargetG}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ForgeRedBright
                                )
                                Text(plan.description, style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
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

    if (showWeightDialog) {
        QuickWeightLogDialog(
            currentWeightKg = profile.currentWeightKg,
            currentWaistCm = profile.waistCm,
            onDismiss = { showWeightDialog = false },
            onSave = { w, waist ->
                viewModel.recordBodyMeasurement(w, waist)
                showWeightDialog = false
            }
        )
    }

    if (showNewPlanDialog) {
        NewDietPlanDialog(
            onDismiss = { showNewPlanDialog = false },
            onSave = { plan ->
                viewModel.saveDietPlan(plan, activate = true)
                showNewPlanDialog = false
            }
        )
    }
}

@Composable
private fun QuickWeightLogDialog(
    currentWeightKg: Double,
    currentWaistCm: Double,
    onDismiss: () -> Unit,
    onSave: (Double, Double) -> Unit
) {
    var weightText by remember { mutableStateOf(String.format(Locale.US, "%.1f", currentWeightKg)) }
    var waistText by remember { mutableStateOf(String.format(Locale.US, "%.1f", currentWaistCm)) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("LOG WEIGHT", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Weight (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = waistText,
                    onValueChange = { waistText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                    label = { Text("Waist (cm, optional)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val w = weightText.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(25.0, 350.0) ?: currentWeightKg
                val waist = waistText.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(40.0, 220.0) ?: currentWaistCm
                onSave(w, waist)
            }) { Text("SAVE", color = ForgeRed) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) } }
    )
}

@Composable
private fun NewDietPlanDialog(
    onDismiss: () -> Unit,
    onSave: (DietPlanEntity) -> Unit
) {
    var name by remember { mutableStateOf("Custom Cut") }
    var cals by remember { mutableStateOf("2000") }
    var protein by remember { mutableStateOf("150") }
    var carbs by remember { mutableStateOf("190") }
    var fat by remember { mutableStateOf("60") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("NEW DIET PLAN", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Plan Name") }, singleLine = true)
                OutlinedTextField(value = cals, onValueChange = { cals = it.filter(Char::isDigit) }, label = { Text("Calories (kcal)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = protein, onValueChange = { protein = it.filter(Char::isDigit) }, label = { Text("P (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = carbs, onValueChange = { carbs = it.filter(Char::isDigit) }, label = { Text("C (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = fat, onValueChange = { fat = it.filter(Char::isDigit) }, label = { Text("F (g)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    DietPlanEntity(
                        name = name.trim().ifBlank { "Custom Plan" },
                        scheduleId = "16:8",
                        fastingHours = 16,
                        eatingHours = 8,
                        calorieTarget = cals.toIntOrNull()?.coerceIn(1200, 6000) ?: 2000,
                        proteinTargetG = protein.toIntOrNull()?.coerceIn(40, 400) ?: 150,
                        carbsTargetG = carbs.toIntOrNull()?.coerceIn(20, 700) ?: 190,
                        fatTargetG = fat.toIntOrNull()?.coerceIn(25, 250) ?: 60,
                        fibreTargetG = 30,
                        description = "Custom nutrition target"
                    )
                )
            }) { Text("SAVE", color = ForgeRed) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) } }
    )
}

@Composable
private fun LogFoodPortionDialog(
    food: FoodItemEntity,
    onDismiss: () -> Unit,
    onConfirm: (MealType, Double) -> Unit
) {
    var mealType by remember { mutableStateOf(MealType.LUNCH) }
    var multText by remember { mutableStateOf("1.0") }
    val mult = multText.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceIn(0.1, 20.0) ?: 1.0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("LOG ${food.name.uppercase()}", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${(food.calories * mult).toInt()} kcal · P ${String.format(Locale.US, "%.1f", food.proteinG * mult)}g · C ${String.format(Locale.US, "%.1f", food.carbsG * mult)}g · F ${String.format(Locale.US, "%.1f", food.fatG * mult)}g", color = ForgeRedBright, style = MaterialTheme.typography.labelMedium)
                OutlinedTextField(value = multText, onValueChange = { multText = it }, label = { Text("Portion multiplier (× ${food.servingDesc})") }, singleLine = true)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealType.entries.chunked(2).forEach { rowItems ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            rowItems.forEach { mt ->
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
                                        Text(
                                            text = mt.label.uppercase(Locale.US),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ForgeWhite,
                                            maxLines = 1
                                        )
                                    }
                                }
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
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) } }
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
                    fun safeNonNeg(raw: String): Double =
                        raw.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceAtLeast(0.0) ?: 0.0
                    onSave(
                        FoodItemEntity(
                            name = name.trim(),
                            brand = "Custom",
                            servingDesc = serving.ifBlank { "1 serving" },
                            calories = (cals.toIntOrNull() ?: 0).coerceAtLeast(0),
                            proteinG = safeNonNeg(protein),
                            carbsG = safeNonNeg(carbs),
                            fatG = safeNonNeg(fat),
                            fibreG = safeNonNeg(fibre),
                            sugarG = safeNonNeg(sugar),
                            sodiumMg = safeNonNeg(sodium),
                            isCustom = true
                        )
                    )
                }
            }) { Text("SAVE FOOD", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) } }
    )
}

@Composable
private fun DietWeightTrendCard(
    currentWeightKg: Double,
    targetWeightKg: Double,
    measurements: List<BodyMeasurementEntity>,
    onQuickLogWeight: () -> Unit
) {
    val points = remember(measurements) {
        measurements
            .sortedBy { it.timestampMs }
            .takeLast(14)
            .map { ChartPoint(label = it.dateKey.takeLast(5), value = it.weightKg.toFloat()) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ForgeCard(modifier = Modifier.fillMaxWidth()) {
            ForgeSectionHeader(
                title = "Weight Trend",
                actionLabel = "+ Log",
                onActionClick = onQuickLogWeight
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    String.format(Locale.US, "Current: %.1f kg", currentWeightKg),
                    style = MaterialTheme.typography.titleSmall,
                    color = ForgeWhite
                )
                Text(
                    String.format(Locale.US, "Target: %.1f kg", targetWeightKg),
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeRedBright
                )
            }
        }
        if (points.size >= 2) {
            ForgeInteractiveLineChart(
                title = "Recent Weigh-Ins",
                unit = "kg",
                points = points,
                accentColor = ForgeRed
            )
        }
    }
}

