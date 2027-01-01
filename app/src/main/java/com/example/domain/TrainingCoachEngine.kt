package com.example.domain

import com.example.data.local.StrengthSetEntity
import java.util.Locale
import kotlin.math.roundToInt

enum class ExperienceLevel(val key: String, val label: String, val setDelta: Int, val restScale: Double) {
    BEGINNER("beginner", "Beginner", -1, 1.15),
    INTERMEDIATE("intermediate", "Intermediate", 0, 1.0),
    ADVANCED("advanced", "Advanced", 1, 0.90);

    companion object {
        fun fromKey(key: String): ExperienceLevel = entries.firstOrNull { it.key == key } ?: INTERMEDIATE
    }
}

enum class TrainingEquipment(val key: String, val label: String) {
    HOME("home", "Home / Minimal Gear"),
    GYM("gym", "Full Gym");

    companion object {
        fun fromKey(key: String): TrainingEquipment = entries.firstOrNull { it.key == key } ?: HOME
    }
}

enum class AbsSubGroup(val label: String) {
    UPPER_ABS("Upper Abs"),
    LOWER_ABS("Lower Abs"),
    OBLIQUES("Obliques"),
    DEEP_CORE("Deep Core")
}

enum class DifficultyLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

data class GoalTrainingProfile(
    val goal: FitnessGoal,
    val shortTitle: String,
    val mainFocus: String,
    val coachSummary: String,
    val recommendedSplit: String,
    val cardioGuideline: String,
    val progressionRule: String,
    val volumeNote: String,
    val coreRecoveryNote: String,
    val recommendedModes: Set<TrainingMode>
)

data class PlannedExercise(
    val id: String,
    val name: String,
    val targetMuscle: String,
    val sets: Int,
    val repsOrDuration: String,
    val defaultRepsValue: Int,
    val defaultRestSec: Int,
    val instructions: String,
    val difficulty: DifficultyLevel,
    val category: ExerciseCategory,
    val absSubGroup: AbsSubGroup? = null,
    val alternatives: List<String> = emptyList(),
    val overloadSuggestion: String? = null,
    val suggestedWeightKg: Double? = null,
    val isReplaced: Boolean = false
) {
    fun toTemplate(): ExerciseTemplate = ExerciseTemplate(
        name = name,
        muscleGroup = targetMuscle,
        isCalisthenics = !category.usesWeight,
        defaultSets = sets,
        defaultReps = defaultRepsValue,
        defaultRestSec = defaultRestSec,
        category = category
    )
}

data class PlannedWorkoutDay(
    val dayIndex: Int, // 0 = Mon .. 6 = Sun
    val dayLabel: String,
    val title: String,
    val focusTag: String,
    val isRestDay: Boolean,
    val estimatedMinutes: Int,
    val intensityLabel: String,
    val recommendedMode: TrainingMode,
    val coachNote: String,
    val exercises: List<PlannedExercise>,
    val isCompletedThisWeek: Boolean = false,
    val includesDedicatedCore: Boolean = false,
    val estimatedDurationSec: Int = estimatedMinutes * 60
)

data class OverloadTip(
    val exerciseName: String,
    val lastPerformance: String,
    val recommendation: String
)

data class WeeklyTrainingPlan(
    val goal: FitnessGoal,
    val goalProfile: GoalTrainingProfile,
    val experience: ExperienceLevel,
    val equipment: TrainingEquipment,
    val trainingDaysPerWeek: Int,
    val targetDurationMin: Int,
    val days: List<PlannedWorkoutDay>,
    val todayDayIndex: Int,
    val completedCount: Int,
    val scheduledTrainingCount: Int,
    val remainingCount: Int,
    val progressiveOverloadHighlights: List<OverloadTip>,
    val coreSessionsPerWeek: Int
) {
    val todayWorkout: PlannedWorkoutDay
        get() = days.getOrNull(todayDayIndex) ?: days.first()

    val nextRecommendedWorkout: PlannedWorkoutDay
        get() {
            val upcoming = (0..6).map { offset -> days[(todayDayIndex + offset) % 7] }
            return upcoming.firstOrNull { !it.isRestDay && !it.isCompletedThisWeek }
                ?: todayWorkout
        }

    val completionFraction: Float
        get() = if (scheduledTrainingCount <= 0) 0f
        else (completedCount.toFloat() / scheduledTrainingCount).coerceIn(0f, 1f)
}

data class TrainingCoachConfig(
    val experience: ExperienceLevel = ExperienceLevel.INTERMEDIATE,
    val equipment: TrainingEquipment = TrainingEquipment.HOME,
    val daysPerWeek: Int = 4,
    val durationMin: Int = 45,
    val completedDays: Set<Int> = emptySet(),
    val exerciseReplacements: Map<String, String> = emptyMap()
)

object TrainingCoachEngine {

    const val CORE_SPOT_REDUCTION_NOTE =
        "Important: Abdominal exercises strengthen, thicken, and define your core muscles, " +
            "but fat loss occurs systemically across the entire body through consistent calorie balance, " +
            "strength training, and cardio — you cannot spot-reduce belly fat with ab workouts alone."

    private val DAY_LABELS = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

    val ABS_CORE_GUIDE_GROUPS: List<Pair<AbsSubGroup, List<String>>> = listOf(
        AbsSubGroup.UPPER_ABS to listOf("Crunches", "Toe Touches", "Sit-Ups"),
        AbsSubGroup.LOWER_ABS to listOf("Hanging Leg Raises", "Leg Raises", "Reverse Crunches", "Flutter Kicks"),
        AbsSubGroup.OBLIQUES to listOf("Russian Twists", "Bicycle Crunches", "Side Plank (sec)"),
        AbsSubGroup.DEEP_CORE to listOf("Plank Hold (sec)", "Dead Bug", "Hollow Body Hold (sec)")
    )

