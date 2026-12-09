package com.rev0nix.civictrack.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ThumbUp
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.rev0nix.civictrack.model.CivicIssue
import com.rev0nix.civictrack.model.MapLayerType
import com.rev0nix.civictrack.model.formatIssueId
import com.rev0nix.civictrack.model.getCategoryIllustrationUrl
import com.rev0nix.civictrack.model.getCategoryName
import com.rev0nix.civictrack.model.getRelativeTime
import com.rev0nix.civictrack.services.NativeLocationService
import com.rev0nix.civictrack.theme.LokifyTheme
import com.rev0nix.civictrack.ui.components.PriorityBadge
import com.rev0nix.civictrack.ui.components.StatusBadge
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

private data class TimelineStep(val key: String, val label: String, val subtitle: String)

private val TIMELINE_STEPS = listOf(
    TimelineStep("Open", "Reported", "Report logged with verified GPS & photo"),
    TimelineStep("Acknowledged", "Acknowledged", "Verified by local ward monitoring cell"),
    TimelineStep("In Progress", "In Progress", "Dispatched to zonal field team"),
    TimelineStep("Resolved", "Resolved", "Remediation completed and verified")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueDetailSheet(
    issue: CivicIssue,
    addressText: String?,
    isUpvoted: Boolean,
    isFollowed: Boolean,
    isAdmin: Boolean,
    onDismiss: () -> Unit,
    onUpvote: (CivicIssue) -> Unit,
    onToggleFollow: (String) -> Unit,
    onShare: (CivicIssue) -> Unit,
    onConfirmFixed: (Boolean) -> Unit,
    onUpdateStatus: (CivicIssue, String) -> Unit,
    onDeleteIssue: (CivicIssue) -> Unit
) {
    val colors = LokifyTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var confirmedChoice by remember(issue.id) { mutableStateOf<String?>(null) }

    val formattedId = formatIssueId(issue.id)
    val categoryLabel = getCategoryName(issue.categoryId)
    val relTime = getRelativeTime(issue.createdAt)
    val imageSrc = issue.photoUrl ?: getCategoryIllustrationUrl(issue.categoryId)
    val locality = NativeLocationService.extractLocality(addressText, issue.latitude, issue.longitude)
    val isResolved = issue.status == "Resolved"

    val normalizedStatus = if (issue.status == "Submitted") "Open" else issue.status
    val statusOrder = listOf("Open", "Acknowledged", "In Progress", "Resolved")
    val currentIdx = statusOrder.indexOf(normalizedStatus)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.bgMain,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Sticky Header Bar
            Surface(color = colors.cardBg, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onDismiss() }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.secondaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "Back",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.secondaryText
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = colors.lightLavender) {
                            Text(
                                text = formattedId,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        if (isAdmin) {
                            Surface(
                                shape = CircleShape,
                                color = colors.lightLavender,
                                border = BorderStroke(1.dp, colors.lavenderBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        "Officer View",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primary
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.bgSecondary,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onShare(issue) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = colors.secondaryText,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.bgSecondary,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onDismiss() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = colors.secondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.border)

            // Scrollable Detail Content
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(colors.bgSecondary)
                ) {
                    AsyncImage(
                        model = imageSrc,
                        contentDescription = issue.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, colors.bgMain.copy(alpha = 0.55f))))
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusBadge(issue.status)
                        PriorityBadge(issue.priority)
                    }
                }

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Title Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    categoryLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary
                                )
                                Text("·", color = colors.mutedText)
                                Text(relTime, fontSize = 12.sp, color = colors.mutedText)
                            }
                            Text(
                                issue.title,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.primaryText
                            )
                        }
                    }

                    // Officer Controls
                    if (isAdmin) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.lavenderBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(colors.lightLavender),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.VerifiedUser,
                                                contentDescription = null,
                                                tint = colors.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                "Officer Actions",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.primaryText
                                            )
                                            Text(
                                                "Update status & notify citizen",
                                                fontSize = 11.sp,
                                                color = colors.mutedText
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onDeleteIssue(issue) }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = null,
                                            tint = colors.errorText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            "Delete",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.errorText
                                        )
                                    }
                                }

                                HorizontalDivider(color = colors.bgSecondary)
                                Text("Tap status to update:", fontSize = 11.sp, color = colors.mutedText)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OfficerStatusButton(
                                        "Open",
                                        "Submitted",
                                        issue.status == "Submitted" || issue.status == "Open",
                                        Icons.Default.Schedule,
                                        Modifier.weight(1f)
                                    ) {
                                        onUpdateStatus(issue, "Submitted")
                                    }
                                    OfficerStatusButton(
                                        "Ack.",
                                        "Acknowledged",
                                        issue.status == "Acknowledged",
                                        Icons.Default.Refresh,
                                        Modifier.weight(1f)
                                    ) {
                                        onUpdateStatus(issue, "Acknowledged")
                                    }
                                    OfficerStatusButton(
                                        "Active",
                                        "In Progress",
                                        issue.status == "In Progress",
                                        Icons.Default.Warning,
                                        Modifier.weight(1f)
                                    ) {
                                        onUpdateStatus(issue, "In Progress")
                                    }
                                    OfficerStatusButton(
                                        "Fixed",
                                        "Resolved",
                                        issue.status == "Resolved",
                                        Icons.Default.CheckCircle,
                                        Modifier.weight(1f)
                                    ) {
                                        onUpdateStatus(issue, "Resolved")
                                    }
                                }

                                if (!issue.userEmail.isNullOrBlank()) {
                                    HorizontalDivider(color = colors.bgSecondary)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("Reported by:", fontSize = 11.sp, color = colors.mutedText)
                                        Text(
                                            issue.userEmail,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primaryText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Progress Timeline
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Progress Timeline",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.mutedText
                            )
                            TIMELINE_STEPS.forEachIndexed { idx, step ->
                                val completed = currentIdx >= 0 && idx < currentIdx
                                val active = idx == currentIdx
                                if (step.key == "Resolved" && !isResolved && !active) return@forEachIndexed

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    active -> colors.primary
                                                    completed -> colors.lightLavender
                                                    else -> colors.bgMain
                                                }
                                            )
                                            .border(
                                                1.dp,
                                                when {
                                                    active -> colors.primary
                                                    completed -> colors.lavenderBorder
                                                    else -> colors.border
                                                },
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (completed) "✓" else "${idx + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                active -> Color.White
                                                completed -> colors.primary
                                                else -> colors.mutedText
                                            }
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = step.label,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    active -> colors.primary
                                                    completed -> colors.primaryText
                                                    else -> colors.mutedText
                                                }
                                            )
                                            if (active) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = colors.lightLavender,
                                                    border = BorderStroke(1.dp, colors.lavenderBorder)
                                                ) {
                                                    Text(
                                                        "Current",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colors.primary,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(step.subtitle, fontSize = 11.sp, color = colors.mutedText)
                                    }
                                }
                            }
                        }
                    }

                    // Location & Embedded Mini Map
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                "Location & Map",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.mutedText
                            )
                            val lat = issue.latitude
                            val lng = issue.longitude
                            if (lat != null && lng != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(145.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, colors.border, RoundedCornerShape(14.dp))
                                ) {
                                    AndroidView(
                                        factory = { ctx ->
                                            initOsmdroidConfig(ctx)
                                            MapView(ctx).apply {
                                                setMultiTouchControls(false)
                                                zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                                                isTilesScaledToDpi = true
                                                controller.setZoom(16.0)
                                                controller.setCenter(GeoPoint(lat, lng))
                                                applyLayerToMap(ctx, this, MapLayerType.STANDARD)
                                                val marker = Marker(this).apply {
                                                    position = GeoPoint(lat, lng)
                                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                                    icon = createPinDrawable(
                                                        ctx,
                                                        if (isResolved) 0xFF20B486.toInt() else 0xFFE56A73.toInt(),
                                                        64
                                                    )
                                                    infoWindow = null
                                                }
                                                overlays.add(marker)
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.lightLavender),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        locality,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = addressText ?: if (lat != null && lng != null) {
                                            "Coordinates: ${String.format(Locale.US, "%.5f", lat)}, ${String.format(Locale.US, "%.5f", lng)}"
                                        } else {
                                            "Location pinned"
                                        },
                                        fontSize = 12.sp,
                                        color = colors.mutedText
                                    )
                                }
                            }

                            if (lat != null && lng != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.lightLavender,
                                    border = BorderStroke(1.dp, colors.lavenderBorder),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            val uri = Uri.parse("https://www.google.com/maps?q=$lat,$lng")
                                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "Open in Google Maps",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primary
                                        )
                                        Icon(
                                            Icons.AutoMirrored.Filled.OpenInNew,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Description
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                "Details",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.mutedText
                            )
                            Text(
                                text = issue.description.ifBlank { "No additional description was provided." },
                                fontSize = 13.sp,
                                color = colors.secondaryText,
                                lineHeight = 19.sp
                            )
                        }
                    }

                    // Citizen Resolution Verification
                    if (isResolved) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.successSoft,
                            border = BorderStroke(1.dp, colors.successBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = colors.success,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            "Marked resolved by municipal team",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.primaryText
                                        )
                                        Text(
                                            "Have you verified the site recently? Let the community know if it's fixed.",
                                            fontSize = 11.sp,
                                            color = colors.secondaryText
                                        )
                                    }
                                }
                                if (confirmedChoice != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.cardBg,
                                        border = BorderStroke(1.dp, colors.successBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            "Thank you! Your feedback has been recorded.",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.successText,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                } else {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                confirmedChoice = "confirmed"
                                                onConfirmFixed(true)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.success,
                                                contentColor = Color.White
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Confirm Fixed", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Button(
                                            onClick = {
                                                confirmedChoice = "disputed"
                                                onConfirmFixed(false)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = colors.cardBg,
                                                contentColor = colors.errorText
                                            ),
                                            border = BorderStroke(1.dp, colors.errorBorder),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Still Broken", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar
            HorizontalDivider(color = colors.border)
            Surface(color = colors.cardBg, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isUpvoted) colors.lightLavender else colors.bgMain,
                        border = BorderStroke(
                            1.dp,
                            if (isUpvoted) colors.primary else colors.border
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onUpvote(issue) }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isUpvoted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                contentDescription = null,
                                tint = if (isUpvoted) colors.primary else colors.secondaryText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Upvote (${issue.upvotes})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isUpvoted) colors.primary else colors.secondaryText
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isFollowed) colors.lightLavender else colors.bgMain,
                        border = BorderStroke(
                            1.dp,
                            if (isFollowed) colors.primary else colors.border
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleFollow(issue.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isFollowed) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = null,
                                tint = if (isFollowed) colors.primary else colors.secondaryText,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isFollowed) "Following" else "Follow",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isFollowed) colors.primary else colors.secondaryText
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.bgMain,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onShare(issue) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Share,
                                contentDescription = "Share",
                                tint = colors.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficerStatusButton(
    label: String,
    @Suppress("UNUSED_PARAMETER") statusKey: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LokifyTheme.colors
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) colors.lightLavender else colors.bgMain,
        border = BorderStroke(
            1.dp,
            if (selected) colors.primary else colors.border
        ),
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) colors.primary else colors.mutedText,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) colors.primary else colors.secondaryText,
                maxLines = 1
            )
        }
    }
}
