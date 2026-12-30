package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.OvalShape
import android.net.Uri
import android.view.MotionEvent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.domain.ForgeFormatters
import com.example.domain.RoutePoint
import com.example.domain.TrainingMode
import com.example.ui.theme.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File
import java.util.Locale

private const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"

enum class ForgeMapLayer(val label: String) {
    DARK("DARK"),
    STREET("STREET"),
    TERRAIN("TERRAIN"),
    SHAPE("SHAPE")
}

private fun createForgeDarkTileFilter(): ColorMatrixColorFilter {
    // High-contrast inverted charcoal matrix tailored to Forge's black & red UI
    val matrix = floatArrayOf(
        -0.88f,  0.00f,  0.00f, 0f, 232f,
         0.00f, -0.88f,  0.00f, 0f, 232f,
         0.00f,  0.00f, -0.84f, 0f, 224f,
         0.00f,  0.00f,  0.00f, 1f,   0f
    )
    return ColorMatrixColorFilter(ColorMatrix(matrix))
}

private fun createRingedDotDrawable(context: Context, fillColor: Int, ringColor: Int, sizeDp: Int): android.graphics.drawable.Drawable {
    val d = context.resources.displayMetrics.density
    val px = (sizeDp * d).toInt().coerceAtLeast(16)
    val ring = ShapeDrawable(OvalShape()).apply {
        intrinsicWidth = px
        intrinsicHeight = px
        paint.color = ringColor
        paint.isAntiAlias = true
    }
    val innerPx = (px * 0.62f).toInt().coerceAtLeast(10)
    val inner = ShapeDrawable(OvalShape()).apply {
        intrinsicWidth = innerPx
        intrinsicHeight = innerPx
        paint.color = fillColor
        paint.isAntiAlias = true
    }
    return android.graphics.drawable.LayerDrawable(arrayOf(ring, inner)).apply {
        val inset = (px - innerPx) / 2
        setLayerInset(1, inset, inset, inset, inset)
    }
}

fun openRouteInGoogleMaps(
    context: Context,
    mode: TrainingMode,
    points: List<RoutePoint>,
    currentLocation: GeoPoint? = null
) {
    val travelMode = when (mode) {
        TrainingMode.CYCLING -> "bicycling"
        else -> "walking"
    }

    val uri: Uri = when {
        points.size >= 2 -> {
            val sampled = sampleRoutePoints(points, maxTotalPoints = 10)
            val origin = sampled.first()
            val destination = sampled.last()
            val waypoints = if (sampled.size > 2) {
                sampled.subList(1, sampled.lastIndex)
            } else {
                emptyList()
            }
            val builder = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
                .appendQueryParameter("api", "1")
                .appendQueryParameter("origin", "${origin.lat},${origin.lng}")
                .appendQueryParameter("destination", "${destination.lat},${destination.lng}")
                .appendQueryParameter("travelmode", travelMode)
            if (waypoints.isNotEmpty()) {
                builder.appendQueryParameter("waypoints", waypoints.joinToString("|") { "${it.lat},${it.lng}" })
            }
            builder.build()
        }
        points.size == 1 -> {
            val p = points.first()
            Uri.parse("geo:${p.lat},${p.lng}?q=${p.lat},${p.lng}(Forge+${Uri.encode(mode.label)})&z=17")
        }
        currentLocation != null -> {
            Uri.parse(
                "geo:${currentLocation.latitude},${currentLocation.longitude}" +
                    "?q=${currentLocation.latitude},${currentLocation.longitude}(Forge+${Uri.encode(mode.label)})&z=17"
            )
        }
        else -> {
            val launch = context.packageManager.getLaunchIntentForPackage(GOOGLE_MAPS_PACKAGE)
            if (launch != null) {
                runCatching { context.startActivity(launch) }
                    .onSuccess { return }
            }
            Uri.parse("geo:0,0?q=")
        }
    }

    val mapsIntent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage(GOOGLE_MAPS_PACKAGE)
    }
    try {
        context.startActivity(mapsIntent)
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Google Maps is not installed on this device.", Toast.LENGTH_SHORT).show()
        }
    }
}