    fun goalProfile(goal: FitnessGoal): GoalTrainingProfile = when (goal) {
        FitnessGoal.FAT_LOSS -> GoalTrainingProfile(
            goal = goal,
            shortTitle = "CUT PHASE",
            mainFocus = "Fat Reduction + Muscle Preservation + Abs Development",
            coachSummary = "Prioritize compound strength to hold lean muscle, add dedicated Abs & Core days with recovery spacing, and pair with sustainable LISS + optional HIIT cardio.",
            recommendedSplit = "Strength + Abs & Core + Cardio Conditioning",
            cardioGuideline = "2–3 LISS sessions (30–45 min) + 1 optional HIIT/Skipping finisher",
            progressionRule = "Maintain strength loads while gradually adding reps, control, or core hold time.",
            volumeNote = "Moderate volume, crisp 45–90s rest to keep work density high.",
            coreRecoveryNote = "Core is trained 2–3 non-consecutive days/week so abdominal fibers recover and grow stronger.",
            recommendedModes = setOf(
                TrainingMode.STRENGTH, TrainingMode.NO_EQUIPMENT,
                TrainingMode.RUNNING, TrainingMode.WALKING, TrainingMode.SKIPPING
            )
        )
        FitnessGoal.MAINTENANCE -> GoalTrainingProfile(
            goal = goal,
            shortTitle = "PERFORM",
            mainFocus = "Balanced Strength + Conditioning + Mobility & Core Stability",
            coachSummary = "Keep your physique sharp, protect joint health, and build reliable all-around athletic output with balanced strength, moderate cardio, and weekly mobility.",
            recommendedSplit = "Full-Body / Upper-Lower + Conditioning + Mobility",
            cardioGuideline = "2 moderate Zone 2 cardio sessions (25–40 min)",
            progressionRule = "Chase clean technique and steady rep quality before small load jumps.",
            volumeNote = "Balanced sets with 60–90s rest for sustainable year-round performance.",
            coreRecoveryNote = "Core stability is woven into strength and mobility work with rest days between hard sessions.",
            recommendedModes = setOf(
                TrainingMode.STRENGTH, TrainingMode.CALISTHENICS,
                TrainingMode.MOBILITY, TrainingMode.STRETCHING, TrainingMode.CYCLING
            )
        )
        FitnessGoal.LEAN_BULK -> GoalTrainingProfile(
            goal = goal,
            shortTitle = "HYPERTROPHY",
            mainFocus = "Muscle Hypertrophy + Progressive Overload + Quality Recovery",
            coachSummary = "Maximize mechanical tension across balanced muscle groups using structured splits, controlled eccentric reps, adequate recovery days, and steady overload.",
            recommendedSplit = "Upper/Lower (4d) or Push/Pull/Legs (5–6d)",
            cardioGuideline = "1–2 light Zone 2 sessions (20–30 min) for heart health without blunting growth",
            progressionRule = "When you hit top-range reps cleanly on 2+ sets, add +2.5 kg upper / +5 kg lower.",
            volumeNote = "Higher muscle-group volume with 75–120s rest for peak hypertrophy.",
            coreRecoveryNote = "Heavy compounds already load the core; 1–2 focused stability blocks per week are optimal.",
            recommendedModes = setOf(
                TrainingMode.STRENGTH, TrainingMode.CALISTHENICS,
                TrainingMode.STRETCHING, TrainingMode.MOBILITY
            )
        )
        FitnessGoal.ENDURANCE -> GoalTrainingProfile(
            goal = goal,
            shortTitle = "ENGINE BUILD",
            mainFocus = "Cardio Stamina + Zone 2 Base + Athletic Work Capacity",
            coachSummary = "Build an aerobic engine with Zone 2 sessions, targeted interval conditioning, functional strength for injury resilience, and deliberate mobility recovery.",
            recommendedSplit = "Zone 2 Base + Intervals + Functional Strength",
            cardioGuideline = "3–4 sessions combining easy Zone 2 base and 1 interval/tempo day",
            progressionRule = "Extend Zone 2 duration by 5–10% weekly or reduce interval rest slightly.",
            volumeNote = "High work capacity focus with crisp transitions and joint care.",
            coreRecoveryNote = "Anti-rotation and deep core stability protect posture during long runs and rides.",
            recommendedModes = setOf(
                TrainingMode.RUNNING, TrainingMode.CYCLING, TrainingMode.HIKING,
                TrainingMode.SKIPPING, TrainingMode.MOBILITY, TrainingMode.WALKING
            )
        )
    }

    fun generateWeeklyPlan(
        goal: FitnessGoal,
        config: TrainingCoachConfig,
        todayDayIndex: Int,
        recentStrengthSets: List<StrengthSetEntity>
    ): WeeklyTrainingPlan {
        val profile = goalProfile(goal)
        val daysCount = config.daysPerWeek.coerceIn(3, 6)
        val isGym = config.equipment == TrainingEquipment.GYM
        val exp = config.experience
        val dur = config.durationMin.coerceIn(20, 90)

        val overloadMap = computeOverloadSuggestions(recentStrengthSets)
        val activeDayIndices = selectTrainingDayIndices(daysCount)

        val rawTemplates = buildTemplatesForGoal(goal, daysCount, isGym, exp, dur)
        val daySlots = (0..6).map { dayIdx ->
            val label = DAY_LABELS[dayIdx]
            val slotPos = activeDayIndices.indexOf(dayIdx)
            val isCompleted = dayIdx in config.completedDays

            if (slotPos == -1) {
                buildRestOrActiveRecoveryDay(dayIdx, label, goal, isCompleted, isGym)
            } else {
                val base = rawTemplates[slotPos % rawTemplates.size]
                val adjustedExercises = base.exercises
                    .take(maxExercisesForDuration(dur, base.exercises.size))
                    .map { ex -> applyPersonalization(ex, exp, config.exerciseReplacements, overloadMap) }
                val (workSec, restSec) = EnergyBalanceCalculator.estimateExercisesTotalSeconds(adjustedExercises)
                val totalSec = if (adjustedExercises.isNotEmpty()) workSec + restSec else dur * 60
                val accurateMinutes = if (adjustedExercises.isNotEmpty()) {
                    (totalSec / 60.0).roundToInt().coerceAtLeast(1)
                } else {
                    dur
                }
                base.copy(
                    dayIndex = dayIdx,
                    dayLabel = label,
                    estimatedMinutes = accurateMinutes,
                    estimatedDurationSec = totalSec,
                    exercises = adjustedExercises,
                    isCompletedThisWeek = isCompleted
                )
            }
        }

        val scheduledCount = daySlots.count { !it.isRestDay }
        val completedCount = daySlots.count { !it.isRestDay && it.isCompletedThisWeek }
        val coreSessions = daySlots.count { !it.isRestDay && it.includesDedicatedCore }

        return WeeklyTrainingPlan(
            goal = goal,
            goalProfile = profile,
            experience = exp,
            equipment = config.equipment,
            trainingDaysPerWeek = daysCount,
            targetDurationMin = dur,
            days = daySlots,
            todayDayIndex = todayDayIndex.coerceIn(0, 6),
            completedCount = completedCount,
            scheduledTrainingCount = scheduledCount,
            remainingCount = (scheduledCount - completedCount).coerceAtLeast(0),
            progressiveOverloadHighlights = overloadMap.values.take(4).toList(),
            coreSessionsPerWeek = coreSessions
        )
    }

    private fun selectTrainingDayIndices(daysPerWeek: Int): List<Int> = when (daysPerWeek) {
        3 -> listOf(0, 2, 4)                // Mon, Wed, Fri
        4 -> listOf(0, 1, 3, 4)             // Mon, Tue, Thu, Fri
        5 -> listOf(0, 1, 2, 4, 5)          // Mon, Tue, Wed, Fri, Sat
        else -> listOf(0, 1, 2, 3, 4, 5)    // Mon–Sat (Sun full rest)
    }

    private fun maxExercisesForDuration(durationMin: Int, available: Int): Int = when {
        durationMin <= 25 -> available.coerceAtMost(4)
        durationMin <= 35 -> available.coerceAtMost(5)
        durationMin <= 50 -> available.coerceAtMost(6)
        else -> available
    }

    private fun applyPersonalization(
        base: PlannedExercise,
        exp: ExperienceLevel,
        replacements: Map<String, String>,
        overloadMap: Map<String, OverloadTip>
    ): PlannedExercise {
        val replacedName = replacements[base.id]
        val finalName = replacedName ?: base.name
        val adjustedSets = (base.sets + exp.setDelta).coerceIn(2, 5)
        val adjustedRest = (base.defaultRestSec * exp.restScale).roundToInt().coerceIn(15, 180)
        val tip = overloadMap[finalName.lowercase(Locale.US)]
        val suggestedWeight = parseSuggestedWeight(tip?.recommendation)

        return base.copy(
            name = finalName,
            sets = adjustedSets,
            defaultRestSec = adjustedRest,
            difficulty = when (exp) {
                ExperienceLevel.BEGINNER -> DifficultyLevel.BEGINNER
                ExperienceLevel.INTERMEDIATE -> base.difficulty
                ExperienceLevel.ADVANCED -> if (base.difficulty == DifficultyLevel.BEGINNER) DifficultyLevel.INTERMEDIATE else DifficultyLevel.ADVANCED
            },
            overloadSuggestion = tip?.recommendation,
            suggestedWeightKg = suggestedWeight,
            isReplaced = replacedName != null && replacedName != base.name
        )
    }

