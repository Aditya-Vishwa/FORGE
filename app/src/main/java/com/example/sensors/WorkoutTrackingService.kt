package com.example.sensors

import android.Manifest
import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.domain.EnergyBalanceCalculator
import com.example.domain.ForgeFormatters
import com.example.domain.GpsSignalQuality
import com.example.domain.RoutePoint
import com.example.domain.TrainingMode
import com.example.notifications.ForgeNotificationHelper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class TrackingTelemetry(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val mode: TrainingMode = TrainingMode.RUNNING,
    val startTimeMs: Long = 0L,
    val elapsedSec: Int = 0,
    val runningSec: Int = 0,
    val walkingSec: Int = 0,
    val distanceMeters: Double = 0.0,
    val currentSpeedMps: Float = 0f,
    val avgSpeedMps: Float = 0f,
    val maxSpeedMps: Float = 0f,
    val avgPaceSecPerKm: Int = 0,
    val currentPaceSecPerKm: Int = 0,
    val steps: Int = 0,
    val elevationGainM: Double = 0.0,
    val caloriesBurned: Int = 0,
    val motionStatus: String = "READY", // READY, WALKING, RUNNING, CYCLING, HIKING
    val gpsAccuracyMeters: Float = 0f,
    val signalQuality: GpsSignalQuality = GpsSignalQuality.NO_SIGNAL,
    val route: List<RoutePoint> = emptyList(),
    val statusNote: String = "Waiting for GPS lock...",
    val voiceStatus: String = ""
)

class WorkoutTrackingService : Service(), SensorEventListener {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var sensorManager: SensorManager
    private lateinit var voiceCoach: VoiceCoach

