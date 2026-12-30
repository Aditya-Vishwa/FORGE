package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.domain.ScannedFoodEstimate
import com.example.domain.ScannedFoodItem
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "FoodScanAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class FoodScanAiService {

    private val foodEstimateSchema = Schema.obj(
        properties = mapOf(
            "mealSummary" to Schema.string(description = "Concise title describing the meal"),
            "items" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Identified food item name"),
                        "portionDescription" to Schema.string(description = "Estimated portion size with grams or household unit"),
                        "calories" to Schema.integer(description = "Estimated kilocalories for this portion"),
                        "proteinG" to Schema.double(description = "Estimated protein in grams"),
                        "carbsG" to Schema.double(description = "Estimated carbohydrates in grams"),
                        "fatG" to Schema.double(description = "Estimated total fat in grams"),
                        "fibreG" to Schema.double(description = "Estimated dietary fibre in grams"),
                        "sugarG" to Schema.double(description = "Estimated sugar in grams"),
                        "sodiumMg" to Schema.double(description = "Estimated sodium in milligrams")
                    )
                ),
                description = "Individual food items visible in the image"
            ),
            "confidenceNote" to Schema.string(description = "Brief note on visual estimate uncertainty and portion assumptions")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = foodEstimateSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary food scan model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary food scan model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun scaleBitmapSafely(source: Bitmap, maxDimension: Int = 1024): Bitmap {
        val largest = max(source.width, source.height)
        if (largest <= maxDimension) return source
        val scale = maxDimension.toFloat() / largest.toFloat()
        val w = (source.width * scale).roundToInt().coerceAtLeast(1)
        val h = (source.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, w, h, true)
    }

    suspend fun analyzeFoodImage(bitmap: Bitmap): ScannedFoodEstimate {
        val scaled = scaleBitmapSafely(bitmap)
        val prompt = content {
            image(scaled)
            text(
                "You are a sports nutrition estimator. Carefully inspect this food photo, " +
                    "identify all visible food items and likely portion sizes, and provide realistic " +
                    "nutritional estimates (calories, protein, carbs, fat, fibre, sugar, sodium). " +
                    "State clearly in confidenceNote that visual analysis is an approximation and " +
                    "users should adjust portions before logging."
            )
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { buffer.append(it) }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI model returned an empty nutrition estimate.")
        }

        val root = JSONObject(jsonText)
        val summary = root.optString("mealSummary", "Scanned Meal")
        val confidence = root.optString(
            "confidenceNote",
            "Estimate only — hidden oils, sauces, and exact gram weights cannot be measured visually."
        )
        val arr = root.optJSONArray("items")
            ?: throw IllegalStateException("AI model response did not include any food items.")
        fun safeNonNegativeDouble(obj: JSONObject, key: String): Double {
            val value = obj.optDouble(key, 0.0)
            return if (value.isFinite()) value.coerceAtLeast(0.0) else 0.0
        }
        val items = mutableListOf<ScannedFoodItem>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            items += ScannedFoodItem(
                name = obj.optString("name", "Food item"),
                portionDescription = obj.optString("portionDescription", "1 serving"),
                calories = obj.optInt("calories", 0).coerceAtLeast(0),
                proteinG = safeNonNegativeDouble(obj, "proteinG"),
                carbsG = safeNonNegativeDouble(obj, "carbsG"),
                fatG = safeNonNegativeDouble(obj, "fatG"),
                fibreG = safeNonNegativeDouble(obj, "fibreG"),
                sugarG = safeNonNegativeDouble(obj, "sugarG"),
                sodiumMg = safeNonNegativeDouble(obj, "sodiumMg"),
            )
        }
        return ScannedFoodEstimate(
            mealSummary = summary,
            items = items,
            totalCalories = items.sumOf { it.calories },
            totalProteinG = items.sumOf { it.proteinG },
            totalCarbsG = items.sumOf { it.carbsG },
            totalFatG = items.sumOf { it.fatG },
            totalFibreG = items.sumOf { it.fibreG },
            totalSugarG = items.sumOf { it.sugarG },
            totalSodiumMg = items.sumOf { it.sodiumMg },
            confidenceNote = confidence
        )
    }
}
