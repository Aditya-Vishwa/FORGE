package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.DailyChallengeTaskEntity
import com.example.data.local.FastingSessionEntity
import com.example.data.local.ForgeDatabase
import com.example.data.local.ForgePreferences
import com.example.data.local.StrengthSetEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.repository.ForgeRepository
import com.example.domain.DifficultyLevel
import com.example.domain.EnergyBalanceCalculator
import com.example.domain.ExerciseCategory
import com.example.domain.ExperienceLevel
import com.example.domain.FitnessGoal
import com.example.domain.ForgeFormatters
import com.example.domain.PlannedExercise
import com.example.domain.PlannedWorkoutDay
import com.example.domain.TrainingCoachConfig
import com.example.domain.TrainingCoachEngine
import com.example.domain.TrainingEquipment
import com.example.domain.TrainingMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ForgeBugFixesTest {

    private lateinit var context: Context
    private lateinit var db: ForgeDatabase
    private lateinit var repo: ForgeRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, ForgeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = ForgeRepository(db.forgeDao(), ForgePreferences(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `migrations 1 2 and 3 to 4 add missing columns and drop removed tables idempotently`() {
        val migrations = listOf(
            1 to ForgeDatabase.MIGRATION_1_4,
            2 to ForgeDatabase.MIGRATION_2_4,
            3 to ForgeDatabase.MIGRATION_3_4
        )
        migrations.forEach { (startVersion, migration) ->
            val helper = FrameworkSQLiteOpenHelperFactory().create(
                SupportSQLiteOpenHelper.Configuration.builder(context)
                    .name(null)
                    .callback(object : SupportSQLiteOpenHelper.Callback(startVersion) {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            db.execSQL(
                                "CREATE TABLE user_profile (id INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, age INTEGER NOT NULL, sex TEXT NOT NULL, heightCm REAL NOT NULL, currentWeightKg REAL NOT NULL, targetWeightKg REAL NOT NULL, waistCm REAL NOT NULL, activityLevel TEXT NOT NULL, fitnessGoal TEXT NOT NULL, useMetric INTEGER NOT NULL, dailyStepsTarget INTEGER NOT NULL, waterTargetMl INTEGER NOT NULL, currentTrainingPlan TEXT NOT NULL)"
                            )
                            db.execSQL(
                                "CREATE TABLE notification_prefs (`key` TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL, enabled INTEGER NOT NULL, hour INTEGER NOT NULL, minute INTEGER NOT NULL)"
                            )
                            db.execSQL(
                                "CREATE TABLE food_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, brand TEXT NOT NULL, servingDesc TEXT NOT NULL, calories INTEGER NOT NULL, proteinG REAL NOT NULL, carbsG REAL NOT NULL, fatG REAL NOT NULL, fibreG REAL NOT NULL, sugarG REAL NOT NULL, sodiumMg REAL NOT NULL, barcode TEXT NOT NULL, isCustom INTEGER NOT NULL, isSavedRecipe INTEGER NOT NULL)"
                            )
                            db.execSQL(
                                "CREATE TABLE fasting_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, scheduleId TEXT NOT NULL, scheduleLabel TEXT NOT NULL, fastingHours INTEGER NOT NULL, startTimeMs INTEGER NOT NULL, targetEndTimeMs INTEGER NOT NULL, endTimeMs INTEGER, isCompleted INTEGER NOT NULL)"
                            )
                            if (startVersion == 3) {
                                listOf(
                                    "nutrition_survey",
                                    "meal_plan_days",
                                    "meal_plan_items",
                                    "shopping_list_items",
                                    "favourite_meals",
                                    "coach_messages",
                                    "nutrition_plan_snapshots"
                                ).forEach { tbl ->
                                    db.execSQL("CREATE TABLE `$tbl` (id INTEGER PRIMARY KEY NOT NULL)")
                                }
                            }
                        }

                        override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                    })
                    .build()
            )
            helper.use { h ->
                val supportDb = h.writableDatabase
                // Running twice verifies idempotency
                migration.migrate(supportDb)
                migration.migrate(supportDb)

                fun columnsOf(table: String): Set<String> {
                    val cols = mutableSetOf<String>()
                    supportDb.query("PRAGMA table_info(`$table`)").use { c ->
                        val nameIdx = c.getColumnIndexOrThrow("name")
                        while (c.moveToNext()) cols += c.getString(nameIdx)
                    }
                    return cols
                }

                assertTrue(
                    "user_profile missing cols for v$startVersion",
                    columnsOf("user_profile").containsAll(
                        listOf(
                            "stepLengthMeters",
                            "stepCalibrated",
                            "qualifiedDayRule",
                            "allowRestDaysInStreak",
                            "restDayOfWeek",
                            "dashboardOrderCsv",
                            "profileConfigured"
                        )
                    )
                )
                assertTrue(
                    "notification_prefs missing cols for v$startVersion",
                    columnsOf("notification_prefs").containsAll(listOf("daysMask", "vibrate", "soundEnabled", "highPriority"))
                )
                assertTrue(
                    "food_items missing cols for v$startVersion",
                    columnsOf("food_items").containsAll(listOf("cuisine", "dietTag", "sourceLabel"))
                )
                assertTrue(
                    "fasting_sessions missing cols for v$startVersion",
                    columnsOf("fasting_sessions").containsAll(listOf("zoneId", "status", "actualDurationMin", "earlyEndReason"))
                )

                val remainingTables = mutableSetOf<String>()
                supportDb.query("SELECT name FROM sqlite_master WHERE type = 'table'").use { c ->
                    while (c.moveToNext()) remainingTables += c.getString(0)
                }
                assertTrue(remainingTables.none { it == "nutrition_survey" || it == "meal_plan_days" || it == "coach_messages" })
            }
        }
    }

    @Test
    fun `computeStreaks counts completed challenge tasks under workout_or_tasks rule`() {
        val today = ForgeFormatters.dateKeyDaysAgo(0)
        val yesterday = ForgeFormatters.dateKeyDaysAgo(1)
        val tasks = listOf(
            DailyChallengeTaskEntity(dayNumber = 1, title = "Task 1", isCompleted = true, completedDateKey = today),
            DailyChallengeTaskEntity(dayNumber = 1, title = "Task 2", isCompleted = true, completedDateKey = yesterday)
        )

        val defaultSummary = repo.computeStreaks(
            workouts = emptyList(),
            meals = emptyList(),
            fasts = emptyList(),
            profile = UserProfileEntity(qualifiedDayRule = "workout_or_tasks", allowRestDaysInStreak = false),
            tasks = tasks
        )
        assertEquals(2, defaultSummary.overallStreak)
        assertEquals(2, defaultSummary.totalActiveDays)

        val workoutOnlySummary = repo.computeStreaks(
            workouts = emptyList(),
            meals = emptyList(),
            fasts = emptyList(),
            profile = UserProfileEntity(qualifiedDayRule = "workout_only", allowRestDaysInStreak = false),
            tasks = tasks
        )
        assertEquals(0, workoutOnlySummary.overallStreak)
    }

    @Test
    fun `startFast closes previously open fasts`() = runBlocking {
        repo.startFast("16:8", "16:8 Intermittent Fasting", 16)
        repo.startFast("14:10", "14:10 Lean", 14)

        val all = db.forgeDao().observeAllFasts().first()
        assertEquals(2, all.size)
        val openFasts = all.filter { it.endTimeMs == null }
        assertEquals(1, openFasts.size)
        assertEquals("14:10", openFasts.first().scheduleId)

        val replaced = all.first { it.scheduleId == "16:8" }
        assertNotNull(replaced.endTimeMs)
        assertEquals("replaced", replaced.status)
    }

    @Test
    fun `deleteWorkout removes associated strength sets`() = runBlocking {
        val workout = WorkoutSessionEntity(
            mode = "strength",
            title = "Upper",
            dateKey = ForgeFormatters.todayKey(),
            startTimeMs = System.currentTimeMillis(),
            durationSec = 1800
        )
        val id = repo.saveWorkout(
            workout,
            listOf(
                StrengthSetEntity(
                    workoutId = 0,
                    exerciseName = "Bench Press",
                    setNumber = 1,
                    reps = 8,
                    weightKg = 60.0,
                    restSec = 90
                )
            )
        ).toInt()

        assertEquals(1, db.forgeDao().observeSetsForWorkout(id).first().size)
        repo.deleteWorkout(workout.copy(id = id))
        assertEquals(0, db.forgeDao().observeSetsForWorkout(id).first().size)
    }

    @Test
    fun `undoLastWater removes latest entry and returns it`() = runBlocking {
        val today = ForgeFormatters.todayKey()
        assertNull(repo.undoLastWater(today))
        repo.addWater(250, today)
        repo.addWater(500, today)

        val removed = repo.undoLastWater(today)
        assertNotNull(removed)
        assertEquals(500, removed?.amountMl)
        assertEquals(250, db.forgeDao().observeWaterTotalForDate(today).first())
    }

    @Test
    fun `dateKeyForTime returns yyyy-MM-dd`() {
        val key = ForgeFormatters.dateKeyForTime(System.currentTimeMillis())
        assertTrue(Regex("\\d{4}-\\d{2}-\\d{2}").matches(key))
    }

    @Test
    fun `backup export and import round-trips all sections and remaps strength sets`() = runBlocking {
        val today = ForgeFormatters.todayKey()
        repo.saveProfile(UserProfileEntity(name = "Alex", age = 29, currentWeightKg = 81.5))
        val wId = repo.saveWorkout(
            WorkoutSessionEntity(
                mode = "strength",
                title = "Push Day",
                dateKey = today,
                startTimeMs = 1_700_000_000_000L,
                durationSec = 2400,
                caloriesBurned = 320
            ),
            listOf(
                StrengthSetEntity(
                    workoutId = 0,
                    exerciseName = "Incline Press",
                    setNumber = 1,
                    reps = 10,
                    weightKg = 50.0,
                    restSec = 90
                )
            )
        ).toInt()
        repo.addWater(500, today)
        repo.startFast("16:8", "16:8", 16)
        repo.saveBodyMeasurement(81.5, 83.0)

        val backup = repo.exportBackupJson()
        repo.resetAllProgress()
        repo.saveProfile(UserProfileEntity(name = "Reset", age = 20, currentWeightKg = 60.0))

        val preview = repo.previewBackupImport(backup).getOrThrow()
        assertEquals(2, preview.backupVersion)
        assertEquals(1, preview.workoutCount)
        assertEquals(1, preview.waterCount)
        assertEquals(1, preview.fastingCount)

        val imported = repo.importBackupJson(backup).getOrThrow()
        assertEquals(1, imported.workoutCount)
        assertEquals("Alex", db.forgeDao().getProfileOnce()?.name)
        assertEquals(500, db.forgeDao().observeWaterTotalForDate(today).first())
        val restoredWorkouts = db.forgeDao().observeAllWorkouts().first()
        assertEquals(1, restoredWorkouts.size)
        val restoredSets = db.forgeDao().observeSetsForWorkout(restoredWorkouts.first().id).first()
        assertEquals(1, restoredSets.size)
        assertEquals("Incline Press", restoredSets.first().exerciseName)
        assertTrue(wId > 0)
    }

    @Test
    fun `backup import supports legacy v1 JSON and rejects invalid files`() = runBlocking {
        val today = ForgeFormatters.todayKey()
        repo.addWater(350, today)
        val v1Json = """
            {
              "app": "FORGE",
              "exportedAtMs": 1700000000000,
              "profile": { "name": "Legacy", "age": 31, "sex": "Male", "heightCm": 180.0, "currentWeightKg": 79.0, "targetWeightKg": 75.0, "waistCm": 82.0 },
              "workouts": [{ "mode": "running", "title": "5K", "dateKey": "$today", "durationSec": 1500, "distanceMeters": 5000.0, "caloriesBurned": 380 }],
              "meals": [],
              "bodyMeasurements": []
            }
        """.trimIndent()

        val result = repo.importBackupJson(v1Json)
        assertTrue(result.isSuccess)
        assertEquals("Legacy", db.forgeDao().getProfileOnce()?.name)
        // Water was not in v1 backup, so existing water log must be preserved
        assertEquals(350, db.forgeDao().observeWaterTotalForDate(today).first())

        assertTrue(repo.previewBackupImport("""{"app":"OTHER"}""").isFailure)
        assertTrue(repo.previewBackupImport("not json").isFailure)
    }

    @Test
    fun `estimatePlannedDay matches exact duration and calories for Zone 2 LISS Cardio Session`() {
        val day = PlannedWorkoutDay(
            dayIndex = 4,
            dayLabel = "FRI",
            title = "Zone 2 LISS Cardio Session",
            focusTag = "CARDIO",
            isRestDay = false,
            estimatedMinutes = 45,
            intensityLabel = "MODERATE",
            recommendedMode = TrainingMode.RUNNING,
            coachNote = "",
            exercises = listOf(
                PlannedExercise(
                    id = "fl_s1",
                    name = "Jumping Jacks",
                    targetMuscle = "Warm-Up",
                    sets = 2,
                    repsOrDuration = "45 sec",
                    defaultRepsValue = 45,
                    defaultRestSec = 29,
                    instructions = "",
                    difficulty = DifficultyLevel.BEGINNER,
                    category = ExerciseCategory.NO_EQUIPMENT
                ),
                PlannedExercise(
                    id = "fl_s2",
                    name = "High Knees",
                    targetMuscle = "Cadence Drill",
                    sets = 2,
                    repsOrDuration = "30 sec",
                    defaultRepsValue = 30,
                    defaultRestSec = 35,
                    instructions = "",
                    difficulty = DifficultyLevel.BEGINNER,
                    category = ExerciseCategory.NO_EQUIPMENT
                ),
                PlannedExercise(
                    id = "fl_s3",
                    name = "Hip Flexor Stretch",
                    targetMuscle = "Post-Cardio Recovery",
                    sets = 2,
                    repsOrDuration = "45 sec/side",
                    defaultRepsValue = 45,
                    defaultRestSec = 17,
                    instructions = "",
                    difficulty = DifficultyLevel.BEGINNER,
                    category = ExerciseCategory.STRETCHING
                )
            )
        )

        val estimate = EnergyBalanceCalculator.estimatePlannedDay(day, weightKg = 94.0)
        // Work: 2*45 + 2*30 + 2*(45*2) = 330s; Rest: 29 + 35 + 17 = 81s
        assertEquals(330, estimate.workSec)
        assertEquals(81, estimate.restSec)
        assertEquals(411, estimate.totalSec)
        assertTrue("Expected ~44 kcal @ 94kg, got ${estimate.caloriesKcal}", estimate.caloriesKcal in 40..48)

        // Also verify /leg is treated as unilateral (2x duration per set)
        val singleLegStretch = PlannedExercise(
            id = "en_r3",
            name = "Hamstring Stretch",
            targetMuscle = "Cool-Down",
            sets = 2,
            repsOrDuration = "45 sec/leg",
            defaultRepsValue = 45,
            defaultRestSec = 15,
            instructions = "",
            difficulty = DifficultyLevel.BEGINNER,
            category = ExerciseCategory.STRETCHING
        )
        assertEquals(90, EnergyBalanceCalculator.estimateExerciseWorkSecPerSet(singleLegStretch))
    }

    @Test
    fun `generateWeeklyPlan derives estimatedMinutes from listed exercises instead of forcing durationMin`() {
        val plan = TrainingCoachEngine.generateWeeklyPlan(
            goal = FitnessGoal.FAT_LOSS,
            config = TrainingCoachConfig(
                experience = ExperienceLevel.BEGINNER,
                equipment = TrainingEquipment.HOME,
                daysPerWeek = 5,
                durationMin = 45
            ),
            todayDayIndex = 4,
            recentStrengthSets = emptyList()
        )
        val cardioDay = plan.days.first { it.title == "Zone 2 LISS Cardio Session" }
        val (workSec, restSec) = EnergyBalanceCalculator.estimateExercisesTotalSeconds(cardioDay.exercises)
        assertEquals(workSec + restSec, cardioDay.estimatedDurationSec)
        assertTrue("Expected realistic duration < 15 min, got ${cardioDay.estimatedMinutes}", cardioDay.estimatedMinutes in 5..14)
    }
}
