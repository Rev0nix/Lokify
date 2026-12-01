package com.rev0nix.civictrack.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.rev0nix.civictrack.model.MapLayerType
import com.rev0nix.civictrack.services.NativeLocationService
import com.rev0nix.civictrack.theme.LokifyColors
import kotlinx.coroutines.launch
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File
import java.util.Locale

private data class CategoryChipItem(val id: Int, val label: String, val icon: ImageVector)

private val REPORT_CATEGORY_CHIPS = listOf(
    CategoryChipItem(1, "Pothole", Icons.Default.DirectionsCar),
    CategoryChipItem(2, "Streetlight", Icons.Default.Lightbulb),
    CategoryChipItem(3, "Garbage", Icons.Default.Delete),
    CategoryChipItem(4, "Water & Sewage", Icons.Default.WaterDrop),
    CategoryChipItem(5, "Drainage", Icons.Default.Waves),
    CategoryChipItem(6, "Road Damage", Icons.Default.Warning),
    CategoryChipItem(7, "Public Safety", Icons.Default.Security),
    CategoryChipItem(8, "Other", Icons.Default.Help)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportIssueSheet(
    initialEmail: String,
    currentLat: Double?,
    currentLng: Double?,
    onRefreshLocation: () -> Unit,
    onDismiss: () -> Unit,
    onSubmit: suspend (
        title: String,
        categoryId: Int,
        description: String,
        userEmail: String,
        photoUri: Uri,
        lat: Double,
        lng: Double
    ) -> Result<Unit>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf(1) }
    var description by remember { mutableStateOf("") }
    var userEmail by remember { mutableStateOf(initialEmail) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }
    var validationError by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var isLocating by remember { mutableStateOf(false) }

    var activeLat by remember { mutableStateOf(currentLat ?: 12.9716) }
    var activeLng by remember { mutableStateOf(currentLng ?: 77.5946) }
    var geocodedAddress by remember { mutableStateOf("Locating address...") }

    LaunchedEffect(currentLat, currentLng) {
        if (currentLat != null && currentLng != null) {
            activeLat = currentLat
            activeLng = currentLng
            geocodedAddress = NativeLocationService.reverseGeocodeAddress(context, currentLat, currentLng)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok && cameraTempUri != null) {
            photoUri = cameraTempUri
            validationError = ""
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val file = File(context.cacheDir, "report_cam_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            cameraTempUri = uri
            cameraLauncher.launch(uri)
        } else {
            validationError = "Camera permission is required to capture photo proof."
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            photoUri = uri
            validationError = ""
        }
    }

    fun openCamera() {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            val file = File(context.cacheDir, "report_cam_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            cameraTempUri = uri
            cameraLauncher.launch(uri)
        } else {
            cameraPermLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text("Report an issue", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = LokifyColors.TextPrimary)
                    Text("Submit photo proof and location for ward remediation", fontSize = 12.sp, color = LokifyColors.TextMuted)
                }
                Surface(
                    shape = CircleShape,
                    color = LokifyColors.BgSecondary,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isSubmitting) { onDismiss() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = LokifyColors.TextSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
            HorizontalDivider(color = LokifyColors.BgSecondary)

            if (validationError.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LokifyColors.RoseSoft,
                    border = BorderStroke(1.dp, LokifyColors.RoseBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = LokifyColors.Rose, modifier = Modifier.size(16.dp))
                        Text(validationError, fontSize = 12.sp, color = LokifyColors.RoseDark)
                    }
                }
            }

            // 1. Photo Proof
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Photo proof *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                    Text("Required for quick verification", fontSize = 11.sp, color = LokifyColors.TextMuted)
                }

                if (photoUri != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, LokifyColors.BorderSubtle, RoundedCornerShape(16.dp))
                    ) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { photoUri = null }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Close, contentDescription = "Remove", tint = LokifyColors.RoseDark, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PhotoPickButton(
                            label = "Take Photo",
                            icon = Icons.Default.CameraAlt,
                            modifier = Modifier.weight(1f),
                            onClick = { openCamera() }
                        )
                        PhotoPickButton(
                            label = "Choose from Gallery",
                            icon = Icons.Default.Image,
                            modifier = Modifier.weight(1f),
                            onClick = { galleryLauncher.launch("image/*") }
                        )
                    }
                }
            }

            // 2. Title
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Issue Title *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("e.g. Broken streetlight or deep pothole", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LokifyColors.PrimaryIndigo,
                        unfocusedBorderColor = LokifyColors.BorderSubtle,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = LokifyColors.BgMain
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 3. Category Grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Category *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                for (rowIdx in REPORT_CATEGORY_CHIPS.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (colIdx in 0..1) {
                            val chip = REPORT_CATEGORY_CHIPS.getOrNull(rowIdx + colIdx) ?: continue
                            val selected = categoryId == chip.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) LokifyColors.PrimaryIndigoSoft else LokifyColors.BgMain,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) LokifyColors.PrimaryIndigo else LokifyColors.BorderSubtle
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { categoryId = chip.id }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        chip.icon,
                                        contentDescription = null,
                                        tint = if (selected) LokifyColors.PrimaryIndigo else LokifyColors.TextMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = chip.label,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) LokifyColors.PrimaryIndigoDark else LokifyColors.TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Description
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Description", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                    Text(
                        text = "${description.length}/500",
                        fontSize = 11.sp,
                        color = if (description.length >= 480) LokifyColors.RoseDark else LokifyColors.TextMuted
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 500) description = it },
                    placeholder = { Text("Add details, landmarks, or specific hazards...", fontSize = 12.sp) },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LokifyColors.PrimaryIndigo,
                        unfocusedBorderColor = LokifyColors.BorderSubtle,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = LokifyColors.BgMain
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 5. Email
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(12.dp))
                    Text("Email (Optional for status notifications)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = LokifyColors.TextSecondary)
                }
                OutlinedTextField(
                    value = userEmail,
                    onValueChange = { userEmail = it },
                    placeholder = { Text("Email address for notifications", fontSize = 12.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LokifyColors.PrimaryIndigo,
                        unfocusedBorderColor = LokifyColors.BorderSubtle,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = LokifyColors.BgMain
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 6. Satellite Location Preview
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(14.dp))
                        Text("Location *", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                    }
                    Surface(
                        shape = CircleShape,
                        color = LokifyColors.EmeraldSoft,
                        border = BorderStroke(1.dp, LokifyColors.EmeraldBorder)
                    ) {
                        Text(
                            "Satellite View",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = LokifyColors.EmeraldDark,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, LokifyColors.BorderSubtle, RoundedCornerShape(16.dp))
                        .background(LokifyColors.BgSecondary)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setMultiTouchControls(false)
                                setBuiltInZoomControls(false)
                                controller.setZoom(17.0)
                                controller.setCenter(GeoPoint(activeLat, activeLng))
                                applyLayerToMap(ctx, this, MapLayerType.SATELLITE)
                            }
                        },
                        update = { map ->
                            map.controller.setCenter(GeoPoint(activeLat, activeLng))
                            val marker = Marker(map).apply {
                                position = GeoPoint(activeLat, activeLng)
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                icon = createPinDrawable(context, 0xFFEF4444.toInt(), 68)
                                infoWindow = null
                            }
                            map.overlays.removeAll { it is Marker }
                            map.overlays.add(marker)
                            map.invalidate()
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isLocating) {
                                isLocating = true
                                onRefreshLocation()
                                scope.launch {
                                    val loc = NativeLocationService.getAccurateLocation(context).getOrNull()
                                    if (loc != null) {
                                        activeLat = loc.latitude
                                        activeLng = loc.longitude
                                        geocodedAddress = loc.fullAddress
                                    }
                                    isLocating = false
                                }
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isLocating) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = LokifyColors.SecondaryEmerald)
                            } else {
                                Icon(Icons.Default.MyLocation, contentDescription = "Refresh GPS", tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.95f),
                        border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isLocating) LokifyColors.PrimaryIndigo else LokifyColors.SecondaryEmerald)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isLocating) "Acquiring high accuracy GPS..." else geocodedAddress,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LokifyColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${String.format(Locale.US, "%.5f", activeLat)}, ${String.format(Locale.US, "%.5f", activeLng)} · GPS locked",
                                    fontSize = 10.sp,
                                    color = LokifyColors.TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // 7. Submit
            Button(
                onClick = {
                    validationError = ""
                    val cleanTitle = title.trim()
                    val selectedPhoto = photoUri
                    if (cleanTitle.isBlank()) {
                        validationError = "Please enter an issue title."
                        return@Button
                    }
                    if (selectedPhoto == null) {
                        validationError = "Photo proof is required. Reports with photos are verified 3x faster."
                        return@Button
                    }
                    isSubmitting = true
                    scope.launch {
                        val res = onSubmit(
                            cleanTitle,
                            categoryId,
                            description.trim(),
                            userEmail.trim().ifBlank { initialEmail },
                            selectedPhoto,
                            activeLat,
                            activeLng
                        )
                        isSubmitting = false
                        if (res.isSuccess) {
                            onDismiss()
                        } else {
                            validationError = res.exceptionOrNull()?.message ?: "Failed to submit report."
                        }
                    }
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LokifyColors.PrimaryIndigo),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Submitting report...", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                } else {
                    Text("Submit Report", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun PhotoPickButton(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = LokifyColors.BgMain,
        border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(LokifyColors.PrimaryIndigoSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = LokifyColors.TextSecondary)
        }
    }
}
