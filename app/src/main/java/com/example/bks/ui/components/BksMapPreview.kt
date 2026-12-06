package com.example.bks.ui.components

import android.annotation.SuppressLint
import android.view.MotionEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.bks.location.BksGeoService
import com.example.bks.location.BksLatLng
import com.example.bks.models.BksAddress
import com.example.bks.ui.theme.BksTheme
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory.circleColor
import org.maplibre.android.style.layers.PropertyFactory.circleRadius
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeColor
import org.maplibre.android.style.layers.PropertyFactory.circleStrokeWidth
import org.maplibre.android.style.layers.PropertyFactory.lineCap
import org.maplibre.android.style.layers.PropertyFactory.lineColor
import org.maplibre.android.style.layers.PropertyFactory.lineJoin
import org.maplibre.android.style.layers.PropertyFactory.lineWidth
import org.maplibre.android.style.sources.GeoJsonSource

private const val OPENFREEMAP_BRIGHT_STYLE = "https://tiles.openfreemap.org/styles/bright"

private const val SRC_ROUTE_FULL = "bks-src-route-full"
private const val SRC_ROUTE_DONE = "bks-src-route-done"
private const val SRC_PIN_PICKUP = "bks-src-pin-pickup"
private const val SRC_PIN_DROP = "bks-src-pin-drop"
private const val SRC_PIN_PRIMARY = "bks-src-pin-primary"

private const val LYR_ROUTE_FULL = "bks-lyr-route-full"
private const val LYR_ROUTE_DONE = "bks-lyr-route-done"
private const val LYR_PIN_PICKUP = "bks-lyr-pin-pickup"
private const val LYR_PIN_DROP = "bks-lyr-pin-drop"
private const val LYR_PIN_PRIMARY = "bks-lyr-pin-primary"

private fun buildPointGeoJson(point: BksLatLng?): String {
    val features = JSONArray()
    if (point != null) {
        val coords = JSONArray().apply {
            put(point.lng)
            put(point.lat)
        }
        val geom = JSONObject().apply {
            put("type", "Point")
            put("coordinates", coords)
        }
        val feature = JSONObject().apply {
            put("type", "Feature")
            put("geometry", geom)
            put("properties", JSONObject())
        }
        features.put(feature)
    }
    return JSONObject().apply {
        put("type", "FeatureCollection")
        put("features", features)
    }.toString()
}

private fun buildLineGeoJson(points: List<BksLatLng>): String {
    val features = JSONArray()
    if (points.size >= 2) {
        val coords = JSONArray()
        points.forEach { p ->
            coords.put(
                JSONArray().apply {
                    put(p.lng)
                    put(p.lat)
                }
            )
        }
        val geom = JSONObject().apply {
            put("type", "LineString")
            put("coordinates", coords)
        }
        val feature = JSONObject().apply {
            put("type", "Feature")
            put("geometry", geom)
            put("properties", JSONObject())
        }
        features.put(feature)
    }
    return JSONObject().apply {
        put("type", "FeatureCollection")
        put("features", features)
    }.toString()
}

private fun ensureOverlayLayers(style: Style) {
    if (style.getSource(SRC_ROUTE_FULL) != null) return

    style.addSource(GeoJsonSource(SRC_ROUTE_FULL, buildLineGeoJson(emptyList())))
    style.addSource(GeoJsonSource(SRC_ROUTE_DONE, buildLineGeoJson(emptyList())))
    style.addSource(GeoJsonSource(SRC_PIN_PICKUP, buildPointGeoJson(null)))
    style.addSource(GeoJsonSource(SRC_PIN_DROP, buildPointGeoJson(null)))
    style.addSource(GeoJsonSource(SRC_PIN_PRIMARY, buildPointGeoJson(null)))

    style.addLayer(
        LineLayer(LYR_ROUTE_FULL, SRC_ROUTE_FULL).withProperties(
            lineColor("#94A3B8"),
            lineWidth(4.5f),
            lineCap(Property.LINE_CAP_ROUND),
            lineJoin(Property.LINE_JOIN_ROUND)
        )
    )
    style.addLayer(
        LineLayer(LYR_ROUTE_DONE, SRC_ROUTE_DONE).withProperties(
            lineColor("#FFBF00"),
            lineWidth(5.5f),
            lineCap(Property.LINE_CAP_ROUND),
            lineJoin(Property.LINE_JOIN_ROUND)
        )
    )
    style.addLayer(
        CircleLayer(LYR_PIN_PICKUP, SRC_PIN_PICKUP).withProperties(
            circleRadius(7.5f),
            circleColor("#16A34A"),
            circleStrokeColor("#FFFFFF"),
            circleStrokeWidth(2.5f)
        )
    )
    style.addLayer(
        CircleLayer(LYR_PIN_DROP, SRC_PIN_DROP).withProperties(
            circleRadius(7.5f),
            circleColor("#EA580C"),
            circleStrokeColor("#FFFFFF"),
            circleStrokeWidth(2.5f)
        )
    )
    style.addLayer(
        CircleLayer(LYR_PIN_PRIMARY, SRC_PIN_PRIMARY).withProperties(
            circleRadius(9f),
            circleColor("#FFBF00"),
            circleStrokeColor("#111216"),
            circleStrokeWidth(2.5f)
        )
    )
}

