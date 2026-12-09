package com.rev0nix.civictrack.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.R
import com.rev0nix.civictrack.model.LocationUiState
import com.rev0nix.civictrack.model.getStatusStyle
import com.rev0nix.civictrack.theme.LokifyTheme

@Composable
fun LokifyLogo(
    size: Dp = 44.dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val colors = LokifyTheme.colors
    Image(
        painter = painterResource(R.drawable.lokify_logo),
        contentDescription = "Lokify Logo",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .border(1.dp, colors.border, RoundedCornerShape(cornerRadius))
    )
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
        shadowElevation = 0.dp,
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
            HorizontalDivider(color = colors.divider)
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
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = colors.divider)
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

                // Prominent Center Report FAB (Round Button)
                Box(
                    modifier = Modifier
                        .offset(y = (-8).dp)
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                        .border(2.dp, colors.bgMain, CircleShape)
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