    private var timerJob: Job? = null
    private var lastLocation: Location? = null
    private var lastElevationM: Double? = null
    private var weightKg: Double = 78.0
    private var strideMeters: Double = 0.76
    private var voiceIntervalMeters: Int = 1000
    private var nextVoiceMilestoneM: Int = 1000
    private var useMetric: Boolean = true
    private var lastAccelMagnitude = 9.81
    private var stepPeaksCooldownMs = 0L

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val state = _telemetry.value
            if (!state.isTracking || state.isPaused) return
            for (loc in result.locations) {
                handleLocationUpdate(loc)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        voiceCoach = VoiceCoach(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val modeKey = intent.getStringExtra(EXTRA_MODE) ?: TrainingMode.RUNNING.key
                val mode = TrainingMode.fromKey(modeKey)
                weightKg = intent.getDoubleExtra(EXTRA_WEIGHT_KG, 78.0)
                strideMeters = intent.getDoubleExtra(EXTRA_STRIDE_M, 0.76)
                voiceIntervalMeters = intent.getIntExtra(EXTRA_VOICE_INTERVAL_M, 1000)
                useMetric = intent.getBooleanExtra(EXTRA_USE_METRIC, true)
                nextVoiceMilestoneM = if (voiceIntervalMeters > 0) voiceIntervalMeters else Int.MAX_VALUE
                startTracking(mode)
            }
            ACTION_UPDATE_VOICE_INTERVAL -> {
                val updatedInterval = intent.getIntExtra(EXTRA_VOICE_INTERVAL_M, voiceIntervalMeters)
                voiceIntervalMeters = updatedInterval
                val current = _telemetry.value
                nextVoiceMilestoneM = computeNextMilestone(current.distanceMeters, voiceIntervalMeters)
                val statusMsg = if (voiceIntervalMeters > 0) {
                    val label = VoiceCoach.formatDistanceSpeech(voiceIntervalMeters.toDouble(), useMetric)
                    val res = voiceCoach.speak("Voice updates set to every $label.")
                    statusFromSpeakResult(res, "Next alert at ${VoiceCoach.formatDistanceSpeech(nextVoiceMilestoneM.toDouble(), useMetric)}")
                } else {
                    voiceCoach.speak("Voice updates off.")
                    "Voice announcements off"
                }
                _telemetry.update { it.copy(voiceStatus = statusMsg) }
            }
            ACTION_TEST_VOICE -> {
                val current = _telemetry.value
                val sampleDist = if (current.distanceMeters >= 50.0) current.distanceMeters else 500.0
                val sampleSec = if (current.elapsedSec >= 10) current.elapsedSec else 165
                val msg = if (current.distanceMeters >= 50.0) {
                    VoiceCoach.formatSplitAnnouncement(sampleDist, sampleSec, useMetric)
                } else {
                    "Voice splits active. Sample update: ${VoiceCoach.formatSplitAnnouncement(sampleDist, sampleSec, useMetric)}"
                }
                val res = voiceCoach.speak(msg)
                val statusMsg = statusFromSpeakResult(res, "Test voice announcement played")
                _telemetry.update { it.copy(voiceStatus = statusMsg) }
            }
            ACTION_PAUSE -> {
                _telemetry.update { it.copy(isPaused = true, motionStatus = "PAUSED") }
                updateNotification("Paused — ${ForgeFormatters.formatDistance(_telemetry.value.distanceMeters, useMetric)}")
                if (voiceIntervalMeters > 0) {
                    voiceCoach.speak("Workout paused.")
                }
            }
            ACTION_RESUME -> {
                lastLocation = null // avoid jump across pause location
                _telemetry.update { it.copy(isPaused = false, motionStatus = "ACTIVE") }
                if (voiceIntervalMeters > 0) {
                    voiceCoach.speak("Workout resumed.")
                }
            }
            ACTION_STOP -> {
                stopTracking()
                stopSelf()
            }
        }
        return START_STICKY
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    private fun startTracking(mode: TrainingMode) {
        if (!hasLocationPermission()) {
            _telemetry.update {
                it.copy(
                    isTracking = false,
                    isPaused = false,
                    statusNote = "Location permission required for GPS tracking."
                )
            }
            stopSelf()
            return
        }

        // Clean up any previously registered callbacks/listeners before starting again
        try {
            fusedClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
        sensorManager.unregisterListener(this)

        lastLocation = null
        lastElevationM = null
        val startVoiceNote = if (voiceIntervalMeters > 0) {
            val intervalSpeech = VoiceCoach.formatDistanceSpeech(voiceIntervalMeters.toDouble(), useMetric)
            val res = voiceCoach.speak("Starting ${mode.label.lowercase(Locale.US)}. Voice updates every $intervalSpeech.")
            statusFromSpeakResult(res, "Voice ready · Next alert at $intervalSpeech")
        } else {
            "Voice announcements off"
        }

        val notif = ForgeNotificationHelper.buildTrackingNotification(
            this,
            "FORGE ${mode.label.uppercase(Locale.US)}",
            "0.00 km · 00:00"
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceCompat.startForeground(
                    this,
                    NOTIF_ID,
                    notif,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                )
            } else {
                startForeground(NOTIF_ID, notif)
            }
        } catch (_: SecurityException) {
            _telemetry.update {
                it.copy(
                    isTracking = false,
                    isPaused = false,
                    statusNote = "Location foreground permission denied by system."
                )
            }
            stopSelf()
            return
        } catch (_: Exception) {
            _telemetry.update {
                it.copy(
                    isTracking = false,
                    isPaused = false,
                    statusNote = "Unable to start tracking service in background."
                )
            }
            stopSelf()
            return
        }

        _telemetry.value = TrackingTelemetry(
            isTracking = true,
            isPaused = false,
            mode = mode,
            startTimeMs = System.currentTimeMillis(),
            motionStatus = if (mode == TrainingMode.CYCLING) "CYCLING" else "READY",
            statusNote = "Acquiring GPS signal...",
            voiceStatus = startVoiceNote
        )

        // Register GPS
        try {
            val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
                .setMinUpdateIntervalMillis(750L)
                .setMinUpdateDistanceMeters(1f)
                .build()
            fusedClient.requestLocationUpdates(req, locationCallback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            _telemetry.update {
                it.copy(statusNote = "Location permission unavailable — using step estimate only.")
            }
        }

        // Register motion sensors
        sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_FASTEST)
        }
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }

        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (true) {
                delay(1000L)
                var notifyContent: String? = null
                _telemetry.update { s ->
                    if (!s.isTracking || s.isPaused) return@update s
                    val elapsed = s.elapsedSec + 1
                    val avgSpeed = if (elapsed > 0) (s.distanceMeters / elapsed).toFloat() else 0f
                    val avgPace = if (s.distanceMeters >= 20.0) {
                        ((elapsed.toDouble() / (s.distanceMeters / 1000.0))).roundToInt()
                    } else 0
                    val isRunningNow = s.currentSpeedMps >= 2.2f || s.motionStatus == "RUNNING"
                    val runSec = if (isRunningNow && s.mode == TrainingMode.RUNNING) s.runningSec + 1 else s.runningSec
                    val walkSec = if (!isRunningNow && s.mode in listOf(TrainingMode.RUNNING, TrainingMode.WALKING)) s.walkingSec + 1 else s.walkingSec
                    val cals = EnergyBalanceCalculator.estimateCardioCalories(s.mode, elapsed, weightKg, s.distanceMeters)
                    if (elapsed % 3 == 0) {
                        notifyContent = "${ForgeFormatters.formatDistance(s.distanceMeters, useMetric)} · ${ForgeFormatters.formatDuration(elapsed.toLong())} · ${ForgeFormatters.formatPace(avgPace, useMetric)}"
                    }
                    s.copy(
                        elapsedSec = elapsed,
                        runningSec = runSec,
                        walkingSec = walkSec,
                        avgSpeedMps = avgSpeed,
                        avgPaceSecPerKm = avgPace,
                        caloriesBurned = cals
                    )
                }
                notifyContent?.let { updateNotification(it) }
            }
        }
    }

    private fun handleLocationUpdate(loc: Location) {
        val accuracy = loc.accuracy
        val quality = when {
            accuracy <= 8f -> GpsSignalQuality.STRONG
            accuracy <= 18f -> GpsSignalQuality.GOOD
            accuracy <= 35f -> GpsSignalQuality.POOR
            else -> GpsSignalQuality.NO_SIGNAL
        }

        // Reject noisy fixes (> 25m error) so zig-zag drift never inflates km or warps field shapes
        if (accuracy > 25f) {
            _telemetry.update {
                it.copy(
                    gpsAccuracyMeters = accuracy,
                    signalQuality = quality,
                    statusNote = "Weak GPS (±${accuracy.roundToInt()}m) — filtering drift"
                )
            }
            return
        }

        val current = _telemetry.value
        val prev = lastLocation
        var addedDistance = 0.0
        var computedSpeed = if (loc.hasSpeed()) loc.speed else 0f
        var addedElevation = 0.0

        if (prev != null) {
            val deltaM = prev.distanceTo(loc).toDouble()
            val dtSec = ((loc.time - prev.time) / 1000.0).coerceAtLeast(0.5)
            val maxRealisticSpeed = if (current.mode == TrainingMode.CYCLING) 28.0 else 13.0
            val derivedSpeed = deltaM / dtSec
            // Adaptive minimum step: crisp 1.0m turns when signal is strong, higher threshold if noisy
            val minStepM = if (accuracy <= 12f) 1.0 else (accuracy * 0.25).coerceIn(1.5, 5.0)
            if (derivedSpeed <= maxRealisticSpeed && deltaM >= minStepM && deltaM <= 150.0) {
                addedDistance = deltaM
                if (!loc.hasSpeed()) {
                    computedSpeed = derivedSpeed.toFloat()
                }
            } else if (deltaM > 150.0 || derivedSpeed > maxRealisticSpeed) {
                // Reject jump spike
                return
            } else {
                // Stationary micro-jitter: keep last accuracy/status updated without adding fake distance
                _telemetry.update {
                    it.copy(
                        gpsAccuracyMeters = accuracy,
                        signalQuality = quality,
                        statusNote = "GPS ±${accuracy.roundToInt()}m"
                    )
                }
                return
            }
        }

        if (loc.hasAltitude()) {
            val alt = loc.altitude
            val prevAlt = lastElevationM
            if (prevAlt == null) {
                lastElevationM = alt
            } else {
                val diff = alt - prevAlt
                if (diff in 0.8..15.0) {
                    addedElevation = diff
                    lastElevationM = alt
                } else if (diff <= -0.8 || diff > 15.0) {
                    lastElevationM = alt
                }
            }
        }

        lastLocation = loc
        var totalDistanceAfter = 0.0
        var elapsedAfter = 0

        _telemetry.update { s ->
            val totalDistance = s.distanceMeters + addedDistance
            val currentPace = if (computedSpeed > 0.35f) (1000f / computedSpeed).roundToInt() else 0
            val modeStatus = when (s.mode) {
                TrainingMode.CYCLING -> "CYCLING"
                TrainingMode.HIKING -> "HIKING"
                else -> when {
                    computedSpeed >= 2.25f -> "RUNNING"
                    computedSpeed >= 0.45f -> "WALKING"
                    else -> "READY"
                }
            }
            val updatedRoute = if (addedDistance > 0.0 || s.route.isEmpty()) {
                s.route + RoutePoint(
                    lat = loc.latitude,
                    lng = loc.longitude,
                    altitudeM = if (loc.hasAltitude()) loc.altitude else 0.0,
                    speedMps = computedSpeed,
                    timestampMs = loc.time
                )
            } else {
                s.route
            }
            totalDistanceAfter = totalDistance
            elapsedAfter = s.elapsedSec
            s.copy(
                distanceMeters = totalDistance,
                currentSpeedMps = computedSpeed,
                maxSpeedMps = maxOf(s.maxSpeedMps, computedSpeed),
                currentPaceSecPerKm = currentPace,
                elevationGainM = s.elevationGainM + addedElevation,
                motionStatus = modeStatus,
                gpsAccuracyMeters = accuracy,
                signalQuality = quality,
                route = updatedRoute,
                statusNote = "GPS ±${accuracy.roundToInt()}m"
            )
        }

        checkVoiceMilestone(totalDistanceAfter, elapsedAfter)
    }

    private fun computeNextMilestone(currentDistanceM: Double, intervalM: Int): Int {
        if (intervalM <= 0) return Int.MAX_VALUE
        val completed = (currentDistanceM / intervalM).toInt()
        return (completed + 1) * intervalM
    }

    private fun checkVoiceMilestone(distanceM: Double, elapsedSec: Int) {
        if (voiceIntervalMeters <= 0 || distanceM < nextVoiceMilestoneM) return
        val milestoneM = nextVoiceMilestoneM
        while (nextVoiceMilestoneM <= distanceM) {
            nextVoiceMilestoneM += voiceIntervalMeters
        }
        val msg = VoiceCoach.formatSplitAnnouncement(distanceM, elapsedSec, useMetric)
        val res = voiceCoach.speak(msg)
        val milestoneLabel = VoiceCoach.formatDistanceSpeech(milestoneM.toDouble(), useMetric)
        val note = statusFromSpeakResult(res, "Announced $milestoneLabel split")
        _telemetry.update { it.copy(voiceStatus = note) }
    }

    private fun statusFromSpeakResult(result: VoiceCoach.SpeakResult, successText: String): String {
        return when (result) {
            VoiceCoach.SpeakResult.MUTED -> "Media volume is muted — turn volume up"
            VoiceCoach.SpeakResult.UNAVAILABLE -> "Text-to-speech engine unavailable"
            VoiceCoach.SpeakResult.WAITING_FOR_ENGINE -> "$successText (initializing voice...)"
            VoiceCoach.SpeakResult.SPOKEN -> successText
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val s = _telemetry.value
        if (!s.isTracking || s.isPaused) return

        when (event.sensor.type) {
            Sensor.TYPE_STEP_DETECTOR -> {
                var addedDist = false
                var distAfter = 0.0
                var elapsedAfter = 0
                _telemetry.update { state ->
                    if (!state.isTracking || state.isPaused) return@update state
                    // Use calibrated stride only as supplementary measurement when GPS is poor/absent
                    val supplementaryDist = if (state.signalQuality == GpsSignalQuality.NO_SIGNAL) {
                        addedDist = true
                        state.distanceMeters + strideMeters
                    } else {
                        state.distanceMeters
                    }
                    distAfter = supplementaryDist
                    elapsedAfter = state.elapsedSec
                    state.copy(steps = state.steps + 1, distanceMeters = supplementaryDist)
                }
                if (addedDist) {
                    checkVoiceMilestone(distAfter, elapsedAfter)
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val mag = sqrt((x * x + y * y + z * z).toDouble())
                val delta = abs(mag - lastAccelMagnitude)
                lastAccelMagnitude = mag
                val now = System.currentTimeMillis()
                // Fallback step/activity detection if step detector sensor is absent
                if (delta > 3.6 && now - stepPeaksCooldownMs > 300L && s.mode != TrainingMode.CYCLING) {
                    stepPeaksCooldownMs = now
                    val hasStepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR) != null
                    var addedDist = false
                    var distAfter = 0.0
                    var elapsedAfter = 0
                    _telemetry.update { state ->
                        if (!state.isTracking || state.isPaused) return@update state
                        val updatedStatus = if (delta > 6.5 && state.mode == TrainingMode.RUNNING) "RUNNING" else state.motionStatus
                        if (!hasStepDetector) {
                            val suppDist = if (state.signalQuality == GpsSignalQuality.NO_SIGNAL) {
                                addedDist = true
                                state.distanceMeters + strideMeters
                            } else {
                                state.distanceMeters
                            }
                            distAfter = suppDist
                            elapsedAfter = state.elapsedSec
                            state.copy(
                                steps = state.steps + 1,
                                distanceMeters = suppDist,
                                motionStatus = updatedStatus
                            )
                        } else if (updatedStatus != state.motionStatus) {
                            state.copy(motionStatus = updatedStatus)
                        } else {
                            state
                        }
                    }
                    if (addedDist) {
                        checkVoiceMilestone(distAfter, elapsedAfter)
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private fun updateNotification(content: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val notif = ForgeNotificationHelper.buildTrackingNotification(
            this,
            "FORGE ${_telemetry.value.mode.label.uppercase(Locale.US)}",
            content
        )
        try {
            manager.notify(NOTIF_ID, notif)
        } catch (_: SecurityException) {
            // Permission may have been revoked mid-session
        }
    }

    private fun stopTracking() {
        timerJob?.cancel()
        try {
            fusedClient.removeLocationUpdates(locationCallback)
        } catch (_: Exception) {}
        sensorManager.unregisterListener(this)
        _telemetry.update { it.copy(isTracking = false, isPaused = false) }
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    override fun onDestroy() {
        stopTracking()
        voiceCoach.shutdown()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.example.forge.action.START_TRACKING"
        const val ACTION_PAUSE = "com.example.forge.action.PAUSE_TRACKING"
        const val ACTION_RESUME = "com.example.forge.action.RESUME_TRACKING"
        const val ACTION_STOP = "com.example.forge.action.STOP_TRACKING"
        const val ACTION_UPDATE_VOICE_INTERVAL = "com.example.forge.action.UPDATE_VOICE_INTERVAL"
        const val ACTION_TEST_VOICE = "com.example.forge.action.TEST_VOICE"

        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_WEIGHT_KG = "extra_weight_kg"
        const val EXTRA_STRIDE_M = "extra_stride_m"
        const val EXTRA_VOICE_INTERVAL_M = "extra_voice_interval_m"
        const val EXTRA_USE_METRIC = "extra_use_metric"
        const val NOTIF_ID = 4101

        private val _telemetry = MutableStateFlow(TrackingTelemetry())
        val telemetry: StateFlow<TrackingTelemetry> = _telemetry.asStateFlow()

        fun resetTelemetry() {
            _telemetry.value = TrackingTelemetry()
        }

        fun serializeRoute(points: List<RoutePoint>): String {
            val arr = JSONArray()
            points.forEach { p ->
                arr.put(JSONObject().apply {
                    put("lat", p.lat)
                    put("lng", p.lng)
                    put("alt", p.altitudeM)
                    put("spd", p.speedMps.toDouble())
                })
            }
            return arr.toString()
        }

        fun parseRoute(json: String): List<RoutePoint> {
            if (json.isBlank()) return emptyList()
            return try {
                val arr = JSONArray(json)
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    RoutePoint(
                        lat = o.optDouble("lat", 0.0),
                        lng = o.optDouble("lng", 0.0),
                        altitudeM = o.optDouble("alt", 0.0),
                        speedMps = o.optDouble("spd", 0.0).toFloat()
                    )
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}
