package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.example.domain.RoutePoint
import com.example.ui.theme.*
import kotlin.math.abs

data class ChartPoint(
    val label: String,
    val value: Float
)

@Composable
fun ForgeInteractiveLineChart(
    title: String,
    unit: String,
    points: List<ChartPoint>,
    accentColor: Color = ForgeRed,
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(points) { mutableStateOf<Int?>(null) }

    ForgeCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title.uppercase(), style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
            val displayPoint = selectedIdx?.let { points.getOrNull(it) } ?: points.lastOrNull()
            if (displayPoint != null) {
                Text(
                    text = "${displayPoint.label}: ${String.format(java.util.Locale.US, "%.1f", displayPoint.value)} $unit",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        if (points.size < 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Log at least 2 entries to plot trend",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
            }
        } else {
            val minVal = points.minOf { it.value }
            val maxVal = points.maxOf { it.value }
            val range = (maxVal - minVal).takeIf { it > 0.001f } ?: 1f

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .pointerInput(points) {
                        detectTapGestures { offset ->
                            val stepX = size.width.toFloat() / (points.size - 1).coerceAtLeast(1)
                            val idx = (offset.x / stepX).toInt().coerceIn(0, points.lastIndex)
                            selectedIdx = idx
                        }
                    }
            ) {
                val padTop = 12f
                val padBottom = 16f
                val chartH = size.height - padTop - padBottom
                val stepX = size.width / (points.size - 1).coerceAtLeast(1)

                // Horizontal grid lines
                for (i in 0..3) {
                    val y = padTop + (chartH / 3f) * i
                    drawLine(
                        color = ForgeBorder,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                val path = Path()
                val fillPath = Path()
                points.forEachIndexed { i, pt ->
                    val x = i * stepX
                    val y = padTop + chartH * (1f - (pt.value - minVal) / range)
                    if (i == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, size.height - padBottom)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                }
                fillPath.lineTo(size.width, size.height - padBottom)
                fillPath.close()

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        listOf(accentColor.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
                drawPath(
                    path = path,
                    color = accentColor,
                    style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                points.forEachIndexed { i, pt ->
                    val x = i * stepX
                    val y = padTop + chartH * (1f - (pt.value - minVal) / range)
                    val isSel = selectedIdx == i || (selectedIdx == null && i == points.lastIndex)
                    drawCircle(
                        color = if (isSel) ForgeWhite else accentColor,
                        radius = if (isSel) 7f else 4f,
                        center = Offset(x, y)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = ForgeGreyDim)
                Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = ForgeGreyDim)
            }
        }
    }
}

@Composable
fun ForgeInteractiveBarChart(
    title: String,
    unit: String,
    points: List<ChartPoint>,
    accentColor: Color = ForgeRed,
    modifier: Modifier = Modifier
) {
    var selectedIdx by remember(points) { mutableStateOf<Int?>(null) }

    ForgeCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title.uppercase(), style = MaterialTheme.typography.titleSmall, color = ForgeWhite)
            val sel = selectedIdx?.let { points.getOrNull(it) } ?: points.lastOrNull()
            if (sel != null) {
                Text(
                    text = "${sel.label}: ${sel.value.toInt()} $unit",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        val maxVal = (points.maxOfOrNull { it.value } ?: 1f).coerceAtLeast(1f)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        if (points.isNotEmpty()) {
                            val slotW = size.width.toFloat() / points.size
                            selectedIdx = (offset.x / slotW).toInt().coerceIn(0, points.lastIndex)
                        }
                    }
                }
        ) {
            if (points.isEmpty()) return@Canvas
            val slotW = size.width / points.size
            val barW = (slotW * 0.56f).coerceAtLeast(6f)
            points.forEachIndexed { i, pt ->
                val ratio = (pt.value / maxVal).coerceIn(0f, 1f)
                val barH = (size.height - 8f) * ratio
                val x = i * slotW + (slotW - barW) / 2f
                val y = size.height - barH
                val color = when {
                    selectedIdx == i -> ForgeWhite
                    pt.value > 0f -> accentColor
                    else -> ForgeSurfaceHigh
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, if (pt.value > 0f) y else size.height - 6f),
                    size = Size(barW, if (pt.value > 0f) barH else 6f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        if (points.size <= 10) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                points.forEach {
                    Text(it.label, style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(points.first().label, style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
                Text(points.last().label, style = MaterialTheme.typography.labelSmall, color = ForgeGrey)
            }
        }
    }
}

@Composable
fun ForgeRouteMapCanvas(
    points: List<RoutePoint>,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val scaleLabel = remember(points) {
        if (points.size < 2) null
        else {
            val avgLatRad = Math.toRadians(points.map { it.lat }.average())
            val metersPerDegLat = 111_320.0
            val metersPerDegLng = metersPerDegLat * kotlin.math.cos(avgLatRad)
            val widthM = (points.maxOf { it.lng } - points.minOf { it.lng }) * metersPerDegLng
            val heightM = (points.maxOf { it.lat } - points.minOf { it.lat }) * metersPerDegLat
            val spanM = maxOf(widthM, heightM, 10.0)
            String.format(java.util.Locale.US, "%.0f × %.0f m field", widthM.coerceAtLeast(0.0), heightM.coerceAtLeast(0.0))
                .takeIf { spanM > 0 }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .background(Color(0xFF0A0A0A), shape = MaterialTheme.shapes.medium)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle tactical meter grid
            val gridSpacing = 48f
            var gx = gridSpacing
            while (gx < size.width) {
                drawLine(Color(0xFF1A1A1A), Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridSpacing
            }
            var gy = gridSpacing
            while (gy < size.height) {
                drawLine(Color(0xFF1A1A1A), Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridSpacing
            }

            if (points.size < 2) return@Canvas

            val avgLatRad = Math.toRadians(points.map { it.lat }.average())
            val metersPerDegLat = 111_320.0
            val metersPerDegLng = (metersPerDegLat * kotlin.math.cos(avgLatRad)).coerceAtLeast(1.0)

            val minLat = points.minOf { it.lat }
            val minLng = points.minOf { it.lng }
            val widthM = ((points.maxOf { it.lng } - minLng) * metersPerDegLng).coerceAtLeast(1.0)
            val heightM = ((points.maxOf { it.lat } - minLat) * metersPerDegLat).coerceAtLeast(1.0)

            val pad = 42f
            val drawW = (size.width - pad * 2).coerceAtLeast(1f)
            val drawH = (size.height - pad * 2).coerceAtLeast(1f)
            // Uniform scale keeps rectangular fields, half laps, and crosses true to shape
            val scale = minOf(drawW / widthM.toFloat(), drawH / heightM.toFloat())
            val contentW = widthM.toFloat() * scale
            val contentH = heightM.toFloat() * scale
            val offsetX = (size.width - contentW) / 2f
            val offsetY = (size.height - contentH) / 2f

            val routePath = Path()
            var startPt = Offset.Zero
            var endPt = Offset.Zero

            points.forEachIndexed { idx, p ->
                val xm = ((p.lng - minLng) * metersPerDegLng).toFloat()
                val ym = ((p.lat - minLat) * metersPerDegLat).toFloat()
                val x = offsetX + xm * scale
                val y = offsetY + (contentH - ym * scale)
                if (idx == 0) {
                    routePath.moveTo(x, y)
                    startPt = Offset(x, y)
                } else {
                    routePath.lineTo(x, y)
                }
                endPt = Offset(x, y)
            }

            // Outer glow + sharp route line
            drawPath(
                path = routePath,
                color = ForgeRed.copy(alpha = 0.25f),
                style = Stroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = routePath,
                color = ForgeRed,
                style = Stroke(width = 5.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            // Start marker (emerald green ring with white core)
            drawCircle(color = ForgeSuccessColor, radius = 9f, center = startPt)
            drawCircle(color = ForgeWhite, radius = 4f, center = startPt)
            // Current / Finish marker (red ring with white core)
            drawCircle(color = ForgeRedBright.copy(alpha = 0.35f), radius = 16f, center = endPt)
            drawCircle(color = ForgeRedBright, radius = 9f, center = endPt)
            drawCircle(color = ForgeWhite, radius = 4f, center = endPt)
        }

        if (scaleLabel != null) {
            Text(
                text = scaleLabel,
                style = MaterialTheme.typography.labelSmall,
                color = ForgeGrey,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }

        if (points.size < 2) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isActive) "RECORDING GPS PATH" else "TRUE-SCALE SHAPE TRACE",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForgeWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isActive) "Move outdoors to trace your field or lap" else "Rectangles, half laps & crosses render to scale",
                    style = MaterialTheme.typography.bodySmall,
                    color = ForgeGrey
                )
            }
        }
    }
}

