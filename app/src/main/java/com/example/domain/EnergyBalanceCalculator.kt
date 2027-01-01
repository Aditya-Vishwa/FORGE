package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class EnergyBalanceBreakdown(
    val bmrKcal: Int,
    val dailyBaselineActivityKcal: Int,
    val recordedExerciseKcal: Int,
    val totalEstimatedExpenditureKcal: Int,
    val caloriesConsumedKcal: Int,
    val netBalanceKcal: Int,
    val targetCaloriesKcal: Int,
    val note: String
)

object EnergyBalanceCalculator {

    /**
     * Validated Mifflin-St Jeor equation for Basal Metabolic Rate (BMR).
     */
    fun calculateBmr(
        weightKg: Double,
        heightCm: Double,
        ageYears: Int,
        sex: String
    ): Double {
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * ageYears)
        return when (sex.lowercase(Locale.US)) {
            "female", "f" -> (base - 161.0).coerceAtLeast(1000.0)
            "other" -> (base - 78.0).coerceAtLeast(1000.0)
            else -> (base + 5.0).coerceAtLeast(1000.0)
        }
    }

    /**
     * Splits Total Daily Energy Expenditure WITHOUT double-counting recorded exercise:
     * - Baseline NEAT uses a conservative non-exercise lifestyle factor (capped at 1.35x when logging workouts)
     * - Recorded exercise calories from today's tracked sessions are added separately on top.
     */
    fun computeBreakdown(
        weightKg: Double,
        heightCm: Double,
        ageYears: Int,
        sex: String,
        activityLevel: ActivityLevel,
        goal: FitnessGoal,
        caloriesConsumed: Int,
        recordedExerciseKcal: Int
    ): EnergyBalanceBreakdown {
        val bmr = calculateBmr(weightKg, heightCm, ageYears, sex)
        val fullTdee = bmr * activityLevel.multiplier

        // Separate lifestyle/NEAT baseline so logged workouts are not double-counted.
        val neatFactor = if (recordedExerciseKcal > 0) {
            (activityLevel.multiplier - 1.0).coerceIn(0.15, 0.35)
        } else {
            (activityLevel.multiplier - 1.0).coerceAtLeast(0.20)
        }
        val baselineActivity = bmr * neatFactor
        val totalExpenditure = (bmr + baselineActivity + recordedExerciseKcal).roundToInt()
        val netBalance = caloriesConsumed - totalExpenditure
        val safeMinimum = if (sex.lowercase(Locale.US).startsWith("f")) 1200 else 1500
        val recommendedTarget = (fullTdee + goal.calorieDelta).roundToInt().coerceAtLeast(safeMinimum)

        val note = if (recordedExerciseKcal > 0) {
            "Baseline activity is capped to non-exercise movement so your logged workouts aren't double-counted."
        } else {
            "Log a workout to replace part of your estimated activity allowance with real session expenditure."
        }

        return EnergyBalanceBreakdown(
            bmrKcal = bmr.roundToInt(),
            dailyBaselineActivityKcal = baselineActivity.roundToInt(),
            recordedExerciseKcal = recordedExerciseKcal,
            totalEstimatedExpenditureKcal = totalExpenditure,
            caloriesConsumedKcal = caloriesConsumed,
            netBalanceKcal = netBalance,
            targetCaloriesKcal = recommendedTarget,
            note = note
        )
    }

    fun estimateCardioCalories(
        mode: TrainingMode,
        durationSec: Int,
        weightKg: Double,
        distanceMeters: Double = 0.0
    ): Int {
        val hours = durationSec / 3600.0
        if (hours <= 0.0) return 0
        val met = when (mode) {
            TrainingMode.RUNNING -> {
                val kmh = if (durationSec > 0) (distanceMeters / 1000.0) / hours else 8.5
                when {
                    kmh >= 12.0 -> 11.5
                    kmh >= 10.0 -> 9.8
                    kmh >= 8.0 -> 8.3
                    else -> 6.8
                }
            }
            TrainingMode.WALKING -> 3.5
            TrainingMode.CYCLING -> 7.5
            TrainingMode.HIKING -> 6.0
            TrainingMode.SKIPPING -> 11.0
            TrainingMode.STRENGTH -> 5.5
            TrainingMode.CALISTHENICS -> 6.5
            TrainingMode.NO_EQUIPMENT -> 6.2
            TrainingMode.STRETCHING -> 2.5
            TrainingMode.MOBILITY -> 3.0
            TrainingMode.FACE_NECK -> 1.8
            TrainingMode.CUSTOM -> 5.0
        }
        return (met * weightKg * hours).roundToInt().coerceAtLeast(1)
    }
}

object ForgeFormatters {
    private fun dateKeyFmt() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun displayDateFmt() = SimpleDateFormat("EEE, MMM d", Locale.US)
    private fun shortDayFmt() = SimpleDateFormat("EEE", Locale.US)

    fun todayKey(): String = dateKeyFmt().format(Date())

    fun dateKeyForTime(millis: Long): String = dateKeyFmt().format(Date(millis))