private fun updateOverlaySources(
    style: Style,
    fullRoute: List<BksLatLng>,
    doneRoute: List<BksLatLng>,
    pickupPin: BksLatLng?,
    dropPin: BksLatLng?,
    primaryPin: BksLatLng?
) {
    ensureOverlayLayers(style)
    style.getSourceAs<GeoJsonSource>(SRC_ROUTE_FULL)?.setGeoJson(buildLineGeoJson(fullRoute))
    style.getSourceAs<GeoJsonSource>(SRC_ROUTE_DONE)?.setGeoJson(buildLineGeoJson(doneRoute))
    style.getSourceAs<GeoJsonSource>(SRC_PIN_PICKUP)?.setGeoJson(buildPointGeoJson(pickupPin))
    style.getSourceAs<GeoJsonSource>(SRC_PIN_DROP)?.setGeoJson(buildPointGeoJson(dropPin))
    style.getSourceAs<GeoJsonSource>(SRC_PIN_PRIMARY)?.setGeoJson(buildPointGeoJson(primaryPin))
}

private fun fitCameraToPoints(
    map: MapLibreMap,
    points: List<BksLatLng>,
    singleCenter: BksLatLng,
    singleZoom: Double = 16.0,
    paddingPx: Int = 80
) {
    if (points.size >= 2) {
        val lats = points.map { it.lat }
        val lngs = points.map { it.lng }
        var north = lats.maxOrNull() ?: singleCenter.lat
        var south = lats.minOrNull() ?: singleCenter.lat
        var east = lngs.maxOrNull() ?: singleCenter.lng
        var west = lngs.minOrNull() ?: singleCenter.lng
        if (north - south < 0.002) {
            north += 0.001
            south -= 0.001
        }
        if (east - west < 0.002) {
            east += 0.001
            west -= 0.001
        }
        val bounds = LatLngBounds.from(north, east, south, west)
        map.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, paddingPx))
    } else {
        map.moveCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(singleCenter.lat, singleCenter.lng),
                singleZoom
            )
        )
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun rememberLifecycleAwareMapView(): MapView {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember(context) {
        MapLibre.getInstance(context)
        MapView(context).apply {
            onCreate(null)
            setOnTouchListener { view, event ->
                if (event.action == MotionEvent.ACTION_DOWN) {
                    view.parent?.requestDisallowInterceptTouchEvent(true)
                }
                false
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            mapView.onStart()
        }
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            mapView.onResume()
        }
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    return mapView
}

/**
 * Google-Maps-quality interactive MapLibre vector map powered by OpenFreeMap Bright tiles.
 * Touching the map opens a full-screen interactive map (with tap-to-pin reverse geocoding).
 */
@Composable
fun JamshedpurMapPreview(
    selectedLocation: BksAddress,
    modifier: Modifier = Modifier,
    secondaryLocation: BksAddress? = null,
    onPickLocationOnMap: ((BksAddress) -> Unit)? = null
) {
    val colors = BksTheme.colors
    var showFullScreenMap by remember { mutableStateOf(false) }
    var mapLibreRef by remember { mutableStateOf<MapLibreMap?>(null) }

    var routePoints by remember(
        selectedLocation.lat,
        selectedLocation.lng,
        secondaryLocation?.lat,
        secondaryLocation?.lng
    ) {
        mutableStateOf<List<BksLatLng>>(emptyList())
    }

    LaunchedEffect(
        selectedLocation.lat,
        selectedLocation.lng,
        secondaryLocation?.lat,
        secondaryLocation?.lng
    ) {
        routePoints = if (secondaryLocation != null) {
            BksGeoService.getDrivingRoute(secondaryLocation, selectedLocation).routePoints
        } else {
            emptyList()
        }
    }

    val mapView = rememberLifecycleAwareMapView()

    // Initialize style & tap listener once when MapLibreMap is ready
    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreRef = map
            map.uiSettings.isAttributionEnabled = false
            map.uiSettings.isLogoEnabled = false
            map.addOnMapClickListener {
                showFullScreenMap = true
                true
            }
            map.setStyle(OPENFREEMAP_BRIGHT_STYLE) { style ->
                val primaryPt = BksLatLng(selectedLocation.lat, selectedLocation.lng)
                val secondaryPt = secondaryLocation?.let { BksLatLng(it.lat, it.lng) }
                val activeLine = if (secondaryPt != null) {
                    routePoints.ifEmpty { listOf(secondaryPt, primaryPt) }
                } else {
                    emptyList()
                }
                updateOverlaySources(
                    style = style,
                    fullRoute = emptyList(),
                    doneRoute = activeLine,
                    pickupPin = secondaryPt,
                    dropPin = null,
                    primaryPin = primaryPt
                )
                fitCameraToPoints(
                    map = map,
                    points = if (secondaryPt != null) activeLine + secondaryPt + primaryPt else emptyList(),
                    singleCenter = primaryPt,
                    singleZoom = 16.0
                )
            }
        }
    }

    // Update pins, route, and camera smoothly whenever selectedLocation / routePoints changes
    LaunchedEffect(selectedLocation.lat, selectedLocation.lng, secondaryLocation?.lat, secondaryLocation?.lng, routePoints) {
        val map = mapLibreRef ?: return@LaunchedEffect
        val style = map.style ?: return@LaunchedEffect
        val primaryPt = BksLatLng(selectedLocation.lat, selectedLocation.lng)
        val secondaryPt = secondaryLocation?.let { BksLatLng(it.lat, it.lng) }
        val activeLine = if (secondaryPt != null) {
            routePoints.ifEmpty { listOf(secondaryPt, primaryPt) }
        } else {
            emptyList()
        }
        updateOverlaySources(
            style = style,
            fullRoute = emptyList(),
            doneRoute = activeLine,
            pickupPin = secondaryPt,
            dropPin = null,
            primaryPin = primaryPt
        )
        fitCameraToPoints(
            map = map,
            points = if (secondaryPt != null) activeLine + secondaryPt + primaryPt else emptyList(),
            singleCenter = primaryPt,
            singleZoom = 16.0
        )
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(colors.mapBackground)
            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
    ) {
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surface.copy(alpha = 0.94f))
                .border(1.dp, colors.border, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = selectedLocation.shortCityDisplay,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textPrimary
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { showFullScreenMap = true },
            shape = RoundedCornerShape(10.dp),
            color = colors.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, colors.border)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "Open Full Map",
                    tint = colors.goldAccentText,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (onPickLocationOnMap != null) "Tap Map" else "Full Map",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.goldAccentText
                )
            }
        }
    }

    if (showFullScreenMap) {
        FullScreenInteractiveMapDialog(
            initialLocation = selectedLocation,
            secondaryLocation = secondaryLocation,
            routePoints = routePoints,
            allowTapToPin = onPickLocationOnMap != null,
            onConfirmPickedLocation = { picked ->
                onPickLocationOnMap?.invoke(picked)
                showFullScreenMap = false
            },
            onDismiss = { showFullScreenMap = false }
        )
    }
}

