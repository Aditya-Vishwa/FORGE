package com.example.data.repository

import com.example.data.local.*
import com.example.domain.ForgeFormatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.Calendar

data class StreakSummary(
    val overallStreak: Int = 0,
    val workoutStreak: Int = 0,
    val nutritionStreak: Int = 0,
    val runningStreak: Int = 0,
    val fastingStreak: Int = 0,
    val totalActiveDays: Int = 0
)

class ForgeRepository(
    private val dao: ForgeDao,
    val prefs: ForgePreferences
) {
    val profile: Flow<UserProfileEntity?> = dao.observeProfile()
    val allFoods: Flow<List<FoodItemEntity>> = dao.observeAllFoods()
    val allMeals: Flow<List<MealLogEntity>> = dao.observeAllMeals()
    val activeFast: Flow<FastingSessionEntity?> = dao.observeActiveFast()
    val allFasts: Flow<List<FastingSessionEntity>> = dao.observeAllFasts()
    val dietPlans: Flow<List<DietPlanEntity>> = dao.observeDietPlans()
    val allWorkouts: Flow<List<WorkoutSessionEntity>> = dao.observeAllWorkouts()
    val recentStrengthSets: Flow<List<StrengthSetEntity>> = dao.observeRecentStrengthSets()
    val customModes: Flow<List<CustomTrainingModeEntity>> = dao.observeCustomModes()
    val challengeTasks: Flow<List<DailyChallengeTaskEntity>> = dao.observeAllChallengeTasks()
    val bodyMeasurements: Flow<List<BodyMeasurementEntity>> = dao.observeBodyMeasurements()
    val achievements: Flow<List<AchievementEntity>> = dao.observeAchievements()
    val notificationPrefs: Flow<List<NotificationPrefEntity>> = dao.observeNotificationPrefs()

    fun mealsForDate(dateKey: String): Flow<List<MealLogEntity>> = dao.observeMealsForDate(dateKey)
    fun waterForDate(dateKey: String): Flow<Int> = dao.observeWaterTotalForDate(dateKey)
    fun waterLogsForDate(dateKey: String): Flow<List<WaterLogEntity>> = dao.observeWaterLogsForDate(dateKey)
    fun workoutsForDate(dateKey: String): Flow<List<WorkoutSessionEntity>> = dao.observeWorkoutsForDate(dateKey)
    fun searchFoods(query: String): Flow<List<FoodItemEntity>> = dao.searchFoods(query)

    suspend fun ensureSeeded() {
        ForgeDatabase.seedIfEmpty(dao)
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        dao.upsertProfile(profile)
    }

    suspend fun saveBodyMeasurement(weightKg: Double, waistCm: Double) {
        if (!weightKg.isFinite() || weightKg <= 0.0 || !waistCm.isFinite() || waistCm <= 0.0) return
        val safeWeight = weightKg.coerceIn(25.0, 350.0)
        val safeWaist = waistCm.coerceIn(40.0, 220.0)
        val today = ForgeFormatters.todayKey()
        dao.insertBodyMeasurement(
            BodyMeasurementEntity(
                dateKey = today,
                weightKg = safeWeight,
                waistCm = safeWaist
            )
        )
        val current = dao.getProfileOnce() ?: ForgeSeedData.defaultProfile
        dao.upsertProfile(current.copy(currentWeightKg = safeWeight, waistCm = safeWaist))
    }

    suspend fun saveStepCalibration(strideMeters: Double) {
        val safeStride = strideMeters.takeIf { it.isFinite() } ?: 0.76
        val current = dao.getProfileOnce() ?: ForgeSeedData.defaultProfile
        dao.upsertProfile(
            current.copy(
                stepLengthMeters = safeStride.coerceIn(0.4, 1.5),
                stepCalibrated = true
            )
        )
    }

    suspend fun updateDashboardOrder(orderCsv: String) {
        val current = dao.getProfileOnce() ?: ForgeSeedData.defaultProfile
        dao.upsertProfile(current.copy(dashboardOrderCsv = orderCsv))
    }

    suspend fun logMeal(meal: MealLogEntity) {
        dao.insertMeal(meal)
        refreshAchievements()
    }

    suspend fun deleteMeal(meal: MealLogEntity) {
        dao.deleteMeal(meal)
    }

    suspend fun addFoodItem(food: FoodItemEntity) {
        dao.insertFood(food)
    }

    suspend fun findByBarcode(barcode: String): FoodItemEntity? = dao.findFoodByBarcode(barcode)

    suspend fun addWater(amountMl: Int, dateKey: String = ForgeFormatters.todayKey()) {
        if (amountMl <= 0) return
        dao.insertWaterLog(
            WaterLogEntity(
                dateKey = dateKey,
                amountMl = amountMl
            )
        )
    }

    suspend fun deleteWaterLog(log: WaterLogEntity) {
        dao.deleteWaterLog(log)
    }

    suspend fun undoLastWater(dateKey: String = ForgeFormatters.todayKey()): WaterLogEntity? {
        val latest = dao.getLatestWaterLogForDate(dateKey) ?: return null
        dao.deleteWaterLog(latest)
        return latest
    }

    suspend fun updateWaterTarget(targetMl: Int) {
        val current = dao.getProfileOnce() ?: ForgeSeedData.defaultProfile
        dao.upsertProfile(current.copy(waterTargetMl = targetMl.coerceIn(500, 10000)))
    }

    suspend fun resetTodayWater(dateKey: String = ForgeFormatters.todayKey()) {
        dao.clearWaterForDate(dateKey)
    }

    suspend fun startFast(scheduleId: String, label: String, fastingHours: Int): Long {
        val now = System.currentTimeMillis()
        dao.closeOpenFasts(now)
        val end = now + fastingHours * 3600_000L
        return dao.insertFast(
            FastingSessionEntity(
                scheduleId = scheduleId,
                scheduleLabel = label,
                fastingHours = fastingHours,
                startTimeMs = now,
                targetEndTimeMs = end,
                endTimeMs = null,
                isCompleted = false,
                status = "active"
            )
        )
    }

    suspend fun endActiveFast(session: FastingSessionEntity, markCompleted: Boolean) {
        val now = System.currentTimeMillis()
        val actualMin = ((now - session.startTimeMs).coerceAtLeast(0L) / 60_000L).toInt()
        dao.updateFast(
            session.copy(
                endTimeMs = now,
                isCompleted = markCompleted,
                status = if (markCompleted) "completed" else "ended_early",
                actualDurationMin = actualMin
            )
        )
        refreshAchievements()
    }

    suspend fun saveDietPlan(plan: DietPlanEntity, activate: Boolean) {
        if (activate) dao.deactivateAllDietPlans()
        dao.insertDietPlan(plan.copy(isActive = activate))
    }

    suspend fun selectDietPlan(id: Int) {
        dao.deactivateAllDietPlans()
        dao.activateDietPlan(id)
    }

    suspend fun deleteDietPlan(plan: DietPlanEntity) {
        dao.deleteDietPlan(plan)
        if (plan.isActive) {
            dao.observeDietPlans().first().firstOrNull()?.let { remaining ->
                dao.activateDietPlan(remaining.id)
            }
        }
    }

    suspend fun saveWorkout(
        workout: WorkoutSessionEntity,
        strengthSets: List<StrengthSetEntity> = emptyList()
    ): Long {
        val id = dao.insertWorkout(workout)
        if (strengthSets.isNotEmpty()) {
            dao.insertStrengthSets(strengthSets.map { it.copy(workoutId = id.toInt()) })
        }
        refreshAchievements()
        return id
    }

    suspend fun deleteWorkout(workout: WorkoutSessionEntity) {
        dao.deleteSetsForWorkout(workout.id)
        dao.deleteWorkout(workout)
    }

    suspend fun addCustomMode(mode: CustomTrainingModeEntity) {
        dao.insertCustomMode(mode)
    }

    suspend fun deleteCustomMode(mode: CustomTrainingModeEntity) {
        dao.deleteCustomMode(mode)
    }

    suspend fun addChallengeTask(task: DailyChallengeTaskEntity): Long {
        return dao.insertChallengeTask(task)
    }

    suspend fun toggleChallengeTask(task: DailyChallengeTaskEntity) {
        val completed = !task.isCompleted
        dao.updateChallengeTask(
            task.copy(
                isCompleted = completed,
                completedDateKey = if (completed) ForgeFormatters.todayKey() else null
            )
        )
        refreshAchievements()
    }

    suspend fun updateChallengeTask(task: DailyChallengeTaskEntity) {
        dao.updateChallengeTask(task)
    }

    suspend fun deleteChallengeTask(task: DailyChallengeTaskEntity) {
        dao.deleteChallengeTask(task)
    }

    suspend fun reorderChallengeTasks(ordered: List<DailyChallengeTaskEntity>) {
        if (ordered.isEmpty()) return
        val updated = ordered.mapIndexed { index, task ->
            task.copy(sortOrder = index)
        }
        dao.updateChallengeTasks(updated)
    }

    suspend fun generateNextChallengeDay(dayNumber: Int, setName: String) {
        val progressiveTasks = listOf(
            DailyChallengeTaskEntity(challengeSetName = setName, dayNumber = dayNumber, title = "Complete scheduled training session (+${(dayNumber * 2).coerceAtMost(20)}% focus)", sortOrder = 0),
            DailyChallengeTaskEntity(challengeSetName = setName, dayNumber = dayNumber, title = "Hit ${8500 + (dayNumber * 250).coerceAtMost(6500)} daily steps", sortOrder = 1),
            DailyChallengeTaskEntity(challengeSetName = setName, dayNumber = dayNumber, title = "Track every meal and protein intake", sortOrder = 2),
            DailyChallengeTaskEntity(challengeSetName = setName, dayNumber = dayNumber, title = "Complete full hydration target", sortOrder = 3),
            DailyChallengeTaskEntity(challengeSetName = setName, dayNumber = dayNumber, title = "Stretch & recover for 10 minutes", sortOrder = 4),
            DailyChallengeTaskEntity(challengeSetName = setName, dayNumber = dayNumber, title = "Sleep on your target schedule", sortOrder = 5),
        )
        dao.insertChallengeTasks(progressiveTasks)
    }

    suspend fun createMultiDayChallenge(name: String, totalDays: Int) {
        val tasks = mutableListOf<DailyChallengeTaskEntity>()
        for (d in 1..totalDays.coerceAtMost(90)) {
            tasks += DailyChallengeTaskEntity(challengeSetName = name, dayNumber = d, title = "Complete Day $d workout", sortOrder = 0)
            tasks += DailyChallengeTaskEntity(challengeSetName = name, dayNumber = d, title = "Hit nutrition & protein goal", sortOrder = 1)
            tasks += DailyChallengeTaskEntity(challengeSetName = name, dayNumber = d, title = "Complete hydration target", sortOrder = 2)
        }
        dao.insertChallengeTasks(tasks)
    }

    suspend fun updateNotificationPref(pref: NotificationPrefEntity) {
        dao.upsertNotificationPref(pref)
    }

    suspend fun deleteNotificationPref(pref: NotificationPrefEntity) {
        dao.deleteNotificationPref(pref)
    }

    fun computeStreaks(
        workouts: List<WorkoutSessionEntity>,
        meals: List<MealLogEntity>,
        fasts: List<FastingSessionEntity>,
        profile: UserProfileEntity?,
        tasks: List<DailyChallengeTaskEntity> = emptyList()
    ): StreakSummary {
        val workoutDays = workouts.map { it.dateKey }.toSet()
        val runningDays = workouts.filter { it.mode == "running" || it.mode == "walking" }.map { it.dateKey }.toSet()
        val mealDays = meals.map { it.dateKey }.toSet()
        val fastDays = fasts.filter { it.isCompleted }.map {
            ForgeFormatters.dateKeyForTime(it.endTimeMs ?: it.startTimeMs)
        }.toSet()
        val completedTaskDays = tasks
            .filter { it.isCompleted && !it.completedDateKey.isNullOrBlank() }
            .mapNotNull { it.completedDateKey }
            .toSet()

        val activeDays = when (profile?.qualifiedDayRule) {
            "workout_only" -> workoutDays
            "nutrition_only" -> mealDays
            "both" -> workoutDays.intersect(mealDays)
            else -> workoutDays + completedTaskDays + mealDays + fastDays
        }

        val allowRestDays = profile?.allowRestDaysInStreak ?: true
        val restDow = profile?.restDayOfWeek ?: Calendar.SATURDAY

        fun countStreak(daysSet: Set<String>, respectRestDay: Boolean): Int {
            var streak = 0
            val cal = Calendar.getInstance()
            for (i in 0..365) {
                val key = ForgeFormatters.dateKeyDaysAgo(i)
                cal.time = java.util.Date()
                cal.add(Calendar.DAY_OF_YEAR, -i)
                val isRest = respectRestDay && cal.get(Calendar.DAY_OF_WEEK) == restDow
                if (key in daysSet) {
                    streak++
                } else if (isRest && streak > 0) {
                    // Scheduled rest day does not break streak
                    continue
                } else if (i == 0) {
                    // Allow today to still be in progress
                    continue
                } else {
                    break
                }
            }
            return streak
        }

        return StreakSummary(
            overallStreak = countStreak(activeDays, allowRestDays),
            workoutStreak = countStreak(workoutDays, allowRestDays),
            nutritionStreak = countStreak(mealDays, false),
            runningStreak = countStreak(runningDays, allowRestDays),
            fastingStreak = countStreak(fastDays, false),
            totalActiveDays = activeDays.size
        )
    }

    suspend fun refreshAchievements() {
        val workouts = dao.observeAllWorkouts().first()
        val meals = dao.observeAllMeals().first()
        val fasts = dao.observeAllFasts().first()
        val profile = dao.getProfileOnce()
        val tasks = dao.observeAllChallengeTasks().first()
        val streaks = computeStreaks(workouts, meals, fasts, profile, tasks)
        val totalDistanceM = workouts.sumOf { it.distanceMeters }.toInt()
        val maxSingleRunM = workouts.maxOfOrNull { it.distanceMeters }?.toInt() ?: 0
        val trackingDays = meals.map { it.dateKey }.distinct().size
        val now = System.currentTimeMillis()

        val progressMap = mapOf(
            "first_workout" to workouts.size,
            "first_5k" to maxSingleRunM,
            "streak_7" to streaks.overallStreak,
            "streak_14" to streaks.overallStreak,
            "streak_30" to streaks.overallStreak,
            "workouts_100" to workouts.size,
            "distance_100k" to totalDistanceM,
            "tracking_30" to trackingDays
        )

        val current = dao.observeAchievements().first()
        current.forEach { ach ->
            val value = progressMap[ach.id] ?: ach.currentValue
            val unlocked = ach.unlockedAtMs ?: if (value >= ach.targetValue) now else null
            if (value != ach.currentValue || unlocked != ach.unlockedAtMs) {
                dao.updateAchievement(ach.copy(currentValue = value, unlockedAtMs = unlocked))
            }
        }
    }

    suspend fun exportBackupJson(): String {
        val profile = dao.getProfileOnce()
        val workouts = dao.observeAllWorkouts().first()
        val strengthSets = dao.observeAllStrengthSets().first()
        val meals = dao.observeAllMeals().first()
        val waterLogs = dao.observeAllWaterLogs().first()
        val fasts = dao.observeAllFasts().first()
        val measurements = dao.observeBodyMeasurements().first()
        val dietPlans = dao.observeDietPlans().first()
        val customFoods = dao.observeAllFoods().first().filter { it.isCustom || it.isSavedRecipe }
        val customModes = dao.observeCustomModes().first()
        val challengeTasks = dao.observeAllChallengeTasks().first()
        val achievements = dao.observeAchievements().first()
        val notificationPrefs = dao.observeNotificationPrefs().first()
        return ForgeBackupCodec.encode(
            profile = profile,
            workouts = workouts,
            strengthSets = strengthSets,
            meals = meals,
            waterLogs = waterLogs,
            fasts = fasts,
            measurements = measurements,
            dietPlans = dietPlans,
            customFoods = customFoods,
            customModes = customModes,
            challengeTasks = challengeTasks,
            achievements = achievements,
            notificationPrefs = notificationPrefs
        )
    }

    suspend fun previewBackupImport(rawJson: String): Result<BackupPreview> {
        val existing = dao.getProfileOnce()
        return ForgeBackupCodec.parse(rawJson, existing).map { it.preview }
    }

    suspend fun importBackupJson(rawJson: String): Result<BackupPreview> {
        val existing = dao.getProfileOnce()
        val parsed = ForgeBackupCodec.parse(rawJson, existing).getOrElse { return Result.failure(it) }

        parsed.profile?.let { dao.upsertProfile(it) }

        parsed.workouts?.let { workoutPairs ->
            dao.clearStrengthSets()
            dao.clearWorkouts()
            val idMap = mutableMapOf<Int, Int>()
            workoutPairs.forEach { (oldId, entity) ->
                val newId = dao.insertWorkout(entity).toInt()
                if (oldId != null && oldId > 0) idMap[oldId] = newId
            }
            parsed.strengthSets?.let { setPairs ->
                val remapped = setPairs.mapNotNull { (oldWorkoutId, setEntity) ->
                    val newWorkoutId = idMap[oldWorkoutId] ?: return@mapNotNull null
                    setEntity.copy(workoutId = newWorkoutId)
                }
                if (remapped.isNotEmpty()) dao.insertStrengthSets(remapped)
            }
        }

        parsed.meals?.let { list ->
            dao.clearMeals()
            if (list.isNotEmpty()) dao.insertMeals(list)
        }

        parsed.waterLogs?.let { list ->
            dao.clearWater()
            if (list.isNotEmpty()) dao.insertWaterLogs(list)
        }

        parsed.fasts?.let { list ->
            dao.clearFasts()
            if (list.isNotEmpty()) dao.insertFasts(list)
        }

        parsed.measurements?.let { list ->
            dao.clearMeasurements()
            if (list.isNotEmpty()) dao.insertBodyMeasurements(list)
        }

        parsed.dietPlans?.let { list ->
            if (list.isNotEmpty()) {
                dao.clearDietPlans()
                val normalized = if (list.any { it.isActive }) list else list.mapIndexed { idx, p -> p.copy(isActive = idx == 0) }
                dao.insertDietPlans(normalized)
            }
        }

        parsed.customFoods?.let { list ->
            dao.clearCustomFoods()
            if (list.isNotEmpty()) dao.insertFoods(list)
        }

        parsed.customModes?.let { list ->
            dao.clearCustomModes()
            list.forEach { dao.insertCustomMode(it) }
        }

        parsed.challengeTasks?.let { list ->
            if (list.isNotEmpty()) {
                dao.clearChallengeTasks()
                dao.insertChallengeTasks(list)
            }
        }

        parsed.achievements?.let { list ->
            if (list.isNotEmpty()) dao.insertAchievements(list)
        }

        parsed.notificationPrefs?.let { list ->
            if (list.isNotEmpty()) {
                dao.clearNotificationPrefs()
                dao.insertNotificationPrefs(list)
            }
        }

        refreshAchievements()
        return Result.success(parsed.preview)
    }

    suspend fun resetAllProgress() {
        dao.clearMeals()
        dao.clearWater()
        dao.clearFasts()
        dao.clearWorkouts()
        dao.clearStrengthSets()
        dao.clearMeasurements()
        dao.resetTasks()
        dao.resetAchievements()
        val today = ForgeFormatters.todayKey()
        prefs.resetProgressPrefs(today, ForgeFormatters.weekKeyForDate(today))
    }
}
