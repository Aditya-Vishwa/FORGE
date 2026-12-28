package com.example.sensors

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TAG = "ForgeVoiceCoach"

/**
 * Reliable TextToSpeech helper for workout split announcements.
 * Handles locale fallback, audio focus ducking, media audio attributes,
 * and queuing messages until the TTS engine finishes binding.
 */
class VoiceCoach(context: Context) {

    enum class SpeakResult {
        SPOKEN,
        WAITING_FOR_ENGINE,
        MUTED,
        UNAVAILABLE
    }

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val speechAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusRequest: AudioFocusRequest? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(speechAttributes)
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener { }
            .build()
    } else null

    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady = false
    @Volatile
    private var initFailed = false
    @Volatile
    private var pendingText: String? = null
    @Volatile
    private var isShutDown = false

    init {
        createEngine()
    }

    private fun createEngine() {
        try {
            tts = TextToSpeech(appContext) { status ->
                if (isShutDown) return@TextToSpeech
                if (status == TextToSpeech.SUCCESS) {
                    configureEngine()
                } else {
                    Log.w(TAG, "TextToSpeech init failed with status=$status")
                    initFailed = true
                    isReady = false
                    pendingText = null
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create TextToSpeech instance", e)
            initFailed = true
            isReady = false
        }
    }

    private fun configureEngine() {
        val engine = tts ?: return
        engine.setAudioAttributes(speechAttributes)
        engine.setSpeechRate(0.98f)
        engine.setPitch(1.0f)

        val candidates = listOf(Locale.getDefault(), Locale.US, Locale.UK, Locale.ENGLISH)
        var languageSelected = false
        for (locale in candidates) {
            val res = engine.setLanguage(locale)
            if (res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED) {
                languageSelected = true
                break
            }
        }
        if (!languageSelected) {
            Log.w(TAG, "No supported TTS language found; leaving engine default locale")
        }

        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) {
                abandonAudioFocus()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                abandonAudioFocus()
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                Log.w(TAG, "TTS utterance error id=$utteranceId code=$errorCode")
                abandonAudioFocus()
            }
        })

        isReady = true
        initFailed = false

        val queued = pendingText
        pendingText = null
        if (!queued.isNullOrBlank()) {
            speakInternal(queued, flush = true)
        }
    }

    fun isMediaMuted(): Boolean {
        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
    }

    fun isEngineReady(): Boolean = isReady

    fun isEngineUnavailable(): Boolean = initFailed

    fun speak(text: String, flush: Boolean = true): SpeakResult {
        if (isShutDown || text.isBlank()) return SpeakResult.UNAVAILABLE
        if (initFailed) {
            return SpeakResult.UNAVAILABLE
        }
        if (!isReady) {
            pendingText = text
            return if (isMediaMuted()) SpeakResult.MUTED else SpeakResult.WAITING_FOR_ENGINE
        }
        val muted = isMediaMuted()
        val spoken = speakInternal(text, flush)
        return when {
            !spoken -> SpeakResult.UNAVAILABLE
            muted -> SpeakResult.MUTED
            else -> SpeakResult.SPOKEN
        }
    }

    private fun speakInternal(text: String, flush: Boolean): Boolean {
        val engine = tts ?: return false
        return try {
            requestAudioFocus()
            val params = Bundle().apply {
                putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val utteranceId = "forge_voice_${System.nanoTime()}"
            val result = engine.speak(text, queueMode, params, utteranceId)
            if (result != TextToSpeech.SUCCESS) {
                Log.w(TAG, "tts.speak returned $result")
                abandonAudioFocus()
                false
            } else {
                true
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error speaking announcement", e)
            abandonAudioFocus()
            false
        }
    }

    private fun requestAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager.requestAudioFocus(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager.requestAudioFocus(
                    null,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun abandonAudioFocus() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                audioManager.abandonAudioFocus(null)
            }
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        isShutDown = true
        pendingText = null
        abandonAudioFocus()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }

    companion object {
        fun formatDistanceSpeech(distanceM: Double, useMetric: Boolean): String {
            return if (useMetric) {
                if (distanceM < 1000.0) {
                    val m = distanceM.roundToInt()
                    "$m meter${if (m == 1) "" else "s"}"
                } else {
                    val km = distanceM / 1000.0
                    if (abs(km - km.roundToInt()) < 0.05) {
                        val whole = km.roundToInt()
                        "$whole kilometer${if (whole == 1) "" else "s"}"
                    } else {
                        String.format(Locale.US, "%.1f kilometers", km)
                    }
                }
            } else {
                val miles = distanceM / 1609.344
                if (abs(miles - 1.0) < 0.05) {
                    "1 mile"
                } else {
                    String.format(Locale.US, "%.2f miles", miles)
                }
            }
        }

        fun formatDurationSpeech(elapsedSec: Int): String {
            val safe = elapsedSec.coerceAtLeast(0)
            val hours = safe / 3600
            val mins = (safe % 3600) / 60
            val secs = safe % 60
            val parts = mutableListOf<String>()
            if (hours > 0) parts += "$hours hour${if (hours == 1) "" else "s"}"
            if (mins > 0) parts += "$mins minute${if (mins == 1) "" else "s"}"
            if (secs > 0 || parts.isEmpty()) parts += "$secs second${if (secs == 1) "" else "s"}"
            return parts.joinToString(" ")
        }

        fun formatSplitAnnouncement(distanceM: Double, elapsedSec: Int, useMetric: Boolean): String {
            val distSpeech = formatDistanceSpeech(distanceM, useMetric)
            val timeSpeech = formatDurationSpeech(elapsedSec)
            val unitMeters = if (useMetric) 1000.0 else 1609.344
            val unitLabel = if (useMetric) "kilometer" else "mile"
            val paceSec = if (distanceM >= 50.0 && elapsedSec > 0) {
                (elapsedSec / (distanceM / unitMeters)).roundToInt()
            } else 0
            val paceSpeech = if (paceSec > 0) {
                val pMin = paceSec / 60
                val pSec = paceSec % 60
                val minPart = if (pMin > 0) "$pMin minute${if (pMin == 1) "" else "s"} " else ""
                "Average pace $minPart$pSec seconds per $unitLabel."
            } else {
                ""
            }
            return "Distance $distSpeech. Time $timeSpeech. $paceSpeech".trim()
        }
    }
}
