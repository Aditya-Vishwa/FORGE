package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FoodScanAiService
import com.example.data.local.*
import com.example.data.repository.BackupPreview
import com.example.data.repository.ForgeRepository
import com.example.data.repository.StreakSummary
import com.example.domain.*
import com.example.notifications.ForgeAlarmScheduler
import com.example.notifications.ForgeNotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject

private const val TAG = "ForgeViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class ForgeViewModel(
    val repository: ForgeRepository,
    private val aiService: FoodScanAiService
) : ViewModel() {

    private val _currentDateKey = MutableStateFlow(ForgeFormatters.todayKey())
    val currentDateKey: StateFlow<String> = _currentDateKey.asStateFlow()

    private val rolloverMutex = Mutex()
    private val seededDeferred = CompletableDeferred<Unit>()
    private var foodScanJob: Job? = null

    val profile: StateFlow<UserProfileEntity> = repository.profile
        .map { it ?: ForgeSeedData.defaultProfile }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ForgeSeedData.defaultProfile)

    val allFoods: StateFlow<List<FoodItemEntity>> = repository.allFoods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayMeals: StateFlow<List<MealLogEntity>> = _currentDateKey
        .flatMapLatest { dateKey -> repository.mealsForDate(dateKey) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMeals: StateFlow<List<MealLogEntity>> = repository.allMeals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayWaterLogs: StateFlow<List<WaterLogEntity>> = _currentDateKey
        .flatMapLatest { dateKey -> repository.waterLogsForDate(dateKey) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayWaterMl: StateFlow<Int> = todayWaterLogs
        .map { logs -> logs.sumOf { it.amountMl } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val waterQuickAmountsMl: StateFlow<List<Int>> = repository.prefs.waterQuickAmountsMl
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(150, 250, 500))

    val activeFast: StateFlow<FastingSessionEntity?> = repository.activeFast
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allFasts: StateFlow<List<FastingSessionEntity>> = repository.allFasts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dietPlans: StateFlow<List<DietPlanEntity>> = repository.dietPlans
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWorkouts: StateFlow<List<WorkoutSessionEntity>> = repository.allWorkouts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayWorkouts: StateFlow<List<WorkoutSessionEntity>> = _currentDateKey
        .flatMapLatest { dateKey -> repository.workoutsForDate(dateKey) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customModes: StateFlow<List<CustomTrainingModeEntity>> = repository.customModes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val challengeTasks: StateFlow<List<DailyChallengeTaskEntity>> = repository.challengeTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bodyMeasurements: StateFlow<List<BodyMeasurementEntity>> = repository.bodyMeasurements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notificationPrefs: StateFlow<List<NotificationPrefEntity>> = repository.notificationPrefs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val voiceIntervalMeters: StateFlow<Int> = repository.prefs.voiceIntervalMeters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1000)

    val selectedChallengeDay: StateFlow<Int> = repository.prefs.selectedChallengeDay
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val skipTargetSets: StateFlow<Int> = repository.prefs.skipTargetSets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 5)

    val skipJumpsPerSet: StateFlow<Int> = repository.prefs.skipJumpsPerSet
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    val skipRestSec: StateFlow<Int> = repository.prefs.skipRestSec
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 45)

    val customFastingHours: StateFlow<Int> = repository.prefs.customFastingHours
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 16)

    val customEatingHours: StateFlow<Int> = repository.prefs.customEatingHours
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 8)

    val localPrivacyOnly: StateFlow<Boolean> = repository.prefs.localPrivacyOnly
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val recentStrengthSets: StateFlow<List<StrengthSetEntity>> = repository.recentStrengthSets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val completedPlanDaysThisWeek: Flow<Set<Int>> = combine(
        repository.prefs.trainingPlanWeekKey,
        repository.prefs.completedPlanDaysCsv,
        _currentDateKey
    ) { savedWeek, csv, today ->
        val currentWeek = ForgeFormatters.weekKeyForDate(today)
        if (savedWeek != currentWeek) {
            emptySet()
        } else {
            csv.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 0..6 }.toSet()
        }
    }

    private val exerciseReplacementsFlow: Flow<Map<String, String>> =
        repository.prefs.exerciseReplacementsJson.map { raw ->
            runCatching {
                val obj = JSONObject(raw)
                val map = linkedMapOf<String, String>()
                obj.keys().forEach { k -> map[k] = obj.optString(k, "") }
                map.filterValues { it.isNotBlank() }
            }.getOrDefault(emptyMap())
        }

    val trainingCoachConfig: StateFlow<TrainingCoachConfig> = combine(
        repository.prefs.trainingExperience,
        repository.prefs.trainingEquipment,
        repository.prefs.trainingDaysPerWeek,
        repository.prefs.trainingDurationMin,
        combine(completedPlanDaysThisWeek, exerciseReplacementsFlow) { d, r -> d to r }
    ) { expKey, eqKey, daysPerWeek, durationMin, (completed, replacements) ->
        TrainingCoachConfig(
            experience = ExperienceLevel.fromKey(expKey),
            equipment = TrainingEquipment.fromKey(eqKey),
            daysPerWeek = daysPerWeek,
            durationMin = durationMin,
            completedDays = completed,
            exerciseReplacements = replacements
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TrainingCoachConfig())

    val weeklyTrainingPlan: StateFlow<WeeklyTrainingPlan> = combine(
        profile,
        trainingCoachConfig,
        _currentDateKey,
        recentStrengthSets
    ) { p, cfg, dateKey, sets ->
        val goal = FitnessGoal.fromKey(p.fitnessGoal)
        val todayIdx = ForgeFormatters.dayOfWeekMondayIndex(dateKey)
        TrainingCoachEngine.generateWeeklyPlan(
            goal = goal,
            config = cfg,
            todayDayIndex = todayIdx,
            recentStrengthSets = sets
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TrainingCoachEngine.generateWeeklyPlan(
            goal = FitnessGoal.FAT_LOSS,
            config = TrainingCoachConfig(),
            todayDayIndex = ForgeFormatters.dayOfWeekMondayIndex(ForgeFormatters.todayKey()),
            recentStrengthSets = emptyList()
        )
    )

    val streaks: StateFlow<StreakSummary> = combine(
        allWorkouts,
        allMeals,
        allFasts,
        combine(profile, challengeTasks) { p, t -> p to t },
        _currentDateKey
    ) { w, m, f, (p, t), _ ->
        repository.computeStreaks(w, m, f, p, t)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StreakSummary())

    val activeDietPlan: StateFlow<DietPlanEntity?> = dietPlans
        .map { list -> list.firstOrNull { it.isActive } ?: list.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val energyBalance: StateFlow<EnergyBalanceBreakdown> = combine(
        profile, todayMeals, todayWorkouts, activeDietPlan
    ) { p, meals, workouts, plan ->
        val consumed = meals.sumOf { it.calories }
        val exerciseBurn = workouts.sumOf { it.caloriesBurned }
        val calc = EnergyBalanceCalculator.computeBreakdown(
            weightKg = p.currentWeightKg,
            heightCm = p.heightCm,
            ageYears = p.age,
            sex = p.sex,
            activityLevel = ActivityLevel.fromKey(p.activityLevel),
            goal = FitnessGoal.fromKey(p.fitnessGoal),
            caloriesConsumed = consumed,
            recordedExerciseKcal = exerciseBurn
        )
        if (plan != null) calc.copy(targetCaloriesKcal = plan.calorieTarget) else calc
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        EnergyBalanceCalculator.computeBreakdown(78.0, 178.0, 26, "Male", ActivityLevel.MODERATE, FitnessGoal.FAT_LOSS, 0, 0)
    )

    private val _foodScanState = MutableStateFlow<FoodScanUiState>(FoodScanUiState.Idle)
    val foodScanState: StateFlow<FoodScanUiState> = _foodScanState.asStateFlow()

    private val _exportJson = MutableStateFlow<String?>(null)
    val exportJson: StateFlow<String?> = _exportJson.asStateFlow()

    private val _pendingImportBackup = MutableStateFlow<BackupPreview?>(null)
    val pendingImportBackup: StateFlow<BackupPreview?> = _pendingImportBackup.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            seededDeferred.complete(Unit)
            handleDayRolloverLocked()
            repository.refreshAchievements()
        }
        viewModelScope.launch {
            while (isActive) {
                delay(ForgeFormatters.msUntilNextMidnight())
                checkAndHandleDayRollover()
            }
        }
    }

    /**
     * Refreshes today's date key and automatically advances the active Challenge Day
     * when the calendar date has moved forward since the last recorded active day.
     */
    fun checkAndHandleDayRollover() {
        viewModelScope.launch {
            seededDeferred.await()
            handleDayRolloverLocked()
        }
    }

    private suspend fun handleDayRolloverLocked() {
        rolloverMutex.withLock {
            val today = ForgeFormatters.todayKey()
            _currentDateKey.value = today

            val lastActive = repository.prefs.lastActiveDateKey.first()
            if (lastActive.isNullOrBlank()) {
                repository.prefs.setLastActiveDateKey(today)
                return
            }

            if (lastActive == today) return

            val deltaDays = ForgeFormatters.daysBetweenKeys(lastActive, today)
            repository.prefs.setLastActiveDateKey(today)

            if (deltaDays > 0) {
                val currentDay = repository.prefs.selectedChallengeDay.first()
                val newDay = if (currentDay <= 0) deltaDays.coerceAtLeast(1) else currentDay + deltaDays

                val existingTasks = repository.challengeTasks.first()
                if (existingTasks.none { it.dayNumber == newDay }) {
                    repository.generateNextChallengeDay(newDay, "FORGE Protocol")
                }

                repository.prefs.setSelectedChallengeDay(newDay)
                repository.refreshAchievements()
                _snackbarMessage.value = "Welcome to Day $newDay!"
            }

            // Reset weekly completed plan days when crossing into a new Monday week
            val currentWeek = ForgeFormatters.weekKeyForDate(today)
            val savedWeek = repository.prefs.trainingPlanWeekKey.first()
            if (savedWeek != currentWeek) {
                repository.prefs.setCompletedPlanDays(currentWeek, emptySet())
            }
        }
    }

    private suspend fun ensureCurrentDate(): String {
        val activeDate = ForgeFormatters.todayKey()
        if (activeDate != _currentDateKey.value) {
            seededDeferred.await()
            handleDayRolloverLocked()
        }
        return activeDate
    }

    fun updateTrainingCoachSetup(
        goal: FitnessGoal,
        experience: ExperienceLevel,
        equipment: TrainingEquipment,
        daysPerWeek: Int,
        durationMin: Int
    ) = viewModelScope.launch {
        val currentProfile = repository.profile.first() ?: ForgeSeedData.defaultProfile
        val splitLabel = TrainingCoachEngine.goalProfile(goal).recommendedSplit
        if (currentProfile.fitnessGoal != goal.key || currentProfile.currentTrainingPlan != splitLabel) {
            repository.saveProfile(
                currentProfile.copy(
                    fitnessGoal = goal.key,
                    currentTrainingPlan = splitLabel,
                    profileConfigured = true
                )
            )
        }
        repository.prefs.setTrainingCoachPreferences(
            experienceKey = experience.key,
            equipmentKey = equipment.key,
            daysPerWeek = daysPerWeek,
            durationMin = durationMin
        )
        _snackbarMessage.value = "Training plan updated for ${goal.label}"
    }

    fun applyFitnessGoalImmediately(goal: FitnessGoal) = viewModelScope.launch {
        val currentProfile = repository.profile.first() ?: ForgeSeedData.defaultProfile
        val splitLabel = TrainingCoachEngine.goalProfile(goal).recommendedSplit
        if (currentProfile.fitnessGoal == goal.key && currentProfile.currentTrainingPlan == splitLabel) return@launch
        repository.saveProfile(
            currentProfile.copy(
                fitnessGoal = goal.key,
                currentTrainingPlan = splitLabel,
                profileConfigured = true
            )
        )
        _snackbarMessage.value = "Train plan switched to ${goal.label}"
    }

    fun applyActivityLevelImmediately(level: ActivityLevel) = viewModelScope.launch {
        val currentProfile = repository.profile.first() ?: ForgeSeedData.defaultProfile
        val suggestedDays = when (level) {
            ActivityLevel.SEDENTARY, ActivityLevel.LIGHT -> 3
            ActivityLevel.MODERATE -> 4
            ActivityLevel.VERY_ACTIVE -> 5
            ActivityLevel.ATHLETE -> 6
        }
        repository.saveProfile(
            currentProfile.copy(
                activityLevel = level.key,
                profileConfigured = true
            )
        )
        val exp = repository.prefs.trainingExperience.first()
        val eq = repository.prefs.trainingEquipment.first()
        val dur = repository.prefs.trainingDurationMin.first()
        repository.prefs.setTrainingCoachPreferences(
            experienceKey = exp,
            equipmentKey = eq,
            daysPerWeek = suggestedDays,
            durationMin = dur
        )
        _snackbarMessage.value = "Activity saved · Weekly plan set to $suggestedDays days/wk"
    }

    fun togglePlanDayCompleted(dayIndex: Int) = viewModelScope.launch {
        val activeDate = ensureCurrentDate()
        val weekKey = ForgeFormatters.weekKeyForDate(activeDate)
        val savedWeek = repository.prefs.trainingPlanWeekKey.first()
        val current = if (savedWeek == weekKey) {
            repository.prefs.completedPlanDaysCsv.first()
                .split(",").mapNotNull { it.trim().toIntOrNull() }.toMutableSet()
        } else mutableSetOf()

        val tag = "plan_day:$weekKey:$dayIndex"
        val targetDateKey = ForgeFormatters.dateKeyForWeekDay(activeDate, dayIndex)
        val plannedDay = weeklyTrainingPlan.value.days.firstOrNull { it.dayIndex == dayIndex }
        val existingAll = repository.allWorkouts.first()

        val added = if (dayIndex in current) {
            current.remove(dayIndex); false
        } else {
            current.add(dayIndex); true
        }
        repository.prefs.setCompletedPlanDays(weekKey, current)

        if (added) {
            if (plannedDay != null && !plannedDay.isRestDay && plannedDay.estimatedMinutes > 0) {
                val alreadyLogged = existingAll.any { w ->
                    w.notes == tag || (w.dateKey == targetDateKey && w.title == plannedDay.title)
                }
                if (!alreadyLogged) {
                    val userWeight = profile.value.currentWeightKg
                    val estKcal = EnergyBalanceCalculator.estimateCardioCalories(
                        mode = plannedDay.recommendedMode,
                        durationSec = plannedDay.estimatedMinutes * 60,
                        weightKg = userWeight
                    )
                    repository.saveWorkout(
                        WorkoutSessionEntity(
                            mode = plannedDay.recommendedMode.key,
                            title = plannedDay.title,
                            dateKey = targetDateKey,
                            startTimeMs = ForgeFormatters.startTimeForDateKey(targetDateKey, activeDate),
                            durationSec = plannedDay.estimatedMinutes * 60,
                            caloriesBurned = estKcal,
                            notes = tag
                        )
                    )
                    _snackbarMessage.value = "Workout logged · ~$estKcal kcal burned"
                    return@launch
                }
            }
            _snackbarMessage.value = "Workout marked completed!"
        } else {
            existingAll.filter { it.notes == tag }.forEach { repository.deleteWorkout(it) }
            _snackbarMessage.value = "Workout marked remaining"
        }
    }

    fun markPlanDayCompleted(dayIndex: Int) = viewModelScope.launch {
        val activeDate = ensureCurrentDate()
        val weekKey = ForgeFormatters.weekKeyForDate(activeDate)
        val savedWeek = repository.prefs.trainingPlanWeekKey.first()
        val current = if (savedWeek == weekKey) {
            repository.prefs.completedPlanDaysCsv.first()
                .split(",").mapNotNull { it.trim().toIntOrNull() }.toMutableSet()
        } else mutableSetOf()
        // If user previously tapped DONE and now finished a tracked workout, drop the estimate to avoid double-counting.
        val tag = "plan_day:$weekKey:$dayIndex"
        repository.allWorkouts.first().filter { it.notes == tag }.forEach { repository.deleteWorkout(it) }
        if (current.add(dayIndex)) {
            repository.prefs.setCompletedPlanDays(weekKey, current)
        }
    }

    fun replacePlanExercise(exerciseId: String, newExerciseName: String) = viewModelScope.launch {
        val raw = repository.prefs.exerciseReplacementsJson.first()
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        obj.put(exerciseId, newExerciseName)
        repository.prefs.setExerciseReplacementsJson(obj.toString())
        _snackbarMessage.value = "Swapped to $newExerciseName"
    }

    fun resetPlanExerciseReplacement(exerciseId: String) = viewModelScope.launch {
        val raw = repository.prefs.exerciseReplacementsJson.first()
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        obj.remove(exerciseId)
        repository.prefs.setExerciseReplacementsJson(obj.toString())
        _snackbarMessage.value = "Restored original exercise"
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun resetFoodScan() {
        foodScanJob?.cancel()
        foodScanJob = null
        _foodScanState.value = FoodScanUiState.Idle
    }

    fun analyzeFoodPhoto(bitmap: Bitmap) {
        foodScanJob?.cancel()
        foodScanJob = viewModelScope.launch {
            _foodScanState.value = FoodScanUiState.Analyzing
            try {
                val estimate = aiService.analyzeFoodImage(bitmap)
                _foodScanState.value = FoodScanUiState.Success(estimate)
            } catch (e: CancellationException) {
                throw e
            } catch (e: TimeoutCancellationException) {
                _foodScanState.value = FoodScanUiState.Error("Food scan timed out. Please try again.")
            } catch (e: Exception) {
                Log.w(TAG, "Food scan failed", e)
                val baseMsg = e.message ?: "Unable to analyze this photo right now."
                val finalMsg = if (baseMsg.contains("app check", ignoreCase = true)) {
                    val diag = com.example.fetchAppCheckDiagnostic()
                    "$baseMsg\n[AppCheck: ${com.example.appCheckStatus} | $diag]"
                } else {
                    baseMsg
                }
                _foodScanState.value = FoodScanUiState.Error(finalMsg)
            }
        }
    }

    fun logMeal(meal: MealLogEntity) = viewModelScope.launch {
        val activeDate = ensureCurrentDate()
        repository.logMeal(meal.copy(dateKey = activeDate))
        _snackbarMessage.value = "Logged ${meal.foodName} (${meal.calories} kcal)"
    }

    fun deleteMeal(meal: MealLogEntity) = viewModelScope.launch {
        repository.deleteMeal(meal)
    }

    fun addFoodToDb(food: FoodItemEntity) = viewModelScope.launch {
        repository.addFoodItem(food)
        _snackbarMessage.value = "Saved ${food.name} to food database"
    }

    fun addWater(ml: Int) = viewModelScope.launch {
        if (ml <= 0) return@launch
        val activeDate = ensureCurrentDate()
        repository.addWater(ml, activeDate)
        _snackbarMessage.value = "Added $ml ml water"
    }

    fun undoLastWater() = viewModelScope.launch {
        val activeDate = ensureCurrentDate()
        val removed = repository.undoLastWater(activeDate) ?: return@launch
        _snackbarMessage.value = "Removed last entry (${removed.amountMl} ml)"
    }

    fun deleteWaterLog(log: WaterLogEntity) = viewModelScope.launch {
        repository.deleteWaterLog(log)
        _snackbarMessage.value = "Removed ${log.amountMl} ml entry"
    }

    fun updateHydrationSettings(targetMl: Int, preset1: Int, preset2: Int, preset3: Int) = viewModelScope.launch {
        repository.updateWaterTarget(targetMl)
        repository.prefs.setWaterQuickAmountsMl(preset1, preset2, preset3)
        _snackbarMessage.value = "Hydration settings saved"
    }

    fun resetTodayWater() = viewModelScope.launch {
        val activeDate = ensureCurrentDate()
        repository.resetTodayWater(activeDate)
        _snackbarMessage.value = "Today's water log cleared"
    }

    fun startFast(schedule: FastingSchedule, customHours: Int = schedule.fastingHours) = viewModelScope.launch {
        val hours = if (schedule == FastingSchedule.CUSTOM) customHours else schedule.fastingHours
        repository.startFast(schedule.id, schedule.label, hours)
        _snackbarMessage.value = "Started ${hours}h fasting window"
    }

    fun endFast(session: FastingSessionEntity) = viewModelScope.launch {
        val reached = System.currentTimeMillis() >= session.targetEndTimeMs
        repository.endActiveFast(session, markCompleted = reached)
        _snackbarMessage.value = if (reached) "Fast completed!" else "Fast ended early"
    }

    fun saveCustomFastingWindow(fastHours: Int, eatHours: Int) = viewModelScope.launch {
        repository.prefs.setCustomFastingWindow(fastHours, eatHours)
    }

    fun selectDietPlan(id: Int) = viewModelScope.launch {
        repository.selectDietPlan(id)
    }

    fun saveDietPlan(plan: DietPlanEntity, activate: Boolean = true) = viewModelScope.launch {
        repository.saveDietPlan(plan, activate)
        _snackbarMessage.value = "Saved diet plan: ${plan.name}"
    }

    fun deleteDietPlan(plan: DietPlanEntity) = viewModelScope.launch {
        repository.deleteDietPlan(plan)
    }

    fun saveWorkout(
        workout: WorkoutSessionEntity,
        strengthSets: List<StrengthSetEntity> = emptyList()
    ) = viewModelScope.launch {
        val activeDate = ensureCurrentDate()
        repository.saveWorkout(workout.copy(dateKey = activeDate), strengthSets)
        _snackbarMessage.value = "Saved ${workout.title}"
    }

    fun deleteWorkout(workout: WorkoutSessionEntity) = viewModelScope.launch {
        repository.deleteWorkout(workout)
    }

    fun addCustomMode(mode: CustomTrainingModeEntity) = viewModelScope.launch {
        repository.addCustomMode(mode)
        _snackbarMessage.value = "Added custom mode: ${mode.name}"
    }

    fun deleteCustomMode(mode: CustomTrainingModeEntity) = viewModelScope.launch {
        repository.deleteCustomMode(mode)
    }

    fun saveStepCalibration(strideMeters: Double) = viewModelScope.launch {
        repository.saveStepCalibration(strideMeters)
        _snackbarMessage.value = String.format(java.util.Locale.US, "Step length calibrated: %.2f m", strideMeters)
    }

    fun setVoiceInterval(meters: Int) = viewModelScope.launch {
        repository.prefs.setVoiceIntervalMeters(meters)
    }

    fun setSkippingConfig(sets: Int, jumpsPerSet: Int, restSec: Int) = viewModelScope.launch {
        repository.prefs.setSkippingConfig(sets, jumpsPerSet, restSec)
    }

    fun saveProfile(updated: UserProfileEntity) = viewModelScope.launch {
        repository.saveProfile(updated)
        _snackbarMessage.value = "Profile saved"
    }

    fun recordBodyMeasurement(weightKg: Double, waistCm: Double) = viewModelScope.launch {
        ensureCurrentDate()
        repository.saveBodyMeasurement(weightKg, waistCm)
        _snackbarMessage.value = "Recorded body metrics"
    }

    fun updateDashboardOrder(sections: List<DashboardSection>) = viewModelScope.launch {
        repository.updateDashboardOrder(sections.joinToString(",") { it.key })
    }

    fun setSelectedChallengeDay(day: Int) = viewModelScope.launch {
        repository.prefs.setSelectedChallengeDay(day)
    }

    fun toggleChallengeTask(task: DailyChallengeTaskEntity) = viewModelScope.launch {
        ensureCurrentDate()
        repository.toggleChallengeTask(task)
    }

    fun addChallengeTask(
        context: Context,
        day: Int,
        title: String,
        frequency: String = "Daily",
        reminderTime: String = ""
    ) = viewModelScope.launch {
        val nextSortOrder = (challengeTasks.value
            .filter { it.dayNumber == day }
            .maxOfOrNull { it.sortOrder } ?: -1) + 1
        val draft = DailyChallengeTaskEntity(
            dayNumber = day,
            title = title.trim(),
            frequency = frequency,
            reminderTime = reminderTime.trim(),
            sortOrder = nextSortOrder
        )
        val newId = repository.addChallengeTask(draft).toInt()
        val saved = draft.copy(id = newId)
        val next = ForgeAlarmScheduler.scheduleTaskReminder(context, saved)
        _snackbarMessage.value = if (next != null) {
            "Task added · Reminder set for $next"
        } else {
            "Task added to Day $day"
        }
    }

    fun updateChallengeTask(context: Context, task: DailyChallengeTaskEntity) = viewModelScope.launch {
        repository.updateChallengeTask(task)
        val next = ForgeAlarmScheduler.scheduleTaskReminder(context, task)
        _snackbarMessage.value = when {
            task.reminderTime.isBlank() -> "Task updated · Reminder cleared"
            next != null -> "Reminder set for $next"
            else -> "Task updated"
        }
    }

    fun reorderChallengeTasks(ordered: List<DailyChallengeTaskEntity>) = viewModelScope.launch {
        repository.reorderChallengeTasks(ordered)
    }

    fun deleteChallengeTask(context: Context, task: DailyChallengeTaskEntity) = viewModelScope.launch {
        ForgeAlarmScheduler.cancelTaskReminder(context, task.id)
        repository.deleteChallengeTask(task)
    }

    fun sendTaskTestNotification(context: Context, dayNumber: Int, title: String) {
        val preview = NotificationPrefEntity(
            key = "task_preview_${dayNumber}_${title.hashCode()}",
            title = "FORGE · Day $dayNumber Challenge",
            description = title.trim().ifBlank { "Complete your challenge task!" },
            enabled = true,
            soundEnabled = true,
            vibrate = true,
            highPriority = true
        )
        val posted = ForgeNotificationHelper.showCustomReminder(context, preview)
        _snackbarMessage.value = if (posted) {
            "Test reminder notification sent"
        } else {
            "Enable notification permission to receive alerts"
        }
    }

    fun rescheduleAllTaskReminders(context: Context) = viewModelScope.launch {
        val tasks = repository.challengeTasks.first()
        ForgeAlarmScheduler.scheduleAllTaskReminders(context, tasks)
    }

    fun generateNextDay(nextDay: Int) = viewModelScope.launch {
        repository.generateNextChallengeDay(nextDay, "FORGE Protocol")
        repository.prefs.setSelectedChallengeDay(nextDay)
        _snackbarMessage.value = "Generated Day $nextDay checklist"
    }

    fun createChallengePlan(name: String, days: Int) = viewModelScope.launch {
        repository.createMultiDayChallenge(name, days)
        _snackbarMessage.value = "Created $days-day challenge: $name"
    }

    fun updateNotificationPref(context: Context, pref: NotificationPrefEntity, showFeedback: Boolean = true) = viewModelScope.launch {
        repository.updateNotificationPref(pref)
        val nextLabel = ForgeAlarmScheduler.scheduleReminder(context, pref)
        if (showFeedback) {
            _snackbarMessage.value = when {
                !pref.enabled -> "${pref.title} disabled"
                pref.daysMask == 0 -> "${pref.title} saved — pick at least one repeat day"
                nextLabel != null -> "${pref.title} set for $nextLabel (${ForgeAlarmScheduler.formatDaysSummary(pref.daysMask)})"
                else -> "${pref.title} updated"
            }
        }
    }

    fun deleteNotificationPref(context: Context, pref: NotificationPrefEntity) = viewModelScope.launch {
        ForgeAlarmScheduler.cancelReminder(context, pref.key)
        repository.deleteNotificationPref(pref)
        _snackbarMessage.value = "Deleted ${pref.title}"
    }

    fun sendTestNotification(context: Context, pref: NotificationPrefEntity) {
        val posted = ForgeNotificationHelper.showCustomReminder(context, pref)
        _snackbarMessage.value = if (posted) {
            "Test notification sent for ${pref.title}"
        } else {
            "Enable notification permission to receive alerts"
        }
    }

    fun rescheduleAllReminders(context: Context) = viewModelScope.launch {
        val list = repository.notificationPrefs.first()
        ForgeAlarmScheduler.scheduleAll(context, list)
        _snackbarMessage.value = "Scheduled ${list.count { it.enabled && it.daysMask != 0 }} active reminders"
    }

    fun setLocalPrivacyOnly(enabled: Boolean) = viewModelScope.launch {
        repository.prefs.setLocalPrivacyOnly(enabled)
    }

    fun generateExportBackup() = viewModelScope.launch {
        _exportJson.value = repository.exportBackupJson()
    }

    fun clearExportPreview() {
        _exportJson.value = null
    }

    fun saveExportToUri(context: Context, uri: Uri, json: String) = viewModelScope.launch {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(json.toByteArray(Charsets.UTF_8))
                    stream.flush()
                } ?: error("Could not open destination file.")
            }
        }
        result.onSuccess {
            _snackbarMessage.value = "Backup saved to file"
            _exportJson.value = null
        }.onFailure { err ->
            Log.w(TAG, "Failed to save backup file", err)
            _snackbarMessage.value = err.message ?: "Failed to save backup file."
        }
    }

    fun loadBackupFromUri(context: Context, uri: Uri) = viewModelScope.launch {
        val rawResult = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                    reader.readText()
                } ?: error("Could not read selected file.")
            }
        }
        val raw = rawResult.getOrElse { err ->
            Log.w(TAG, "Failed to read backup file", err)
            _snackbarMessage.value = err.message ?: "Failed to read selected file."
            return@launch
        }
        repository.previewBackupImport(raw)
            .onSuccess { preview -> _pendingImportBackup.value = preview }
            .onFailure { err -> _snackbarMessage.value = err.message ?: "Invalid FORGE backup file." }
    }

    fun confirmBackupImport(context: Context) = viewModelScope.launch {
        val pending = _pendingImportBackup.value ?: return@launch
        _pendingImportBackup.value = null
        repository.importBackupJson(pending.rawJson)
            .onSuccess { preview ->
                runCatching {
                    val notifPrefs = repository.notificationPrefs.first()
                    ForgeAlarmScheduler.scheduleAll(context, notifPrefs)
                    val tasks = repository.challengeTasks.first()
                    ForgeAlarmScheduler.scheduleAllTaskReminders(context, tasks)
                }
                _snackbarMessage.value = "Restored ${preview.workoutCount} workouts, ${preview.mealCount} meals, and profile"
            }
            .onFailure { err ->
                Log.w(TAG, "Failed to restore backup", err)
                _snackbarMessage.value = err.message ?: "Failed to restore backup."
            }
    }

    fun clearPendingImport() {
        _pendingImportBackup.value = null
    }

    fun resetAllProgress() = viewModelScope.launch {
        repository.resetAllProgress()
        _snackbarMessage.value = "All workout and nutrition logs reset"
    }

    class Factory(
        private val repository: ForgeRepository,
        private val aiService: FoodScanAiService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ForgeViewModel(repository, aiService) as T
        }
    }
}
