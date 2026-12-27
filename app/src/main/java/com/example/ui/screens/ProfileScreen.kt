package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.ActivityLevel
import com.example.domain.FitnessGoal
import com.example.domain.ForgeFormatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ForgeViewModel
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: ForgeViewModel,
    onOpenEnergyBalance: () -> Unit,
    onOpenStreaks: () -> Unit
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationPrefs.collectAsStateWithLifecycle()
    val localPrivacyOnly by viewModel.localPrivacyOnly.collectAsStateWithLifecycle()
    val exportJson by viewModel.exportJson.collectAsStateWithLifecycle()

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    var sex by remember(profile.sex) { mutableStateOf(profile.sex) }
    var heightText by remember(profile.heightCm) { mutableStateOf(String.format(Locale.US, "%.0f", profile.heightCm)) }
    var weightText by remember(profile.currentWeightKg) { mutableStateOf(String.format(Locale.US, "%.1f", profile.currentWeightKg)) }
    var targetWeightText by remember(profile.targetWeightKg) { mutableStateOf(String.format(Locale.US, "%.1f", profile.targetWeightKg)) }
    var waistText by remember(profile.waistCm) { mutableStateOf(String.format(Locale.US, "%.1f", profile.waistCm)) }
    var activityLevel by remember(profile.activityLevel) { mutableStateOf(ActivityLevel.fromKey(profile.activityLevel)) }
    var goal by remember(profile.fitnessGoal) { mutableStateOf(FitnessGoal.fromKey(profile.fitnessGoal)) }
    var useMetric by remember(profile.useMetric) { mutableStateOf(profile.useMetric) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* handled gracefully */ }

    val hasCamera = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    val hasLocation = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val hasNotif = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ForgeBlack)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ForgeTopBar(
                title = "Profile & Settings",
                subtitle = "Targets, reminders, units & data control"
            )
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(
                    title = "Athlete Profile",
                    actionLabel = "BMR/TDEE",
                    onActionClick = onOpenEnergyBalance
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("profile_name_input"))
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ageText, onValueChange = { ageText = it }, label = { Text("Age") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = heightText, onValueChange = { heightText = it }, label = { Text("Height (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Weight (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = targetWeightText, onValueChange = { targetWeightText = it }, label = { Text("Target (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = waistText, onValueChange = { waistText = it }, label = { Text("Waist (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Text("SEX", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Male", "Female", "Other").forEach { option ->
                        val sel = sex.equals(option, ignoreCase = true)
                        Surface(
                            color = if (sel) ForgeRed else ForgeSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { sex = option }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(option.uppercase(), style = MaterialTheme.typography.labelLarge, color = ForgeWhite)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("PREFERRED UNITS", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(true to "Metric (kg / km)", false to "Imperial (lb / mi)").forEach { (metric, label) ->
                        val sel = useMetric == metric
                        Surface(
                            color = if (sel) ForgeRed else ForgeSurfaceElevated,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, if (sel) ForgeRed else ForgeBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { useMetric = metric }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = ForgeWhite)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("ACTIVITY LEVEL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(4.dp))
                ActivityLevel.entries.forEach { lvl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { activityLevel = lvl },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = activityLevel == lvl, onClick = { activityLevel = lvl }, colors = RadioButtonDefaults.colors(selectedColor = ForgeRed))
                        Text(lvl.label, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("FITNESS GOAL", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Spacer(Modifier.height(4.dp))
                FitnessGoal.entries.forEach { g ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable { goal = g },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = goal == g, onClick = { goal = g }, colors = RadioButtonDefaults.colors(selectedColor = ForgeRed))
                        Text(g.label, style = MaterialTheme.typography.bodyMedium, color = ForgeWhite)
                    }
                }
                Spacer(Modifier.height(12.dp))
                ForgePrimaryButton(
                    text = "Save Profile",
                    icon = Icons.Default.Save,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_profile_button",
                    onClick = {
                        viewModel.saveProfile(
                            profile.copy(
                                name = name.trim().ifBlank { "Athlete" },
                                age = (ageText.toIntOrNull() ?: profile.age).coerceIn(13, 100),
                                sex = sex,
                                heightCm = (heightText.toDoubleOrNull() ?: profile.heightCm).coerceIn(100.0, 250.0),
                                currentWeightKg = (weightText.toDoubleOrNull() ?: profile.currentWeightKg).coerceIn(30.0, 250.0),
                                targetWeightKg = (targetWeightText.toDoubleOrNull() ?: profile.targetWeightKg).coerceIn(30.0, 250.0),
                                waistCm = (waistText.toDoubleOrNull() ?: profile.waistCm).coerceIn(40.0, 200.0),
                                activityLevel = activityLevel.key,
                                fitnessGoal = goal.key,
                                useMetric = useMetric,
                                profileConfigured = true
                            )
                        )
                    }
                )
            }
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenStreaks) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocalFireDepartment, null, tint = ForgeRed)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("STREAK RULES & ACHIEVEMENTS", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                            Text("Define completed day & rest day protection", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, null, tint = ForgeGrey)
                }
            }
        }

        item {
            ForgeSectionHeader(title = "Notifications & Reminders", subtitle = "Scheduled locally with WorkManager")
        }

        items(notifications, key = { it.key }) { pref ->
            ForgeCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pref.title, style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                        Text("${pref.description} · ${String.format(Locale.US, "%02d:%02d", pref.hour, pref.minute)}", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                    }
                    Switch(
                        checked = pref.enabled,
                        onCheckedChange = { checked ->
                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotif) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            viewModel.updateNotificationPref(context, pref.copy(enabled = checked))
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = ForgeWhite, checkedTrackColor = ForgeRed)
                    )
                }
            }
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(title = "Privacy & Permissions")
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Offline-First Local Storage", style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
                        Text("All logs stay inside local Room database on device", style = MaterialTheme.typography.bodySmall, color = ForgeGrey)
                    }
                    Switch(
                        checked = localPrivacyOnly,
                        onCheckedChange = { viewModel.setLocalPrivacyOnly(it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = ForgeWhite, checkedTrackColor = ForgeRed)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Location GPS: ${if (hasLocation) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall, color = if (hasLocation) ForgeSuccessColor else ForgeGrey)
                Text("Camera (Scanner): ${if (hasCamera) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall, color = if (hasCamera) ForgeSuccessColor else ForgeGrey)
                Text("Notifications: ${if (hasNotif) "Granted" else "Not granted"}", style = MaterialTheme.typography.bodySmall, color = if (hasNotif) ForgeSuccessColor else ForgeGrey)
                Spacer(Modifier.height(10.dp))
                ForgeOutlinedButton(
                    text = "Open App Permissions",
                    icon = Icons.Default.Security,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                )
            }
        }

        item {
            ForgeCard(modifier = Modifier.fillMaxWidth()) {
                ForgeSectionHeader(title = "Data Export & Reset")
                Spacer(Modifier.height(10.dp))
                ForgePrimaryButton(
                    text = "Export Backup (JSON)",
                    icon = Icons.Default.Download,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.generateExportBackup() }
                )
                Spacer(Modifier.height(10.dp))
                ForgeOutlinedButton(
                    text = "Reset All Progress",
                    icon = Icons.Default.DeleteForever,
                    borderColor = ForgeRed,
                    contentColor = ForgeRedBright,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showResetConfirm = true }
                )
            }
        }
    }

    exportJson?.let { json ->
        AlertDialog(
            onDismissRequest = { viewModel.clearExportPreview() },
            containerColor = ForgeCharcoal,
            title = { Text("FORGE BACKUP JSON", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Text(
                    text = json.take(1200) + if (json.length > 1200) "\n..." else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeGrey
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val share = Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_SUBJECT, "FORGE Backup ${ForgeFormatters.todayKey()}")
                        putExtra(Intent.EXTRA_TEXT, json)
                    }
                    context.startActivity(Intent.createChooser(share, "Share FORGE Backup"))
                    viewModel.clearExportPreview()
                }) { Text("SHARE", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.clearExportPreview() }) { Text("CLOSE", color = ForgeGrey) }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ForgeCharcoal,
            title = { Text("RESET ALL PROGRESS?", style = MaterialTheme.typography.headlineSmall, color = ForgeRedBright) },
            text = { Text("This deletes all recorded workouts, meal logs, fasting history, water entries, body measurements, and resets tasks and achievements.", style = MaterialTheme.typography.bodySmall, color = ForgeGrey) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetAllProgress()
                    showResetConfirm = false
                }) { Text("RESET", color = ForgeRedBright, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("CANCEL", color = ForgeGrey) }
            }
        )
    }
}
