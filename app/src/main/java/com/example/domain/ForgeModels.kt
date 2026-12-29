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
    NO_EQUIPMENT("no_equipment", "No-Equipment", false),
    STRETCHING("stretching", "Stretching", false),
    MOBILITY("mobility", "Mobility Training", false),
    FACE_NECK("face_neck", "Face, Jaw & Neck", false),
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

enum class ExerciseCategory(val label: String, val mode: TrainingMode, val usesWeight: Boolean, val unitLabel: String) {
    STRENGTH("Strength Training", TrainingMode.STRENGTH, true, "Reps"),
    CALISTHENICS("Calisthenics", TrainingMode.CALISTHENICS, false, "Reps/Sec"),
    NO_EQUIPMENT("No-Equipment Workout", TrainingMode.NO_EQUIPMENT, false, "Reps/Sec"),
    ABS_CORE("Abs & Core", TrainingMode.NO_EQUIPMENT, false, "Reps/Sec"),
    STRETCHING("Stretching", TrainingMode.STRETCHING, false, "Sec Hold"),
    MOBILITY("Mobility Training", TrainingMode.MOBILITY, false, "Reps/Sec"),
    FACE_NECK("Face, Jaw & Neck", TrainingMode.FACE_NECK, false, "Reps/Sec")
}

data class ExerciseTemplate(
    val name: String,
    val muscleGroup: String,
    val isCalisthenics: Boolean,
    val defaultSets: Int,
    val defaultReps: Int,
    val defaultRestSec: Int,
    val category: ExerciseCategory = if (isCalisthenics) ExerciseCategory.CALISTHENICS else ExerciseCategory.STRENGTH
)