@Composable
private fun FullScreenInteractiveMapDialog(
    initialLocation: BksAddress,
    secondaryLocation: BksAddress?,
    routePoints: List<BksLatLng>,
    allowTapToPin: Boolean,
    onConfirmPickedLocation: (BksAddress) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = BksTheme.colors
    val scope = rememberCoroutineScope()
    var pinnedAddress by remember { mutableStateOf(initialLocation) }
    var isResolvingPin by remember { mutableStateOf(false) }
    var mapLibreRef by remember { mutableStateOf<MapLibreMap?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val fullMapView = rememberLifecycleAwareMapView()

        LaunchedEffect(fullMapView) {
            fullMapView.getMapAsync { map ->
                mapLibreRef = map
                map.uiSettings.isAttributionEnabled = false
                map.uiSettings.isLogoEnabled = false

                if (allowTapToPin) {
                    map.addOnMapClickListener { clickedLatLng ->
                        isResolvingPin = true
                        scope.launch {
                            val resolved = BksGeoService.reverseGeocode(
                                clickedLatLng.latitude,
                                clickedLatLng.longitude
                            )
                            pinnedAddress = resolved.copy(label = "Map Pin")
                            isResolvingPin = false
                        }
                        true
                    }
                }

                map.setStyle(OPENFREEMAP_BRIGHT_STYLE) { style ->
                    val primaryPt = BksLatLng(pinnedAddress.lat, pinnedAddress.lng)
                    val secondaryPt = secondaryLocation?.let { BksLatLng(it.lat, it.lng) }
                    val linePts = if (secondaryPt != null) {
                        routePoints.ifEmpty { listOf(secondaryPt, primaryPt) }
                    } else {
                        emptyList()
                    }
                    updateOverlaySources(
                        style = style,
                        fullRoute = emptyList(),
                        doneRoute = linePts,
                        pickupPin = secondaryPt,
                        dropPin = null,
                        primaryPin = primaryPt
                    )
                    fitCameraToPoints(
                        map = map,
                        points = if (secondaryPt != null) linePts + secondaryPt + primaryPt else emptyList(),
                        singleCenter = primaryPt,
                        singleZoom = 16.5,
                        paddingPx = 110
                    )
                }
            }
        }

        LaunchedEffect(pinnedAddress.lat, pinnedAddress.lng) {
            val map = mapLibreRef ?: return@LaunchedEffect
            val style = map.style ?: return@LaunchedEffect
            val primaryPt = BksLatLng(pinnedAddress.lat, pinnedAddress.lng)
            val secondaryPt = secondaryLocation?.let { BksLatLng(it.lat, it.lng) }
            val linePts = if (secondaryPt != null) {
                routePoints.ifEmpty { listOf(secondaryPt, primaryPt) }
            } else {
                emptyList()
            }
            updateOverlaySources(
                style = style,
                fullRoute = emptyList(),
                doneRoute = linePts,
                pickupPin = secondaryPt,
                dropPin = null,
                primaryPin = primaryPt
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            AndroidView(
                factory = { fullMapView },
                modifier = Modifier.fillMaxSize()
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(14.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.surface.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = colors.goldAccentText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (allowTapToPin) "Tap anywhere on map to pin" else "Interactive Route Map",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary
                            )
                            Text(
                                text = pinnedAddress.shortCityDisplay,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.background)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Map",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(14.dp),
                shape = RoundedCornerShape(18.dp),
                color = colors.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, colors.border)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isResolvingPin) "Finding address..." else pinnedAddress.shortCityDisplay,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isResolvingPin) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = colors.gold
                            )
                        }
                    }
                    Text(
                        text = pinnedAddress.fullAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    BksPrimaryButton(
                        text = if (allowTapToPin) "Use This Pinned Location" else "Done",
                        enabled = !isResolvingPin,
                        onClick = {
                            if (allowTapToPin) {
                                onConfirmPickedLocation(pinnedAddress)
                            } else {
                                onDismiss()
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Google-Maps-quality MapLibre live tracking map showing pickup, drop, road route, and moving rider.
 */
@Composable
fun OsmLiveTrackingMap(
    pickupLat: Double,
    pickupLng: Double,
    dropLat: Double,
    dropLng: Double,
    pickupArea: String,
    dropArea: String,
    progress: Float,
    modifier: Modifier = Modifier
) {
    var showFullMap by remember { mutableStateOf(false) }
    var mapLibreRef by remember { mutableStateOf<MapLibreMap?>(null) }

    var routePoints by remember(pickupLat, pickupLng, dropLat, dropLng) {
        mutableStateOf(
            listOf(
                BksLatLng(pickupLat, pickupLng),
                BksLatLng(dropLat, dropLng)
            )
        )
    }

    LaunchedEffect(pickupLat, pickupLng, dropLat, dropLng) {
        val dummyPickup = BksAddress(
            id = "p",
            label = "Pickup",
            areaName = pickupArea,
            fullAddress = pickupArea,
            city = pickupArea,
            lat = pickupLat,
            lng = pickupLng
        )
        val dummyDrop = BksAddress(
            id = "d",
            label = "Drop",
            areaName = dropArea,
            fullAddress = dropArea,
            city = dropArea,
            lat = dropLat,
            lng = dropLng
        )
        routePoints = BksGeoService.getDrivingRoute(dummyPickup, dummyDrop).routePoints
    }

    val clamped = progress.coerceIn(0f, 1f)
    val riderPoint = remember(routePoints, clamped) {
        if (routePoints.size >= 2) {
            val idx = (clamped * (routePoints.size - 1)).toInt().coerceIn(0, routePoints.lastIndex)
            routePoints[idx]
        } else {
            BksLatLng(
                pickupLat + (dropLat - pickupLat) * clamped,
                pickupLng + (dropLng - pickupLng) * clamped
            )
        }
    }
    val doneRoute = remember(routePoints, clamped) {
        if (routePoints.size >= 2) {
            val count = ((clamped * (routePoints.size - 1)).toInt() + 1).coerceIn(2, routePoints.size)
            routePoints.take(count)
        } else {
            routePoints
        }
    }

    val mapView = rememberLifecycleAwareMapView()

    LaunchedEffect(mapView) {
        mapView.getMapAsync { map ->
            mapLibreRef = map
            map.uiSettings.isAttributionEnabled = false
            map.uiSettings.isLogoEnabled = false
            map.addOnMapClickListener {
                showFullMap = true
                true
            }
            map.setStyle(OPENFREEMAP_BRIGHT_STYLE) { style ->
                val pickupPin = BksLatLng(pickupLat, pickupLng)
                val dropPin = BksLatLng(dropLat, dropLng)
                updateOverlaySources(
                    style = style,
                    fullRoute = routePoints,
                    doneRoute = doneRoute,
                    pickupPin = pickupPin,
                    dropPin = dropPin,
                    primaryPin = riderPoint
                )
                fitCameraToPoints(
                    map = map,
                    points = routePoints + pickupPin + dropPin,
                    singleCenter = riderPoint,
                    paddingPx = 85
                )
            }
        }
    }

    LaunchedEffect(routePoints, riderPoint, doneRoute) {
        val map = mapLibreRef ?: return@LaunchedEffect
        val style = map.style ?: return@LaunchedEffect
        val pickupPin = BksLatLng(pickupLat, pickupLng)
        val dropPin = BksLatLng(dropLat, dropLng)
        updateOverlaySources(
            style = style,
            fullRoute = routePoints,
            doneRoute = doneRoute,
            pickupPin = pickupPin,
            dropPin = dropPin,
            primaryPin = riderPoint
        )
        fitCameraToPoints(
            map = map,
            points = routePoints + pickupPin + dropPin,
            singleCenter = riderPoint,
            paddingPx = 85
        )
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )

    if (showFullMap) {
        val dropAddr = BksAddress(
            id = "track_drop",
            label = "Drop",
            areaName = dropArea,
            fullAddress = "$pickupArea → $dropArea",
            city = dropArea,
            lat = dropLat,
            lng = dropLng
        )
        val pickupAddr = BksAddress(
            id = "track_pickup",
            label = "Pickup",
            areaName = pickupArea,
            fullAddress = pickupArea,
            city = pickupArea,
            lat = pickupLat,
            lng = pickupLng
        )
        FullScreenInteractiveMapDialog(
            initialLocation = dropAddr,
            secondaryLocation = pickupAddr,
            routePoints = routePoints,
            allowTapToPin = false,
            onConfirmPickedLocation = {},
            onDismiss = { showFullMap = false }
        )
    }
}
