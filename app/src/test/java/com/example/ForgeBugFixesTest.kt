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
import com.example.domain.ForgeFormatters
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
    fun `migration 1 to 2 adds missing columns idempotently`() {
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(null)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE notification_prefs (`key` TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, description TEXT NOT NULL, enabled INTEGER NOT NULL, hour INTEGER NOT NULL, minute INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE food_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, brand TEXT NOT NULL, servingDesc TEXT NOT NULL, calories INTEGER NOT NULL, proteinG REAL NOT NULL, carbsG REAL NOT NULL, fatG REAL NOT NULL, fibreG REAL NOT NULL, sugarG REAL NOT NULL, sodiumMg REAL NOT NULL, barcode TEXT NOT NULL, isCustom INTEGER NOT NULL, isSavedRecipe INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE fasting_sessions (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, scheduleId TEXT NOT NULL, scheduleLabel TEXT NOT NULL, fastingHours INTEGER NOT NULL, startTimeMs INTEGER NOT NULL, targetEndTimeMs INTEGER NOT NULL, endTimeMs INTEGER, isCompleted INTEGER NOT NULL)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.use { h ->
            val supportDb = h.writableDatabase
            // Running twice verifies idempotency
            ForgeDatabase.MIGRATION_1_2.migrate(supportDb)
            ForgeDatabase.MIGRATION_1_2.migrate(supportDb)

            fun columnsOf(table: String): Set<String> {
                val cols = mutableSetOf<String>()
                supportDb.query("PRAGMA table_info(`$table`)").use { c ->
                    val nameIdx = c.getColumnIndexOrThrow("name")
                    while (c.moveToNext()) cols += c.getString(nameIdx)
                }
                return cols
            }

            assertTrue(columnsOf("notification_prefs").containsAll(listOf("daysMask", "vibrate", "soundEnabled", "highPriority")))
            assertTrue(columnsOf("food_items").containsAll(listOf("cuisine", "dietTag", "sourceLabel")))
            assertTrue(columnsOf("fasting_sessions").containsAll(listOf("zoneId", "status", "actualDurationMin", "earlyEndReason")))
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
}
