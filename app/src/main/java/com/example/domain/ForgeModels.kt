package com.example.domain

enum class BottomTab(val label: String) {
    HOME("HOME"),
    TRAIN("TRAIN"),
    DIET("DIET"),
    PROGRESS("PROGRESS"),
    PROFILE("PROFILE")
}

enum class DashboardSection(val key: String, val label: String) {
    HERO_STREAK("hero_streak", "Training Day & Streak"),
    CALORIE_MACROS("calorie_macros", "Calories & Macros"),
    DAILY_ACTIVITY("daily_activity", "Duration, Distance & Steps"),
    TASKS_WEEKLY("tasks_weekly", "Daily Tasks & Weekly Plan"),
    QUICK_ACCESS("quick_access", "Quick-Access Modes");

    companion object {
        val defaultOrder: List<DashboardSection> = entries.toList()
        fun parseOrder(csv: String): List<DashboardSection> {
            val mapped = csv.split(",")
                .mapNotNull { key -> entries.firstOrNull { it.key == key.trim() } }
            val missing = entries.filter { it !in mapped }
            return mapped + missing
        }
    }
}

enum class ActivityLevel(val key: String, val label: String, val multiplier: Double) {
    SEDENTARY("sedentary", "Sedentary (Desk Job)", 1.2),
    LIGHT("light", "Lightly Active (1–3 days/wk)", 1.375),
    MODERATE("moderate", "Moderately Active (3–5 days/wk)", 1.55),
    VERY_ACTIVE("very_active", "Very Active (6–7 days/wk)", 1.725),
    ATHLETE("athlete", "Athlete (2× Daily)", 1.9);

    companion object {
        fun fromKey(key: String): ActivityLevel = entries.firstOrNull { it.key == key } ?: MODERATE
    }
}

enum class FitnessGoal(val key: String, val label: String, val calorieDelta: Int) {
    FAT_LOSS("fat_loss", "Fat Loss (Cut)", -400),
    MAINTENANCE("maintenance", "Maintain & Perform", 0),
    LEAN_BULK("lean_bulk", "Lean Muscle Gain", 300),
    ENDURANCE("endurance", "Endurance & Conditioning", 150);

    companion object {
        fun fromKey(key: String): FitnessGoal = entries.firstOrNull { it.key == key } ?: MAINTENANCE
    }
}

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack")
}

enum class TrainingMode(val key: String, val label: String, val isGps: Boolean) {
    RUNNING("running", "Running", true),
    WALKING("walking", "Walking", true),
    SKIPPING("skipping", "Skipping Rope", false),
    CYCLING("cycling", "Cycling", true),
    HIKING("hiking", "Hiking", true),
    STRENGTH("strength", "Strength Training", false),
    CALISTHENICS("calisthenics", "Calisthenics", false),
    CUSTOM("custom", "Custom Workout", false);

    companion object {
        fun fromKey(key: String): TrainingMode = entries.firstOrNull { it.key == key } ?: CUSTOM
    }
}

enum class FastingSchedule(
    val id: String,
    val label: String,
    val fastingHours: Int,
    val eatingHours: Int,
    val warning: String? = null
) {
    F_12_12("12:12", "12:12 Circadian", 12, 12, null),
    F_14_10("14:10", "14:10 Beginner", 14, 10, null),
    F_16_8("16:8", "16:8 Leangains", 16, 8, null),
    F_18_6("18:6", "18:6 Focused", 18, 6, "Ensure adequate protein and electrolytes during your 6-hour eating window."),
    F_20_4("20:4", "20:4 Warrior", 20, 4, "Extended fasting may reduce workout intensity or be unsuitable for pregnancy, diabetes, or eating-disorder history."),
    OMAD("omad", "OMAD (23:1)", 23, 1, "One Meal A Day makes hitting daily protein and fibre targets difficult. Consult a healthcare professional before using OMAD regularly."),
    CUSTOM("custom", "Custom Window", 16, 8, "Do not set extreme calorie restriction or prolonged fasts without medical supervision.");

    companion object {
        fun fromId(id: String): FastingSchedule = entries.firstOrNull { it.id == id } ?: F_16_8
    }
}

