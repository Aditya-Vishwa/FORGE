package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.MealLogEntity
import com.example.domain.FoodScanUiState
import com.example.domain.ForgeFormatters
import com.example.domain.MealType
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import java.util.Locale

@Composable
fun FoodScannerScreen(
    viewModel: ForgeViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = {
        viewModel.resetFoodScan()
        onBack()
    })

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scanState by viewModel.foodScanState.collectAsStateWithLifecycle()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var selectedMealType by remember { mutableStateOf(MealType.LUNCH) }
    var portionMultiplier by remember { mutableDoubleStateOf(1.0) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, _, _ -> decoder.isMutableRequired = true }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
            } catch (_: Exception) {
                null
            }
            if (bmp != null) {
                capturedBitmap = bmp
                viewModel.analyzeFoodPhoto(bmp)
            }
        }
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
                title = "AI Food Scanner",
                subtitle = "Snap or pick a meal photo for nutrition estimates",
                onBack = {
                    viewModel.resetFoodScan()
                    onBack()
                }
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(ForgeCharcoal, MaterialTheme.shapes.medium)
            ) {
                val bmp = capturedBitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Captured food photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = {
                            capturedBitmap = null
                            viewModel.resetFoodScan()
                        },
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(Icons.Default.Refresh, "Retake photo", tint = ForgeWhite)
                    }
                } else if (hasCameraPermission) {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val providerFuture = ProcessCameraProvider.getInstance(ctx)
                            providerFuture.addListener({
                                try {
                                    val cameraProvider = providerFuture.get()
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val capture = ImageCapture.Builder().build()
                                    imageCapture = capture
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        capture
                                    )
                                } catch (_: Exception) {}
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = ForgeRed, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Camera Access Needed", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
                        Text(
                            "Grant camera permission or pick a meal photo from your gallery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeGrey
                        )
                        Spacer(Modifier.height(10.dp))
                        ForgePrimaryButton(
                            text = "Enable Camera",
                            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ForgePrimaryButton(
                    text = "Scan Photo",
                    icon = Icons.Default.Camera,
                    enabled = hasCameraPermission && imageCapture != null && scanState !is FoodScanUiState.Analyzing,
                    modifier = Modifier.weight(1f),
                    testTag = "capture_food_button",
                    onClick = {
                        val cap = imageCapture ?: return@ForgePrimaryButton
                        cap.takePicture(
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val buffer = image.planes[0].buffer
                                    val bytes = ByteArray(buffer.remaining())
                                    buffer.get(bytes)
                                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                    image.close()
                                    if (bitmap != null) {
                                        capturedBitmap = bitmap
                                        viewModel.analyzeFoodPhoto(bitmap)
                                    }
                                }

                                override fun onError(exception: ImageCaptureException) {
                                    viewModel.postMessage("Capture failed: ${exception.message}")
                                }
                            }
                        )
                    }
                )
                ForgeOutlinedButton(
                    text = "Gallery",
                    icon = Icons.Default.PhotoLibrary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            }
        }

        item {
            when (val state = scanState) {
                is FoodScanUiState.Idle -> {
                    ForgeCard {
                        Text("ESTIMATE NOTICE", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Visual analysis provides approximate macros. Adjust the portion slider before logging.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ForgeGrey
                        )
                    }
                }

                is FoodScanUiState.Analyzing -> {
                    ForgeCard(borderColor = ForgeRed) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                            CircularProgressIndicator(color = ForgeRed, modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("ANALYZING MEAL...", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
                                Text("Identifying visible items and portion sizes", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                            }
                        }
                    }
                }

                is FoodScanUiState.Error -> {
                    ForgeCard(containerColor = ForgeRedContainer, borderColor = ForgeWarningColor) {
                        Text("SCAN FAILED", style = MaterialTheme.typography.headlineSmall, color = ForgeWarningColor)
                        Spacer(Modifier.height(4.dp))
                        Text(state.message, style = MaterialTheme.typography.bodySmall, color = ForgeWhite)
                    }
                }

                is FoodScanUiState.Success -> {
                    val est = state.estimate
                    val cals = (est.totalCalories * portionMultiplier).toInt()
                    val p = est.totalProteinG * portionMultiplier
                    val c = est.totalCarbsG * portionMultiplier
                    val f = est.totalFatG * portionMultiplier
                    val fib = est.totalFibreG * portionMultiplier

                    ForgeCard(borderColor = ForgeRed) {
                        Text(est.mealSummary.uppercase(), style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            ForgeStatBadge("kcal", "$cals", ForgeRed, Modifier.weight(1f))
                            ForgeStatBadge("Protein", String.format(Locale.US, "%.0fg", p), ForgeWhite, Modifier.weight(1f))
                            ForgeStatBadge("Carbs", String.format(Locale.US, "%.0fg", c), ForgeWhite, Modifier.weight(1f))
                            ForgeStatBadge("Fat", String.format(Locale.US, "%.0fg", f), ForgeGrey, Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(10.dp))
                        est.items.forEach { item ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${item.name} (${item.portionDescription})", style = MaterialTheme.typography.bodySmall, color = ForgeWhite, modifier = Modifier.weight(1f))
                                Text("${item.calories} kcal", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("PORTION SCALE: ${String.format(Locale.US, "%.2f×", portionMultiplier)}", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                        Slider(
                            value = portionMultiplier.toFloat(),
                            onValueChange = { portionMultiplier = it.toDouble() },
                            valueRange = 0.25f..3.0f,
                            steps = 10,
                            colors = SliderDefaults.colors(thumbColor = ForgeRed, activeTrackColor = ForgeRed)
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            MealType.entries.forEach { mt ->
                                val sel = mt == selectedMealType
                                Surface(
                                    color = if (sel) ForgeRed else ForgeSurfaceElevated,
                                    shape = MaterialTheme.shapes.extraSmall,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clickable { selectedMealType = mt }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(mt.label.take(5).uppercase(), style = MaterialTheme.typography.labelSmall, color = ForgeWhite)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(est.confidenceNote, style = MaterialTheme.typography.labelSmall, color = ForgeWarningColor)
                        Spacer(Modifier.height(12.dp))
                        ForgePrimaryButton(
                            text = "Confirm & Log Meal",
                            icon = Icons.Default.Check,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "confirm_scanned_meal_button",
                            onClick = {
                                viewModel.logMeal(
                                    MealLogEntity(
                                        dateKey = ForgeFormatters.todayKey(),
                                        mealType = selectedMealType.label,
                                        foodName = est.mealSummary,
                                        portionDesc = String.format(Locale.US, "%.2f× AI estimate", portionMultiplier),
                                        portionMultiplier = portionMultiplier,
                                        calories = cals,
                                        proteinG = p,
                                        carbsG = c,
                                        fatG = f,
                                        fibreG = fib,
                                        sugarG = est.totalSugarG * portionMultiplier,
                                        sodiumMg = est.totalSodiumMg * portionMultiplier,
                                        source = "ai_scan"
                                    )
                                )
                                viewModel.resetFoodScan()
                                onBack()
                            }
                        )
                    }
                }
            }
        }
    }
}
