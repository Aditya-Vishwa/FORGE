package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.forgeDataStore by preferencesDataStore(name = "forge_prefs")

class ForgePreferences(private val context: Context) {

    private object Keys {
        val VOICE_ANNOUNCEMENT_INTERVAL_M = intPreferencesKey("voice_announcement_interval_m")
        val SELECTED_CHALLENGE_DAY = intPreferencesKey("selected_challenge_day")
        val LOCAL_PRIVACY_ONLY = booleanPreferencesKey("local_privacy_only")
        val ACTIVE_FASTING_SCHEDULE = stringPreferencesKey("active_fasting_schedule")
        val CUSTOM_FASTING_HOURS = intPreferencesKey("custom_fasting_hours")
        val CUSTOM_EATING_HOURS = intPreferencesKey("custom_eating_hours")
        val SKIP_TARGET_SETS = intPreferencesKey("skip_target_sets")
        val SKIP_JUMPS_PER_SET = intPreferencesKey("skip_jumps_per_set")
        val SKIP_REST_SEC = intPreferencesKey("skip_rest_sec")
        val WATER_PRESET_1_ML = intPreferencesKey("water_preset_1_ml")
        val WATER_PRESET_2_ML = intPreferencesKey("water_preset_2_ml")
        val WATER_PRESET_3_ML = intPreferencesKey("water_preset_3_ml")
        val LAST_ACTIVE_DATE_KEY = stringPreferencesKey("last_active_date_key")
        val TRAINING_EXPERIENCE = stringPreferencesKey("training_experience")
        val TRAINING_EQUIPMENT = stringPreferencesKey("training_equipment")
        val TRAINING_DAYS_PER_WEEK = intPreferencesKey("training_days_per_week")
        val TRAINING_DURATION_MIN = intPreferencesKey("training_duration_min")
        val TRAINING_PLAN_WEEK_KEY = stringPreferencesKey("training_plan_week_key")
        val COMPLETED_PLAN_DAYS_CSV = stringPreferencesKey("completed_plan_days_csv")
        val EXERCISE_REPLACEMENTS_JSON = stringPreferencesKey("exercise_replacements_json")
    }

