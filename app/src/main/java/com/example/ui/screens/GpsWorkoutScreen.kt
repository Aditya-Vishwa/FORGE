package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.WorkoutSessionEntity
import com.example.domain.ForgeFormatters
import com.example.domain.GpsSignalQuality
import com.example.domain.TrainingMode
import com.example.sensors.StepCalibrationManager
import com.example.sensors.VoiceCoach
import com.example.sensors.WorkoutTrackingService
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import com.google.android.gms.location.LocationServices
import org.osmdroid.util.GeoPoint
import java.util.Locale

@Composable
fun GpsWorkoutScreen(
    mode: TrainingMode,
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val voiceInterval by viewModel.voiceIntervalMeters.collectAsStateWithLifecycle()
    val telemetry by WorkoutTrackingService.telemetry.collectAsStateWithLifecycle()

    var showCalibrationDialog by remember {
        mutableStateOf(mode == TrainingMode.RUNNING && !profile.stepCalibrated)
    }
    var permissionDeniedNote by remember { mutableStateOf<String?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }
    var currentLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var showFullscreenMap by remember { mutableStateOf(false) }
    var localVoiceStatus by remember { mutableStateOf("") }
    val previewVoiceCoach = remember { VoiceCoach(context) }

    DisposableEffect(Unit) {
        onDispose { previewVoiceCoach.shutdown() }
    }

    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            try {
                LocationServices.getFusedLocationProviderClient(context)
                    .lastLocation
                    .addOnSuccessListener { loc ->
                        if (loc != null) {
                            currentLocation = GeoPoint(loc.latitude, loc.longitude)
                        }
                    }
            } catch (_: SecurityException) {
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fineOk = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseOk = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = fineOk || coarseOk
        if (!hasLocationPermission) {
            permissionDeniedNote = "Location permission is required to start live GPS tracking."
            viewModel.postMessage("Location permission denied — allow location to start GPS tracking")
        } else {
            permissionDeniedNote = null
            startTrackingService(context, mode, profile.currentWeightKg, profile.stepLengthMeters, voiceInterval, profile.useMetric)
                ?.let { err -> viewModel.postMessage(err) }
        }
    }

    fun requestAndStart() {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            needed += Manifest.permission.ACCESS_FINE_LOCATION
            needed += Manifest.permission.ACCESS_COARSE_LOCATION
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.ACTIVITY_RECOGNITION
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed += Manifest.permission.POST_NOTIFICATIONS
        }
        if (needed.isEmpty()) {
            startTrackingService(context, mode, profile.currentWeightKg, profile.stepLengthMeters, voiceInterval, profile.useMetric)
                ?.let { err -> viewModel.postMessage(err) }
        } else {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

    val signalColor = when (telemetry.signalQuality) {
        GpsSignalQuality.STRONG -> ForgeSuccessColor
        GpsSignalQuality.GOOD -> ForgeWarningColor
        GpsSignalQuality.POOR -> ForgeRed
        GpsSignalQuality.NO_SIGNAL -> ForgeGrey
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ForgeTopBar(
                title = mode.label,
                subtitle = if (profile.stepCalibrated) {
                    String.format(Locale.US, "Stride: %.2f m · %s", profile.stepLengthMeters, telemetry.statusNote)
                } else "Uncalibrated stride · ${telemetry.statusNote}",
                onBack = onBack,
                actions = {
                    if (mode == TrainingMode.RUNNING || mode == TrainingMode.WALKING) {
                        TextButton(onClick = { showCalibrationDialog = true }) {
                            Text("CALIBRATE", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            )
        }

        if (permissionDeniedNote != null) {
            item {
                Surface(
                    color = ForgeRedContainer,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, ForgeWarningColor)
                ) {
                    Text(
                        text = permissionDeniedNote.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = ForgeWhite,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        // Large live distance & status hero
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth(), borderColor = if (telemetry.isTracking) ForgeRed else ForgeBorder) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    ForgeBadgePill(telemetry.motionStatus, if (telemetry.isTracking && !telemetry.isPaused) ForgeRed else ForgeGrey)
                    ForgeBadgePill(telemetry.signalQuality.label, signalColor)
                }
                Spacer(Modifier.height(10.dp))
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = ForgeFormatters.formatDistanceValue(telemetry.distanceMeters, profile.useMetric),
                        style = MaterialTheme.typography.displayLarge,
                        color = ForgeWhite
                    )
                    Text(
                        text = if (profile.useMetric) "KILOMETERS" else "MILES",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeGrey
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Time", ForgeFormatters.formatDuration(telemetry.elapsedSec.toLong()), ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge(
                        if (mode == TrainingMode.CYCLING) "Speed" else "Pace",
                        if (mode == TrainingMode.CYCLING) ForgeFormatters.formatSpeed(telemetry.currentSpeedMps, profile.useMetric)
                        else ForgeFormatters.formatPace(telemetry.avgPaceSecPerKm, profile.useMetric),
                        ForgeRed,
                        Modifier.weight(1f)
                    )
                    ForgeStatBadge("Calories", "${telemetry.caloriesBurned}", ForgeWhite, Modifier.weight(1f))
                }
            }
        }

        // Live keyless map + true-scale field route tracker
        item {
            ForgeLiveRouteMap(
                points = telemetry.route,
                currentLocation = telemetry.route.lastOrNull()?.let { GeoPoint(it.lat, it.lng) } ?: currentLocation,
                isActive = telemetry.isTracking,
                mode = mode,
                heightDp = 265,
                onExpand = { showFullscreenMap = true }
            )
        }

        // Detailed telemetry metrics
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    ForgeStatBadge("Avg Speed", ForgeFormatters.formatSpeed(telemetry.avgSpeedMps, profile.useMetric), ForgeWhite, Modifier.weight(1f))
                    ForgeStatBadge("Max Speed", ForgeFormatters.formatSpeed(telemetry.maxSpeedMps, profile.useMetric), ForgeRed, Modifier.weight(1f))
                    ForgeStatBadge("Elevation", String.format(Locale.US, "+%.0f m", telemetry.elevationGainM), ForgeWhite, Modifier.weight(1f))
                }
                if (mode == TrainingMode.RUNNING || mode == TrainingMode.WALKING) {
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        ForgeStatBadge("Steps", "${telemetry.steps}", ForgeWhite, Modifier.weight(1f))
                        ForgeStatBadge("Run Time", ForgeFormatters.formatDuration(telemetry.runningSec.toLong()), ForgeRed, Modifier.weight(1f))
                        ForgeStatBadge("Walk Time", ForgeFormatters.formatDuration(telemetry.walkingSec.toLong()), ForgeGrey, Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "GPS is primary outdoors with drift filtering; calibrated stride supplements signal dropouts. Accuracy varies by terrain and sky visibility.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeGreyDim
                )
            }
        }

        // Voice announcements selector
        item {
            ForgeCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("VOICE ANNOUNCEMENT INTERVAL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                    TextButton(
                        onClick = {
                            if (telemetry.isTracking) {
                                runCatching {
                                    context.startService(
                                        Intent(context, WorkoutTrackingService::class.java).apply {
                                            action = WorkoutTrackingService.ACTION_TEST_VOICE
                                        }
                                    )
                                }
                                if (previewVoiceCoach.isMediaMuted()) {
                                    viewModel.postMessage("Media volume is muted — turn volume up to hear voice splits")
                                }
                            } else {
                                val sample = "Voice splits ready. ${VoiceCoach.formatSplitAnnouncement(500.0, 165, profile.useMetric)}"
                                val res = previewVoiceCoach.speak(sample)
                                localVoiceStatus = when (res) {
                                    VoiceCoach.SpeakResult.MUTED -> "Media volume is muted — turn volume up to hear voice splits"
                                    VoiceCoach.SpeakResult.UNAVAILABLE -> "Text-to-speech engine unavailable on this device"
                                    VoiceCoach.SpeakResult.WAITING_FOR_ENGINE -> "Starting voice engine..."
                                    VoiceCoach.SpeakResult.SPOKEN -> "Test voice announcement played"
                                }
                                if (res == VoiceCoach.SpeakResult.MUTED || res == VoiceCoach.SpeakResult.UNAVAILABLE) {
                                    viewModel.postMessage(localVoiceStatus)
                                }
                            }
                        },
                        modifier = Modifier.testTag("test_voice_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Test voice announcement",
                            tint = ForgeRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("TEST", color = ForgeRed, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "OFF", 500 to "500m", 1000 to "1 km", 2000 to "2 km").forEach { (m, lbl) ->
                        val sel = voiceInterval == m
                        Surface(
                            color = if (sel) ForgeRed else ForgeSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("voice_interval_$m")
                                .clickable {
                                    viewModel.setVoiceInterval(m)
                                    if (telemetry.isTracking) {
                                        runCatching {
                                            context.startService(
                                                Intent(context, WorkoutTrackingService::class.java).apply {
                                                    action = WorkoutTrackingService.ACTION_UPDATE_VOICE_INTERVAL
                                                    putExtra(WorkoutTrackingService.EXTRA_VOICE_INTERVAL_M, m)
                                                }
                                            )
                                        }
                                    } else {
                                        localVoiceStatus = if (m > 0) {
                                            "Will announce every ${VoiceCoach.formatDistanceSpeech(m.toDouble(), profile.useMetric)}"
                                        } else {
                                            "Voice announcements off"
                                        }
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = ForgeWhite)
                            }
                        }
                    }
                }
                val isMuted = previewVoiceCoach.isMediaMuted()
                val statusText = when {
                    isMuted && voiceInterval > 0 -> "Media volume is muted — turn up media volume to hear splits"
                    telemetry.isTracking && telemetry.voiceStatus.isNotBlank() -> telemetry.voiceStatus
                    localVoiceStatus.isNotBlank() -> localVoiceStatus
                    voiceInterval > 0 -> "Speaks distance, time & pace even with screen off"
                    else -> "Voice announcements turned off"
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMuted && voiceInterval > 0) ForgeWarningColor else ForgeGreyDim
                )
            }
        }

        // Control buttons
        item {
            if (!telemetry.isTracking) {
                ForgePrimaryButton(
                    text = "Start ${mode.label}",
                    icon = Icons.Default.PlayArrow,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "gps_start_button",
                    onClick = { requestAndStart() }
                )
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ForgeOutlinedButton(
                        text = if (telemetry.isPaused) "Resume" else "Pause",
                        icon = if (telemetry.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val action = if (telemetry.isPaused) WorkoutTrackingService.ACTION_RESUME else WorkoutTrackingService.ACTION_PAUSE
                            runCatching {
                                context.startService(Intent(context, WorkoutTrackingService::class.java).apply { this.action = action })
                            }
                        }
                    )
                    ForgePrimaryButton(
                        text = "Finish & Save",
                        icon = Icons.Default.Stop,
                        modifier = Modifier.weight(1f),
                        testTag = "gps_finish_button",
                        onClick = {
                            val snapshot = telemetry
                            runCatching {
                                context.startService(Intent(context, WorkoutTrackingService::class.java).apply {
                                    action = WorkoutTrackingService.ACTION_STOP
                                })
                            }
                            if (snapshot.elapsedSec >= 3) {
                                viewModel.saveWorkout(
                                    WorkoutSessionEntity(
                                        mode = mode.key,
                                        title = "${mode.label} Session",
                                        dateKey = ForgeFormatters.todayKey(),
                                        startTimeMs = if (snapshot.startTimeMs > 0) snapshot.startTimeMs else System.currentTimeMillis(),
                                        durationSec = snapshot.elapsedSec,
                                        distanceMeters = snapshot.distanceMeters,
                                        runningSec = snapshot.runningSec,
                                        walkingSec = snapshot.walkingSec,
                                        avgSpeedMps = snapshot.avgSpeedMps,
                                        maxSpeedMps = snapshot.maxSpeedMps,
                                        avgPaceSecPerKm = snapshot.avgPaceSecPerKm,
                                        steps = snapshot.steps,
                                        elevationGainM = snapshot.elevationGainM,
                                        caloriesBurned = snapshot.caloriesBurned,
                                        routeJson = WorkoutTrackingService.serializeRoute(snapshot.route)
                                    )
                                )
                            }
                            WorkoutTrackingService.resetTelemetry()
                        }
                    )
                }
            }
        }
    }

    if (showCalibrationDialog) {
        StepCalibrationDialog(
            onDismiss = { showCalibrationDialog = false },
            onSave = { stride ->
                viewModel.saveStepCalibration(stride)
                showCalibrationDialog = false
            }
        )
    }

    if (showFullscreenMap) {
        ForgeFullscreenRouteMapDialog(
            title = "Live ${mode.label} Map",
            points = telemetry.route,
            currentLocation = telemetry.route.lastOrNull()?.let { GeoPoint(it.lat, it.lng) } ?: currentLocation,
            isActive = telemetry.isTracking,
            mode = mode,
            distanceMeters = telemetry.distanceMeters,
            useMetric = profile.useMetric,
            isSavedRoute = false,
            onDismiss = { showFullscreenMap = false }
        )
    }
}

