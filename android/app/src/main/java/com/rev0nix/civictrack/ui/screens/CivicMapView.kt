package com.rev0nix.civictrack.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rev0nix.civictrack.BuildConfig
import com.rev0nix.civictrack.model.CivicIssue
import com.rev0nix.civictrack.model.MapLayerType
import com.rev0nix.civictrack.model.formatIssueId
import com.rev0nix.civictrack.model.getCategoryName
import com.rev0nix.civictrack.model.getRelativeTime
import com.rev0nix.civictrack.model.getStatusStyle
import com.rev0nix.civictrack.services.NativeLocationService
import com.rev0nix.civictrack.theme.LokifyTheme
import com.rev0nix.civictrack.ui.components.StatusBadge
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.MapTileProviderBasic
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.util.MapTileIndex
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.TilesOverlay
import java.io.File

private val ESRI_SATELLITE_SOURCE = object : OnlineTileSourceBase(
    "EsriWorldImagery",
    0, 19, 256, ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        return "${baseUrl}$z/$y/$x"
    }
}

private val ESRI_LABELS_SOURCE = object : OnlineTileSourceBase(
    "EsriHybridLabels",
    0, 19, 256, ".png",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        return "${baseUrl}$z/$y/$x"
    }
}

private val ESRI_TERRAIN_SOURCE = object : OnlineTileSourceBase(
    "EsriWorldTopo",
    0, 19, 256, ".jpg",
    arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Topo_Map/MapServer/tile/")
) {
    override fun getTileURLString(pMapTileIndex: Long): String {
        val z = MapTileIndex.getZoom(pMapTileIndex)
        val x = MapTileIndex.getX(pMapTileIndex)
        val y = MapTileIndex.getY(pMapTileIndex)
        return "${baseUrl}$z/$y/$x"
    }
}

fun initOsmdroidConfig(context: Context) {
    val appCtx = context.applicationContext
    val cfg = Configuration.getInstance()
    val baseDir = File(appCtx.cacheDir, "osmdroid").apply { mkdirs() }
    val tileDir = File(baseDir, "tiles").apply { mkdirs() }
    cfg.osmdroidBasePath = baseDir
    cfg.osmdroidTileCache = tileDir
    cfg.userAgentValue = "LokifyAndroid/${BuildConfig.VERSION_NAME} (${appCtx.packageName})"
}

fun createPinDrawable(context: Context, colorInt: Int, sizePx: Int = 78): Drawable {
    val heightPx = (sizePx * 1.25f).toInt()
    val bmp = Bitmap.createBitmap(sizePx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val cx = sizePx / 2f
    val r = sizePx * 0.38f
    val cy = sizePx * 0.42f

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorInt
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = sizePx * 0.06f
    }

    val path = Path().apply {
        moveTo(cx, cy - r)
        cubicTo(cx + r * 0.9f, cy - r, cx + r, cy - r * 0.2f, cx + r, cy + r * 0.1f)
        cubicTo(cx + r, cy + r * 0.65f, cx + r * 0.25f, cy + r * 1.35f, cx, heightPx - 4f)
        cubicTo(cx - r * 0.25f, cy + r * 1.35f, cx - r, cy + r * 0.65f, cx - r, cy + r * 0.1f)
        cubicTo(cx - r, cy - r * 0.2f, cx - r * 0.9f, cy - r, cx, cy - r)
        close()
    }
    canvas.drawPath(path, fillPaint)
    canvas.drawPath(path, strokePaint)

    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#171A2B")
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, r * 0.48f, innerPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, r * 0.22f, dotPaint)

    return BitmapDrawable(context.resources, bmp)
}

fun createUserLocationDrawable(context: Context): Drawable {
    val sizePx = 46
    val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val c = sizePx / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(72, 81, 70, 216)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#5146D8")
        style = Paint.Style.FILL
    }
    canvas.drawCircle(c, c, sizePx * 0.46f, haloPaint)
    canvas.drawCircle(c, c, sizePx * 0.28f, borderPaint)
    canvas.drawCircle(c, c, sizePx * 0.20f, corePaint)
    return BitmapDrawable(context.resources, bmp)
}

