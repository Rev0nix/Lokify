package com.rev0nix.civictrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rev0nix.civictrack.model.CIVIC_CATEGORIES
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

@Composable
fun FeedScreen(
    issues: List<CivicIssue>,
    addresses: Map<String, String>,
    userLat: Double?,
    userLng: Double?,
    upvotedIds: Set<String>,
    isAdmin: Boolean,
    preferredLayer: MapLayerType,
    onLayerChanged: (MapLayerType) -> Unit,
    onRefreshLocation: () -> Unit,
    onSelectIssue: (CivicIssue) -> Unit,
    onUpvote: (CivicIssue) -> Unit,
    onShareIssue: (CivicIssue) -> Unit,
    onExportCsv: () -> Unit,
    onExitAdmin: () -> Unit
) {
    val colors = LokifyTheme.colors
    var activeCategory by remember { mutableStateOf("all") }
    var activeStatus by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf("list") }

    val totalCount = issues.size
    val openCount = issues.count { it.status == "Submitted" || it.status == "Open" }
    val inProgressCount = issues.count { it.status == "In Progress" }
    val resolvedCount = issues.count { it.status == "Resolved" }

    val filteredIssues = remember(issues, activeCategory, activeStatus, searchQuery, addresses) {
        issues.filter { issue ->
            if (activeCategory != "all" && issue.categoryId.toString() != activeCategory) {
                return@filter false
            }
            when (activeStatus) {
                "Resolved" -> if (issue.status != "Resolved") return@filter false
                "In Progress" -> if (issue.status != "In Progress") return@filter false
                "Open" -> if (issue.status != "Open" && issue.status != "Submitted") return@filter false
            }
            val q = searchQuery.trim().lowercase()
            if (q.isNotEmpty()) {
                val matches = issue.title.lowercase().contains(q) ||
                    issue.description.lowercase().contains(q) ||
                    (addresses[issue.id]?.lowercase()?.contains(q) == true) ||
                    formatIssueId(issue.id).lowercase().contains(q) ||
                    (issue.userEmail?.lowercase()?.contains(q) == true)
                if (!matches) return@filter false
            }
            true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgMain)
    ) {
        Surface(
            color = colors.cardBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = "Community Feed",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.primaryText
                        )
                        Text(
                            text = "Reports and updates near your neighborhood",
                            fontSize = 11.sp,
                            color = colors.secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.bgSecondary,
                            border = BorderStroke(1.dp, colors.border)
                        ) {
                            Row(modifier = Modifier.padding(2.dp)) {
                                ViewModeChip(
                                    label = "List",
                                    icon = Icons.AutoMirrored.Filled.List,
                                    selected = viewMode == "list",
                                    onClick = { viewMode = "list" }
                                )
                                ViewModeChip(
                                    label = "Map",
                                    icon = Icons.Default.Map,
                                    selected = viewMode == "map",
                                    onClick = { viewMode = "map" }
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (showSearch || searchQuery.isNotBlank()) colors.lightLavender else colors.bgSecondary,
                            border = BorderStroke(
                                1.dp,
                                if (showSearch || searchQuery.isNotBlank()) colors.lavenderBorder else colors.border
                            ),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSearch = !showSearch }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = if (showSearch || searchQuery.isNotBlank()) colors.primary else colors.secondaryText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (isAdmin) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.lightLavender,
                        border = BorderStroke(1.dp, colors.lavenderBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(colors.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                                Column {
                                    Text(
                                        text = "WARD OFFICER VIEW",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.primary
                                    )
                                    Text(
                                        text = "Tap any report card to manage status",
                                        fontSize = 11.sp,
                                        color = colors.secondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.cardBg,
                                    border = BorderStroke(1.dp, colors.lavenderBorder),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onExportCsv() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, tint = colors.primary, modifier = Modifier.size(12.dp))
                                        Text("CSV", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
                                    }
                                }
                                Text(
                                    text = "Exit",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.errorText,
                                    modifier = Modifier
                                        .clickable { onExitAdmin() }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // 4 Statistics Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    MetricTile("TOTAL", totalCount, colors.bgMain, colors.border, colors.secondaryText, colors.primaryText, Modifier.weight(1f))
                    MetricTile("OPEN", openCount, colors.errorSoft, colors.errorBorder, colors.errorText, colors.errorText, Modifier.weight(1f))
                    MetricTile("ACTIVE", inProgressCount, colors.warningSoft, colors.warningBorder, colors.warningText, colors.warningText, Modifier.weight(1f))
                    MetricTile("FIXED", resolvedCount, colors.successSoft, colors.successBorder, colors.successText, colors.successText, Modifier.weight(1f))
                }

                if (showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search reports by title, location or ID...", fontSize = 12.sp, color = colors.secondaryText) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(16.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                Text(
                                    text = "Clear",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primary,
                                    modifier = Modifier
                                        .clickable { searchQuery = "" }
                                        .padding(end = 10.dp)
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.border,
                            focusedContainerColor = colors.cardBg,
                            unfocusedContainerColor = colors.bgMain,
                            focusedTextColor = colors.primaryText,
                            unfocusedTextColor = colors.primaryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Category Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    for (cat in CIVIC_CATEGORIES) {
                        val selected = activeCategory == cat.id
                        Surface(
                            shape = CircleShape,
                            color = if (selected) colors.primary else colors.bgMain,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.primary else colors.border
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { activeCategory = cat.id }
                        ) {
                            Text(
                                text = cat.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) Color.White else colors.secondaryText,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Status Filter Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.bgSecondary,
                        border = BorderStroke(1.dp, colors.border)
                    ) {
                        Row(modifier = Modifier.padding(2.dp)) {
                            listOf("All", "Open", "In Progress", "Resolved").forEach { st ->
                                val selected = activeStatus == st
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (selected) colors.cardBg else Color.Transparent,
                                    shadowElevation = if (selected) 1.dp else 0.dp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { activeStatus = st }
                                ) {
                                    Text(
                                        text = st,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) colors.primaryText else colors.secondaryText,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "${filteredIssues.size} ${if (filteredIssues.size == 1) "report" else "reports"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.secondaryText
                    )
                }
            }
        }
        HorizontalDivider(color = colors.border)

        if (viewMode == "map") {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                CivicMapView(
                    userLat = userLat,
                    userLng = userLng,
                    issues = filteredIssues,
                    addresses = addresses,
                    initialLayer = preferredLayer,
                    onLayerChanged = onLayerChanged,
                    onSelectIssue = onSelectIssue,
                    onRefreshLocation = onRefreshLocation,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else if (filteredIssues.isEmpty()) {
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
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(colors.lightLavender),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("No reports found", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "No issues match the selected category or status filter in this locality.",
                            fontSize = 12.sp,
                            color = colors.secondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = {
                                activeCategory = "all"
                                activeStatus = "All"
                                searchQuery = ""
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.lightLavender,
                                contentColor = colors.primary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text("Reset Filters", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredIssues, key = { it.id }) { issue ->
                    val isUpvoted = upvotedIds.contains(issue.id)
                    val locality = NativeLocationService.extractLocality(
                        addresses[issue.id],
                        issue.latitude,
                        issue.longitude
                    )
                    val imageSrc = issue.photoUrl ?: getCategoryIllustrationUrl(issue.categoryId)

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = colors.cardBg,
                        border = BorderStroke(1.dp, colors.border),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable { onSelectIssue(issue) }
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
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
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    colors.bgMain.copy(alpha = 0.14f),
                                                    Color.Transparent,
                                                    colors.bgMain.copy(alpha = 0.45f)
                                                )
                                            )
                                        )
                                )

                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusBadge(issue.status)
                                    PriorityBadge(issue.priority)
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = colors.cardBg.copy(alpha = 0.94f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = colors.primary, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = locality,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (isAdmin) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.primary.copy(alpha = 0.94f),
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                Text("Tap card to manage report", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                            }
                                            Text("Officer Control", fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f))
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = colors.lightLavender
                                    ) {
                                        Text(
                                            text = formatIssueId(issue.id),
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = colors.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = getCategoryName(issue.categoryId),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.secondaryText
                                    )
                                    Text("·", color = colors.mutedText)
                                    Text(
                                        text = getRelativeTime(issue.createdAt),
                                        fontSize = 12.sp,
                                        color = colors.mutedText
                                    )
                                }

                                Text(
                                    text = issue.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primaryText
                                )

                                if (issue.description.isNotBlank()) {
                                    Text(
                                        text = issue.description,
                                        fontSize = 12.sp,
                                        color = colors.secondaryText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 17.sp
                                    )
                                }

                                if (isAdmin && !issue.userEmail.isNullOrBlank()) {
                                    HorizontalDivider(color = colors.border, modifier = Modifier.padding(top = 4.dp))
                                    Text(
                                        text = "By: ${issue.userEmail}",
                                        fontSize = 11.sp,
                                        color = colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            HorizontalDivider(color = colors.border)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(colors.bgMain.copy(alpha = 0.7f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isUpvoted) colors.lightLavender else colors.cardBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isUpvoted) colors.lavenderBorder else colors.border
                                    ),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { onUpvote(issue) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isUpvoted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                                            contentDescription = "Upvote",
                                            tint = if (isUpvoted) colors.primary else colors.secondaryText,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = issue.upvotes.toString(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isUpvoted) colors.primary else colors.secondaryText
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.cardBg,
                                        border = BorderStroke(1.dp, colors.border),
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .clickable { onShareIssue(issue) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Share, contentDescription = "Share", tint = colors.secondaryText, modifier = Modifier.size(14.dp))
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onSelectIssue(issue) }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isAdmin) "Manage" else "View Details",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primary
                                        )
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = colors.primary, modifier = Modifier.size(13.dp))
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
private fun ViewModeChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LokifyTheme.colors
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) colors.cardBg else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) colors.primary else colors.secondaryText,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) colors.primary else colors.secondaryText
            )
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    count: Int,
    bg: Color,
    border: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = labelColor, letterSpacing = 0.5.sp)
            Spacer(Modifier.height(2.dp))
            Text(count.toString(), fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
        }
    }
}