    fun dateKeyDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return dateKeyFmt().format(cal.time)
    }

    fun shortDayLabel(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return shortDayFmt().format(cal.time).uppercase(Locale.US)
    }

    fun displayToday(): String = displayDateFmt().format(Date()).uppercase(Locale.US)

    fun displayDate(dateKey: String): String {
        val parsed = runCatching { dateKeyFmt().parse(dateKey) }.getOrNull()
        return displayDateFmt().format(parsed ?: Date()).uppercase(Locale.US)
    }

    /**
     * DST-safe calendar day difference between two yyyy-MM-dd keys.
     * Returns 0 if fromDateKey >= toDateKey or either key cannot be parsed.
     */
    fun daysBetweenKeys(fromDateKey: String, toDateKey: String): Int {
        if (fromDateKey == toDateKey) return 0
        val fmt = dateKeyFmt().apply { isLenient = false }
        val fromDate = runCatching { fmt.parse(fromDateKey) }.getOrNull() ?: return 0
        val toDate = runCatching { fmt.parse(toDateKey) }.getOrNull() ?: return 0
        val fromCal = Calendar.getInstance().apply {
            time = fromDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val toCal = Calendar.getInstance().apply {
            time = toDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!fromCal.before(toCal)) return 0
        var days = 0
        while (fromCal.before(toCal) && days < 365) {
            fromCal.add(Calendar.DAY_OF_YEAR, 1)
            days++
        }
        return days
    }

    /**
     * Returns an ISO-style year-week key (e.g. "2026-W53") anchored to Monday.
     */
    fun weekKeyForDate(dateKey: String): String {
        val parsed = runCatching { dateKeyFmt().parse(dateKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            time = parsed
        }
        val week = cal.get(Calendar.WEEK_OF_YEAR)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val adjustedYear = when {
            month == Calendar.DECEMBER && week == 1 -> year + 1
            month == Calendar.JANUARY && week >= 52 -> year - 1
            else -> year
        }
        return String.format(Locale.US, "%04d-W%02d", adjustedYear, week)
    }

    /**
     * Returns 0 for Monday .. 6 for Sunday for the given yyyy-MM-dd date key.
     */
    fun dayOfWeekMondayIndex(dateKey: String): Int {
        val parsed = runCatching { dateKeyFmt().parse(dateKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply { time = parsed }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    /**
     * Returns the yyyy-MM-dd date key for the given Monday-based day index (0..6)
     * within the same week as anchorDateKey.
     */
    fun dateKeyForWeekDay(anchorDateKey: String, mondayBasedDayIndex: Int): String {
        val anchorIdx = dayOfWeekMondayIndex(anchorDateKey)
        val parsed = runCatching { dateKeyFmt().parse(anchorDateKey) }.getOrNull() ?: Date()
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, mondayBasedDayIndex.coerceIn(0, 6) - anchorIdx)
        }
        return dateKeyFmt().format(cal.time)
    }

    /**
     * Returns current timestamp when dateKey is today, otherwise noon local time on that date.
     */
    fun startTimeForDateKey(dateKey: String, todayKey: String = todayKey()): Long {
        if (dateKey == todayKey) return System.currentTimeMillis()
        val parsed = runCatching { dateKeyFmt().parse(dateKey) }.getOrNull() ?: return System.currentTimeMillis()
        return Calendar.getInstance().apply {
            time = parsed
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Milliseconds until 00:00:01 local time on the next calendar day.
     */
    fun msUntilNextMidnight(): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 1)
            set(Calendar.MILLISECOND, 0)
        }
        return (next.timeInMillis - now.timeInMillis).coerceAtLeast(1_000L)
    }

    fun formatDuration(totalSeconds: Long): String {
        val s = totalSeconds.coerceAtLeast(0L)
        val hrs = s / 3600
        val mins = (s % 3600) / 60
        val secs = s % 60
        return if (hrs > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatPace(secPerKm: Int, useMetric: Boolean): String {
        if (secPerKm <= 0 || secPerKm > 3600) return "--:--"
        val adjusted = if (useMetric) secPerKm else (secPerKm * 1.60934).roundToInt()
        val m = adjusted / 60
        val s = adjusted % 60
        val unit = if (useMetric) "/km" else "/mi"
        return String.format(Locale.US, "%d:%02d%s", m, s, unit)
    }

    fun formatDistance(meters: Double, useMetric: Boolean): String {
        return if (useMetric) {
            String.format(Locale.US, "%.2f km", meters / 1000.0)
        } else {
            String.format(Locale.US, "%.2f mi", meters / 1609.344)
        }
    }

    fun formatDistanceValue(meters: Double, useMetric: Boolean): String {
        return if (useMetric) {
            String.format(Locale.US, "%.2f", meters / 1000.0)
        } else {
            String.format(Locale.US, "%.2f", meters / 1609.344)
        }
    }

    fun formatWeight(kg: Double, useMetric: Boolean): String {
        return if (useMetric) {
            String.format(Locale.US, "%.1f kg", kg)
        } else {
            String.format(Locale.US, "%.1f lb", kg * 2.20462)
        }
    }

    fun formatSpeed(mps: Float, useMetric: Boolean): String {
        val kmh = mps * 3.6
        return if (useMetric) {
            String.format(Locale.US, "%.1f km/h", kmh)
        } else {
            String.format(Locale.US, "%.1f mph", kmh / 1.60934)
        }
    }
}
