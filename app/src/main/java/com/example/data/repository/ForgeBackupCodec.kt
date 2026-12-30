package com.example.data.repository

import com.example.data.local.*
import org.json.JSONArray
import org.json.JSONObject

data class BackupPreview(
    val rawJson: String,
    val backupVersion: Int,
    val exportedAtMs: Long,
    val hasProfile: Boolean,
    val workoutCount: Int,
    val mealCount: Int,
    val waterCount: Int,
    val fastingCount: Int,
    val measurementCount: Int,
    val dietPlanCount: Int,
    val customFoodCount: Int,
    val taskCount: Int
)

data class ParsedBackup(
    val preview: BackupPreview,
    val profile: UserProfileEntity?,
    val workouts: List<Pair<Int?, WorkoutSessionEntity>>?, // oldId -> entity
    val strengthSets: List<Pair<Int, StrengthSetEntity>>?, // oldWorkoutId -> entity
    val meals: List<MealLogEntity>?,
    val waterLogs: List<WaterLogEntity>?,
    val fasts: List<FastingSessionEntity>?,
    val measurements: List<BodyMeasurementEntity>?,
    val dietPlans: List<DietPlanEntity>?,
    val customFoods: List<FoodItemEntity>?,
    val customModes: List<CustomTrainingModeEntity>?,
    val challengeTasks: List<DailyChallengeTaskEntity>?,
    val achievements: List<AchievementEntity>?,
    val notificationPrefs: List<NotificationPrefEntity>?
)

object ForgeBackupCodec {
    const val CURRENT_VERSION = 2

    private fun JSONObject.safeDouble(key: String, fallback: Double): Double {
        if (!has(key) || isNull(key)) return fallback
        val v = optDouble(key, fallback)
        return if (v.isFinite()) v else fallback
    }

    private fun JSONObject.safeFloat(key: String, fallback: Float): Float {
        if (!has(key) || isNull(key)) return fallback
        val v = optDouble(key, fallback.toDouble())
        return if (v.isFinite()) v.toFloat() else fallback
    }

    fun encode(
        profile: UserProfileEntity?,
        workouts: List<WorkoutSessionEntity>,
        strengthSets: List<StrengthSetEntity>,
        meals: List<MealLogEntity>,
        waterLogs: List<WaterLogEntity>,
        fasts: List<FastingSessionEntity>,
        measurements: List<BodyMeasurementEntity>,
        dietPlans: List<DietPlanEntity>,
        customFoods: List<FoodItemEntity>,
        customModes: List<CustomTrainingModeEntity>,
        challengeTasks: List<DailyChallengeTaskEntity>,
        achievements: List<AchievementEntity>,
        notificationPrefs: List<NotificationPrefEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "FORGE")
        root.put("backupVersion", CURRENT_VERSION)
        root.put("exportedAtMs", System.currentTimeMillis())

        profile?.let { p ->
            root.put("profile", JSONObject().apply {
                put("name", p.name)
                put("age", p.age)
                put("sex", p.sex)
                put("heightCm", p.heightCm)
                put("currentWeightKg", p.currentWeightKg)
                put("targetWeightKg", p.targetWeightKg)
                put("waistCm", p.waistCm)
                put("activityLevel", p.activityLevel)
                put("fitnessGoal", p.fitnessGoal)
                put("useMetric", p.useMetric)
                put("stepLengthMeters", p.stepLengthMeters)
                put("stepCalibrated", p.stepCalibrated)
                put("dailyStepsTarget", p.dailyStepsTarget)
                put("waterTargetMl", p.waterTargetMl)
                put("currentTrainingPlan", p.currentTrainingPlan)
                put("qualifiedDayRule", p.qualifiedDayRule)
                put("allowRestDaysInStreak", p.allowRestDaysInStreak)
                put("restDayOfWeek", p.restDayOfWeek)
                put("dashboardOrderCsv", p.dashboardOrderCsv)
                put("profileConfigured", p.profileConfigured)
            })
        }