    private fun parseSuggestedWeight(rec: String?): Double? {
        if (rec == null) return null
        val regex = Regex("""(\d+(?:\.\d+)?)\s*kg""")
        return regex.find(rec)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    }

    private fun computeOverloadSuggestions(sets: List<StrengthSetEntity>): Map<String, OverloadTip> {
        if (sets.isEmpty()) return emptyMap()
        val grouped = sets.groupBy { it.exerciseName.trim().lowercase(Locale.US) }
        val result = linkedMapOf<String, OverloadTip>()

        grouped.forEach { (key, exSets) ->
            val latest = exSets.take(6)
            val displayName = latest.first().exerciseName
            val topWeight = latest.maxOf { it.weightKg }
            val topReps = latest.filter { it.weightKg == topWeight }.maxOfOrNull { it.reps } ?: 0
            val setsAtTop = latest.count { it.weightKg == topWeight && it.reps >= (topReps - 1).coerceAtLeast(1) }

            val isLowerCompound = "squat" in key || "deadlift" in key || "row" in key || "lunge" in key
            val tip = if (topWeight > 0.0 && setsAtTop >= 2) {
                val inc = if (isLowerCompound) 5.0 else 2.5
                val nextLoad = ((topWeight + inc) * 2.0).roundToInt() / 2.0
                OverloadTip(
                    exerciseName = displayName,
                    lastPerformance = "$setsAtTop sets × $topReps @ ${formatWeightCompact(topWeight)} kg",
                    recommendation = "Try ${formatWeightCompact(nextLoad)} kg (+${formatWeightCompact(inc)} kg)"
                )
            } else if (topWeight == 0.0 && setsAtTop >= 2) {
                val isHold = "plank" in key || "hold" in key || "sit" in key
                val rec = if (isHold) {
                    "Add +10 sec hold (${topReps + 10}s target)"
                } else {
                    "Push +2 reps (${topReps + 2} reps target)"
                }
                OverloadTip(
                    exerciseName = displayName,
                    lastPerformance = "$setsAtTop sets × $topReps${if (isHold) "s" else " reps"}",
                    recommendation = rec
                )
            } else null

            if (tip != null) result[key] = tip
        }
        return result
    }

    private fun formatWeightCompact(kg: Double): String =
        if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format(Locale.US, "%.1f", kg)

