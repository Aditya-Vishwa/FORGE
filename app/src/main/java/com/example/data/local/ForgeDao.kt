package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ForgeDao {
    // Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    // Food DB
    @Query("SELECT * FROM food_items ORDER BY isCustom DESC, name ASC")
    fun observeAllFoods(): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE name LIKE '%' || :query || '%' OR brand LIKE '%' || :query || '%' ORDER BY isCustom DESC, name ASC")
    fun searchFoods(query: String): Flow<List<FoodItemEntity>>

    @Query("SELECT * FROM food_items WHERE barcode = :barcode LIMIT 1")
    suspend fun findFoodByBarcode(barcode: String): FoodItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFoods(foods: List<FoodItemEntity>)

    @Delete
    suspend fun deleteFood(food: FoodItemEntity)

    // Meal logs
    @Query("SELECT * FROM meal_logs WHERE dateKey = :dateKey ORDER BY timestampMs DESC")
    fun observeMealsForDate(dateKey: String): Flow<List<MealLogEntity>>

    @Query("SELECT * FROM meal_logs ORDER BY timestampMs DESC")
    fun observeAllMeals(): Flow<List<MealLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<MealLogEntity>)

    @Delete
    suspend fun deleteMeal(meal: MealLogEntity)

    // Water logs
    @Query("SELECT COALESCE(SUM(amountMl), 0) FROM water_logs WHERE dateKey = :dateKey")
    fun observeWaterTotalForDate(dateKey: String): Flow<Int>

    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey ORDER BY timestampMs DESC, id DESC")
    fun observeWaterLogsForDate(dateKey: String): Flow<List<WaterLogEntity>>

    @Query("SELECT * FROM water_logs ORDER BY timestampMs DESC, id DESC")
    fun observeAllWaterLogs(): Flow<List<WaterLogEntity>>

    @Insert
    suspend fun insertWaterLog(log: WaterLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLogs(logs: List<WaterLogEntity>)

    @Delete
    suspend fun deleteWaterLog(log: WaterLogEntity)

    @Query("SELECT * FROM water_logs WHERE dateKey = :dateKey ORDER BY timestampMs DESC, id DESC LIMIT 1")
    suspend fun getLatestWaterLogForDate(dateKey: String): WaterLogEntity?

    @Query("DELETE FROM water_logs WHERE id = (SELECT id FROM water_logs WHERE dateKey = :dateKey ORDER BY timestampMs DESC, id DESC LIMIT 1)")
    suspend fun deleteLatestWaterLogForDate(dateKey: String)

    @Query("DELETE FROM water_logs WHERE dateKey = :dateKey")
    suspend fun clearWaterForDate(dateKey: String)

    // Fasting
    @Query("SELECT * FROM fasting_sessions WHERE endTimeMs IS NULL ORDER BY startTimeMs DESC LIMIT 1")
    fun observeActiveFast(): Flow<FastingSessionEntity?>

    @Query("SELECT * FROM fasting_sessions ORDER BY startTimeMs DESC")
    fun observeAllFasts(): Flow<List<FastingSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFast(session: FastingSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFasts(sessions: List<FastingSessionEntity>)

    @Update
    suspend fun updateFast(session: FastingSessionEntity)

    @Query("UPDATE fasting_sessions SET endTimeMs = :nowMs, isCompleted = 0, status = 'replaced', actualDurationMin = MAX(0, CAST((:nowMs - startTimeMs) / 60000 AS INTEGER)) WHERE endTimeMs IS NULL")
    suspend fun closeOpenFasts(nowMs: Long)

    // Diet plans
    @Query("SELECT * FROM diet_plans ORDER BY isActive DESC, name ASC")
    fun observeDietPlans(): Flow<List<DietPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDietPlan(plan: DietPlanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDietPlans(plans: List<DietPlanEntity>)

    @Query("UPDATE diet_plans SET isActive = 0")
    suspend fun deactivateAllDietPlans()

    @Query("UPDATE diet_plans SET isActive = 1 WHERE id = :id")
    suspend fun activateDietPlan(id: Int)

    @Delete
    suspend fun deleteDietPlan(plan: DietPlanEntity)

    // Workouts
    @Query("SELECT * FROM workout_sessions ORDER BY startTimeMs DESC")
    fun observeAllWorkouts(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions WHERE dateKey = :dateKey ORDER BY startTimeMs DESC")
    fun observeWorkoutsForDate(dateKey: String): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutSessionEntity): Long

    @Delete
    suspend fun deleteWorkout(workout: WorkoutSessionEntity)

    // Strength sets
    @Query("SELECT * FROM strength_sets WHERE workoutId = :workoutId ORDER BY setNumber ASC")
    fun observeSetsForWorkout(workoutId: Int): Flow<List<StrengthSetEntity>>

    @Query("SELECT * FROM strength_sets ORDER BY timestampMs DESC LIMIT 200")
    fun observeRecentStrengthSets(): Flow<List<StrengthSetEntity>>

    @Query("SELECT * FROM strength_sets ORDER BY timestampMs ASC, setNumber ASC")
    fun observeAllStrengthSets(): Flow<List<StrengthSetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStrengthSets(sets: List<StrengthSetEntity>)

    @Query("DELETE FROM strength_sets WHERE workoutId = :workoutId")
    suspend fun deleteSetsForWorkout(workoutId: Int)

    // Custom training modes
    @Query("SELECT * FROM custom_training_modes ORDER BY name ASC")
    fun observeCustomModes(): Flow<List<CustomTrainingModeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomMode(mode: CustomTrainingModeEntity)

    @Delete
    suspend fun deleteCustomMode(mode: CustomTrainingModeEntity)

    // Daily challenges
    @Query("SELECT * FROM daily_challenge_tasks ORDER BY dayNumber ASC, sortOrder ASC, id ASC")
    fun observeAllChallengeTasks(): Flow<List<DailyChallengeTaskEntity>>

    @Query("SELECT * FROM daily_challenge_tasks WHERE id = :id LIMIT 1")
    suspend fun getChallengeTaskById(id: Int): DailyChallengeTaskEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallengeTask(task: DailyChallengeTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallengeTasks(tasks: List<DailyChallengeTaskEntity>)

    @Update
    suspend fun updateChallengeTask(task: DailyChallengeTaskEntity)

    @Update
    suspend fun updateChallengeTasks(tasks: List<DailyChallengeTaskEntity>)

    @Delete
    suspend fun deleteChallengeTask(task: DailyChallengeTaskEntity)

    // Body measurements
    @Query("SELECT * FROM body_measurements ORDER BY timestampMs DESC")
    fun observeBodyMeasurements(): Flow<List<BodyMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyMeasurement(entry: BodyMeasurementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyMeasurements(entries: List<BodyMeasurementEntity>)

    // Achievements
    @Query("SELECT * FROM achievements ORDER BY unlockedAtMs DESC, targetValue ASC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(items: List<AchievementEntity>)

    @Update
    suspend fun updateAchievement(item: AchievementEntity)

    // Notifications
    @Query("SELECT * FROM notification_prefs ORDER BY hour ASC, minute ASC")
    fun observeNotificationPrefs(): Flow<List<NotificationPrefEntity>>

    @Query("SELECT * FROM notification_prefs WHERE `key` = :key LIMIT 1")
    suspend fun getNotificationPrefByKey(key: String): NotificationPrefEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotificationPref(pref: NotificationPrefEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationPrefs(prefs: List<NotificationPrefEntity>)

    @Delete
    suspend fun deleteNotificationPref(pref: NotificationPrefEntity)

    // Reset helpers
    @Query("DELETE FROM meal_logs") suspend fun clearMeals()
    @Query("DELETE FROM water_logs") suspend fun clearWater()
    @Query("DELETE FROM fasting_sessions") suspend fun clearFasts()
    @Query("DELETE FROM workout_sessions") suspend fun clearWorkouts()
    @Query("DELETE FROM strength_sets") suspend fun clearStrengthSets()
    @Query("DELETE FROM body_measurements") suspend fun clearMeasurements()
    @Query("DELETE FROM diet_plans") suspend fun clearDietPlans()
    @Query("DELETE FROM custom_training_modes") suspend fun clearCustomModes()
    @Query("DELETE FROM daily_challenge_tasks") suspend fun clearChallengeTasks()
    @Query("DELETE FROM food_items WHERE isCustom = 1 OR isSavedRecipe = 1") suspend fun clearCustomFoods()
    @Query("DELETE FROM notification_prefs") suspend fun clearNotificationPrefs()
    @Query("UPDATE daily_challenge_tasks SET isCompleted = 0, completedDateKey = NULL") suspend fun resetTasks()
    @Query("UPDATE achievements SET currentValue = 0, unlockedAtMs = NULL") suspend fun resetAchievements()
}