    val voiceIntervalMeters: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.VOICE_ANNOUNCEMENT_INTERVAL_M] ?: 1000
    }

    val selectedChallengeDay: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.SELECTED_CHALLENGE_DAY] ?: 1
    }

    val lastActiveDateKey: Flow<String?> = context.forgeDataStore.data.map {
        it[Keys.LAST_ACTIVE_DATE_KEY]
    }

    val localPrivacyOnly: Flow<Boolean> = context.forgeDataStore.data.map {
        it[Keys.LOCAL_PRIVACY_ONLY] ?: true
    }

    val customFastingHours: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.CUSTOM_FASTING_HOURS] ?: 16
    }

    val customEatingHours: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.CUSTOM_EATING_HOURS] ?: 8
    }

    val skipTargetSets: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.SKIP_TARGET_SETS] ?: 5
    }

    val skipJumpsPerSet: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.SKIP_JUMPS_PER_SET] ?: 100
    }

    val skipRestSec: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.SKIP_REST_SEC] ?: 45
    }

    val waterQuickAmountsMl: Flow<List<Int>> = context.forgeDataStore.data.map { prefs ->
        listOf(
            prefs[Keys.WATER_PRESET_1_ML] ?: 150,
            prefs[Keys.WATER_PRESET_2_ML] ?: 250,
            prefs[Keys.WATER_PRESET_3_ML] ?: 500
        )
    }

    val trainingExperience: Flow<String> = context.forgeDataStore.data.map {
        it[Keys.TRAINING_EXPERIENCE] ?: "intermediate"
    }

    val trainingEquipment: Flow<String> = context.forgeDataStore.data.map {
        it[Keys.TRAINING_EQUIPMENT] ?: "home"
    }

    val trainingDaysPerWeek: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.TRAINING_DAYS_PER_WEEK] ?: 4
    }

    val trainingDurationMin: Flow<Int> = context.forgeDataStore.data.map {
        it[Keys.TRAINING_DURATION_MIN] ?: 45
    }

    val trainingPlanWeekKey: Flow<String?> = context.forgeDataStore.data.map {
        it[Keys.TRAINING_PLAN_WEEK_KEY]
    }

    val completedPlanDaysCsv: Flow<String> = context.forgeDataStore.data.map {
        it[Keys.COMPLETED_PLAN_DAYS_CSV] ?: ""
    }

    val exerciseReplacementsJson: Flow<String> = context.forgeDataStore.data.map {
        it[Keys.EXERCISE_REPLACEMENTS_JSON] ?: "{}"
    }

    suspend fun setVoiceIntervalMeters(meters: Int) {
        context.forgeDataStore.edit { it[Keys.VOICE_ANNOUNCEMENT_INTERVAL_M] = meters }
    }

    suspend fun setSelectedChallengeDay(day: Int) {
        context.forgeDataStore.edit { it[Keys.SELECTED_CHALLENGE_DAY] = day }
    }

    suspend fun setLastActiveDateKey(dateKey: String) {
        context.forgeDataStore.edit { it[Keys.LAST_ACTIVE_DATE_KEY] = dateKey }
    }

    suspend fun setLocalPrivacyOnly(enabled: Boolean) {
        context.forgeDataStore.edit { it[Keys.LOCAL_PRIVACY_ONLY] = enabled }
    }

    suspend fun setCustomFastingWindow(fastHours: Int, eatHours: Int) {
        context.forgeDataStore.edit {
            it[Keys.CUSTOM_FASTING_HOURS] = fastHours.coerceIn(8, 22)
            it[Keys.CUSTOM_EATING_HOURS] = eatHours.coerceIn(2, 16)
        }
    }

    suspend fun setSkippingConfig(sets: Int, jumpsPerSet: Int, restSec: Int) {
        context.forgeDataStore.edit {
            it[Keys.SKIP_TARGET_SETS] = sets.coerceIn(1, 30)
            it[Keys.SKIP_JUMPS_PER_SET] = jumpsPerSet.coerceIn(10, 1000)
            it[Keys.SKIP_REST_SEC] = restSec.coerceIn(10, 300)
        }
    }

    suspend fun setWaterQuickAmountsMl(p1: Int, p2: Int, p3: Int) {
        context.forgeDataStore.edit {
            it[Keys.WATER_PRESET_1_ML] = p1.coerceIn(50, 3000)
            it[Keys.WATER_PRESET_2_ML] = p2.coerceIn(50, 3000)
            it[Keys.WATER_PRESET_3_ML] = p3.coerceIn(50, 3000)
        }
    }

    suspend fun setTrainingCoachPreferences(
        experienceKey: String,
        equipmentKey: String,
        daysPerWeek: Int,
        durationMin: Int
    ) {
        context.forgeDataStore.edit {
            it[Keys.TRAINING_EXPERIENCE] = experienceKey
            it[Keys.TRAINING_EQUIPMENT] = equipmentKey
            it[Keys.TRAINING_DAYS_PER_WEEK] = daysPerWeek.coerceIn(3, 6)
            it[Keys.TRAINING_DURATION_MIN] = durationMin.coerceIn(20, 90)
        }
    }

    suspend fun setCompletedPlanDays(weekKey: String, days: Set<Int>) {
        context.forgeDataStore.edit {
            it[Keys.TRAINING_PLAN_WEEK_KEY] = weekKey
            it[Keys.COMPLETED_PLAN_DAYS_CSV] = days.sorted().joinToString(",")
        }
    }

    suspend fun setExerciseReplacementsJson(json: String) {
        context.forgeDataStore.edit {
            it[Keys.EXERCISE_REPLACEMENTS_JSON] = json
        }
    }

    suspend fun resetProgressPrefs(todayKey: String, currentWeekKey: String) {
        context.forgeDataStore.edit {
            it[Keys.SELECTED_CHALLENGE_DAY] = 1
            it[Keys.LAST_ACTIVE_DATE_KEY] = todayKey
            it[Keys.TRAINING_PLAN_WEEK_KEY] = currentWeekKey
            it[Keys.COMPLETED_PLAN_DAYS_CSV] = ""
            it[Keys.EXERCISE_REPLACEMENTS_JSON] = "{}"
        }
    }
}
