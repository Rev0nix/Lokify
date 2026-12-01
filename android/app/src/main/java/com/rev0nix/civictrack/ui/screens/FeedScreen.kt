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
import com.rev0nix.civictrack.theme.LokifyColors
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
    var activeCategory by remember { mutableStateOf("all") }
    var activeStatus by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearch by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf("list") } // "list" | "map"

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
            .background(LokifyColors.BgMain)
    ) {
        // Pinned Header & Filter Strip
        Surface(
            color = Color.White.copy(alpha = 0.96f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Community Feed",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = LokifyColors.TextPrimary
                        )
                        Text(
                            text = "Reports and updates near your neighborhood",
                            fontSize = 11.sp,
                            color = LokifyColors.TextMuted
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // List / Map Switch
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LokifyColors.BgSecondary,
                            border = BorderStroke(1.dp, LokifyColors.BorderSubtle)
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

                        // Search button
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (showSearch || searchQuery.isNotBlank()) LokifyColors.PrimaryIndigoSoft else LokifyColors.BgSecondary,
                            border = BorderStroke(
                                1.dp,
                                if (showSearch || searchQuery.isNotBlank()) LokifyColors.PrimaryIndigoBorder else LokifyColors.BorderSubtle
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
                                    tint = if (showSearch || searchQuery.isNotBlank()) LokifyColors.PrimaryIndigo else LokifyColors.TextMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Officer Banner
                if (isAdmin) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LokifyColors.PrimaryIndigoSoft,
                        border = BorderStroke(1.dp, LokifyColors.PrimaryIndigoBorder),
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
                                        .background(LokifyColors.PrimaryIndigo),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                }
                                Column {
                                    Text(
                                        text = "WARD OFFICER VIEW",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LokifyColors.PrimaryIndigoDark
                                    )
                                    Text(
                                        text = "Tap any report card to manage status",
                                        fontSize = 11.sp,
                                        color = LokifyColors.TextSecondary,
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
                                    color = Color.White,
                                    border = BorderStroke(1.dp, LokifyColors.PrimaryIndigoBorder),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onExportCsv() }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.Download, contentDescription = null, tint = LokifyColors.PrimaryIndigoDark, modifier = Modifier.size(12.dp))
                                        Text("CSV", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = LokifyColors.PrimaryIndigoDark)
                                    }
                                }
                                Text(
                                    text = "Exit",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LokifyColors.RoseDark,
                                    modifier = Modifier
                                        .clickable { onExitAdmin() }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                // 4 Metric Tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetricTile("TOTAL", totalCount, LokifyColors.BgMain, LokifyColors.BorderSubtle, LokifyColors.TextMuted, LokifyColors.TextPrimary, Modifier.weight(1f))
                    MetricTile("OPEN", openCount, LokifyColors.RoseSoft, LokifyColors.RoseBorder, LokifyColors.RoseDark, LokifyColors.RoseDark, Modifier.weight(1f))
                    MetricTile("ACTIVE", inProgressCount, LokifyColors.AmberSoft, LokifyColors.AmberBorder, Color(0xFFB45309), LokifyColors.Amber, Modifier.weight(1f))
                    MetricTile("FIXED", resolvedCount, LokifyColors.EmeraldSoft, LokifyColors.EmeraldBorder, LokifyColors.EmeraldDark, LokifyColors.SecondaryEmerald, Modifier.weight(1f))
                }

                if (showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search reports by title, location or ID...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = LokifyColors.TextMuted, modifier = Modifier.size(16.dp)) },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                Text(
                                    text = "Clear",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = LokifyColors.PrimaryIndigo,
                                    modifier = Modifier
                                        .clickable { searchQuery = "" }
                                        .padding(end = 10.dp)
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LokifyColors.PrimaryIndigo,
                            unfocusedBorderColor = LokifyColors.BorderSubtle,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = LokifyColors.BgMain
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Category Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (cat in CIVIC_CATEGORIES) {
                        val selected = activeCategory == cat.id
                        Surface(
                            shape = CircleShape,
                            color = if (selected) LokifyColors.PrimaryIndigo else LokifyColors.BgMain,
                            border = BorderStroke(
                                1.dp,
                                if (selected) LokifyColors.PrimaryIndigo else LokifyColors.BorderSubtle
                            ),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { activeCategory = cat.id }
                        ) {
                            Text(
                                text = cat.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) Color.White else LokifyColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
                        color = LokifyColors.BgSecondary,
                        border = BorderStroke(1.dp, LokifyColors.BorderSubtle)
                    ) {
                        Row(modifier = Modifier.padding(2.dp)) {
                            listOf("All", "Open", "In Progress", "Resolved").forEach { st ->
                                val selected = activeStatus == st
                                Surface(
                                    shape = RoundedCornerShape(9.dp),
                                    color = if (selected) Color.White else Color.Transparent,
                                    shadowElevation = if (selected) 1.dp else 0.dp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .clickable { activeStatus = st }
                                ) {
                                    Text(
                                        text = st,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) LokifyColors.TextPrimary else LokifyColors.TextMuted,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "${filteredIssues.size} ${if (filteredIssues.size == 1) "report" else "reports"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = LokifyColors.TextMuted
                    )
                }
            }
        }
        HorizontalDivider(color = LokifyColors.BorderSubtle)

        // Content: Map or List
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
                    color = Color.White,
                    border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(LokifyColors.PrimaryIndigoSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = LokifyColors.PrimaryIndigo)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("No reports found", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "No issues match the selected category or status filter in this locality.",
                            fontSize = 12.sp,
                            color = LokifyColors.TextMuted
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                activeCategory = "all"
                                activeStatus = "All"
                                searchQuery = ""
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LokifyColors.PrimaryIndigoSoft,
                                contentColor = LokifyColors.PrimaryIndigoDark
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset filters", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { onSelectIssue(issue) }
                    ) {
                        Column {
                            // Card Image
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .background(LokifyColors.BgSecondary)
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
                                                    Color(0x22000000),
                                                    Color.Transparent,
                                                    Color(0x550F172A)
                                                )
                                            )
                                        )
                                )

                                // Top Left Badges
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

                                // Top Right Locality Pill
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = locality,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = LokifyColors.TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (isAdmin) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = LokifyColors.PrimaryIndigo.copy(alpha = 0.94f),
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
                                            Text("Officer Control", fontSize = 10.sp, color = Color(0xFFE0E7FF))
                                        }
                                    }
                                }
                            }

                            // Card Body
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
                                        color = LokifyColors.PrimaryIndigoSoft
                                    ) {
                                        Text(
                                            text = formatIssueId(issue.id),
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = LokifyColors.PrimaryIndigo,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = getCategoryName(issue.categoryId),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = LokifyColors.TextSecondary
                                    )
                                    Text("·", color = LokifyColors.TextMuted)
                                    Text(
                                        text = getRelativeTime(issue.createdAt),
                                        fontSize = 12.sp,
                                        color = LokifyColors.TextMuted
                                    )
                                }

                                Text(
                                    text = issue.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = LokifyColors.TextPrimary
                                )

                                if (issue.description.isNotBlank()) {
                                    Text(
                                        text = issue.description,
                                        fontSize = 12.sp,
                                        color = LokifyColors.TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 17.sp
                                    )
                                }

                                if (isAdmin && !issue.userEmail.isNullOrBlank()) {
                                    HorizontalDivider(color = LokifyColors.BgSecondary, modifier = Modifier.padding(top = 4.dp))
                                    Text(
                                        text = "By: ${issue.userEmail}",
                                        fontSize = 11.sp,
                                        color = LokifyColors.TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            HorizontalDivider(color = LokifyColors.BgSecondary)

                            // Bottom Bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(LokifyColors.BgMain.copy(alpha = 0.7f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isUpvoted) LokifyColors.PrimaryIndigoSoft else Color.White,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isUpvoted) LokifyColors.PrimaryIndigoBorder else LokifyColors.BorderSubtle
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
                                            tint = if (isUpvoted) LokifyColors.PrimaryIndigo else LokifyColors.TextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = issue.upvotes.toString(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isUpvoted) LokifyColors.PrimaryIndigoDark else LokifyColors.TextSecondary
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.White,
                                        border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .clickable { onShareIssue(issue) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Share, contentDescription = "Share", tint = LokifyColors.TextMuted, modifier = Modifier.size(14.dp))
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
                                            color = LokifyColors.PrimaryIndigo
                                        )
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(13.dp))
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
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) Color.White else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (selected) LokifyColors.PrimaryIndigo else LokifyColors.TextMuted,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) LokifyColors.PrimaryIndigo else LokifyColors.TextMuted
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
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = labelColor)
            Text(count.toString(), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
        }
    }
}