        root.put("workouts", JSONArray().apply {
            workouts.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("mode", w.mode)
                    put("title", w.title)
                    put("dateKey", w.dateKey)
                    put("startTimeMs", w.startTimeMs)
                    put("durationSec", w.durationSec)
                    put("distanceMeters", w.distanceMeters)
                    put("runningSec", w.runningSec)
                    put("walkingSec", w.walkingSec)
                    put("avgSpeedMps", w.avgSpeedMps.toDouble())
                    put("maxSpeedMps", w.maxSpeedMps.toDouble())
                    put("avgPaceSecPerKm", w.avgPaceSecPerKm)
                    put("steps", w.steps)
                    put("jumps", w.jumps)
                    put("restSec", w.restSec)
                    put("totalSets", w.totalSets)
                    put("elevationGainM", w.elevationGainM)
                    put("caloriesBurned", w.caloriesBurned)
                    put("routeJson", w.routeJson)
                    put("notes", w.notes)
                })
            }
        })

        root.put("strengthSets", JSONArray().apply {
            strengthSets.forEach { s ->
                put(JSONObject().apply {
                    put("workoutId", s.workoutId)
                    put("exerciseName", s.exerciseName)
                    put("setNumber", s.setNumber)
                    put("reps", s.reps)
                    put("weightKg", s.weightKg)
                    put("restSec", s.restSec)
                    put("timestampMs", s.timestampMs)
                })
            }
        })

        root.put("meals", JSONArray().apply {
            meals.forEach { m ->
                put(JSONObject().apply {
                    put("dateKey", m.dateKey)
                    put("mealType", m.mealType)
                    put("foodName", m.foodName)
                    put("portionDesc", m.portionDesc)
                    put("portionMultiplier", m.portionMultiplier)
                    put("calories", m.calories)
                    put("proteinG", m.proteinG)
                    put("carbsG", m.carbsG)
                    put("fatG", m.fatG)
                    put("fibreG", m.fibreG)
                    put("sugarG", m.sugarG)
                    put("sodiumMg", m.sodiumMg)
                    put("source", m.source)
                    put("timestampMs", m.timestampMs)
                })
            }
        })

        root.put("waterLogs", JSONArray().apply {
            waterLogs.forEach { w ->
                put(JSONObject().apply {
                    put("dateKey", w.dateKey)
                    put("amountMl", w.amountMl)
                    put("timestampMs", w.timestampMs)
                })
            }
        })

        root.put("fastingSessions", JSONArray().apply {
            fasts.forEach { f ->
                put(JSONObject().apply {
                    put("scheduleId", f.scheduleId)
                    put("scheduleLabel", f.scheduleLabel)
                    put("fastingHours", f.fastingHours)
                    put("startTimeMs", f.startTimeMs)
                    put("targetEndTimeMs", f.targetEndTimeMs)
                    if (f.endTimeMs != null) put("endTimeMs", f.endTimeMs)
                    put("isCompleted", f.isCompleted)
                    put("zoneId", f.zoneId)
                    put("status", f.status)
                    put("actualDurationMin", f.actualDurationMin)
                    put("earlyEndReason", f.earlyEndReason)
                })
            }
        })

        root.put("bodyMeasurements", JSONArray().apply {
            measurements.forEach { b ->
                put(JSONObject().apply {
                    put("dateKey", b.dateKey)
                    put("weightKg", b.weightKg)
                    put("waistCm", b.waistCm)
                    put("timestampMs", b.timestampMs)
                })
            }
        })

        root.put("dietPlans", JSONArray().apply {
            dietPlans.forEach { d ->
                put(JSONObject().apply {
                    put("name", d.name)
                    put("scheduleId", d.scheduleId)
                    put("fastingHours", d.fastingHours)
                    put("eatingHours", d.eatingHours)
                    put("calorieTarget", d.calorieTarget)
                    put("proteinTargetG", d.proteinTargetG)
                    put("carbsTargetG", d.carbsTargetG)
                    put("fatTargetG", d.fatTargetG)
                    put("fibreTargetG", d.fibreTargetG)
                    put("description", d.description)
                    put("isActive", d.isActive)
                })
            }
        })

        root.put("customFoods", JSONArray().apply {
            customFoods.forEach { f ->
                put(JSONObject().apply {
                    put("name", f.name)
                    put("brand", f.brand)
                    put("servingDesc", f.servingDesc)
                    put("calories", f.calories)
                    put("proteinG", f.proteinG)
                    put("carbsG", f.carbsG)
                    put("fatG", f.fatG)
                    put("fibreG", f.fibreG)
                    put("sugarG", f.sugarG)
                    put("sodiumMg", f.sodiumMg)
                    put("barcode", f.barcode)
                    put("isCustom", f.isCustom)
                    put("isSavedRecipe", f.isSavedRecipe)
                    put("cuisine", f.cuisine)
                    put("dietTag", f.dietTag)
                    put("sourceLabel", f.sourceLabel)
                })
            }
        })

        root.put("customModes", JSONArray().apply {
            customModes.forEach { m ->
                put(JSONObject().apply {
                    put("name", m.name)
                    put("category", m.category)
                    put("metricLabel", m.metricLabel)
                    put("goalValue", m.goalValue)
                })
            }
        })

        root.put("challengeTasks", JSONArray().apply {
            challengeTasks.forEach { t ->
                put(JSONObject().apply {
                    put("challengeSetName", t.challengeSetName)
                    put("dayNumber", t.dayNumber)
                    put("title", t.title)
                    put("frequency", t.frequency)
                    put("reminderTime", t.reminderTime)
                    put("isCompleted", t.isCompleted)
                    if (t.completedDateKey != null) put("completedDateKey", t.completedDateKey)
                    put("sortOrder", t.sortOrder)
                })
            }
        })

        root.put("achievements", JSONArray().apply {
            achievements.forEach { a ->
                put(JSONObject().apply {
                    put("id", a.id)
                    put("title", a.title)
                    put("subtitle", a.subtitle)
                    put("category", a.category)
                    put("targetValue", a.targetValue)
                    put("currentValue", a.currentValue)
                    if (a.unlockedAtMs != null) put("unlockedAtMs", a.unlockedAtMs)
                })
            }
        })

        root.put("notificationPrefs", JSONArray().apply {
            notificationPrefs.forEach { n ->
                put(JSONObject().apply {
                    put("key", n.key)
                    put("title", n.title)
                    put("description", n.description)
                    put("enabled", n.enabled)
                    put("hour", n.hour)
                    put("minute", n.minute)
                    put("daysMask", n.daysMask)
                    put("vibrate", n.vibrate)
                    put("soundEnabled", n.soundEnabled)
                    put("highPriority", n.highPriority)
                })
            }
        })

        return root.toString(2)
    }

    fun parse(rawJson: String, existingProfile: UserProfileEntity? = null): Result<ParsedBackup> = runCatching {
        require(rawJson.isNotBlank()) { "Backup file is empty." }
        val root = JSONObject(rawJson)
        val appName = root.optString("app", "")
        require(appName.equals("FORGE", ignoreCase = true)) {
            "Not a valid FORGE backup file."
        }
        val version = root.optInt("backupVersion", 1)
        val exportedAtMs = root.optLong("exportedAtMs", 0L)
        val baseProfile = existingProfile ?: ForgeSeedData.defaultProfile

        val profile = root.optJSONObject("profile")?.let { p ->
            baseProfile.copy(
                id = 1,
                name = p.optString("name", baseProfile.name).ifBlank { baseProfile.name },
                age = p.optInt("age", baseProfile.age).takeIf { it in 10..120 } ?: baseProfile.age,
                sex = p.optString("sex", baseProfile.sex).ifBlank { baseProfile.sex },
                heightCm = p.safeDouble("heightCm", baseProfile.heightCm).takeIf { it in 80.0..260.0 } ?: baseProfile.heightCm,
                currentWeightKg = p.safeDouble("currentWeightKg", baseProfile.currentWeightKg).takeIf { it in 25.0..350.0 } ?: baseProfile.currentWeightKg,
                targetWeightKg = p.safeDouble("targetWeightKg", baseProfile.targetWeightKg).takeIf { it in 25.0..350.0 } ?: baseProfile.targetWeightKg,
                waistCm = p.safeDouble("waistCm", baseProfile.waistCm).takeIf { it in 40.0..220.0 } ?: baseProfile.waistCm,
                activityLevel = p.optString("activityLevel", baseProfile.activityLevel).ifBlank { baseProfile.activityLevel },
                fitnessGoal = p.optString("fitnessGoal", baseProfile.fitnessGoal).ifBlank { baseProfile.fitnessGoal },
                useMetric = p.optBoolean("useMetric", baseProfile.useMetric),
                stepLengthMeters = p.safeDouble("stepLengthMeters", baseProfile.stepLengthMeters).coerceIn(0.3, 1.5),
                stepCalibrated = p.optBoolean("stepCalibrated", baseProfile.stepCalibrated),
                dailyStepsTarget = p.optInt("dailyStepsTarget", baseProfile.dailyStepsTarget).coerceIn(500, 100000),
                waterTargetMl = p.optInt("waterTargetMl", baseProfile.waterTargetMl).coerceIn(500, 12000),
                currentTrainingPlan = p.optString("currentTrainingPlan", baseProfile.currentTrainingPlan).ifBlank { baseProfile.currentTrainingPlan },
                qualifiedDayRule = p.optString("qualifiedDayRule", baseProfile.qualifiedDayRule).ifBlank { baseProfile.qualifiedDayRule },
                allowRestDaysInStreak = p.optBoolean("allowRestDaysInStreak", baseProfile.allowRestDaysInStreak),
                restDayOfWeek = p.optInt("restDayOfWeek", baseProfile.restDayOfWeek).coerceIn(1, 7),
                dashboardOrderCsv = p.optString("dashboardOrderCsv", baseProfile.dashboardOrderCsv).ifBlank { baseProfile.dashboardOrderCsv },
                profileConfigured = p.optBoolean("profileConfigured", baseProfile.profileConfigured)
            )
        }

        val now = System.currentTimeMillis()

        val workouts: List<Pair<Int?, WorkoutSessionEntity>>? = root.optJSONArray("workouts")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val oldId = if (o.has("id") && !o.isNull("id")) o.optInt("id") else null
                    add(
                        oldId to WorkoutSessionEntity(
                            id = 0,
                            mode = o.optString("mode", "strength"),
                            title = o.optString("title", "Workout"),
                            dateKey = o.optString("dateKey", ""),
                            startTimeMs = o.optLong("startTimeMs", now - i * 1000L),
                            durationSec = o.optInt("durationSec", 0).coerceAtLeast(0),
                            distanceMeters = o.safeDouble("distanceMeters", 0.0).coerceAtLeast(0.0),
                            runningSec = o.optInt("runningSec", 0).coerceAtLeast(0),
                            walkingSec = o.optInt("walkingSec", 0).coerceAtLeast(0),
                            avgSpeedMps = o.safeFloat("avgSpeedMps", 0f).coerceAtLeast(0f),
                            maxSpeedMps = o.safeFloat("maxSpeedMps", 0f).coerceAtLeast(0f),
                            avgPaceSecPerKm = o.optInt("avgPaceSecPerKm", 0).coerceAtLeast(0),
                            steps = o.optInt("steps", 0).coerceAtLeast(0),
                            jumps = o.optInt("jumps", 0).coerceAtLeast(0),
                            restSec = o.optInt("restSec", 0).coerceAtLeast(0),
                            totalSets = o.optInt("totalSets", 0).coerceAtLeast(0),
                            elevationGainM = o.safeDouble("elevationGainM", 0.0).coerceAtLeast(0.0),
                            caloriesBurned = o.optInt("caloriesBurned", 0).coerceAtLeast(0),
                            routeJson = o.optString("routeJson", ""),
                            notes = o.optString("notes", "")
                        )
                    )
                }
            }
        }

        val strengthSets: List<Pair<Int, StrengthSetEntity>>? = root.optJSONArray("strengthSets")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val oldWorkoutId = o.optInt("workoutId", -1)
                    if (oldWorkoutId <= 0) continue
                    add(
                        oldWorkoutId to StrengthSetEntity(
                            id = 0,
                            workoutId = 0,
                            exerciseName = o.optString("exerciseName", "Exercise"),
                            setNumber = o.optInt("setNumber", 1).coerceAtLeast(1),
                            reps = o.optInt("reps", 0).coerceAtLeast(0),
                            weightKg = o.safeDouble("weightKg", 0.0).coerceAtLeast(0.0),
                            restSec = o.optInt("restSec", 0).coerceAtLeast(0),
                            timestampMs = o.optLong("timestampMs", now)
                        )
                    )
                }
            }
        }

        val meals: List<MealLogEntity>? = root.optJSONArray("meals")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        MealLogEntity(
                            id = 0,
                            dateKey = o.optString("dateKey", ""),
                            mealType = o.optString("mealType", "Snack"),
                            foodName = o.optString("foodName", "Meal"),
                            portionDesc = o.optString("portionDesc", "1 serving"),
                            portionMultiplier = o.safeDouble("portionMultiplier", 1.0).coerceAtLeast(0.05),
                            calories = o.optInt("calories", 0).coerceAtLeast(0),
                            proteinG = o.safeDouble("proteinG", 0.0).coerceAtLeast(0.0),
                            carbsG = o.safeDouble("carbsG", 0.0).coerceAtLeast(0.0),
                            fatG = o.safeDouble("fatG", 0.0).coerceAtLeast(0.0),
                            fibreG = o.safeDouble("fibreG", 0.0).coerceAtLeast(0.0),
                            sugarG = o.safeDouble("sugarG", 0.0).coerceAtLeast(0.0),
                            sodiumMg = o.safeDouble("sodiumMg", 0.0).coerceAtLeast(0.0),
                            source = o.optString("source", "backup"),
                            timestampMs = o.optLong("timestampMs", now - i * 1000L)
                        )
                    )
                }
            }
        }

        val waterLogs: List<WaterLogEntity>? = root.optJSONArray("waterLogs")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val amt = o.optInt("amountMl", 0)
                    if (amt <= 0) continue
                    add(
                        WaterLogEntity(
                            id = 0,
                            dateKey = o.optString("dateKey", ""),
                            amountMl = amt,
                            timestampMs = o.optLong("timestampMs", now - i * 1000L)
                        )
                    )
                }
            }
        }

        val fasts: List<FastingSessionEntity>? = root.optJSONArray("fastingSessions")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val endMs = if (o.has("endTimeMs") && !o.isNull("endTimeMs")) o.optLong("endTimeMs") else null
                    add(
                        FastingSessionEntity(
                            id = 0,
                            scheduleId = o.optString("scheduleId", "16:8"),
                            scheduleLabel = o.optString("scheduleLabel", "16:8"),
                            fastingHours = o.optInt("fastingHours", 16).coerceIn(1, 72),
                            startTimeMs = o.optLong("startTimeMs", now),
                            targetEndTimeMs = o.optLong("targetEndTimeMs", now),
                            endTimeMs = endMs,
                            isCompleted = o.optBoolean("isCompleted", false),
                            zoneId = o.optString("zoneId", ""),
                            status = o.optString("status", if (endMs == null) "active" else "completed"),
                            actualDurationMin = o.optInt("actualDurationMin", 0).coerceAtLeast(0),
                            earlyEndReason = o.optString("earlyEndReason", "")
                        )
                    )
                }
            }
        }

        val measurements: List<BodyMeasurementEntity>? = root.optJSONArray("bodyMeasurements")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val w = o.safeDouble("weightKg", 0.0)
                    val waist = o.safeDouble("waistCm", 0.0)
                    if (w <= 0.0 || waist <= 0.0) continue
                    add(
                        BodyMeasurementEntity(
                            id = 0,
                            dateKey = o.optString("dateKey", ""),
                            weightKg = w.coerceIn(25.0, 350.0),
                            waistCm = waist.coerceIn(40.0, 220.0),
                            timestampMs = o.optLong("timestampMs", now - i * 1000L)
                        )
                    )
                }
            }
        }

        val dietPlans: List<DietPlanEntity>? = root.optJSONArray("dietPlans")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        DietPlanEntity(
                            id = 0,
                            name = o.optString("name", "Custom Plan"),
                            scheduleId = o.optString("scheduleId", "16:8"),
                            fastingHours = o.optInt("fastingHours", 16).coerceIn(1, 23),
                            eatingHours = o.optInt("eatingHours", 8).coerceIn(1, 23),
                            calorieTarget = o.optInt("calorieTarget", 2000).coerceIn(800, 10000),
                            proteinTargetG = o.optInt("proteinTargetG", 150).coerceAtLeast(0),
                            carbsTargetG = o.optInt("carbsTargetG", 200).coerceAtLeast(0),
                            fatTargetG = o.optInt("fatTargetG", 65).coerceAtLeast(0),
                            fibreTargetG = o.optInt("fibreTargetG", 30).coerceAtLeast(0),
                            description = o.optString("description", ""),
                            isActive = o.optBoolean("isActive", false)
                        )
                    )
                }
            }
        }

        val customFoods: List<FoodItemEntity>? = root.optJSONArray("customFoods")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        FoodItemEntity(
                            id = 0,
                            name = o.optString("name", "Custom Food"),
                            brand = o.optString("brand", "Custom"),
                            servingDesc = o.optString("servingDesc", "100 g"),
                            calories = o.optInt("calories", 0).coerceAtLeast(0),
                            proteinG = o.safeDouble("proteinG", 0.0).coerceAtLeast(0.0),
                            carbsG = o.safeDouble("carbsG", 0.0).coerceAtLeast(0.0),
                            fatG = o.safeDouble("fatG", 0.0).coerceAtLeast(0.0),
                            fibreG = o.safeDouble("fibreG", 0.0).coerceAtLeast(0.0),
                            sugarG = o.safeDouble("sugarG", 0.0).coerceAtLeast(0.0),
                            sodiumMg = o.safeDouble("sodiumMg", 0.0).coerceAtLeast(0.0),
                            barcode = o.optString("barcode", ""),
                            isCustom = o.optBoolean("isCustom", true),
                            isSavedRecipe = o.optBoolean("isSavedRecipe", false),
                            cuisine = o.optString("cuisine", "International"),
                            dietTag = o.optString("dietTag", "non_vegetarian"),
                            sourceLabel = o.optString("sourceLabel", "custom")
                        )
                    )
                }
            }
        }

        val customModes: List<CustomTrainingModeEntity>? = root.optJSONArray("customModes")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        CustomTrainingModeEntity(
                            id = 0,
                            name = o.optString("name", "Custom Mode"),
                            category = o.optString("category", "Conditioning"),
                            metricLabel = o.optString("metricLabel", "Minutes"),
                            goalValue = o.safeDouble("goalValue", 30.0).coerceAtLeast(0.0)
                        )
                    )
                }
            }
        }

        val challengeTasks: List<DailyChallengeTaskEntity>? = root.optJSONArray("challengeTasks")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val completedDate = if (o.has("completedDateKey") && !o.isNull("completedDateKey")) {
                        o.optString("completedDateKey").ifBlank { null }
                    } else null
                    add(
                        DailyChallengeTaskEntity(
                            id = 0,
                            challengeSetName = o.optString("challengeSetName", "FORGE 30-Day Protocol"),
                            dayNumber = o.optInt("dayNumber", 1).coerceAtLeast(1),
                            title = o.optString("title", "Task"),
                            frequency = o.optString("frequency", "Daily"),
                            reminderTime = o.optString("reminderTime", ""),
                            isCompleted = o.optBoolean("isCompleted", false),
                            completedDateKey = completedDate,
                            sortOrder = o.optInt("sortOrder", i)
                        )
                    )
                }
            }
        }

        val achievements: List<AchievementEntity>? = root.optJSONArray("achievements")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val id = o.optString("id", "").ifBlank { continue }
                    val unlocked = if (o.has("unlockedAtMs") && !o.isNull("unlockedAtMs")) o.optLong("unlockedAtMs") else null
                    add(
                        AchievementEntity(
                            id = id,
                            title = o.optString("title", id),
                            subtitle = o.optString("subtitle", ""),
                            category = o.optString("category", "General"),
                            targetValue = o.optInt("targetValue", 1).coerceAtLeast(1),
                            currentValue = o.optInt("currentValue", 0).coerceAtLeast(0),
                            unlockedAtMs = unlocked
                        )
                    )
                }
            }
        }

        val notificationPrefs: List<NotificationPrefEntity>? = root.optJSONArray("notificationPrefs")?.let { arr ->
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val key = o.optString("key", "").ifBlank { continue }
                    add(
                        NotificationPrefEntity(
                            key = key,
                            title = o.optString("title", "Reminder"),
                            description = o.optString("description", ""),
                            enabled = o.optBoolean("enabled", true),
                            hour = o.optInt("hour", 8).coerceIn(0, 23),
                            minute = o.optInt("minute", 0).coerceIn(0, 59),
                            daysMask = o.optInt("daysMask", 127).coerceIn(0, 127),
                            vibrate = o.optBoolean("vibrate", true),
                            soundEnabled = o.optBoolean("soundEnabled", true),
                            highPriority = o.optBoolean("highPriority", false)
                        )
                    )
                }
            }
        }

        val preview = BackupPreview(
            rawJson = rawJson,
            backupVersion = version,
            exportedAtMs = exportedAtMs,
            hasProfile = profile != null,
            workoutCount = workouts?.size ?: 0,
            mealCount = meals?.size ?: 0,
            waterCount = waterLogs?.size ?: 0,
            fastingCount = fasts?.size ?: 0,
            measurementCount = measurements?.size ?: 0,
            dietPlanCount = dietPlans?.size ?: 0,
            customFoodCount = customFoods?.size ?: 0,
            taskCount = challengeTasks?.size ?: 0
        )

        ParsedBackup(
            preview = preview,
            profile = profile,
            workouts = workouts,
            strengthSets = strengthSets,
            meals = meals,
            waterLogs = waterLogs,
            fasts = fasts,
            measurements = measurements,
            dietPlans = dietPlans,
            customFoods = customFoods,
            customModes = customModes,
            challengeTasks = challengeTasks,
            achievements = achievements,
            notificationPrefs = notificationPrefs
        )
    }
}
