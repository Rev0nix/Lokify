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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rev0nix.civictrack.model.CivicIssue
import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.services.NativeUpdaterService
import com.rev0nix.civictrack.theme.LokifyColors

@Composable
fun ProfileScreen(
    user: CivicUser,
    userLocality: String,
    issues: List<CivicIssue>,
    myIssuesCount: Int,
    onNavigateTab: (String) -> Unit,
    onLogout: () -> Unit,
    onCheckUpdate: () -> Unit,
    onShowMessage: (String, String) -> Unit,
    onUpdateProfile: (name: String, email: String, locality: String) -> Unit
) {
    val context = LocalContext.current
    val appVersion = remember { NativeUpdaterService.getInstalledVersion(context) }

    var isEditing by remember { mutableStateOf(false) }
    var editName by remember(user.name) { mutableStateOf(user.name) }
    var editEmail by remember(user.email) { mutableStateOf(user.email) }
    var editLocality by remember(userLocality) { mutableStateOf(userLocality) }
    var avatarError by remember { mutableStateOf(false) }

    val resolvedCount = issues.count {
        it.status == "Resolved" && (it.userEmail.equals(user.email, ignoreCase = true) || user.email.isBlank())
    }
    val activeCount = (myIssuesCount - resolvedCount).coerceAtLeast(0)

    val initials = if (user.isAdmin) {
        "WO"
    } else {
        user.name.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }.ifBlank { "CR" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LokifyColors.BgMain)
    ) {
        Surface(color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("Settings & Profile", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = LokifyColors.TextPrimary)
                Text(
                    text = if (user.isAdmin) "Ward administrative controls and account settings" else "Citizen account, notifications, and preferences",
                    fontSize = 12.sp,
                    color = LokifyColors.TextMuted
                )
            }
        }
        HorizontalDivider(color = LokifyColors.BorderSubtle)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (user.isAdmin) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = LokifyColors.PrimaryIndigoSoft,
                    border = BorderStroke(1.dp, LokifyColors.PrimaryIndigoBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(LokifyColors.PrimaryIndigo),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("WARD OFFICER ACTIVE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LokifyColors.PrimaryIndigoDark)
                                Text("Official municipal control over report cards active", fontSize = 11.sp, color = LokifyColors.TextSecondary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, LokifyColors.RoseBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onLogout() }
                        ) {
                            Text(
                                "Sign Out",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LokifyColors.RoseDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Profile Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (user.avatarUrl.isNotBlank() && !avatarError) {
                                AsyncImage(
                                    model = user.avatarUrl,
                                    contentDescription = user.name,
                                    contentScale = ContentScale.Crop,
                                    onError = { avatarError = true },
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(1.dp, LokifyColors.PrimaryIndigoBorder, RoundedCornerShape(18.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (user.isAdmin) LokifyColors.PrimaryIndigo else LokifyColors.PrimaryIndigoSoft)
                                        .border(
                                            1.dp,
                                            if (user.isAdmin) LokifyColors.PrimaryIndigo else LokifyColors.PrimaryIndigoBorder,
                                            RoundedCornerShape(18.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = initials,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (user.isAdmin) Color.White else LokifyColors.PrimaryIndigo
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = user.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = LokifyColors.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = if (user.isAdmin) LokifyColors.PrimaryIndigoSoft else LokifyColors.EmeraldSoft,
                                        border = BorderStroke(
                                            1.dp,
                                            if (user.isAdmin) LokifyColors.PrimaryIndigoBorder else LokifyColors.EmeraldBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                if (user.isAdmin) Icons.Default.Shield else Icons.Default.Person,
                                                contentDescription = null,
                                                tint = if (user.isAdmin) LokifyColors.PrimaryIndigoDark else LokifyColors.EmeraldDark,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = if (user.isAdmin) "ADMIN" else if (user.isGoogleUser) "GOOGLE" else "CITIZEN",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (user.isAdmin) LokifyColors.PrimaryIndigoDark else LokifyColors.EmeraldDark
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(12.dp))
                                    Text(user.email, fontSize = 12.sp, color = LokifyColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = LokifyColors.SecondaryEmerald, modifier = Modifier.size(12.dp))
                                    Text(userLocality, fontSize = 12.sp, color = LokifyColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = LokifyColors.BgMain,
                            border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { isEditing = !isEditing }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = LokifyColors.TextSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (isEditing) {
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = LokifyColors.BgSecondary)
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Edit Profile", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextPrimary)
                            OutlinedTextField(
                                value = editName,
                                onValueChange = { editName = it },
                                label = { Text("Display Name", fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LokifyColors.PrimaryIndigo, unfocusedBorderColor = LokifyColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editEmail,
                                onValueChange = { editEmail = it },
                                label = { Text("Email", fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LokifyColors.PrimaryIndigo, unfocusedBorderColor = LokifyColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = editLocality,
                                onValueChange = { editLocality = it },
                                label = { Text("Locality", fontSize = 11.sp) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = LokifyColors.PrimaryIndigo, unfocusedBorderColor = LokifyColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onUpdateProfile(
                                            editName.trim().ifBlank { user.name },
                                            editEmail.trim().ifBlank { user.email },
                                            editLocality.trim().ifBlank { userLocality }
                                        )
                                        isEditing = false
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = LokifyColors.PrimaryIndigo),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Save Changes", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Button(
                                    onClick = { isEditing = false },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LokifyColors.BgSecondary,
                                        contentColor = LokifyColors.TextSecondary
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = LokifyColors.BgSecondary)
                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProfileStatBox(myIssuesCount.toString(), "REPORTS", LokifyColors.BgMain, LokifyColors.BorderSubtle, LokifyColors.TextPrimary, LokifyColors.TextMuted, Modifier.weight(1f))
                        ProfileStatBox(resolvedCount.toString(), "RESOLVED", LokifyColors.EmeraldSoft, LokifyColors.EmeraldBorder, LokifyColors.SecondaryEmerald, LokifyColors.EmeraldDark, Modifier.weight(1f))
                        ProfileStatBox(activeCount.toString(), "ACTIVE", LokifyColors.AmberSoft, LokifyColors.AmberBorder, LokifyColors.Amber, Color(0xFFB45309), Modifier.weight(1f))
                    }
                }
            }

            // Activity & Alerts Section
            Text("Activity & Alerts", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextMuted, modifier = Modifier.padding(horizontal = 4.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        label = "My Reports",
                        subtitle = null,
                        badge = if (myIssuesCount > 0) myIssuesCount.toString() else null,
                        onClick = { onNavigateTab("my-issues") }
                    )
                    HorizontalDivider(color = LokifyColors.BgSecondary)
                    ProfileMenuRow(
                        icon = Icons.Default.Bookmark,
                        label = "Saved Issues",
                        subtitle = null,
                        badge = null,
                        onClick = { onShowMessage("Saved Issues", "Showing your saved issues in this session.") }
                    )
                    HorizontalDivider(color = LokifyColors.BgSecondary)
                    ProfileMenuRow(
                        icon = Icons.Default.Notifications,
                        label = "Notifications",
                        subtitle = "Real-time issue status updates & alerts",
                        badge = null,
                        onClick = { onNavigateTab("alerts") }
                    )
                }
            }

            // Preferences & App Section
            Text("Preferences & App", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LokifyColors.TextMuted, modifier = Modifier.padding(horizontal = 4.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Default.CloudDownload,
                        label = "Software Update",
                        subtitle = "Version $appVersion · Tap to check updates",
                        badge = "v$appVersion",
                        onClick = onCheckUpdate
                    )
                    HorizontalDivider(color = LokifyColors.BgSecondary)
                    ProfileMenuRow(
                        icon = Icons.Default.Explore,
                        label = "Location Accuracy",
                        subtitle = "High accuracy native Android GPS enabled",
                        badge = null,
                        onClick = { onShowMessage("Location Accuracy", "High-Accuracy native Android LocationManager & Geocoder active.") }
                    )
                    HorizontalDivider(color = LokifyColors.BgSecondary)
                    ProfileMenuRow(
                        icon = Icons.Default.Shield,
                        label = "Privacy & Security",
                        subtitle = "Encrypted & Play Protect Verified",
                        badge = null,
                        onClick = { onShowMessage("Privacy & Security", "Lokify is pure native Android with minimal verified permissions.") }
                    )
                    HorizontalDivider(color = LokifyColors.BgSecondary)
                    ProfileMenuRow(
                        icon = Icons.Default.Info,
                        label = "About Lokify",
                        subtitle = "v$appVersion · Civic Grievance Tracker",
                        badge = null,
                        onClick = { onShowMessage("About Lokify", "Lokify v$appVersion\nPure Native Android Civic Grievance & Municipal Issue Redressal Platform.") }
                    )
                }
            }

            // Sign Out
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.dp, LokifyColors.BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onLogout() }
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = LokifyColors.RoseDark, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign out", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = LokifyColors.RoseDark)
                }
            }
        }
    }
}

@Composable
private fun ProfileStatBox(
    value: String,
    label: String,
    bg: Color,
    border: Color,
    valueColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = valueColor)
            Text(label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = labelColor)
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    label: String,
    subtitle: String?,
    badge: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(LokifyColors.PrimaryIndigoSoft)
                    .border(1.dp, LokifyColors.PrimaryIndigoBorder, RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = LokifyColors.PrimaryIndigo, modifier = Modifier.size(17.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = LokifyColors.TextPrimary)
                if (!subtitle.isNullOrBlank()) {
                    Text(subtitle, fontSize = 11.sp, color = LokifyColors.TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (!badge.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = LokifyColors.PrimaryIndigoSoft,
                border = BorderStroke(1.dp, LokifyColors.PrimaryIndigoBorder)
            ) {
                Text(
                    badge,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LokifyColors.PrimaryIndigoDark,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        } else {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = LokifyColors.TextMuted, modifier = Modifier.size(17.dp))
        }
    }
}
