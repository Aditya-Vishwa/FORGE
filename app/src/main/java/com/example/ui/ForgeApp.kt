package com.example.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.CustomTrainingModeEntity
import com.example.domain.AppScreen
import com.example.domain.BottomTab
import com.example.domain.ExerciseCategory
import com.example.domain.PlannedWorkoutDay
import com.example.domain.TrainingMode
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel

@Composable
fun ForgeApp(viewModel: ForgeViewModel) {
    var activeTab by remember { mutableStateOf(BottomTab.HOME) }
    var currentScreen by remember { mutableStateOf(AppScreen.MAIN_TABS) }
    var activeGpsMode by remember { mutableStateOf(TrainingMode.RUNNING) }
    var activeCustomMode by remember { mutableStateOf<CustomTrainingModeEntity?>(null) }
    var activePlannedDay by remember { mutableStateOf<PlannedWorkoutDay?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkAndHandleDayRollover()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    fun navTabIcon(tab: BottomTab, selected: Boolean): ImageVector = when (tab) {
        BottomTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        BottomTab.TRAIN -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
        BottomTab.DIET -> if (selected) Icons.Filled.Restaurant else Icons.Outlined.Restaurant
        BottomTab.PROGRESS -> if (selected) Icons.Filled.ShowChart else Icons.Outlined.ShowChart
        BottomTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
    ) {
        val useRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ForgeBlack,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = ForgeSurfaceElevated,
                        contentColor = ForgeWhite,
                        actionColor = ForgeRed
                    )
                }
            },
            bottomBar = {
                if (!useRail && currentScreen == AppScreen.MAIN_TABS) {
                    NavigationBar(
                        containerColor = ForgeCharcoal,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        BottomTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = navTabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = ForgeWhite,
                                    selectedTextColor = ForgeRed,
                                    indicatorColor = ForgeRed,
                                    unselectedIconColor = ForgeGrey,
                                    unselectedTextColor = ForgeGrey
                                ),
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && currentScreen == AppScreen.MAIN_TABS) {
                    NavigationRail(
                        containerColor = ForgeCharcoal,
                        contentColor = ForgeWhite
                    ) {
                        Spacer(Modifier.height(12.dp))
                        BottomTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { activeTab = tab },
                                icon = { Icon(navTabIcon(tab, selected), tab.label) },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = ForgeWhite,
                                    selectedTextColor = ForgeRed,
                                    indicatorColor = ForgeRed,
                                    unselectedIconColor = ForgeGrey,
                                    unselectedTextColor = ForgeGrey
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = currentScreen, label = "screen_transition") { screen ->
                        when (screen) {
                            AppScreen.MAIN_TABS -> {
                                when (activeTab) {
                                    BottomTab.HOME -> HomeScreen(
                                        viewModel = viewModel,
                                        onOpenDiet = { activeTab = BottomTab.DIET },
                                        onOpenRunning = {
                                            activeGpsMode = TrainingMode.RUNNING
                                            currentScreen = AppScreen.GPS_WORKOUT
                                        },
                                        onOpenSkipping = { currentScreen = AppScreen.SKIPPING },
                                        onOpenStrength = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.STRENGTH
                                        },
                                        onOpenCycling = {
                                            activeGpsMode = TrainingMode.CYCLING
                                            currentScreen = AppScreen.GPS_WORKOUT
                                        },
                                        onOpenHiking = {
                                            activeGpsMode = TrainingMode.HIKING
                                            currentScreen = AppScreen.GPS_WORKOUT
                                        },
                                        onOpenScanner = { currentScreen = AppScreen.FOOD_SCANNER },
                                        onOpenChallenges = { currentScreen = AppScreen.CHALLENGES },
                                        onOpenStreaks = { currentScreen = AppScreen.STREAKS },
                                        onOpenEnergyBalance = { currentScreen = AppScreen.ENERGY_BALANCE }
                                    )

                                    BottomTab.TRAIN -> TrainScreen(
                                        viewModel = viewModel,
                                        onOpenGpsMode = { mode ->
                                            activeGpsMode = mode
                                            currentScreen = AppScreen.GPS_WORKOUT
                                        },
                                        onOpenSkipping = { currentScreen = AppScreen.SKIPPING },
                                        onOpenStrength = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.STRENGTH
                                        },
                                        onOpenCalisthenics = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.CALISTHENICS
                                        },
                                        onOpenNoEquipment = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.NO_EQUIPMENT
                                        },
                                        onOpenAbsCore = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.ABS_CORE
                                        },
                                        onOpenStretching = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.STRETCHING
                                        },
                                        onOpenMobility = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.MOBILITY
                                        },
                                        onOpenFaceNeck = {
                                            activePlannedDay = null
                                            currentScreen = AppScreen.FACE_NECK
                                        },
                                        onOpenPlannedWorkout = { planned ->
                                            activePlannedDay = planned
                                            currentScreen = when (planned.focusTag) {
                                                "ABS & CORE" -> AppScreen.ABS_CORE
                                                "MOBILITY", "RECOVERY" -> AppScreen.MOBILITY
                                                else -> if (planned.exercises.any { it.category.usesWeight }) AppScreen.STRENGTH else AppScreen.NO_EQUIPMENT
                                            }
                                        },
                                        onOpenCustomWorkout = { custom ->
                                            activeCustomMode = custom
                                            currentScreen = AppScreen.CUSTOM_WORKOUT
                                        },
                                        onOpenChallenges = { currentScreen = AppScreen.CHALLENGES }
                                    )

                                    BottomTab.DIET -> DietScreen(
                                        viewModel = viewModel,
                                        onOpenScanner = { currentScreen = AppScreen.FOOD_SCANNER },
                                        onOpenEnergyBalance = { currentScreen = AppScreen.ENERGY_BALANCE }
                                    )

                                    BottomTab.PROGRESS -> ProgressScreen(
                                        viewModel = viewModel,
                                        onOpenStreaks = { currentScreen = AppScreen.STREAKS }
                                    )

                                    BottomTab.PROFILE -> ProfileScreen(
                                        viewModel = viewModel,
                                        onOpenEnergyBalance = { currentScreen = AppScreen.ENERGY_BALANCE },
                                        onOpenStreaks = { currentScreen = AppScreen.STREAKS }
                                    )
                                }
                            }

                            AppScreen.GPS_WORKOUT -> GpsWorkoutScreen(
                                mode = activeGpsMode,
                                viewModel = viewModel,
                                onBack = { currentScreen = AppScreen.MAIN_TABS }
                            )

                            AppScreen.SKIPPING -> SkippingScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = AppScreen.MAIN_TABS }
                            )

                            AppScreen.STRENGTH -> StrengthWorkoutScreen(
                                category = ExerciseCategory.STRENGTH,
                                viewModel = viewModel,
                                onBack = { activePlannedDay = null; currentScreen = AppScreen.MAIN_TABS },
                                plannedDay = activePlannedDay
                            )

                            AppScreen.CALISTHENICS -> StrengthWorkoutScreen(
                                category = ExerciseCategory.CALISTHENICS,
                                viewModel = viewModel,
                                onBack = { activePlannedDay = null; currentScreen = AppScreen.MAIN_TABS },
                                plannedDay = activePlannedDay
                            )

                            AppScreen.NO_EQUIPMENT -> StrengthWorkoutScreen(
                                category = ExerciseCategory.NO_EQUIPMENT,
                                viewModel = viewModel,
                                onBack = { activePlannedDay = null; currentScreen = AppScreen.MAIN_TABS },
                                plannedDay = activePlannedDay
                            )

                            AppScreen.ABS_CORE -> StrengthWorkoutScreen(
                                category = ExerciseCategory.ABS_CORE,
                                viewModel = viewModel,
                                onBack = { activePlannedDay = null; currentScreen = AppScreen.MAIN_TABS },
                                plannedDay = activePlannedDay
                            )

                            AppScreen.STRETCHING -> StrengthWorkoutScreen(
                                category = ExerciseCategory.STRETCHING,
                                viewModel = viewModel,
                                onBack = { activePlannedDay = null; currentScreen = AppScreen.MAIN_TABS },
                                plannedDay = activePlannedDay
                            )

                            AppScreen.MOBILITY -> StrengthWorkoutScreen(
                                category = ExerciseCategory.MOBILITY,
                                viewModel = viewModel,
                                onBack = { activePlannedDay = null; currentScreen = AppScreen.MAIN_TABS },
                                plannedDay = activePlannedDay
                            )

                            AppScreen.FACE_NECK -> StrengthWorkoutScreen(
                                category = ExerciseCategory.FACE_NECK,
                                viewModel = viewModel,
                                onBack = { activePlannedDay = null; currentScreen = AppScreen.MAIN_TABS },
                                plannedDay = activePlannedDay
                            )

                            AppScreen.FOOD_SCANNER -> FoodScannerScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = AppScreen.MAIN_TABS }
                            )

                            AppScreen.ENERGY_BALANCE -> EnergyBalanceScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = AppScreen.MAIN_TABS }
                            )

                            AppScreen.CHALLENGES -> ChallengesScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = AppScreen.MAIN_TABS }
                            )

                            AppScreen.STREAKS -> StreaksScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = AppScreen.MAIN_TABS }
                            )

                            AppScreen.CUSTOM_WORKOUT -> CustomWorkoutScreen(
                                customMode = activeCustomMode,
                                viewModel = viewModel,
                                onBack = { currentScreen = AppScreen.MAIN_TABS }
                            )
                        }
                    }
                }
            }
        }
    }
}
