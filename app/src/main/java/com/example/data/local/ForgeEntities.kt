package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Athlete",
    val age: Int = 26,
    val sex: String = "Male",
    val heightCm: Double = 178.0,
    val currentWeightKg: Double = 78.0,
    val targetWeightKg: Double = 74.0,
    val waistCm: Double = 84.0,
    val activityLevel: String = "moderate",
    val fitnessGoal: String = "fat_loss",
    val useMetric: Boolean = true,
    val stepLengthMeters: Double = 0.76,
    val stepCalibrated: Boolean = false,
    val dailyStepsTarget: Int = 10000,
    val waterTargetMl: Int = 3000,
    val currentTrainingPlan: String = "FORGE Foundation — 5-Day Split",
    val qualifiedDayRule: String = "workout_or_tasks",
    val allowRestDaysInStreak: Boolean = true,
    val restDayOfWeek: Int = 7, // Calendar.SUNDAY = 1; 7 = Saturday
    val dashboardOrderCsv: String = "hero_streak,calorie_macros,daily_activity,tasks_weekly,quick_access",
    val profileConfigured: Boolean = false
)

@Entity(tableName = "food_items")
data class FoodItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val brand: String = "Generic",
    val servingDesc: String = "100 g",
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fibreG: Double = 0.0,
    val sugarG: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val barcode: String = "",
    val isCustom: Boolean = false,
    val isSavedRecipe: Boolean = false,
    val cuisine: String = "International",
    val dietTag: String = "non_vegetarian",
    val sourceLabel: String = "verified_db"
)

@Entity(tableName = "meal_logs")
data class MealLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateKey: String,
    val mealType: String,
    val foodName: String,
    val portionDesc: String,
    val portionMultiplier: Double = 1.0,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fibreG: Double = 0.0,
    val sugarG: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val source: String = "manual",
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateKey: String,
    val amountMl: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "fasting_sessions")
data class FastingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val scheduleId: String,
    val scheduleLabel: String,
    val fastingHours: Int,
    val startTimeMs: Long,
    val targetEndTimeMs: Long,
    val endTimeMs: Long? = null,
    val isCompleted: Boolean = false,
    val zoneId: String = "",
    val status: String = "active",
    val actualDurationMin: Int = 0,
    val earlyEndReason: String = ""
)

@Entity(tableName = "diet_plans")
data class DietPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val scheduleId: String,
    val fastingHours: Int,
    val eatingHours: Int,
    val calorieTarget: Int,
    val proteinTargetG: Int,
    val carbsTargetG: Int,
    val fatTargetG: Int,
    val fibreTargetG: Int,
    val description: String,
    val isActive: Boolean = false
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mode: String,
    val title: String,
    val dateKey: String,
    val startTimeMs: Long,
    val durationSec: Int,
    val distanceMeters: Double = 0.0,
    val runningSec: Int = 0,
    val walkingSec: Int = 0,
    val avgSpeedMps: Float = 0f,
    val maxSpeedMps: Float = 0f,
    val avgPaceSecPerKm: Int = 0,
    val steps: Int = 0,
    val jumps: Int = 0,
    val restSec: Int = 0,
    val totalSets: Int = 0,
    val elevationGainM: Double = 0.0,
    val caloriesBurned: Int = 0,
    val routeJson: String = "",
    val notes: String = ""
)

@Entity(tableName = "strength_sets")
data class StrengthSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutId: Int,
    val exerciseName: String,
    val setNumber: Int,
    val reps: Int,
    val weightKg: Double,
    val restSec: Int,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_training_modes")
data class CustomTrainingModeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String = "Conditioning",
    val metricLabel: String = "Minutes",
    val goalValue: Double = 30.0
)

@Entity(tableName = "daily_challenge_tasks")
data class DailyChallengeTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val challengeSetName: String = "FORGE 30-Day Protocol",
    val dayNumber: Int,
    val title: String,
    val frequency: String = "Daily",
    val reminderTime: String = "",
    val isCompleted: Boolean = false,
    val completedDateKey: String? = null,
    val sortOrder: Int = 0
)

@Entity(tableName = "body_measurements")
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateKey: String,
    val weightKg: Double,
    val waistCm: Double,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val targetValue: Int,
    val currentValue: Int = 0,
    val unlockedAtMs: Long? = null
)

@Entity(tableName = "notification_prefs")
data class NotificationPrefEntity(
    @PrimaryKey val key: String,
    val title: String,
    val description: String,
    val enabled: Boolean = true,
    val hour: Int = 8,
    val minute: Int = 0,
    val daysMask: Int = 127,
    val vibrate: Boolean = true,
    val soundEnabled: Boolean = true,
    val highPriority: Boolean = false
)
