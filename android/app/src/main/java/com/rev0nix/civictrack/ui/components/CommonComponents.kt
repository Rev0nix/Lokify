package com.rev0nix.civictrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartToy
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rev0nix.civictrack.model.GoogleAccountItem
import com.rev0nix.civictrack.model.LocationUiState
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.model.formatDisplayNameFromEmail
import com.rev0nix.civictrack.model.getStatusStyle
import com.rev0nix.civictrack.model.stableAccountHashId
import com.rev0nix.civictrack.theme.LokifyTheme

@Composable
fun LokifyLogo(
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val colors = LokifyTheme.colors
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, RoundedCornerShape(cornerRadius), ambientColor = colors.primary)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF7569ED), Color(0xFF5146D8), Color(0xFF3E34B5))
                )
            )
            .border(1.dp, Color(0x66A59EFF), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.78f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.43f

            drawCircle(
                color = Color(0x55D5D9FF),
                radius = w * 0.34f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.025f)
            )
            drawCircle(
                color = Color(0x88EEF0FF),
                radius = w * 0.25f,
                center = Offset(cx, cy),
                style = Stroke(width = w * 0.02f)
            )

            val pinPath = Path().apply {
                val r = w * 0.23f
                moveTo(cx, cy - r)
                cubicTo(cx + r * 0.85f, cy - r, cx + r, cy - r * 0.2f, cx + r, cy + r * 0.1f)
                cubicTo(cx + r, cy + r * 0.7f, cx + r * 0.25f, cy + r * 1.4f, cx, cy + r * 1.68f)
                cubicTo(cx - r * 0.25f, cy + r * 1.4f, cx - r, cy + r * 0.7f, cx - r, cy + r * 0.1f)
                cubicTo(cx - r, cy - r * 0.2f, cx - r * 0.85f, cy - r, cx, cy - r)
                close()
            }
            drawPath(pinPath, color = Color.White)

            drawCircle(color = Color(0xFF312E81), radius = w * 0.11f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF20B486), radius = w * 0.058f, center = Offset(cx, cy))
            drawCircle(color = Color.White, radius = w * 0.022f, center = Offset(cx, cy))

            drawOval(
                color = Color(0xDD20B486),
                topLeft = Offset(cx - w * 0.16f, h * 0.85f),
                size = Size(w * 0.32f, h * 0.075f),
                style = Stroke(width = w * 0.025f)
            )
        }
    }
}

