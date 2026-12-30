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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notification_prefs ADD COLUMN daysMask INTEGER NOT NULL DEFAULT 127")
                db.execSQL("ALTER TABLE notification_prefs ADD COLUMN vibrate INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE notification_prefs ADD COLUMN soundEnabled INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE notification_prefs ADD COLUMN highPriority INTEGER NOT NULL DEFAULT 0")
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