enum class TimeFilter(val label: String, val days: Int) {
    WEEK("7D", 7),
    MONTH("30D", 30),
    YEAR("1Y", 365)
}

enum class GpsSignalQuality(val label: String) {
    NO_SIGNAL("NO GPS"),
    POOR("WEAK"),
    GOOD("GOOD"),
    STRONG("LOCKED")
}

data class RoutePoint(
    val lat: Double,
    val lng: Double,
    val altitudeM: Double = 0.0,
    val speedMps: Float = 0f,
    val timestampMs: Long = System.currentTimeMillis()
)

data class ScannedFoodItem(
    val name: String,
    val portionDescription: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fibreG: Double,
    val sugarG: Double,
    val sodiumMg: Double
)

data class ScannedFoodEstimate(
    val mealSummary: String,
    val items: List<ScannedFoodItem>,
    val totalCalories: Int,
    val totalProteinG: Double,
    val totalCarbsG: Double,
    val totalFatG: Double,
    val totalFibreG: Double,
    val totalSugarG: Double,
    val totalSodiumMg: Double,
    val confidenceNote: String
)

sealed interface FoodScanUiState {
    data object Idle : FoodScanUiState
    data object Analyzing : FoodScanUiState
    data class Success(val estimate: ScannedFoodEstimate) : FoodScanUiState
    data class Error(val message: String) : FoodScanUiState
}

data class ExerciseTemplate(
    val name: String,
    val muscleGroup: String,
    val isCalisthenics: Boolean,
    val defaultSets: Int,
    val defaultReps: Int,
    val defaultRestSec: Int
)

val DEFAULT_EXERCISES = listOf(
    // Strength
    ExerciseTemplate("Barbell Back Squat", "Legs", false, 4, 8, 120),
    ExerciseTemplate("Barbell Bench Press", "Chest", false, 4, 8, 90),
    ExerciseTemplate("Conventional Deadlift", "Back / Posterior", false, 3, 5, 150),
    ExerciseTemplate("Overhead Barbell Press", "Shoulders", false, 4, 8, 90),
    ExerciseTemplate("Weighted Pull-Up / Lat Pulldown", "Back", false, 3, 10, 90),
    ExerciseTemplate("Romanian Deadlift", "Hamstrings", false, 3, 10, 90),
    ExerciseTemplate("Dumbbell Incline Press", "Chest", false, 3, 10, 75),
    ExerciseTemplate("Barbell Bent-Over Row", "Back", false, 4, 8, 90),
    ExerciseTemplate("Cable Face Pull", "Rear Delts", false, 3, 15, 60),
    ExerciseTemplate("Dumbbell Bicep Curl", "Arms", false, 3, 12, 60),
    ExerciseTemplate("Tricep Rope Pushdown", "Arms", false, 3, 12, 60),
    // Calisthenics
    ExerciseTemplate("Push-Ups", "Chest / Triceps", true, 4, 15, 60),
    ExerciseTemplate("Bodyweight Squats", "Legs", true, 4, 20, 60),
    ExerciseTemplate("Pull-Ups", "Back / Biceps", true, 4, 8, 90),
    ExerciseTemplate("Plank Hold (sec)", "Core", true, 3, 60, 45),
    ExerciseTemplate("Walking Lunges", "Legs", true, 3, 16, 60),
    ExerciseTemplate("Burpees", "Full Body", true, 4, 12, 60),
    ExerciseTemplate("Dips", "Chest / Triceps", true, 3, 12, 75),
    ExerciseTemplate("Mountain Climbers", "Core / Conditioning", true, 3, 30, 45),
)

enum class AppScreen {
    MAIN_TABS,
    GPS_WORKOUT,
    SKIPPING,
    STRENGTH,
    CALISTHENICS,
    FOOD_SCANNER,
    ENERGY_BALANCE,
    CHALLENGES,
    STREAKS,
    CUSTOM_WORKOUT
}