@Composable
fun GoogleGLogo(modifier: Modifier = Modifier.size(20.dp)) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.19f
        val inset = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(inset, inset)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 145f,
            sweepAngle = 70f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 35f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width * 0.94f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun StatusBadge(status: String?) {
    val colors = LokifyTheme.colors
    val style = getStatusStyle(status, colors)
    Surface(
        shape = CircleShape,
        color = style.bgColor.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, style.borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(style.dotColor)
            )
            Text(
                text = style.label,
                color = style.textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun PriorityBadge(priority: String?) {
    if (priority.isNullOrBlank()) return
    val colors = LokifyTheme.colors
    val (bg, border, text) = when (priority) {
        "Critical", "High" -> Triple(colors.errorSoft, colors.errorBorder, colors.errorText)
        "Medium" -> Triple(colors.warningSoft, colors.warningBorder, colors.warningText)
        else -> Triple(colors.successSoft, colors.successBorder, colors.successText)
    }
    Surface(
        shape = CircleShape,
        color = bg.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, border)
    ) {
        Text(
            text = priority,
            color = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun MobileTopHeader(
    currentLocality: String,
    locationState: LocationUiState,
    unreadAlertsCount: Int,
    onRefreshLocation: () -> Unit,
    onOpenAlerts: () -> Unit
) {
    val colors = LokifyTheme.colors
    Surface(
        color = colors.cardBg,
        tonalElevation = 0.dp,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    LokifyLogo(size = 30.dp, cornerRadius = 9.dp)
                    Text(
                        text = "Lokify",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primaryText
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colors.success)
                    )
                }

                // Responsive GPS Locality Pill
                val (pillBg, pillBorder, pillText) = when (locationState) {
                    LocationUiState.LOCATING -> Triple(colors.bgSecondary, colors.border, colors.secondaryText)
                    LocationUiState.PERMISSION_DENIED -> Triple(colors.errorSoft, colors.errorBorder, colors.errorText)
                    LocationUiState.UNAVAILABLE -> Triple(colors.warningSoft, colors.warningBorder, colors.warningText)
                    LocationUiState.FOUND -> Triple(colors.lightLavender, colors.lavenderBorder, colors.primary)
                }

                Surface(
                    shape = CircleShape,
                    color = pillBg,
                    border = BorderStroke(1.dp, pillBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(CircleShape)
                        .clickable { onRefreshLocation() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        when (locationState) {
                            LocationUiState.LOCATING -> CircularProgressIndicator(
                                modifier = Modifier.size(11.dp),
                                strokeWidth = 1.6.dp,
                                color = colors.primary
                            )
                            LocationUiState.PERMISSION_DENIED -> Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = colors.error,
                                modifier = Modifier.size(12.dp)
                            )
                            else -> Icon(
                                Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = pillText,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = when (locationState) {
                                LocationUiState.LOCATING -> "Acquiring GPS..."
                                LocationUiState.PERMISSION_DENIED -> "Permission needed"
                                LocationUiState.UNAVAILABLE -> "Retry Location"
                                LocationUiState.FOUND -> currentLocality.ifBlank { "Current Location" }
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = pillText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Refresh GPS",
                            tint = pillText.copy(alpha = 0.75f),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                // Alerts button
                Box {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.bgSecondary,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenAlerts() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Alerts",
                                tint = colors.secondaryText,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    if (unreadAlertsCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 3.dp, y = (-3).dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(colors.error)
                                .border(1.5.dp, colors.cardBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (unreadAlertsCount > 9) "9+" else unreadAlertsCount.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.border)
        }
    }
}

@Composable
fun LokifyBottomNav(
    activeTab: String,
    onTabChange: (String) -> Unit,
    onOpenReport: () -> Unit
) {
    val colors = LokifyTheme.colors
    Surface(
        color = colors.cardBg,
        shadowElevation = 8.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = colors.border)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                NavTabItem(
                    label = "Feed",
                    selected = activeTab == "feed",
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    onClick = { onTabChange("feed") }
                )
                NavTabItem(
                    label = "Map",
                    selected = activeTab == "map",
                    selectedIcon = Icons.Filled.LocationOn,
                    unselectedIcon = Icons.Outlined.LocationOn,
                    onClick = { onTabChange("map") }
                )

                // Prominent Center Report FAB
                Box(
                    modifier = Modifier
                        .offset(y = (-8).dp)
                        .size(50.dp)
                        .shadow(8.dp, RoundedCornerShape(16.dp), ambientColor = colors.primary)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(colors.secondary, colors.primary)
                            )
                        )
                        .border(2.dp, colors.bgMain, RoundedCornerShape(16.dp))
                        .clickable { onOpenReport() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Report an Issue",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }

                NavTabItem(
                    label = "Lok AI",
                    selected = activeTab == "lok-ai",
                    selectedIcon = Icons.Filled.SmartToy,
                    unselectedIcon = Icons.Outlined.SmartToy,
                    showOnlineDot = true,
                    onClick = { onTabChange("lok-ai") }
                )
                NavTabItem(
                    label = "Profile",
                    selected = activeTab == "profile",
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    onClick = { onTabChange("profile") }
                )
            }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    showOnlineDot: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LokifyTheme.colors
    val tint = if (selected) colors.primary else colors.mutedText
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(21.dp)
            )
            if (showOnlineDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(colors.success)
                        .border(1.5.dp, colors.cardBg, CircleShape)
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint
        )
    }
}

private val AVATAR_PALETTE = listOf(
    Color(0xFF5146D8),
    Color(0xFF20B486),
    Color(0xFF0284C7),
    Color(0xFF7569ED),
    Color(0xFFEAB64B)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleAccountChooserBottomSheet(
    accounts: List<GoogleAccountItem>,
    onDismiss: () -> Unit,
    onSelectAccount: (GoogleAccountItem) -> Unit,
    onOpenDevicePicker: () -> Unit
) {
    val colors = LokifyTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedEmail by remember { mutableStateOf<String?>(null) }
    var isAddingAnother by remember { mutableStateOf(false) }
    var customEmail by remember { mutableStateOf("") }
    var customError by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.cardBg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.bgMain,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            GoogleGLogo(Modifier.size(16.dp))
                        }
                    }
                    Text(
                        text = "Sign in with Google",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primaryText
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = colors.bgSecondary,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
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

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = colors.border)
            Spacer(Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LokifyLogo(size = 38.dp, cornerRadius = 11.dp)
                Column {
                    Text(
                        text = "Choose an account",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.primaryText
                    )
                    Text(
                        text = "to continue to Lokify",
                        fontSize = 12.sp,
                        color = colors.secondaryText
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(accounts, key = { _, item -> item.email }) { idx, acc ->
                    val isSelected = selectedEmail == acc.email
                    val hasRealPhoto = acc.photoUrl.isNotBlank() && !acc.photoUrl.contains("ui-avatars.com")
                    val initials = acc.displayName.split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() }
                        .ifBlank { acc.email.take(1).uppercase() }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) colors.lightLavender else colors.cardBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) colors.primary else colors.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedEmail = acc.email
                                onSelectAccount(acc)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (hasRealPhoto) {
                                    AsyncImage(
                                        model = acc.photoUrl,
                                        contentDescription = acc.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, colors.border, CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(AVATAR_PALETTE[idx % AVATAR_PALETTE.size]),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = acc.displayName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = acc.email,
                                        fontSize = 12.sp,
                                        color = colors.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(colors.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.lightLavender
                                ) {
                                    Text(
                                        text = "Continue",
                                        color = colors.primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.bgMain,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenDevicePicker() }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.lightLavender),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Smartphone,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (accounts.isNotEmpty()) {
                                        "Choose another Google account on device"
                                    } else {
                                        "Select Google account from device"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primaryText
                                )
                                Text(
                                    text = "Opens Android system Google account selector",
                                    fontSize = 11.sp,
                                    color = colors.secondaryText
                                )
                            }
                        }
                    }
                }

                item {
                    if (!isAddingAnother) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.cardBg,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { isAddingAnother = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(colors.bgSecondary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = colors.secondaryText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Use another account",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.primaryText
                                    )
                                    Text(
                                        text = "Enter a Gmail or Google Workspace address",
                                        fontSize = 11.sp,
                                        color = colors.secondaryText
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.bgMain,
                            border = BorderStroke(1.dp, colors.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Add Google Account",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primaryText
                                )
                                OutlinedTextField(
                                    value = customEmail,
                                    onValueChange = {
                                        customEmail = it
                                        customError = ""
                                    },
                                    placeholder = { Text("name@gmail.com", fontSize = 12.sp, color = colors.secondaryText) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primary,
                                        unfocusedBorderColor = colors.border,
                                        focusedContainerColor = colors.cardBg,
                                        unfocusedContainerColor = colors.cardBg,
                                        focusedTextColor = colors.primaryText,
                                        unfocusedTextColor = colors.primaryText
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (customError.isNotBlank()) {
                                    Text(
                                        text = customError,
                                        fontSize = 11.sp,
                                        color = colors.errorText,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        isAddingAnother = false
                                        customEmail = ""
                                        customError = ""
                                    }) {
                                        Text("Cancel", color = colors.secondaryText, fontSize = 12.sp)
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            val clean = customEmail.trim().lowercase()
                                            if (!clean.contains("@") || !clean.contains(".")) {
                                                customError = "Please enter a valid Google email address."
                                            } else {
                                                val name = formatDisplayNameFromEmail(clean)
                                                onSelectAccount(
                                                    GoogleAccountItem(
                                                        id = stableAccountHashId(clean),
                                                        email = clean,
                                                        displayName = name,
                                                        photoUrl = buildAvatarUrl(name),
                                                        authProvider = "google-one-tap"
                                                    )
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text("Continue", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider(color = colors.border)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Shield,
                    contentDescription = null,
                    tint = colors.success,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Google shares your name, email, and avatar with Lokify.",
                    fontSize = 11.sp,
                    color = colors.secondaryText
                )
            }
        }
    }
}
