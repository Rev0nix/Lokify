package com.rev0nix.civictrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.rev0nix.civictrack.R
import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.model.GoogleAccountItem
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.model.formatDisplayNameFromEmail
import com.rev0nix.civictrack.theme.LokifyTheme
import com.rev0nix.civictrack.ui.components.GoogleAccountChooserBottomSheet
import com.rev0nix.civictrack.ui.components.GoogleGLogo
import com.rev0nix.civictrack.ui.components.LokifyLogo

@Composable
fun AuthScreen(
    discoveredGoogleAccounts: List<GoogleAccountItem>,
    onLaunchSystemGooglePicker: () -> Unit,
    onLogin: (CivicUser) -> Unit
) {
    val colors = LokifyTheme.colors
    var activeTab by remember { mutableStateOf("citizen") }
    var citizenEmail by remember { mutableStateOf("") }
    var officerEmail by remember { mutableStateOf("") }
    var officerPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showGoogleChooser by remember { mutableStateOf(false) }

    val primaryOneTapAccount = discoveredGoogleAccounts.firstOrNull()

    fun finishGoogleLogin(acc: GoogleAccountItem) {
        showGoogleChooser = false
        val ts = System.currentTimeMillis()
        val user = CivicUser(
            id = acc.id,
            name = acc.displayName.ifBlank { formatDisplayNameFromEmail(acc.email) },
            email = acc.email.trim().lowercase(),
            role = "citizen",
            authProvider = acc.authProvider.ifBlank { "google-native" },
            avatarUrl = acc.photoUrl.ifBlank { buildAvatarUrl(acc.displayName) },
            token = acc.idToken.ifBlank { "google_session_$ts" },
            loginTime = ts.toString()
        )
        onLogin(user)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgMain)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            colors.lightLavender,
                            colors.bgMain
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Cover Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(R.drawable.hero_cover),
                        contentDescription = "Lokify Cover",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Transparent,
                                        Color(0xA610131D)
                                    )
                                )
                            )
                    )

                    Surface(
                        shape = CircleShape,
                        color = colors.cardBg.copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = colors.success,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Smart Civic Tracker",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LokifyLogo(size = 38.dp, cornerRadius = 11.dp)
                        Column {
                            Text(
                                text = "Welcome to Lokify",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = "Report civic issues & track live repairs",
                                fontSize = 11.sp,
                                color = Color(0xFFE2E5ED)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Main Auth Card
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = colors.cardBg,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.bgSecondary,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TabButton(
                                label = "Citizen Login",
                                icon = Icons.Default.Person,
                                selected = activeTab == "citizen",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activeTab = "citizen"
                                    errorMessage = ""
                                }
                            )
                            TabButton(
                                label = "Ward Officer",
                                icon = Icons.Default.Shield,
                                selected = activeTab == "officer",
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    activeTab = "officer"
                                    errorMessage = ""
                                }
                            )
                        }
                    }

                    if (errorMessage.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.errorSoft,
                            border = BorderStroke(1.dp, colors.errorBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = colors.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = errorMessage,
                                    fontSize = 12.sp,
                                    color = colors.errorText
                                )
                            }
                        }
                    }

                    if (activeTab == "citizen") {
                        if (primaryOneTapAccount != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.lightLavender,
                                border = BorderStroke(1.dp, colors.lavenderBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { finishGoogleLogin(primaryOneTapAccount) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box {
                                            val hasPhoto = primaryOneTapAccount.photoUrl.isNotBlank() &&
                                                !primaryOneTapAccount.photoUrl.contains("ui-avatars.com")
                                            if (hasPhoto) {
                                                AsyncImage(
                                                    model = primaryOneTapAccount.photoUrl,
                                                    contentDescription = primaryOneTapAccount.displayName,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = primaryOneTapAccount.displayName.take(1).uppercase(),
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.cardBg)
                                                    .border(1.dp, colors.border, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                GoogleGLogo(Modifier.size(10.dp))
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Continue as ${primaryOneTapAccount.displayName}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.primaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = primaryOneTapAccount.email,
                                                fontSize = 11.sp,
                                                color = colors.secondaryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.bgMain,
                            border = BorderStroke(1.dp, colors.border),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showGoogleChooser = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 13.dp, horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                GoogleGLogo(Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = if (primaryOneTapAccount != null) {
                                        "Use another Google account"
                                    } else {
                                        "Continue with Google"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.primaryText
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                            Text(
                                text = "OR SIGN IN WITH EMAIL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.secondaryText
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = colors.border)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Email Address",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.secondaryText
                            )
                            OutlinedTextField(
                                value = citizenEmail,
                                onValueChange = { citizenEmail = it },
                                placeholder = { Text("you@example.com", fontSize = 12.sp, color = colors.secondaryText) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Email,
                                        contentDescription = null,
                                        tint = colors.secondaryText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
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

                        Button(
                            onClick = {
                                val clean = citizenEmail.trim().lowercase()
                                if (clean.isBlank()) {
                                    errorMessage = "Please enter your email address to continue."
                                } else if (!clean.contains("@") || !clean.contains(".")) {
                                    errorMessage = "Please enter a valid email address (e.g. name@domain.com)."
                                } else {
                                    val name = formatDisplayNameFromEmail(clean)
                                    val ts = System.currentTimeMillis()
                                    onLogin(
                                        CivicUser(
                                            id = "usr_$ts",
                                            name = name,
                                            email = clean,
                                            role = "citizen",
                                            authProvider = "email",
                                            avatarUrl = buildAvatarUrl(name),
                                            token = "session_$ts",
                                            loginTime = ts.toString()
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continue with Email", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.lightLavender,
                            border = BorderStroke(1.dp, colors.lavenderBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.VerifiedUser,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Official municipal officer login for grievance inspection and status updates.",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.primaryText
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Official Email Address",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.secondaryText
                            )
                            OutlinedTextField(
                                value = officerEmail,
                                onValueChange = { officerEmail = it },
                                placeholder = { Text("officer@municipality.gov", fontSize = 12.sp, color = colors.secondaryText) },
                                leadingIcon = {
                                    Icon(Icons.Default.Email, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(16.dp))
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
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

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Password",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.secondaryText
                            )
                            OutlinedTextField(
                                value = officerPassword,
                                onValueChange = { officerPassword = it },
                                placeholder = { Text("Enter officer password", fontSize = 12.sp, color = colors.secondaryText) },
                                leadingIcon = {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(16.dp))
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = "Toggle password",
                                            tint = colors.secondaryText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                },
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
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

                        Button(
                            onClick = {
                                val mail = officerEmail.trim()
                                val pass = officerPassword.trim()
                                if (mail.isBlank() || !mail.contains("@")) {
                                    errorMessage = "Please enter your official municipal email address."
                                } else if (pass.length < 4) {
                                    errorMessage = "Invalid credentials. Please verify your municipal email and password."
                                } else {
                                    val ts = System.currentTimeMillis()
                                    onLogin(
                                        CivicUser(
                                            id = "adm_$ts",
                                            name = "Ward Inspection Officer",
                                            email = mail,
                                            role = "admin",
                                            authProvider = "officer",
                                            token = "admin_session_$ts",
                                            loginTime = ts.toString()
                                        )
                                    )
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            contentPadding = PaddingValues(vertical = 13.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Sign In as Ward Officer", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = "Lokify Civic Infrastructure · Verified Native Android",
                fontSize = 11.sp,
                color = colors.secondaryText
            )
        }
    }

    if (showGoogleChooser) {
        GoogleAccountChooserBottomSheet(
            accounts = discoveredGoogleAccounts,
            onDismiss = { showGoogleChooser = false },
            onSelectAccount = { acc -> finishGoogleLogin(acc) },
            onOpenDevicePicker = {
                showGoogleChooser = false
                onLaunchSystemGooglePicker()
            }
        )
    }
}

@Composable
private fun TabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = LokifyTheme.colors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.cardBg else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, colors.border) else null,
        shadowElevation = if (selected) 1.dp else 0.dp,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) colors.primary else colors.secondaryText,
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) colors.primary else colors.secondaryText
            )
        }
    }
}
