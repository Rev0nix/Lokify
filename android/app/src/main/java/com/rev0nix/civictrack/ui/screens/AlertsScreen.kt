package com.rev0nix.civictrack.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.model.ActivityAlert
import com.rev0nix.civictrack.model.formatIssueId
import com.rev0nix.civictrack.model.getRelativeTime
import com.rev0nix.civictrack.model.parseIsoTimestampMillis
import com.rev0nix.civictrack.theme.LokifyTheme
import java.util.Calendar

@Composable
fun AlertsScreen(
    alerts: List<ActivityAlert>,
    onMarkAllRead: () -> Unit,
    onMarkRead: (String) -> Unit,
    onSelectAlert: (ActivityAlert) -> Unit,
    onBack: () -> Unit
) {
    val colors = LokifyTheme.colors
    val unreadCount = alerts.count { !it.read }

    val grouped = remember(alerts) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis
        val yesterdayStart = todayStart - 24L * 60 * 60 * 1000
        val today = mutableListOf<ActivityAlert>()
        val yesterday = mutableListOf<ActivityAlert>()
        val earlier = mutableListOf<ActivityAlert>()
        for (a in alerts) {
            val ms = parseIsoTimestampMillis(a.createdAt)
            when {
                ms >= todayStart -> today.add(a)
                ms >= yesterdayStart -> yesterday.add(a)
                else -> earlier.add(a)
            }
        }
        Triple(today, yesterday, earlier)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgMain)
    ) {
        Surface(color = colors.cardBg, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.bgSecondary,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onBack() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.secondaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            "Updates & Alerts",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.primaryText
                        )
                        Text(
                            "Status dispatch notices & municipal actions",
                            fontSize = 11.sp,
                            color = colors.mutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (unreadCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.lightLavender,
                        border = BorderStroke(1.dp, colors.lavenderBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onMarkAllRead() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                "Mark all read",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = colors.border)

        if (alerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.lightLavender),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No alerts yet",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primaryText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Updates regarding your reports and municipal notifications will appear here.",
                            fontSize = 12.sp,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (grouped.first.isNotEmpty()) {
                    item { SectionLabel("Today") }
                    items(grouped.first, key = { it.id }) { alert ->
                        AlertRowCard(alert, onClick = {
                            onMarkRead(alert.id)
                            onSelectAlert(alert)
                        })
                    }
                }
                if (grouped.second.isNotEmpty()) {
                    item { SectionLabel("Yesterday") }
                    items(grouped.second, key = { it.id }) { alert ->
                        AlertRowCard(alert, onClick = {
                            onMarkRead(alert.id)
                            onSelectAlert(alert)
                        })
                    }
                }
                if (grouped.third.isNotEmpty()) {
                    item { SectionLabel("Earlier") }
                    items(grouped.third, key = { it.id }) { alert ->
                        AlertRowCard(alert, onClick = {
                            onMarkRead(alert.id)
                            onSelectAlert(alert)
                        })
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    val colors = LokifyTheme.colors
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = colors.mutedText,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

private data class AlertVisualStyle(
    val icon: ImageVector,
    val bg: Color,
    val border: Color,
    val tint: Color
)

@Composable
private fun AlertRowCard(
    alert: ActivityAlert,
    onClick: () -> Unit
) {
    val colors = LokifyTheme.colors
    val isUnread = !alert.read
    val style = when {
        alert.status == "Resolved" || alert.type == "resolved" -> AlertVisualStyle(
            Icons.Default.CheckCircle,
            colors.successSoft,
            colors.successBorder,
            colors.success
        )
        alert.status == "In Progress" || alert.type == "work_started" -> AlertVisualStyle(
            Icons.Default.Build,
            colors.lightLavender,
            colors.lavenderBorder,
            colors.primary
        )
        alert.type == "reply" -> AlertVisualStyle(
            Icons.AutoMirrored.Filled.Message,
            colors.lightLavender,
            colors.lavenderBorder,
            colors.secondary
        )
        else -> AlertVisualStyle(
            Icons.Default.Info,
            colors.bgSecondary,
            colors.border,
            colors.primary
        )
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.cardBg,
        border = BorderStroke(
            1.dp,
            if (isUnread) colors.lavenderBorder else colors.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            if (isUnread) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(style.bg)
                        .border(1.dp, style.border, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(style.icon, contentDescription = null, tint = style.tint, modifier = Modifier.size(18.dp))
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (!alert.issueId.isNullOrBlank()) formatIssueId(alert.issueId) else "LOKIFY",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary
                        )
                        Text("·", color = colors.mutedText)
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = colors.mutedText, modifier = Modifier.size(11.dp))
                        Text(getRelativeTime(alert.createdAt), fontSize = 11.sp, color = colors.mutedText)
                    }
                    Text(alert.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                    Text(alert.description, fontSize = 12.sp, color = colors.secondaryText, lineHeight = 16.sp)
                }
            }
        }
    }
}