private fun startTrackingService(
    context: android.content.Context,
    mode: TrainingMode,
    weightKg: Double,
    strideM: Double,
    voiceIntervalM: Int,
    useMetric: Boolean
): String? {
    val intent = Intent(context, WorkoutTrackingService::class.java).apply {
        action = WorkoutTrackingService.ACTION_START
        putExtra(WorkoutTrackingService.EXTRA_MODE, mode.key)
        putExtra(WorkoutTrackingService.EXTRA_WEIGHT_KG, weightKg)
        putExtra(WorkoutTrackingService.EXTRA_STRIDE_M, strideM)
        putExtra(WorkoutTrackingService.EXTRA_VOICE_INTERVAL_M, voiceIntervalM)
        putExtra(WorkoutTrackingService.EXTRA_USE_METRIC, useMetric)
    }
    return try {
        ContextCompat.startForegroundService(context, intent)
        null
    } catch (_: SecurityException) {
        "Location permission is required to start GPS tracking."
    } catch (_: IllegalStateException) {
        "Could not start tracking service right now. Please try again."
    }
}

@Composable
private fun StepCalibrationDialog(
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    val context = LocalContext.current
    val calManager = remember { StepCalibrationManager(context) }
    val countedSteps by calManager.stepCount.collectAsStateWithLifecycle()
    val running by calManager.isRunning.collectAsStateWithLifecycle()
    var distanceText by remember { mutableStateOf("50") }

    DisposableEffect(Unit) {
        onDispose { calManager.stop() }
    }

    val knownDistM = distanceText.toDoubleOrNull()?.takeIf { it.isFinite() }?.coerceAtLeast(1.0) ?: 50.0
    val calculatedStride = if (countedSteps > 0) knownDistM / countedSteps else 0.76

    AlertDialog(
        onDismissRequest = {
            calManager.stop()
            onDismiss()
        },
        containerColor = ForgeCharcoal,
        title = {
            Text("STEP CALIBRATION", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Walk a known straight distance (e.g., 50m or 100m), enter the distance below, and tap Start Counting.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { distanceText = it },
                    label = { Text("Known Distance (meters)") },
                    singleLine = true
                )
                Surface(
                    color = ForgeSurfaceElevated,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$countedSteps", style = MaterialTheme.typography.displaySmall, color = ForgeRed)
                        Text("STEPS COUNTED", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            String.format(Locale.US, "Avg stride: %.2f m", calculatedStride),
                            style = MaterialTheme.typography.labelMedium,
                            color = ForgeWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { calManager.addManualStep(-1) }, modifier = Modifier.weight(1f)) {
                        Text("-1", color = ForgeWhite)
                    }
                    OutlinedButton(onClick = { calManager.addManualStep(1) }, modifier = Modifier.weight(1f)) {
                        Text("+1", color = ForgeWhite)
                    }
                }
                ForgePrimaryButton(
                    text = if (running) "Stop Counting" else "Start Walking Test",
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { if (running) calManager.stop() else calManager.start() }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                calManager.stop()
                onSave(calculatedStride.coerceIn(0.4, 1.5))
            }) { Text("SAVE CALIBRATION", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
        },
        dismissButton = {
            TextButton(onClick = {
                calManager.stop()
                onDismiss()
            }) { Text("SKIP", color = ForgeGrey) }
        }
    )
}