fun applyLayerToMap(context: Context, map: MapView, layer: MapLayerType) {
    if (map.tag == layer) return
    map.tag = layer

    val overlaysToRemove = map.overlays.filterIsInstance<TilesOverlay>()
    map.overlays.removeAll(overlaysToRemove)

    when (layer) {
        MapLayerType.SATELLITE -> {
            map.setTileSource(ESRI_SATELLITE_SOURCE)
        }
        MapLayerType.HYBRID -> {
            map.setTileSource(ESRI_SATELLITE_SOURCE)
            val labelProvider = MapTileProviderBasic(context.applicationContext, ESRI_LABELS_SOURCE)
            val labelOverlay = TilesOverlay(labelProvider, context.applicationContext).apply {
                loadingBackgroundColor = android.graphics.Color.TRANSPARENT
                loadingLineColor = android.graphics.Color.TRANSPARENT
            }
            map.overlays.add(0, labelOverlay)
        }
        MapLayerType.STANDARD -> map.setTileSource(TileSourceFactory.MAPNIK)
        MapLayerType.TERRAIN -> map.setTileSource(ESRI_TERRAIN_SOURCE)
    }
    map.invalidate()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CivicMapView(
    userLat: Double?,
    userLng: Double?,
    issues: List<CivicIssue>,
    addresses: Map<String, String>,
    initialLayer: MapLayerType = MapLayerType.SATELLITE,
    onLayerChanged: (MapLayerType) -> Unit = {},
    onSelectIssue: (CivicIssue) -> Unit,
    onRefreshLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = LokifyTheme.colors

    var activeLayer by remember { mutableStateOf(initialLayer) }
    var isLayerSheetOpen by remember { mutableStateOf(false) }
    var selectedPinIssue by remember { mutableStateOf<CivicIssue?>(null) }
    var mapViewRef by remember { mutableStateOf<MapView?>(null) }

    val centerLat = userLat ?: 12.9716
    val centerLng = userLng ?: 77.5946

    DisposableEffect(lifecycleOwner, mapViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapViewRef?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = modifier.background(colors.bgSecondary)) {
        AndroidView(
            factory = { ctx ->
                initOsmdroidConfig(ctx)
                MapView(ctx).apply {
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    controller.setZoom(15.0)
                    controller.setCenter(GeoPoint(centerLat, centerLng))
                    applyLayerToMap(ctx, this, activeLayer)
                    onResume()
                    mapViewRef = this
                }
            },
            update = { map ->
                applyLayerToMap(context, map, activeLayer)
                val nonTileOverlays = map.overlays.filter { it !is TilesOverlay }
                map.overlays.removeAll(nonTileOverlays)

                map.overlays.add(
                    MapEventsOverlay(object : MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                            selectedPinIssue = null
                            return false
                        }

                        override fun longPressHelper(p: GeoPoint?): Boolean = false
                    })
                )

                if (userLat != null && userLng != null) {
                    val userMarker = Marker(map).apply {
                        position = GeoPoint(userLat, userLng)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = createUserLocationDrawable(context)
                        infoWindow = null
                    }
                    map.overlays.add(userMarker)
                }

                for (issue in issues) {
                    val lat = issue.latitude ?: continue
                    val lng = issue.longitude ?: continue
                    val statusStyle = getStatusStyle(issue.status, colors)
                    val marker = Marker(map).apply {
                        position = GeoPoint(lat, lng)
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        icon = createPinDrawable(context, statusStyle.markerHex)
                        title = issue.title
                        infoWindow = null
                        setOnMarkerClickListener { _, _ ->
                            selectedPinIssue = issue
                            map.controller.animateTo(GeoPoint(lat, lng))
                            true
                        }
                    }
                    map.overlays.add(marker)
                }

                map.invalidate()
            },
            modifier = Modifier.fillMaxSize()
        )

        // Floating Right Controls
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MapControlButton(
                icon = Icons.Default.Explore,
                contentDescription = "Reset Orientation",
                onClick = {
                    mapViewRef?.mapOrientation = 0f
                    mapViewRef?.controller?.animateTo(GeoPoint(centerLat, centerLng))
                    mapViewRef?.controller?.setZoom(15.0)
                }
            )
            MapControlButton(
                icon = Icons.Default.Layers,
                contentDescription = "Map Layers",
                highlighted = isLayerSheetOpen || activeLayer != MapLayerType.STANDARD,
                onClick = { isLayerSheetOpen = true }
            )
            MapControlButton(
                icon = Icons.Default.MyLocation,
                contentDescription = "My Location",
                onClick = {
                    onRefreshLocation()
                    mapViewRef?.controller?.animateTo(GeoPoint(centerLat, centerLng))
                    mapViewRef?.controller?.setZoom(16.0)
                }
            )
            HorizontalDivider(modifier = Modifier.width(22.dp), color = colors.border)
            MapControlButton(
                icon = Icons.Default.Add,
                contentDescription = "Zoom In",
                onClick = { mapViewRef?.controller?.zoomIn() }
            )
            MapControlButton(
                icon = Icons.Default.Remove,
                contentDescription = "Zoom Out",
                onClick = { mapViewRef?.controller?.zoomOut() }
            )
        }

        // Selected Pin Issue Preview Card
        val pinIssue = selectedPinIssue
        if (pinIssue != null) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colors.cardBg.copy(alpha = 0.97f),
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = colors.lightLavender
                            ) {
                                Text(
                                    text = formatIssueId(pinIssue.id),
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = getCategoryName(pinIssue.categoryId),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.secondaryText
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusBadge(pinIssue.status)
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Close",
                                tint = colors.mutedText,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedPinIssue = null }
                            )
                        }
                    }

                    Text(
                        text = pinIssue.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = NativeLocationService.extractLocality(
                                    addresses[pinIssue.id],
                                    pinIssue.latitude,
                                    pinIssue.longitude
                                ),
                                fontSize = 11.sp,
                                color = colors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!pinIssue.createdAt.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = colors.secondaryText,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = getRelativeTime(pinIssue.createdAt),
                                    fontSize = 11.sp,
                                    color = colors.secondaryText
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onSelectIssue(pinIssue) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                        contentPadding = PaddingValues(vertical = 11.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Full Issue Details", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }

    if (isLayerSheetOpen) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { isLayerSheetOpen = false },
            sheetState = sheetState,
            containerColor = colors.cardBg,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Layers, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Text("Select Map Layer", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.bgSecondary,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { isLayerSheetOpen = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(15.dp))
                        }
                    }
                }

                HorizontalDivider(color = colors.border)

                val layers = MapLayerType.entries
                for (rowIdx in layers.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (colIdx in 0..1) {
                            val layer = layers.getOrNull(rowIdx + colIdx) ?: continue
                            val isSelected = activeLayer == layer
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) colors.lightLavender else colors.bgMain,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.primary else colors.border
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(92.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        activeLayer = layer
                                        onLayerChanged(layer)
                                        isLayerSheetOpen = false
                                    }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isSelected) colors.primary else colors.cardBg,
                                            border = if (isSelected) null else BorderStroke(1.dp, colors.border)
                                        ) {
                                            Text(
                                                text = layer.badge,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else colors.secondaryText,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                            }
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = layer.displayName,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) colors.primary else colors.primaryText
                                        )
                                        Text(
                                            text = layer.subtitle,
                                            fontSize = 10.sp,
                                            color = colors.secondaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MapControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LokifyTheme.colors
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = if (highlighted) colors.primary else colors.cardBg.copy(alpha = 0.96f),
        border = BorderStroke(
            1.dp,
            if (highlighted) colors.primary else colors.border
        ),
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) Color.White else colors.secondaryText,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
