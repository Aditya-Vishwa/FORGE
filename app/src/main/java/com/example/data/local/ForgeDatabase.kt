package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserProfileEntity::class,
        FoodItemEntity::class,
        MealLogEntity::class,
        WaterLogEntity::class,
        FastingSessionEntity::class,
        DietPlanEntity::class,
        WorkoutSessionEntity::class,
        StrengthSetEntity::class,
        CustomTrainingModeEntity::class,
        DailyChallengeTaskEntity::class,
        BodyMeasurementEntity::class,
        AchievementEntity::class,
        NotificationPrefEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class ForgeDatabase : RoomDatabase() {
    abstract fun forgeDao(): ForgeDao

    companion object {
        @Volatile
        private var INSTANCE: ForgeDatabase? = null
        private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        private fun tableExists(db: SupportSQLiteDatabase, table: String): Boolean {
            db.query(
                "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?",
                arrayOf(table)
            ).use { cursor ->
                return cursor.moveToFirst()
            }
        }

        private fun addColumnIfMissing(
            db: SupportSQLiteDatabase,
            table: String,
            column: String,
            definition: String
        ) {
            if (!tableExists(db, table)) return
            val cursor = db.query("PRAGMA table_info(`$table`)")
            var exists = false
            cursor.use { c ->
                val nameIdx = c.getColumnIndex("name")
                while (c.moveToNext()) {
                    if (nameIdx >= 0 && c.getString(nameIdx) == column) {
                        exists = true
                        break
                    }
                }
            }
            if (!exists) {
                db.execSQL("ALTER TABLE `$table` ADD COLUMN `$column` $definition")
            }
        }

        private fun ensureV4Schema(db: SupportSQLiteDatabase) {
            addColumnIfMissing(db, "user_profile", "stepLengthMeters", "REAL NOT NULL DEFAULT 0.76")
            addColumnIfMissing(db, "user_profile", "stepCalibrated", "INTEGER NOT NULL DEFAULT 0")
            addColumnIfMissing(db, "user_profile", "qualifiedDayRule", "TEXT NOT NULL DEFAULT 'workout_or_tasks'")
            addColumnIfMissing(db, "user_profile", "allowRestDaysInStreak", "INTEGER NOT NULL DEFAULT 1")
            addColumnIfMissing(db, "user_profile", "restDayOfWeek", "INTEGER NOT NULL DEFAULT 7")
            addColumnIfMissing(db, "user_profile", "dashboardOrderCsv", "TEXT NOT NULL DEFAULT 'hero_streak,calorie_macros,daily_activity,tasks_weekly,quick_access'")
            addColumnIfMissing(db, "user_profile", "profileConfigured", "INTEGER NOT NULL DEFAULT 0")

            addColumnIfMissing(db, "notification_prefs", "daysMask", "INTEGER NOT NULL DEFAULT 127")
            addColumnIfMissing(db, "notification_prefs", "vibrate", "INTEGER NOT NULL DEFAULT 1")
            addColumnIfMissing(db, "notification_prefs", "soundEnabled", "INTEGER NOT NULL DEFAULT 1")
            addColumnIfMissing(db, "notification_prefs", "highPriority", "INTEGER NOT NULL DEFAULT 0")

            addColumnIfMissing(db, "food_items", "cuisine", "TEXT NOT NULL DEFAULT 'International'")
            addColumnIfMissing(db, "food_items", "dietTag", "TEXT NOT NULL DEFAULT 'non_vegetarian'")
            addColumnIfMissing(db, "food_items", "sourceLabel", "TEXT NOT NULL DEFAULT 'verified_db'")

            addColumnIfMissing(db, "fasting_sessions", "zoneId", "TEXT NOT NULL DEFAULT ''")
            addColumnIfMissing(db, "fasting_sessions", "status", "TEXT NOT NULL DEFAULT 'active'")
            addColumnIfMissing(db, "fasting_sessions", "actualDurationMin", "INTEGER NOT NULL DEFAULT 0")
            addColumnIfMissing(db, "fasting_sessions", "earlyEndReason", "TEXT NOT NULL DEFAULT ''")

            // Drop removed FORGE FAST tables while preserving all user data in core tables.
            db.execSQL("DROP TABLE IF EXISTS `nutrition_survey`")
            db.execSQL("DROP TABLE IF EXISTS `meal_plan_days`")
            db.execSQL("DROP TABLE IF EXISTS `meal_plan_items`")
            db.execSQL("DROP TABLE IF EXISTS `shopping_list_items`")
            db.execSQL("DROP TABLE IF EXISTS `favourite_meals`")
            db.execSQL("DROP TABLE IF EXISTS `coach_messages`")
            db.execSQL("DROP TABLE IF EXISTS `nutrition_plan_snapshots`")
        }

        // Covers upgrades from v1, older v2 (missing food_items/fasting_sessions columns),
        // newer v2, and v3 FORGE FAST builds without wiping user data.
        val MIGRATION_1_4 = object : Migration(1, 4) {
            override fun migrate(db: SupportSQLiteDatabase) = ensureV4Schema(db)
        }

        val MIGRATION_2_4 = object : Migration(2, 4) {
            override fun migrate(db: SupportSQLiteDatabase) = ensureV4Schema(db)
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) = ensureV4Schema(db)
        }

        fun getInstance(context: Context): ForgeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): ForgeDatabase {
            return Room.databaseBuilder(
                context,
                ForgeDatabase::class.java,
                "forge_database.db"
            )
                .addMigrations(MIGRATION_1_4, MIGRATION_2_4, MIGRATION_3_4)
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        dbScope.launch {
                            seedIfEmpty(getInstance(context).forgeDao())
                        }
                    }
                })
                .build()
        }

        suspend fun seedIfEmpty(dao: ForgeDao) {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(ForgeSeedData.defaultProfile)
                dao.insertDietPlans(ForgeSeedData.defaultDietPlans)
                dao.insertFoods(ForgeSeedData.defaultFoods)
                dao.insertChallengeTasks(ForgeSeedData.defaultChallengeTasks)
                dao.insertAchievements(ForgeSeedData.defaultAchievements)
                dao.insertNotificationPrefs(ForgeSeedData.defaultNotifications)
            }
        }
    }
}
