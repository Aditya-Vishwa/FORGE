package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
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
    version = 1,
    exportSchema = false
)
abstract class ForgeDatabase : RoomDatabase() {
    abstract fun forgeDao(): ForgeDao

    companion object {
        @Volatile
        private var INSTANCE: ForgeDatabase? = null
        private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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
