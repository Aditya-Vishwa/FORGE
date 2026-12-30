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
    version = 2,
    exportSchema = false
)
abstract class ForgeDatabase : RoomDatabase() {
    abstract fun forgeDao(): ForgeDao

    companion object {
        @Volatile
        private var INSTANCE: ForgeDatabase? = null
        private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        private fun addColumnIfMissing(
            db: SupportSQLiteDatabase,
            table: String,
            column: String,
            definition: String
        ) {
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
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
            }
        }

        // Safe downgrade migration so existing v3 devices drop only removed FORGE FAST tables
        // and preserve all workouts, profile, meals, hydration, and fasting records.
        val MIGRATION_3_2 = object : Migration(3, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `nutrition_survey`")
                db.execSQL("DROP TABLE IF EXISTS `meal_plan_days`")
                db.execSQL("DROP TABLE IF EXISTS `meal_plan_items`")
                db.execSQL("DROP TABLE IF EXISTS `shopping_list_items`")
                db.execSQL("DROP TABLE IF EXISTS `favourite_meals`")
                db.execSQL("DROP TABLE IF EXISTS `coach_messages`")
                db.execSQL("DROP TABLE IF EXISTS `nutrition_plan_snapshots`")
            }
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
                .addMigrations(MIGRATION_1_2, MIGRATION_3_2)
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