val DEFAULT_EXERCISES = listOf(
    // Strength
    ExerciseTemplate("Barbell Back Squat", "Legs", false, 4, 8, 120, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Barbell Bench Press", "Chest", false, 4, 8, 90, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Conventional Deadlift", "Back / Posterior", false, 3, 5, 150, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Overhead Barbell Press", "Shoulders", false, 4, 8, 90, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Weighted Pull-Up / Lat Pulldown", "Back", false, 3, 10, 90, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Romanian Deadlift", "Hamstrings", false, 3, 10, 90, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Dumbbell Incline Press", "Chest", false, 3, 10, 75, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Barbell Bent-Over Row", "Back", false, 4, 8, 90, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Cable Face Pull", "Rear Delts", false, 3, 15, 60, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Dumbbell Bicep Curl", "Arms", false, 3, 12, 60, ExerciseCategory.STRENGTH),
    ExerciseTemplate("Tricep Rope Pushdown", "Arms", false, 3, 12, 60, ExerciseCategory.STRENGTH),
    // Calisthenics
    ExerciseTemplate("Push-Ups", "Chest / Triceps", true, 4, 15, 60, ExerciseCategory.CALISTHENICS),
    ExerciseTemplate("Bodyweight Squats", "Legs", true, 4, 20, 60, ExerciseCategory.CALISTHENICS),
    ExerciseTemplate("Pull-Ups", "Back / Biceps", true, 4, 8, 90, ExerciseCategory.CALISTHENICS),
    ExerciseTemplate("Plank Hold (sec)", "Core", true, 3, 60, 45, ExerciseCategory.CALISTHENICS),
    ExerciseTemplate("Walking Lunges", "Legs", true, 3, 16, 60, ExerciseCategory.CALISTHENICS),
    ExerciseTemplate("Burpees", "Full Body", true, 4, 12, 60, ExerciseCategory.CALISTHENICS),
    ExerciseTemplate("Dips", "Chest / Triceps", true, 3, 12, 75, ExerciseCategory.CALISTHENICS),
    ExerciseTemplate("Mountain Climbers", "Core / Conditioning", true, 3, 30, 45, ExerciseCategory.CALISTHENICS),
    // No-Equipment Bodyweight & Conditioning
    ExerciseTemplate("Jumping Jacks", "Full Body / Cardio", true, 3, 40, 30, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Lunges", "Legs / Glutes", true, 3, 20, 45, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Sit-Ups", "Core / Abs", true, 3, 20, 45, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Leg Raises", "Lower Abs", true, 3, 15, 45, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("High Knees", "Cardio / Legs", true, 3, 40, 30, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Glute Bridge", "Glutes / Hamstrings", true, 3, 15, 40, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Wall Sit (sec)", "Quads / Endurance", true, 3, 45, 45, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Russian Twists", "Obliques / Core", true, 3, 24, 40, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Bicycle Crunches", "Core / Obliques", true, 3, 24, 40, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Superman Hold (sec)", "Lower Back", true, 3, 30, 30, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Push-Ups", "Chest / Triceps", true, 3, 15, 45, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Bodyweight Squats", "Legs", true, 3, 20, 45, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Burpees", "Full Body", true, 3, 10, 60, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Mountain Climbers", "Core / Conditioning", true, 3, 30, 40, ExerciseCategory.NO_EQUIPMENT),
    ExerciseTemplate("Plank Hold (sec)", "Core", true, 3, 45, 40, ExerciseCategory.NO_EQUIPMENT),
    // Dedicated Abs & Core (Upper Abs, Lower Abs, Obliques, Deep Core)
    ExerciseTemplate("Crunches", "Upper Abs", true, 3, 20, 40, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Toe Touches", "Upper Abs", true, 3, 20, 40, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Sit-Ups", "Upper Abs", true, 3, 18, 45, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Hanging Leg Raises", "Lower Abs", true, 3, 12, 60, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Leg Raises", "Lower Abs", true, 3, 15, 45, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Reverse Crunches", "Lower Abs", true, 3, 16, 45, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Flutter Kicks", "Lower Abs", true, 3, 30, 40, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Russian Twists", "Obliques", true, 3, 24, 40, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Bicycle Crunches", "Obliques", true, 3, 24, 40, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Side Plank (sec)", "Obliques", true, 3, 35, 35, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Plank Hold (sec)", "Deep Core", true, 3, 60, 45, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Dead Bug", "Deep Core", true, 3, 16, 40, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Hollow Body Hold (sec)", "Deep Core", true, 3, 30, 45, ExerciseCategory.ABS_CORE),
    ExerciseTemplate("Mountain Climbers", "Deep Core", true, 3, 30, 40, ExerciseCategory.ABS_CORE),
    // Stretching
    ExerciseTemplate("Hamstring Stretch", "Hamstrings / Back", true, 2, 45, 15, ExerciseCategory.STRETCHING),
    ExerciseTemplate("Hip Flexor Stretch", "Hip Flexors", true, 2, 45, 15, ExerciseCategory.STRETCHING),
    ExerciseTemplate("Quad Stretch", "Quadriceps", true, 2, 40, 15, ExerciseCategory.STRETCHING),
    ExerciseTemplate("Child's Pose", "Back / Shoulders", true, 2, 60, 15, ExerciseCategory.STRETCHING),
    ExerciseTemplate("Cobra Stretch", "Abs / Spine", true, 2, 40, 15, ExerciseCategory.STRETCHING),
    ExerciseTemplate("Cross-Body Shoulder Stretch", "Shoulders", true, 2, 30, 15, ExerciseCategory.STRETCHING),
    ExerciseTemplate("Chest Opener Stretch", "Chest / Front Delts", true, 2, 40, 15, ExerciseCategory.STRETCHING),
    // Mobility Training
    ExerciseTemplate("Cat-Cow Flow", "Spine / Core", true, 2, 12, 20, ExerciseCategory.MOBILITY),
    ExerciseTemplate("World's Greatest Stretch", "Full Body / Hips", true, 2, 8, 25, ExerciseCategory.MOBILITY),
    ExerciseTemplate("Thoracic Rotations", "Upper Back", true, 2, 10, 20, ExerciseCategory.MOBILITY),
    ExerciseTemplate("90/90 Hip Switches", "Hips", true, 2, 10, 20, ExerciseCategory.MOBILITY),
    ExerciseTemplate("Arm Circles", "Shoulders", true, 2, 20, 15, ExerciseCategory.MOBILITY),
    ExerciseTemplate("Ankle Dorsiflexion Rocks", "Ankles / Calves", true, 2, 12, 15, ExerciseCategory.MOBILITY),
    ExerciseTemplate("Deep Squat Hold & Pry", "Hips / Ankles", true, 2, 45, 25, ExerciseCategory.MOBILITY),
    // Facial Exercises
    ExerciseTemplate("Cheekbone Lift (Smile Hold)", "Cheeks / Mid-Face", true, 2, 30, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Cheek Puff & Transfer", "Cheeks / Mouth", true, 2, 20, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Brow Lift & Resistance", "Forehead / Eyes", true, 2, 15, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Eye Squeeze & Release", "Eye Area", true, 2, 15, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Fish Face Sculpt", "Cheeks / Jaw", true, 2, 30, 15, ExerciseCategory.FACE_NECK),
    // Jawline Exercises
    ExerciseTemplate("Chin Lift (Sky Kiss)", "Jawline / Front Neck", true, 2, 15, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Mewing Posture Hold", "Jaw / Tongue Posture", true, 2, 45, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Vowel Stretch (O-E)", "Jawline / Lips", true, 2, 15, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Jaw Jut & Release", "Jaw / Chin", true, 2, 12, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Tongue-to-Roof Press", "Submental / Jaw", true, 2, 15, 15, ExerciseCategory.FACE_NECK),
    // Neck Exercises
    ExerciseTemplate("Chin Tucks", "Deep Neck Flexors", true, 3, 12, 20, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Side Neck Tilt Stretch", "Side Neck / Traps", true, 2, 30, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Neck Rotation (L/R)", "Neck Mobility", true, 2, 12, 15, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Neck Flexion & Extension", "Front & Back Neck", true, 2, 10, 20, ExerciseCategory.FACE_NECK),
    ExerciseTemplate("Isometric Neck Press", "Neck Strength", true, 2, 20, 20, ExerciseCategory.FACE_NECK),
)

enum class AppScreen {
    MAIN_TABS,
    GPS_WORKOUT,
    SKIPPING,
    STRENGTH,
    CALISTHENICS,
    NO_EQUIPMENT,
    ABS_CORE,
    STRETCHING,
    MOBILITY,
    FACE_NECK,
    FOOD_SCANNER,
    ENERGY_BALANCE,
    CHALLENGES,
    STREAKS,
    CUSTOM_WORKOUT
}