private fun sampleRoutePoints(points: List<RoutePoint>, maxTotalPoints: Int): List<RoutePoint> {
    if (points.size <= maxTotalPoints) return points
    val result = mutableListOf<RoutePoint>()
    result.add(points.first())
    val step = (points.size - 1).toDouble() / (maxTotalPoints - 1).toDouble()
    for (i in 1 until maxTotalPoints - 1) {
        result.add(points[(i * step).toInt().coerceIn(1, points.lastIndex - 1)])
    }
    result.add(points.last())
    return result
}

fun ensureOsmConfigured(context: Context) {
    val cfg = Configuration.getInstance()
    val ua = cfg.userAgentValue
    if (ua.isNullOrBlank() || ua.equals("osmdroid", ignoreCase = true)) {
        cfg.userAgentValue = "Forge/${com.example.BuildConfig.VERSION_NAME} (${context.packageName})"
    }
    val basePath = File(context.cacheDir, "osmdroid")
    val tileCache = File(basePath, "tiles")
    if (!tileCache.exists()) tileCache.mkdirs()
    cfg.osmdroidBasePath = basePath
    cfg.osmdroidTileCache = tileCache
}

@Composable
fun ForgeLiveRouteMap(
    points: List<RoutePoint>,
    currentLocation: GeoPoint?,
    isActive: Boolean,
    mode: TrainingMode,
    modifier: Modifier = Modifier,
    heightDp: Int = 260,
    isSavedRoute: Boolean = false,
    allowExpand: Boolean = true,
    onExpand: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var selectedLayer by remember {
        mutableStateOf(if (mode == TrainingMode.HIKING) ForgeMapLayer.TERRAIN else ForgeMapLayer.DARK)
    }
    var internalExpanded by remember { mutableStateOf(false) }

    val handleExpand: () -> Unit = {
        if (onExpand != null) onExpand() else internalExpanded = true
    }

    val shape = MaterialTheme.shapes.medium

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(shape)
            .background(ForgeBlack)
            .testTag("live_route_map")
    ) {
        if (selectedLayer == ForgeMapLayer.SHAPE) {
            ForgeRouteMapCanvas(
                points = points,
                isActive = isActive,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            OsmRouteMapView(
                points = points,
                currentLocation = currentLocation,
                isActive = isActive,
                mode = mode,
                layer = selectedLayer,
                isSavedRoute = isSavedRoute,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top-left layer selector: DARK / STREET / TERRAIN / SHAPE
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ForgeMapLayer.entries.forEach { layer ->
                MapLayerChip(
                    label = layer.label,
                    selected = selectedLayer == layer,
                    onClick = { selectedLayer = layer }
                )
            }
        }

        // Top-right expand button
        if (allowExpand) {
            Surface(
                color = ForgeBlack.copy(alpha = 0.85f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ForgeBorder),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clickable(onClick = handleExpand)
                    .testTag("expand_map_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.OpenInFull,
                        contentDescription = "Expand map",
                        tint = ForgeWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Bottom-right direct Open in Google Maps app button (no API key required)
        Surface(
            color = ForgeBlack.copy(alpha = 0.90f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, ForgeRed),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .heightIn(min = 48.dp)
                .clickable { openRouteInGoogleMaps(context, mode, points, currentLocation) }
                .testTag("open_google_maps_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInNew,
                    contentDescription = "Open in Google Maps",
                    tint = ForgeRed,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "GOOGLE MAPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = ForgeWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (internalExpanded) {
        ForgeFullscreenRouteMapDialog(
            title = if (isSavedRoute) "${mode.label} Route" else "Live ${mode.label} Map",
            points = points,
            currentLocation = currentLocation,
            isActive = isActive,
            mode = mode,
            distanceMeters = null,
            useMetric = true,
            isSavedRoute = isSavedRoute,
            onDismiss = { internalExpanded = false }
        )
    }
}

@Composable
private fun OsmRouteMapView(
    points: List<RoutePoint>,
    currentLocation: GeoPoint?,
    isActive: Boolean,
    mode: TrainingMode,
    layer: ForgeMapLayer,
    isSavedRoute: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val darkFilter = remember { createForgeDarkTileFilter() }

    val startIcon = remember(context) {
        createRingedDotDrawable(context, AndroidColor.parseColor("#22C55E"), AndroidColor.WHITE, 16)
    }
    val liveIcon = remember(context) {
        createRingedDotDrawable(context, AndroidColor.parseColor("#E50914"), AndroidColor.WHITE, 18)
    }

    var followUser by remember { mutableStateOf(!isSavedRoute) }
    var didInitialCenter by remember { mutableStateOf(false) }

    val mapView = remember(context) {
        ensureOsmConfigured(context)
        MapView(context).apply {
            setMultiTouchControls(true)
            isTilesScaledToDpi = true
            minZoomLevel = 3.0
            maxZoomLevel = 21.0
            controller.setZoom(18.0)
            val initPoint = points.lastOrNull()?.let { GeoPoint(it.lat, it.lng) }
                ?: currentLocation
                ?: GeoPoint(20.5937, 78.9629)
            controller.setCenter(initPoint)
            setOnTouchListener { _, event ->
                if (event.action == MotionEvent.ACTION_MOVE) {
                    followUser = false
                }
                false
            }
        }
    }

    val glowLine = remember(mapView) {
        Polyline(mapView).apply {
            outlinePaint.color = AndroidColor.argb(90, 229, 9, 20)
            outlinePaint.strokeWidth = 22f
            outlinePaint.strokeCap = Paint.Cap.ROUND
            outlinePaint.strokeJoin = Paint.Join.ROUND
            outlinePaint.isAntiAlias = true
        }
    }
    val mainLine = remember(mapView) {
        Polyline(mapView).apply {
            outlinePaint.color = AndroidColor.parseColor("#E50914")
            outlinePaint.strokeWidth = 9f
            outlinePaint.strokeCap = Paint.Cap.ROUND
            outlinePaint.strokeJoin = Paint.Join.ROUND
            outlinePaint.isAntiAlias = true
        }
    }
    val startMarker = remember(mapView) {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = startIcon
            title = "Start"
        }
    }
    val currentMarker = remember(mapView) {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            icon = liveIcon
            title = if (isSavedRoute) "Finish" else "Current Position"
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { mapView },
            update = { mv ->
                // Apply tile layer & dark filter
                when (layer) {
                    ForgeMapLayer.DARK -> {
                        if (mv.tileProvider.tileSource != TileSourceFactory.MAPNIK) {
                            mv.setTileSource(TileSourceFactory.MAPNIK)
                        }
                        mv.overlayManager.tilesOverlay.setColorFilter(darkFilter)
                        mv.overlayManager.tilesOverlay.loadingBackgroundColor = AndroidColor.BLACK
                        mv.overlayManager.tilesOverlay.loadingLineColor = AndroidColor.parseColor("#2A2A2A")
                    }
                    ForgeMapLayer.STREET -> {
                        if (mv.tileProvider.tileSource != TileSourceFactory.MAPNIK) {
                            mv.setTileSource(TileSourceFactory.MAPNIK)
                        }
                        mv.overlayManager.tilesOverlay.setColorFilter(null)
                    }
                    ForgeMapLayer.TERRAIN -> {
                        if (mv.tileProvider.tileSource != TileSourceFactory.OpenTopo) {
                            mv.setTileSource(TileSourceFactory.OpenTopo)
                        }
                        mv.overlayManager.tilesOverlay.setColorFilter(null)
                    }
                    ForgeMapLayer.SHAPE -> Unit
                }

                // Refresh route overlays cleanly
                mv.overlays.clear()
                val geoPoints = points.map { GeoPoint(it.lat, it.lng) }
                if (geoPoints.size >= 2) {
                    glowLine.setPoints(geoPoints)
                    mainLine.setPoints(geoPoints)
                    mv.overlays.add(glowLine)
                    mv.overlays.add(mainLine)
                }

                geoPoints.firstOrNull()?.let { start ->
                    startMarker.position = start
                    mv.overlays.add(startMarker)
                }

                val livePos = geoPoints.lastOrNull() ?: currentLocation
                if (livePos != null && (geoPoints.size >= 2 || geoPoints.isEmpty())) {
                    currentMarker.position = livePos
                    currentMarker.title = if (isActive && !isSavedRoute) "Live (${mode.label})" else "Finish"
                    mv.overlays.add(currentMarker)
                }

                // Camera behavior: fit saved route once, or smoothly follow active run/walk/hike
                if (isSavedRoute && geoPoints.size >= 2 && !didInitialCenter) {
                    didInitialCenter = true
                    mv.post {
                        runCatching {
                            val box = BoundingBox.fromGeoPointsSafe(geoPoints).increaseByScale(1.35f)
                            mv.zoomToBoundingBox(box, false, 64)
                        }
                    }
                } else if (followUser && livePos != null) {
                    if (!didInitialCenter) {
                        didInitialCenter = true
                        mv.controller.setZoom(18.0)
                        mv.controller.setCenter(livePos)
                    } else if (geoPoints.isNotEmpty()) {
                        mv.controller.animateTo(livePos)
                    }
                }

                mv.invalidate()
            }
        )

        // Bottom-left Follow & Fit controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!isSavedRoute) {
                Surface(
                    color = if (followUser) ForgeRed.copy(alpha = 0.92f) else ForgeBlack.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (followUser) ForgeRed else ForgeBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clickable {
                            followUser = true
                            val target = points.lastOrNull()?.let { GeoPoint(it.lat, it.lng) } ?: currentLocation
                            if (target != null) {
                                mapView.controller.setZoom(maxOf(mapView.zoomLevelDouble, 18.0))
                                mapView.controller.animateTo(target)
                            }
                        }
                        .testTag("recenter_map_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Follow live location",
                            tint = ForgeWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (points.size >= 2) {
                Surface(
                    color = ForgeBlack.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ForgeBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clickable {
                            followUser = false
                            val geoPoints = points.map { GeoPoint(it.lat, it.lng) }
                            runCatching {
                                val box = BoundingBox.fromGeoPointsSafe(geoPoints).increaseByScale(1.35f)
                                mapView.zoomToBoundingBox(box, true, 64)
                            }
                        }
                        .testTag("fit_route_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.FitScreen,
                            contentDescription = "Fit full route",
                            tint = ForgeWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapLayerChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) ForgeRed else ForgeBlack.copy(alpha = 0.82f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, if (selected) ForgeRed else ForgeBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(34.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = ForgeWhite,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
fun ForgeFullscreenRouteMapDialog(
    title: String,
    points: List<RoutePoint>,
    currentLocation: GeoPoint?,
    isActive: Boolean,
    mode: TrainingMode,
    distanceMeters: Double?,
    useMetric: Boolean,
    isSavedRoute: Boolean = false,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ForgeBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title.uppercase(Locale.US),
                        style = MaterialTheme.typography.headlineSmall,
                        color = ForgeWhite
                    )
                    val subtitle = buildString {
                        if (distanceMeters != null && distanceMeters > 0) {
                            append(ForgeFormatters.formatDistance(distanceMeters, useMetric))
                            append(" · ")
                        }
                        append("${points.size} GPS pts · No API key required")
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = ForgeGrey
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_fullscreen_map_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Close map", tint = ForgeWhite)
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
            ) {
                ForgeLiveRouteMap(
                    points = points,
                    currentLocation = currentLocation,
                    isActive = isActive,
                    mode = mode,
                    heightDp = 900,
                    isSavedRoute = isSavedRoute,
                    allowExpand = false,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ForgePrimaryButton(
                    text = "Open in Google Maps",
                    icon = Icons.Default.OpenInNew,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { openRouteInGoogleMaps(context, mode, points, currentLocation) }
                )
            }
        }
    }
}