    private fun buildRestOrActiveRecoveryDay(
        dayIdx: Int,
        label: String,
        goal: FitnessGoal,
        isCompleted: Boolean,
        isGym: Boolean
    ): PlannedWorkoutDay {
        val isMidWeek = dayIdx in 1..4
        return if (isMidWeek) {
            PlannedWorkoutDay(
                dayIndex = dayIdx,
                dayLabel = label,
                title = "Active Recovery & Mobility",
                focusTag = "RECOVERY",
                isRestDay = true,
                estimatedMinutes = 20,
                intensityLabel = "LOW",
                recommendedMode = TrainingMode.MOBILITY,
                coachNote = if (goal == FitnessGoal.FAT_LOSS) {
                    "Walk 7,000–10,000 easy steps + 10–15 min mobility. Lets abs & strength muscles recover while keeping daily calorie burn high."
                } else {
                    "Light walking, gentle stretching, and joint mobility to reduce soreness and prime your next session."
                },
                exercises = listOf(
                    ex("rec_catcow", "Cat-Cow Flow", "Spine / Core", 2, "12 slow reps", 12, 20, "Exhale and round spine up, inhale and gently arch chest forward.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Child's Pose", "Thoracic Rotations")),
                    ex("rec_hip", "90/90 Hip Switches", "Hips", 2, "10 reps/side", 10, 20, "Rotate both knees smoothly between sides while keeping chest upright.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Hip Flexor Stretch", "Deep Squat Hold & Pry")),
                    ex("rec_ham", "Hamstring Stretch", "Hamstrings / Back", 2, "45 sec hold", 45, 15, "Hinge from the hips with a flat back until you feel a mild pull.", DifficultyLevel.BEGINNER, ExerciseCategory.STRETCHING, alternatives = listOf("Quad Stretch", "Cobra Stretch"))
                ),
                isCompletedThisWeek = isCompleted
            )
        } else {
            PlannedWorkoutDay(
                dayIndex = dayIdx,
                dayLabel = label,
                title = "Full Rest & Recovery Day",
                focusTag = "REST",
                isRestDay = true,
                estimatedMinutes = 0,
                intensityLabel = "LOW",
                recommendedMode = TrainingMode.STRETCHING,
                coachNote = "Muscles repair and grow during rest, not while training. Hit protein, hydrate well, and prioritize 7.5–8.5 hours of sleep.",
                exercises = emptyList(),
                isCompletedThisWeek = isCompleted
            )
        }
    }

    private fun buildTemplatesForGoal(
        goal: FitnessGoal,
        daysCount: Int,
        isGym: Boolean,
        exp: ExperienceLevel,
        durationMin: Int
    ): List<PlannedWorkoutDay> = when (goal) {
        FitnessGoal.FAT_LOSS -> buildFatLossPlan(daysCount, isGym)
        FitnessGoal.MAINTENANCE -> buildMaintenancePlan(daysCount, isGym)
        FitnessGoal.LEAN_BULK -> buildLeanBulkPlan(daysCount, isGym)
        FitnessGoal.ENDURANCE -> buildEndurancePlan(daysCount, isGym)
    }

    private fun buildFatLossPlan(daysCount: Int, isGym: Boolean): List<PlannedWorkoutDay> {
        val fullBodyA = PlannedWorkoutDay(
            dayIndex = 0, dayLabel = "MON",
            title = "Full-Body Strength + Lower Abs",
            focusTag = "STRENGTH",
            isRestDay = false, estimatedMinutes = 45, intensityLabel = "HIGH",
            recommendedMode = if (isGym) TrainingMode.STRENGTH else TrainingMode.NO_EQUIPMENT,
            coachNote = "Keep compound lifts crisp to signal muscle retention during your calorie deficit. Finish with controlled lower-ab work.",
            includesDedicatedCore = true,
            exercises = if (isGym) listOf(
                ex("fl_a1", "Barbell Back Squat", "Legs / Glutes", 4, "8–10 reps", 10, 90, "Brace core before descent, reach parallel, drive through whole foot.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Bodyweight Squats", "Lunges")),
                ex("fl_a2", "Barbell Bench Press", "Chest / Triceps", 3, "8–10 reps", 10, 90, "Retract shoulder blades, lower to mid-chest, press with steady tempo.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Push-Ups", "Dumbbell Incline Press")),
                ex("fl_a3", "Barbell Bent-Over Row", "Back / Biceps", 3, "10–12 reps", 12, 75, "Hinge to ~45°, pull elbows to ribs, avoid swinging torso.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Weighted Pull-Up / Lat Pulldown", "Pull-Ups")),
                ex("fl_a4", "Romanian Deadlift", "Hamstrings / Glutes", 3, "10–12 reps", 12, 75, "Push hips back with soft knees until deep hamstring stretch.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Glute Bridge", "Conventional Deadlift")),
                ex("fl_a5", "Hanging Leg Raises", "Lower Abs", 3, "10–12 reps", 12, 60, "Curl pelvis upward at top instead of swinging legs with momentum.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.LOWER_ABS, listOf("Leg Raises", "Reverse Crunches")),
                ex("fl_a6", "Plank Hold (sec)", "Deep Core", 3, "45–60 sec", 50, 45, "Squeeze glutes, lock ribs down, maintain a neutral spine.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Dead Bug", "Hollow Body Hold (sec)"))
            ) else listOf(
                ex("fl_ah1", "Bodyweight Squats", "Legs / Glutes", 4, "18–20 reps", 20, 60, "Control the 3-second lowering phase and explode up to standing.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Lunges", "Wall Sit (sec)")),
                ex("fl_ah2", "Push-Ups", "Chest / Triceps", 4, "12–15 reps", 15, 60, "Straight body line from head to heels, elbows tucked ~45°.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Dips", "Superman Hold (sec)")),
                ex("fl_ah3", "Lunges", "Legs / Glutes", 3, "12 reps/leg", 16, 60, "Step long so both knees form 90°, drive through front heel.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Walking Lunges", "Glute Bridge")),
                ex("fl_ah4", "Mountain Climbers", "Core / Conditioning", 3, "30 sec", 30, 40, "Keep hips level and drive knees rapidly toward chest.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("High Knees", "Jumping Jacks")),
                ex("fl_ah5", "Leg Raises", "Lower Abs", 3, "15 reps", 15, 45, "Glue lower back to floor; lower legs slowly without arching.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.LOWER_ABS, listOf("Reverse Crunches", "Flutter Kicks")),
                ex("fl_ah6", "Plank Hold (sec)", "Deep Core", 3, "50 sec", 50, 45, "Brace abs tight as if anticipating a punch, breathe evenly.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Dead Bug", "Hollow Body Hold (sec)"))
            )
        )

        val dedicatedAbsCardio = PlannedWorkoutDay(
            dayIndex = 1, dayLabel = "TUE",
            title = "Dedicated Abs, Core & LISS Cardio",
            focusTag = "ABS & CORE",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.ABS_CORE_MODE_FALLBACK,
            coachNote = "Targets all 4 abdominal zones (Upper, Lower, Obliques, Deep Core), followed by 20–25 min brisk walking or easy jogging to elevate calorie expenditure.",
            includesDedicatedCore = true,
            exercises = listOf(
                ex("fl_c1", "Crunches", "Upper Abs", 3, "18–20 reps", 20, 40, "Lift shoulder blades off the mat by curling ribs to pelvis — do not pull neck.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.UPPER_ABS, listOf("Toe Touches", "Sit-Ups")),
                ex("fl_c2", if (isGym) "Hanging Leg Raises" else "Reverse Crunches", "Lower Abs", 3, "12–15 reps", 15, 45, "Tuck pelvis up smoothly and lower slowly to keep constant lower-ab tension.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.LOWER_ABS, listOf("Leg Raises", "Flutter Kicks", "Reverse Crunches")),
                ex("fl_c3", "Bicycle Crunches", "Obliques", 3, "24 total reps", 24, 40, "Rotate shoulder toward opposite knee with steady tempo — no frantic twisting.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.OBLIQUES, listOf("Russian Twists", "Side Plank (sec)")),
                ex("fl_c4", "Side Plank (sec)", "Obliques", 3, "35 sec/side", 35, 35, "Keep hips stacked high and neck long; switch sides without dropping.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.OBLIQUES, listOf("Russian Twists", "Dead Bug")),
                ex("fl_c5", "Dead Bug", "Deep Core", 3, "16 total reps", 16, 40, "Press lower back firmly into floor while extending opposite arm and leg.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Plank Hold (sec)", "Hollow Body Hold (sec)")),
                ex("fl_c6", "Jumping Jacks", "LISS / Conditioning", 3, "45 sec", 45, 30, "Light athletic rhythm to raise heart rate and add extra fat-loss output.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("High Knees", "Burpees"))
            )
        )

        val fullBodyB = PlannedWorkoutDay(
            dayIndex = 3, dayLabel = "THU",
            title = "Full-Body Preservation Strength",
            focusTag = "STRENGTH",
            isRestDay = false, estimatedMinutes = 45, intensityLabel = "HIGH",
            recommendedMode = if (isGym) TrainingMode.STRENGTH else TrainingMode.CALISTHENICS,
            coachNote = "Second compound stimulus of the week to lock in strength and keep metabolism supported while cutting.",
            exercises = if (isGym) listOf(
                ex("fl_b1", "Overhead Barbell Press", "Shoulders / Triceps", 3, "8–10 reps", 10, 90, "Squeeze glutes and abs so ribs stay stacked over hips.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Dumbbell Incline Press", "Push-Ups")),
                ex("fl_b2", "Weighted Pull-Up / Lat Pulldown", "Back / Biceps", 4, "8–12 reps", 10, 90, "Drive elbows down and back, pause briefly at full contraction.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Pull-Ups", "Barbell Bent-Over Row")),
                ex("fl_b3", "Dumbbell Incline Press", "Upper Chest", 3, "10–12 reps", 12, 75, "Lower dumbbells outside upper chest for a full stretch.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Push-Ups", "Dips")),
                ex("fl_b4", "Walking Lunges", "Legs / Glutes", 3, "16 total steps", 16, 75, "Keep torso tall, tap back knee softly, push smoothly forward.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Lunges", "Barbell Back Squat")),
                ex("fl_b5", "Cable Face Pull", "Rear Delts / Posture", 3, "15 reps", 15, 60, "Pull rope to forehead with thumbs rotated back for shoulder health.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Superman Hold (sec)", "Arm Circles")),
                ex("fl_b6", "Tricep Rope Pushdown", "Arms / Triceps", 3, "12–15 reps", 12, 60, "Pin elbows beside ribs and fully extend at the bottom.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Dips", "Push-Ups"))
            ) else listOf(
                ex("fl_bh1", "Pull-Ups", "Back / Biceps", 3, "6–10 reps", 8, 90, "Full hang to chin over bar; use controlled negatives if building up.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Superman Hold (sec)", "Push-Ups")),
                ex("fl_bh2", "Dips", "Chest / Triceps", 3, "10–12 reps", 12, 75, "Keep shoulders depressed away from ears and elbows reaching ~90°.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Push-Ups", "Tricep Rope Pushdown")),
                ex("fl_bh3", "Glute Bridge", "Glutes / Hamstrings", 4, "15 reps", 15, 45, "Drive through heels and hold peak glute squeeze for 2 seconds.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Bodyweight Squats", "Lunges")),
                ex("fl_bh4", "Burpees", "Full Body", 3, "10–12 reps", 10, 60, "Controlled drop to plank, tight core push-up, soft athletic jump.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Jumping Jacks", "High Knees")),
                ex("fl_bh5", "Wall Sit (sec)", "Quads / Endurance", 3, "45–60 sec", 45, 45, "Thighs parallel to ground, back flat against wall, breathe steadily.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Bodyweight Squats", "Lunges")),
                ex("fl_bh6", "Superman Hold (sec)", "Lower Back / Posture", 3, "30 sec", 30, 35, "Lift chest and thighs slightly while keeping neck neutral.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Child's Pose", "Cat-Cow Flow"))
            )
        )

        val hiitCore = PlannedWorkoutDay(
            dayIndex = 4, dayLabel = "FRI",
            title = "Core Sculpt + Conditioning Finisher",
            focusTag = "ABS & CORE",
            isRestDay = false, estimatedMinutes = 35, intensityLabel = "HIGH",
            recommendedMode = TrainingMode.SKIPPING,
            coachNote = "Spaced 48+ hours after Tuesday's ab session for optimal recovery. Pairs core definition work with crisp conditioning.",
            includesDedicatedCore = true,
            exercises = listOf(
                ex("fl_f1", "Toe Touches", "Upper Abs", 3, "20 reps", 20, 40, "Legs raised vertically; reach fingertips up by contracting upper abs.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.UPPER_ABS, listOf("Crunches", "Sit-Ups")),
                ex("fl_f2", "Flutter Kicks", "Lower Abs", 3, "30 sec", 30, 40, "Small crisp kicks a few inches off the floor while lower back stays pinned.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.LOWER_ABS, listOf("Leg Raises", "Reverse Crunches")),
                ex("fl_f3", "Russian Twists", "Obliques", 3, "24 total reps", 24, 40, "Lean back slightly with long spine and rotate ribs cleanly side to side.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.OBLIQUES, listOf("Bicycle Crunches", "Side Plank (sec)")),
                ex("fl_f4", "Hollow Body Hold (sec)", "Deep Core", 3, "30 sec", 30, 45, "Tuck pelvis, flatten low back, lift shoulders and heels gently off floor.", DifficultyLevel.ADVANCED, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Plank Hold (sec)", "Dead Bug")),
                ex("fl_f5", "High Knees", "HIIT Conditioning", 3, "40 sec", 40, 30, "Drive knees above hips rapidly on balls of feet with arm pump.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Jumping Jacks", "Mountain Climbers"))
            )
        )

        val lissCardio = PlannedWorkoutDay(
            dayIndex = 5, dayLabel = "SAT",
            title = "Zone 2 LISS Cardio Session",
            focusTag = "CARDIO",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.RUNNING,
            coachNote = "Conversational Zone 2 pace maximizes fat oxidation with minimal fatigue so you're fresh for Monday's lift.",
            exercises = listOf(
                ex("fl_s1", "Jumping Jacks", "Warm-Up", 2, "45 sec", 45, 25, "Easy tempo warm-up to raise temperature before your run or brisk walk.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Arm Circles", "High Knees")),
                ex("fl_s2", "High Knees", "Cadence Drill", 2, "30 sec", 30, 30, "Light upright running drill to groove fast turnover.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Jumping Jacks", "Lunges")),
                ex("fl_s3", "Hip Flexor Stretch", "Post-Cardio Recovery", 2, "45 sec/side", 45, 15, "Tuck pelvis under gently to release tight hip flexors after cardio.", DifficultyLevel.BEGINNER, ExerciseCategory.STRETCHING, alternatives = listOf("Quad Stretch", "Hamstring Stretch"))
            )
        )

        val optionalAbsMobility = PlannedWorkoutDay(
            dayIndex = 6, dayLabel = "SAT",
            title = "Upper/Posterior Strength + Mobility",
            focusTag = "CONDITIONING",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.NO_EQUIPMENT,
            coachNote = "Extra conditioning volume without overworking the abs. Keep effort crisp around RPE 7–8.",
            exercises = listOf(
                ex("fl_x1", "Push-Ups", "Chest / Triceps", 3, "15 reps", 15, 50, "Controlled eccentric, full chest tap, crisp lockout.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Dips", "Dumbbell Incline Press")),
                ex("fl_x2", "Bodyweight Squats", "Legs", 3, "20 reps", 20, 50, "Sit deep into hips with knees tracking over toes.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Lunges", "Wall Sit (sec)")),
                ex("fl_x3", "World's Greatest Stretch", "Full Body / Hips", 2, "8 reps/side", 8, 25, "Open thoracic spine toward the lead knee and breathe deeply.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Cat-Cow Flow", "90/90 Hip Switches")),
                ex("fl_x4", "Plank Hold (sec)", "Deep Core", 2, "45 sec", 45, 40, "Light core activation without exhausting recovery.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Dead Bug", "Cobra Stretch"))
            )
        )

        return when (daysCount) {
            3 -> listOf(fullBodyA, dedicatedAbsCardio, fullBodyB)
            4 -> listOf(fullBodyA, dedicatedAbsCardio, fullBodyB, hiitCore)
            5 -> listOf(fullBodyA, dedicatedAbsCardio, fullBodyB, hiitCore, lissCardio)
            else -> listOf(fullBodyA, dedicatedAbsCardio, fullBodyB, hiitCore, lissCardio, optionalAbsMobility)
        }
    }

    private fun buildMaintenancePlan(daysCount: Int, isGym: Boolean): List<PlannedWorkoutDay> {
        val strengthA = PlannedWorkoutDay(
            dayIndex = 0, dayLabel = "MON",
            title = "Balanced Strength A",
            focusTag = "STRENGTH",
            isRestDay = false, estimatedMinutes = 45, intensityLabel = "MODERATE",
            recommendedMode = if (isGym) TrainingMode.STRENGTH else TrainingMode.CALISTHENICS,
            coachNote = "Maintain strength across key push, pull, and lower-body patterns with clean tempo.",
            exercises = if (isGym) listOf(
                ex("mt_a1", "Barbell Back Squat", "Legs", 3, "8 reps", 8, 90, "Controlled depth, strong brace, smooth ascent.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Bodyweight Squats", "Lunges")),
                ex("mt_a2", "Barbell Bench Press", "Chest", 3, "8 reps", 8, 90, "Stable feet, neutral wrists, controlled chest touch.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Push-Ups", "Dumbbell Incline Press")),
                ex("mt_a3", "Barbell Bent-Over Row", "Back", 3, "10 reps", 10, 90, "Squeeze shoulder blades at the top of every rep.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Pull-Ups", "Weighted Pull-Up / Lat Pulldown")),
                ex("mt_a4", "Plank Hold (sec)", "Deep Core", 3, "60 sec", 60, 45, "Solid anti-extension core posture with calm breathing.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Dead Bug", "Side Plank (sec)"))
            ) else listOf(
                ex("mt_ah1", "Push-Ups", "Chest / Triceps", 3, "15 reps", 15, 60, "Crisp full range reps with core locked.", DifficultyLevel.BEGINNER, ExerciseCategory.CALISTHENICS, alternatives = listOf("Dips", "Superman Hold (sec)")),
                ex("mt_ah2", "Pull-Ups", "Back / Biceps", 3, "8 reps", 8, 90, "Controlled dead hang to chin-over-bar.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Superman Hold (sec)", "Arm Circles")),
                ex("mt_ah3", "Bodyweight Squats", "Legs", 3, "20 reps", 20, 60, "Even weight across feet, upright torso.", DifficultyLevel.BEGINNER, ExerciseCategory.CALISTHENICS, alternatives = listOf("Lunges", "Wall Sit (sec)")),
                ex("mt_ah4", "Dead Bug", "Deep Core", 3, "16 total reps", 16, 40, "Low back stays glued to mat throughout.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Plank Hold (sec)", "Side Plank (sec)"))
            )
        )

        val cardioFlow = PlannedWorkoutDay(
            dayIndex = 1, dayLabel = "TUE",
            title = "Moderate Cardio + Core Stability",
            focusTag = "CARDIO",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.CYCLING,
            coachNote = "Build cardiovascular health without excess fatigue. Pair 25–30 min steady cardio with anti-rotation core work.",
            includesDedicatedCore = true,
            exercises = listOf(
                ex("mt_c1", "Jumping Jacks", "Warm-Up", 2, "40 sec", 40, 25, "Easy rhythmic warm-up.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("High Knees", "Arm Circles")),
                ex("mt_c2", "Side Plank (sec)", "Obliques", 3, "35 sec/side", 35, 35, "Maintain straight alignment through hips and shoulders.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.OBLIQUES, listOf("Russian Twists", "Bicycle Crunches")),
                ex("mt_c3", "Reverse Crunches", "Lower Abs", 3, "15 reps", 15, 40, "Curl hips smoothly upward, control the drop.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.LOWER_ABS, listOf("Leg Raises", "Flutter Kicks")),
                ex("mt_c4", "Mountain Climbers", "Conditioning", 3, "30 sec", 30, 40, "Steady athletic cadence with flat hips.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("High Knees", "Burpees"))
            )
        )

        val conditioning = PlannedWorkoutDay(
            dayIndex = 3, dayLabel = "THU",
            title = "Full-Body Conditioning",
            focusTag = "CONDITIONING",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "HIGH",
            recommendedMode = TrainingMode.NO_EQUIPMENT,
            coachNote = "Athletic total-body effort to maintain speed, stamina, and work capacity.",
            exercises = listOf(
                ex("mt_b1", "Walking Lunges", "Legs / Glutes", 3, "16 steps", 16, 60, "Balanced stride, soft back-knee tap.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Lunges", "Bodyweight Squats")),
                ex("mt_b2", "Burpees", "Full Body", 3, "10 reps", 10, 60, "Explosive hip snap and controlled landing.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Jumping Jacks", "High Knees")),
                ex("mt_b3", "Glute Bridge", "Posterior Chain", 3, "15 reps", 15, 45, "Pause at top squeezing glutes firmly.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Romanian Deadlift", "Superman Hold (sec)")),
                ex("mt_b4", "Russian Twists", "Obliques", 3, "24 total reps", 24, 40, "Rotate ribs cleanly with braced core.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.OBLIQUES, listOf("Bicycle Crunches", "Side Plank (sec)"))
            )
        )

        val mobilityRecovery = PlannedWorkoutDay(
            dayIndex = 4, dayLabel = "FRI",
            title = "Mobility, Flexibility & Posture",
            focusTag = "MOBILITY",
            isRestDay = false, estimatedMinutes = 30, intensityLabel = "LOW",
            recommendedMode = TrainingMode.MOBILITY,
            coachNote = "Protect shoulders, hips, ankles, and spine to feel athletic all week long.",
            exercises = listOf(
                ex("mt_m1", "World's Greatest Stretch", "Full Body / Hips", 2, "8 reps/side", 8, 25, "Open chest smoothly toward front knee.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Cat-Cow Flow", "Hip Flexor Stretch")),
                ex("mt_m2", "Thoracic Rotations", "Upper Back", 2, "10 reps/side", 10, 20, "Keep hips stable and follow your elbow with your eyes.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Arm Circles", "Chest Opener Stretch")),
                ex("mt_m3", "90/90 Hip Switches", "Hips", 2, "10 reps/side", 10, 20, "Smooth hip rotation with tall posture.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Deep Squat Hold & Pry", "Hamstring Stretch")),
                ex("mt_m4", "Ankle Dorsiflexion Rocks", "Ankles / Calves", 2, "12 reps/side", 12, 15, "Drive knee over toes while keeping heel planted flat.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Quad Stretch", "Child's Pose"))
            )
        )

        val weekendOutdoor = PlannedWorkoutDay(
            dayIndex = 5, dayLabel = "SAT",
            title = "Outdoor Hike / Run",
            focusTag = "CARDIO",
            isRestDay = false, estimatedMinutes = 50, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.HIKING,
            coachNote = "Active weekend session — enjoy an easy trail, jog, or long brisk walk.",
            exercises = listOf(
                ex("mt_w1", "Deep Squat Hold & Pry", "Hips / Ankles", 2, "45 sec", 45, 25, "Gentle warm-up hold before heading outdoors.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("90/90 Hip Switches", "Hip Flexor Stretch")),
                ex("mt_w2", "Cobra Stretch", "Spine / Abs", 2, "40 sec", 40, 15, "Unwind anterior chain after your session.", DifficultyLevel.BEGINNER, ExerciseCategory.STRETCHING, alternatives = listOf("Child's Pose", "Chest Opener Stretch"))
            )
        )

        return when (daysCount) {
            3 -> listOf(strengthA, conditioning, mobilityRecovery)
            4 -> listOf(strengthA, cardioFlow, conditioning, mobilityRecovery)
            5 -> listOf(strengthA, cardioFlow, conditioning, mobilityRecovery, weekendOutdoor)
            else -> listOf(strengthA, cardioFlow, conditioning, mobilityRecovery, weekendOutdoor, strengthA.copy(title = "Upper Strength & Core", focusTag = "STRENGTH"))
        }
    }

    private fun buildLeanBulkPlan(daysCount: Int, isGym: Boolean): List<PlannedWorkoutDay> {
        val upperA = PlannedWorkoutDay(
            dayIndex = 0, dayLabel = "MON",
            title = if (daysCount >= 5) "Push Day — Chest, Shoulders, Triceps" else "Upper Hypertrophy A",
            focusTag = "HYPERTROPHY",
            isRestDay = false, estimatedMinutes = 55, intensityLabel = "HIGH",
            recommendedMode = if (isGym) TrainingMode.STRENGTH else TrainingMode.CALISTHENICS,
            coachNote = "Chase controlled 2–3 sec eccentrics and leave only 1–2 clean reps in the tank on working sets.",
            exercises = if (isGym) listOf(
                ex("lb_u1", "Barbell Bench Press", "Chest", 4, "8–10 reps", 8, 120, "Full stretch across chest, press explosively without bouncing.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Dumbbell Incline Press", "Push-Ups")),
                ex("lb_u2", "Overhead Barbell Press", "Shoulders", 3, "8–10 reps", 10, 90, "Keep core locked and press cleanly vertically.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Dumbbell Incline Press", "Push-Ups")),
                ex("lb_u3", "Dumbbell Incline Press", "Upper Chest", 3, "10–12 reps", 12, 90, "30° bench angle, deep controlled stretch at bottom.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Dips", "Push-Ups")),
                ex("lb_u4", "Barbell Bent-Over Row", "Back / Lats", 4, "8–10 reps", 10, 90, "Balance pushing volume with strong upper-back pulling.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Weighted Pull-Up / Lat Pulldown", "Pull-Ups")),
                ex("lb_u5", "Tricep Rope Pushdown", "Triceps", 3, "12–15 reps", 12, 60, "Spread rope at bottom for peak lateral-head contraction.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Dips", "Push-Ups")),
                ex("lb_u6", "Dumbbell Bicep Curl", "Biceps", 3, "10–12 reps", 12, 60, "Pin elbows tight, control the lower fully.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Pull-Ups", "Cable Face Pull"))
            ) else listOf(
                ex("lb_uh1", "Push-Ups", "Chest / Triceps", 4, "15–20 reps", 18, 75, "Slow 3-second lowering phase to maximize hypertrophy tension.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Dips", "Plank Hold (sec)")),
                ex("lb_uh2", "Dips", "Chest / Triceps", 4, "10–12 reps", 12, 90, "Slight forward lean for chest emphasis, elbows to 90°.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Push-Ups", "Superman Hold (sec)")),
                ex("lb_uh3", "Pull-Ups", "Back / Biceps", 4, "8–10 reps", 8, 90, "Full range dead hang to chin over bar.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Superman Hold (sec)", "Arm Circles")),
                ex("lb_uh4", "Plank Hold (sec)", "Deep Core", 3, "60 sec", 60, 45, "Bracing strength transfers directly to bigger compound lifts.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Dead Bug", "Hollow Body Hold (sec)"))
            )
        )

        val lowerA = PlannedWorkoutDay(
            dayIndex = 1, dayLabel = "TUE",
            title = if (daysCount >= 5) "Pull Day — Back, Rear Delts, Biceps" else "Lower Hypertrophy A + Core",
            focusTag = "HYPERTROPHY",
            isRestDay = false, estimatedMinutes = 55, intensityLabel = "HIGH",
            recommendedMode = if (isGym) TrainingMode.STRENGTH else TrainingMode.CALISTHENICS,
            coachNote = "Prioritize progressive overload on your primary compound lift first while fresh.",
            includesDedicatedCore = true,
            exercises = if (isGym && daysCount < 5) listOf(
                ex("lb_l1", "Barbell Back Squat", "Quads / Glutes", 4, "6–8 reps", 8, 120, "Brace hard, full depth, drive knees slightly out.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Walking Lunges", "Bodyweight Squats")),
                ex("lb_l2", "Romanian Deadlift", "Hamstrings / Glutes", 4, "8–10 reps", 10, 105, "Slow hip hinge, feel full hamstring stretch.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Conventional Deadlift", "Glute Bridge")),
                ex("lb_l3", "Walking Lunges", "Legs / Glutes", 3, "16 steps", 16, 75, "Constant tension across quads and glutes.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Lunges", "Wall Sit (sec)")),
                ex("lb_l4", "Hanging Leg Raises", "Lower Abs", 3, "12 reps", 12, 60, "Posterior pelvic tilt at top for weighted ab stimulus.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.LOWER_ABS, listOf("Reverse Crunches", "Leg Raises"))
            ) else if (isGym) listOf(
                ex("lb_p1", "Conventional Deadlift", "Back / Posterior", 3, "5–6 reps", 5, 150, "Keep bar close to shins, pack lats, lock glutes at top.", DifficultyLevel.ADVANCED, ExerciseCategory.STRENGTH, alternatives = listOf("Romanian Deadlift", "Barbell Bent-Over Row")),
                ex("lb_p2", "Weighted Pull-Up / Lat Pulldown", "Back / Lats", 4, "8–12 reps", 10, 90, "Pause at bottom stretch and top squeeze.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Pull-Ups", "Barbell Bent-Over Row")),
                ex("lb_p3", "Cable Face Pull", "Rear Delts", 4, "15 reps", 15, 60, "Keep elbows high and externally rotate shoulders.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Superman Hold (sec)", "Arm Circles")),
                ex("lb_p4", "Dumbbell Bicep Curl", "Biceps", 3, "10–12 reps", 12, 60, "Full supination, zero swinging.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Pull-Ups", "Barbell Bent-Over Row"))
            ) else listOf(
                ex("lb_lh1", "Bodyweight Squats", "Quads / Glutes", 4, "20–25 reps", 20, 60, "Pause 2 seconds at bottom to increase muscle time under tension.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Lunges", "Wall Sit (sec)")),
                ex("lb_lh2", "Lunges", "Legs / Glutes", 4, "14 reps/leg", 16, 60, "Deep controlled reps for single-leg hypertrophy.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Walking Lunges", "Glute Bridge")),
                ex("lb_lh3", "Glute Bridge", "Hamstrings / Glutes", 4, "15–20 reps", 18, 50, "Squeeze hard at top and lower slowly.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Romanian Deadlift", "Superman Hold (sec)")),
                ex("lb_lh4", "Leg Raises", "Lower Abs", 3, "15 reps", 15, 45, "Slow controlled lowering with lower back pinned.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.LOWER_ABS, listOf("Reverse Crunches", "Flutter Kicks"))
            )
        )

        val legsPpl = PlannedWorkoutDay(
            dayIndex = 2, dayLabel = "WED",
            title = "Legs — Quads, Hamstrings, Core",
            focusTag = "HYPERTROPHY",
            isRestDay = false, estimatedMinutes = 55, intensityLabel = "HIGH",
            recommendedMode = if (isGym) TrainingMode.STRENGTH else TrainingMode.NO_EQUIPMENT,
            coachNote = "Build lower-body power and structural strength. Fuel carbs around this session.",
            includesDedicatedCore = true,
            exercises = listOf(
                ex("lb_leg1", if (isGym) "Barbell Back Squat" else "Bodyweight Squats", "Quads / Glutes", 4, if (isGym) "8 reps" else "22 reps", if (isGym) 8 else 22, 110, "Keep heels grounded and chest tall on every rep.", DifficultyLevel.INTERMEDIATE, if (isGym) ExerciseCategory.STRENGTH else ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Walking Lunges", "Wall Sit (sec)")),
                ex("lb_leg2", if (isGym) "Romanian Deadlift" else "Glute Bridge", "Hamstrings / Glutes", 4, if (isGym) "10 reps" else "18 reps", if (isGym) 10 else 18, 90, "Maximize stretch on hamstrings with flat spine.", DifficultyLevel.INTERMEDIATE, if (isGym) ExerciseCategory.STRENGTH else ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Lunges", "Superman Hold (sec)")),
                ex("lb_leg3", "Walking Lunges", "Legs / Glutes", 3, "16 steps", 16, 75, "Balanced stride length to target both quads and glutes.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Lunges", "Wall Sit (sec)")),
                ex("lb_leg4", "Side Plank (sec)", "Obliques / Stability", 3, "40 sec/side", 40, 40, "Solid lateral trunk strength for heavy lower-body work.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.OBLIQUES, listOf("Dead Bug", "Plank Hold (sec)"))
            )
        )

        val upperB = upperA.copy(
            dayIndex = 3, dayLabel = "THU",
            title = "Upper Hypertrophy B",
            coachNote = "Second upper-body stimulus focusing on chest/back angles and arm volume."
        )

        val lowerB = legsPpl.copy(
            dayIndex = 4, dayLabel = "FRI",
            title = "Lower Hypertrophy B + Stability",
            coachNote = "Finish strong before weekend recovery — log weights to trigger next week's overload targets."
        )

        val armsShoulders = PlannedWorkoutDay(
            dayIndex = 5, dayLabel = "SAT",
            title = "Shoulders, Arms & Light Conditioning",
            focusTag = "HYPERTROPHY",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.STRENGTH,
            coachNote = "Targeted volume for delts, arms, and posture plus light blood-flow cardio.",
            exercises = listOf(
                ex("lb_s1", "Overhead Barbell Press", "Shoulders", 3, "10 reps", 10, 90, "Smooth vertical lockout with core braced.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.STRENGTH, alternatives = listOf("Push-Ups", "Dips")),
                ex("lb_s2", "Cable Face Pull", "Rear Delts", 4, "15 reps", 15, 60, "External rotation pause at peak contraction.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Arm Circles", "Chest Opener Stretch")),
                ex("lb_s3", "Dumbbell Bicep Curl", "Biceps", 3, "12 reps", 12, 60, "Full stretch at bottom, hard squeeze at top.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Pull-Ups", "Tricep Rope Pushdown")),
                ex("lb_s4", "Tricep Rope Pushdown", "Triceps", 3, "12 reps", 12, 60, "Controlled eccentric without swinging torso.", DifficultyLevel.BEGINNER, ExerciseCategory.STRENGTH, alternatives = listOf("Dips", "Push-Ups"))
            )
        )

        return when (daysCount) {
            3 -> listOf(upperA.copy(title = "Full-Body Hypertrophy A"), legsPpl.copy(title = "Full-Body Hypertrophy B"), lowerA.copy(title = "Full-Body Hypertrophy C"))
            4 -> listOf(upperA, lowerA, upperB, lowerB)
            5 -> listOf(upperA, lowerA, legsPpl, upperB, lowerB)
            else -> listOf(upperA, lowerA, legsPpl, upperB, lowerB, armsShoulders)
        }
    }

    private fun buildEndurancePlan(daysCount: Int, isGym: Boolean): List<PlannedWorkoutDay> {
        val zone2Run = PlannedWorkoutDay(
            dayIndex = 0, dayLabel = "MON",
            title = "Zone 2 Aerobic Base Run",
            focusTag = "CARDIO",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.RUNNING,
            coachNote = "Keep effort conversational — you should be able to speak full sentences. Builds mitochondrial density and heart efficiency.",
            exercises = listOf(
                ex("en_r1", "Ankle Dorsiflexion Rocks", "Ankle Prep", 2, "12 reps/side", 12, 15, "Open ankles gently before heading out.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Hip Flexor Stretch", "Arm Circles")),
                ex("en_r2", "High Knees", "Strides Warm-Up", 2, "30 sec", 30, 30, "Quick light turnover to prime running mechanics.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Jumping Jacks", "Lunges")),
                ex("en_r3", "Hamstring Stretch", "Cool-Down", 2, "45 sec/leg", 45, 15, "Restore hamstring length after your run.", DifficultyLevel.BEGINNER, ExerciseCategory.STRETCHING, alternatives = listOf("Quad Stretch", "Hip Flexor Stretch"))
            )
        )

        val functionalStrength = PlannedWorkoutDay(
            dayIndex = 1, dayLabel = "TUE",
            title = "Functional Endurance Strength + Core",
            focusTag = "STRENGTH",
            isRestDay = false, estimatedMinutes = 40, intensityLabel = "MODERATE",
            recommendedMode = if (isGym) TrainingMode.STRENGTH else TrainingMode.NO_EQUIPMENT,
            coachNote = "Single-leg stability, posterior chain resilience, and anti-extension core strength reduce injury risk over long miles.",
            includesDedicatedCore = true,
            exercises = listOf(
                ex("en_s1", "Walking Lunges", "Legs / Stability", 3, "16 steps", 16, 60, "Keep knee tracking straight for running durability.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.CALISTHENICS, alternatives = listOf("Lunges", "Bodyweight Squats")),
                ex("en_s2", if (isGym) "Romanian Deadlift" else "Glute Bridge", "Posterior Chain", 3, "12 reps", 12, 75, "Powerful glutes and hamstrings drive stride efficiency.", DifficultyLevel.INTERMEDIATE, if (isGym) ExerciseCategory.STRENGTH else ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Superman Hold (sec)", "Bodyweight Squats")),
                ex("en_s3", "Push-Ups", "Upper Body", 3, "15 reps", 15, 50, "Maintain upright shoulder endurance for long sessions.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Dips", "Barbell Bench Press")),
                ex("en_s4", "Dead Bug", "Deep Core", 3, "16 total reps", 16, 40, "Stabilizes pelvis during late-run fatigue.", DifficultyLevel.BEGINNER, ExerciseCategory.ABS_CORE, AbsSubGroup.DEEP_CORE, listOf("Plank Hold (sec)", "Side Plank (sec)")),
                ex("en_s5", "Side Plank (sec)", "Obliques / Posture", 3, "40 sec/side", 40, 35, "Locks lateral trunk alignment.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.ABS_CORE, AbsSubGroup.OBLIQUES, listOf("Russian Twists", "Bicycle Crunches"))
            )
        )

        val intervalDay = PlannedWorkoutDay(
            dayIndex = 2, dayLabel = "WED",
            title = "HIIT Intervals & Work Capacity",
            focusTag = "CONDITIONING",
            isRestDay = false, estimatedMinutes = 35, intensityLabel = "HIGH",
            recommendedMode = TrainingMode.SKIPPING,
            coachNote = "Crisp work-to-rest intervals expand VO2 max and lactate tolerance. Stop each interval with sharp form.",
            exercises = listOf(
                ex("en_i1", "Jumping Jacks", "Dynamic Warm-Up", 2, "45 sec", 45, 25, "Gradually build heart rate and shoulder warmth.", DifficultyLevel.BEGINNER, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Arm Circles", "High Knees")),
                ex("en_i2", "Burpees", "Anaerobic Intervals", 4, "30 sec work", 12, 60, "Consistent crisp tempo across all rounds.", DifficultyLevel.ADVANCED, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Mountain Climbers", "High Knees")),
                ex("en_i3", "High Knees", "Speed Intervals", 4, "30 sec work", 30, 45, "Drive knees fast and keep elbows swinging straight.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Jumping Jacks", "Mountain Climbers")),
                ex("en_i4", "Mountain Climbers", "Core Conditioning", 3, "40 sec work", 40, 40, "Flat torso, steady breathing under fatigue.", DifficultyLevel.INTERMEDIATE, ExerciseCategory.NO_EQUIPMENT, alternatives = listOf("Plank Hold (sec)", "Bicycle Crunches"))
            )
        )

        val cyclingZone2 = PlannedWorkoutDay(
            dayIndex = 4, dayLabel = "FRI",
            title = "Cross-Training Zone 2 Ride",
            focusTag = "CARDIO",
            isRestDay = false, estimatedMinutes = 45, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.CYCLING,
            coachNote = "Low-impact aerobic volume adds stamina without pounding joints.",
            exercises = listOf(
                ex("en_cy1", "90/90 Hip Switches", "Hip Mobility", 2, "10 reps/side", 10, 20, "Open hip capsules before and after riding.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Hip Flexor Stretch", "Deep Squat Hold & Pry")),
                ex("en_cy2", "Quad Stretch", "Post-Ride Stretch", 2, "40 sec/leg", 40, 15, "Relax front thighs after sustained pedaling.", DifficultyLevel.BEGINNER, ExerciseCategory.STRETCHING, alternatives = listOf("Hamstring Stretch", "Child's Pose"))
            )
        )

        val longAerobic = PlannedWorkoutDay(
            dayIndex = 5, dayLabel = "SAT",
            title = "Long Aerobic Endurance Session",
            focusTag = "CARDIO",
            isRestDay = false, estimatedMinutes = 60, intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.HIKING,
            coachNote = "Cornerstone endurance builder: go slower than you think and stay steady throughout.",
            exercises = listOf(
                ex("en_la1", "World's Greatest Stretch", "Full Body Warm-Up", 2, "8 reps/side", 8, 25, "Open hips, hamstrings, and thoracic spine.", DifficultyLevel.BEGINNER, ExerciseCategory.MOBILITY, alternatives = listOf("Cat-Cow Flow", "Ankle Dorsiflexion Rocks")),
                ex("en_la2", "Child's Pose", "Recovery Decompression", 2, "60 sec", 60, 15, "Deep diaphragmatic breathing to down-regulate heart rate.", DifficultyLevel.BEGINNER, ExerciseCategory.STRETCHING, alternatives = listOf("Cobra Stretch", "Hamstring Stretch"))
            )
        )

        return when (daysCount) {
            3 -> listOf(zone2Run, functionalStrength, intervalDay)
            4 -> listOf(zone2Run, functionalStrength, intervalDay, cyclingZone2)
            5 -> listOf(zone2Run, functionalStrength, intervalDay, cyclingZone2, longAerobic)
            else -> listOf(zone2Run, functionalStrength, intervalDay, cyclingZone2, longAerobic, functionalStrength.copy(title = "Mobility & Core Resilience", focusTag = "MOBILITY", recommendedMode = TrainingMode.MOBILITY))
        }
    }

    private fun ex(
        id: String,
        name: String,
        targetMuscle: String,
        sets: Int,
        repsOrDuration: String,
        defaultRepsValue: Int,
        defaultRestSec: Int,
        instructions: String,
        difficulty: DifficultyLevel,
        category: ExerciseCategory,
        absSubGroup: AbsSubGroup? = null,
        alternatives: List<String> = emptyList()
    ): PlannedExercise = PlannedExercise(
        id = id,
        name = name,
        targetMuscle = targetMuscle,
        sets = sets,
        repsOrDuration = repsOrDuration,
        defaultRepsValue = defaultRepsValue,
        defaultRestSec = defaultRestSec,
        instructions = instructions,
        difficulty = difficulty,
        category = category,
        absSubGroup = absSubGroup,
        alternatives = alternatives
    )
}

// Local helper alias pointing dedicated abs/core plan days to NO_EQUIPMENT mode key in Room
private val TrainingMode.Companion.ABS_CORE_MODE_FALLBACK: TrainingMode
    get() = TrainingMode.NO_EQUIPMENT
