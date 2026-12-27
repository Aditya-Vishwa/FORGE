package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.WaterLogEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HydrationCard(
    waterMl: Int,
    targetMl: Int,
    quickAmountsMl: List<Int>,
    logs: List<WaterLogEntity>,
    onAddWater: (Int) -> Unit,
    onUndoLast: () -> Unit,
    onDeleteLog: (WaterLogEntity) -> Unit,
    onResetToday: () -> Unit,
    onSaveSettings: (targetMl: Int, p1: Int, p2: Int, p3: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var showCustomizeDialog by remember { mutableStateOf(false) }
    var showCustomAddDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    val safeTarget = targetMl.coerceAtLeast(1)
    val pct = ((waterMl * 100) / safeTarget).coerceAtMost(999)
    val presets = listOf(
        quickAmountsMl.getOrElse(0) { 150 },
        quickAmountsMl.getOrElse(1) { 250 },
        quickAmountsMl.getOrElse(2) { 500 }
    )
    val latestLog = logs.firstOrNull()
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.US) }

    ForgeCard(modifier = modifier.fillMaxWidth()) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.WaterDrop,
                    contentDescription = null,
                    tint = ForgeWaterColor,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text("HYDRATION", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite)
                    Text(
                        text = String.format(Locale.US, "%,d / %,d ml", waterMl, targetMl),
                        style = MaterialTheme.typography.labelMedium,
                        color = ForgeWaterColor
                    )
                }
            }
            IconButton(
                onClick = { showCustomizeDialog = true },
                modifier = Modifier.testTag("hydration_customize_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = "Customize hydration target and quick-add buttons",
                    tint = ForgeGrey
                )
            }
        }

        Spacer(Modifier.height(10.dp))
        ForgeProgressBar(
            label = "Water Target",
            valueText = "$pct%",
            progress = (waterMl.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f),
            color = ForgeWaterColor
        )

        Spacer(Modifier.height(12.dp))

        // Full-width, evenly spaced quick-add buttons (never clipped on narrow screens)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEachIndexed { idx, amount ->
                Surface(
                    color = ForgeSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (idx == 2) ForgeWaterColor else ForgeBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddWater(amount)
                        }
                        .testTag("hydration_add_preset_$idx")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                        Text(
                            text = "+$amount",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (idx == 2) ForgeWaterColor else ForgeWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
            Surface(
                color = ForgeSurfaceElevated,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ForgeRed.copy(alpha = 0.7f)),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clickable { showCustomAddDialog = true }
                    .testTag("hydration_add_custom_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add custom water amount",
                        tint = ForgeRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "ML",
                        style = MaterialTheme.typography.labelMedium,
                        color = ForgeRed,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }

        // Rollback / Undo & History row
        if (logs.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = ForgeRedContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ForgeDarkRed),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onUndoLast()
                        }
                        .testTag("hydration_undo_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Undo last water entry",
                            tint = ForgeRedBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (latestLog != null) "UNDO (${latestLog.amountMl} ml)" else "UNDO",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    color = ForgeSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ForgeBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clickable { showHistory = !showHistory }
                        .testTag("hydration_history_toggle")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Text(
                            text = "LOG (${logs.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeGrey,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = if (showHistory) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Toggle today's water log",
                            tint = ForgeGrey,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.testTag("hydration_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Reset today's water",
                        tint = ForgeGreyDim
                    )
                }
            }

            AnimatedVisibility(visible = showHistory) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HorizontalDivider(color = ForgeBorder)
                    Spacer(Modifier.height(4.dp))
                    logs.take(15).forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = ForgeWaterColor.copy(alpha = 0.85f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "+${entry.amountMl} ml",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForgeWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = timeFmt.format(Date(entry.timestampMs)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForgeGrey
                                )
                            }
                            IconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onDeleteLog(entry)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove ${entry.amountMl} ml entry",
                                    tint = ForgeGreyDim,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (logs.size > 15) {
                        Text(
                            text = "Showing latest 15 of ${logs.size} entries",
                            style = MaterialTheme.typography.labelSmall,
                            color = ForgeGreyDim
                        )
                    }
                }
            }
        }
    }

    if (showCustomAddDialog) {
        AddCustomWaterDialog(
            onDismiss = { showCustomAddDialog = false },
            onAdd = { ml ->
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onAddWater(ml)
                showCustomAddDialog = false
            }
        )
    }

    if (showCustomizeDialog) {
        HydrationCustomizeDialog(
            currentTargetMl = targetMl,
            currentPresets = presets,
            onDismiss = { showCustomizeDialog = false },
            onSave = { newTarget, p1, p2, p3 ->
                onSaveSettings(newTarget, p1, p2, p3)
                showCustomizeDialog = false
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = ForgeCharcoal,
            title = { Text("RESET HYDRATION?", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
            text = {
                Text(
                    "Remove all ${logs.size} water entries (%,d ml) logged today?".format(Locale.US, waterMl),
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onResetToday()
                    showResetConfirm = false
                    showHistory = false
                }) { Text("RESET", color = ForgeRed, style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("CANCEL", color = ForgeGrey) }
            }
        )
    }
}

@Composable
private fun AddCustomWaterDialog(
    onDismiss: () -> Unit,
    onAdd: (Int) -> Unit
) {
    var input by remember { mutableStateOf("350") }
    val parsed = input.toIntOrNull()?.coerceIn(1, 5000)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("ADD CUSTOM WATER", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { if (it.length <= 4) input = it.filter(Char::isDigit) },
                    label = { Text("Amount (ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(100, 200, 330, 400, 600, 750, 1000).forEach { ml ->
                        Surface(
                            color = if (parsed == ml) ForgeWaterColor.copy(alpha = 0.22f) else ForgeSurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (parsed == ml) ForgeWaterColor else ForgeBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { input = ml.toString() }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                Text("$ml", style = MaterialTheme.typography.labelMedium, color = ForgeWhite)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = parsed != null && parsed > 0,
                onClick = { parsed?.let(onAdd) }
            ) {
                Text("ADD ${parsed ?: 0} ML", color = ForgeWaterColor, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) }
        }
    )
}

@Composable
private fun HydrationCustomizeDialog(
    currentTargetMl: Int,
    currentPresets: List<Int>,
    onDismiss: () -> Unit,
    onSave: (targetMl: Int, p1: Int, p2: Int, p3: Int) -> Unit
) {
    var targetText by remember { mutableStateOf(currentTargetMl.toString()) }
    var p1Text by remember { mutableStateOf(currentPresets.getOrElse(0) { 150 }.toString()) }
    var p2Text by remember { mutableStateOf(currentPresets.getOrElse(1) { 250 }.toString()) }
    var p3Text by remember { mutableStateOf(currentPresets.getOrElse(2) { 500 }.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ForgeCharcoal,
        title = { Text("CUSTOMIZE HYDRATION", style = MaterialTheme.typography.headlineSmall, color = ForgeWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Daily Target (ml)", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { if (it.length <= 5) targetText = it.filter(Char::isDigit) },
                    label = { Text("Target (500 – 10,000 ml)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(2000, 2500, 3000, 3500, 4000, 5000).forEach { ml ->
                        val sel = targetText.toIntOrNull() == ml
                        Surface(
                            color = if (sel) ForgeWaterColor.copy(alpha = 0.22f) else ForgeSurfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (sel) ForgeWaterColor else ForgeBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { targetText = ml.toString() }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                Text("${ml / 1000.0}L", style = MaterialTheme.typography.labelSmall, color = ForgeWhite)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text("Quick-Add Buttons (ml)", style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = p1Text,
                        onValueChange = { if (it.length <= 4) p1Text = it.filter(Char::isDigit) },
                        label = { Text("Btn 1") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = p2Text,
                        onValueChange = { if (it.length <= 4) p2Text = it.filter(Char::isDigit) },
                        label = { Text("Btn 2") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = p3Text,
                        onValueChange = { if (it.length <= 4) p3Text = it.filter(Char::isDigit) },
                        label = { Text("Btn 3") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val target = (targetText.toIntOrNull() ?: currentTargetMl).coerceIn(500, 10000)
                val p1 = (p1Text.toIntOrNull() ?: 150).coerceIn(50, 3000)
                val p2 = (p2Text.toIntOrNull() ?: 250).coerceIn(50, 3000)
                val p3 = (p3Text.toIntOrNull() ?: 500).coerceIn(50, 3000)
                onSave(target, p1, p2, p3)
            }) {
                Text("SAVE", color = ForgeRed, style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("CANCEL", color = ForgeGrey) }
        }
    )
}
