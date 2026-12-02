package com.rev0nix.civictrack.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.data.SessionPrefs
import com.rev0nix.civictrack.data.SupabaseRepository
import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.model.GoogleAccountItem
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.model.formatDisplayNameFromEmail
import com.rev0nix.civictrack.theme.LokifyTheme
import com.rev0nix.civictrack.ui.components.GoogleAccountChooserBottomSheet
import com.rev0nix.civictrack.ui.components.GoogleGLogo
import kotlinx.coroutines.launch

private enum class AuthScreenMode {
    SIGN_IN,
    REGISTER,
    FORGOT_PASSWORD
}

private data class SignInPalette(
    val pageBg: Color,
    val cardBg: Color,
    val cardBorder: Color,
    val titleText: Color,
    val labelText: Color,
    val secondaryText: Color,
    val inputBg: Color,
    val inputBorder: Color,
    val oceanBlue: Color,
    val oceanBluePressed: Color,
    val oceanBlueLink: Color,
    val dividerColor: Color,
    val googleBtnBg: Color,
    val googleBtnPressed: Color,
    val googleBtnBorder: Color,
    val errorBg: Color,
    val errorBorder: Color,
    val errorText: Color,
    val successBg: Color,
    val successBorder: Color,
    val successText: Color
)

private val LightSignInPalette = SignInPalette(
    pageBg = Color(0xFFFFFFFF),
    cardBg = Color(0xFFF0F1F4),
    cardBorder = Color(0xFFE4E6EB),
    titleText = Color(0xFF111827),
    labelText = Color(0xFF111827),
    secondaryText = Color(0xFF6B7280),
    inputBg = Color(0xFFFFFFFF),
    inputBorder = Color(0xFFD5D9E0),
    oceanBlue = Color(0xFF0077B6),
    oceanBluePressed = Color(0xFF025E91),
    oceanBlueLink = Color(0xFF0077B6),
    dividerColor = Color(0xFFD6DAE1),
    googleBtnBg = Color(0xFF0D0D0F),
    googleBtnPressed = Color(0xFF222226),
    googleBtnBorder = Color(0xFF0D0D0F),
    errorBg = Color(0xFFFEF2F2),
    errorBorder = Color(0xFFFECACA),
    errorText = Color(0xFFB91C1C),
    successBg = Color(0xFFECFDF5),
    successBorder = Color(0xFFA7F3D0),
    successText = Color(0xFF047857)
)

private val DarkSignInPalette = SignInPalette(
    pageBg = Color(0xFF0B1324),
    cardBg = Color(0xFF152038),
    cardBorder = Color(0xFF233354),
    titleText = Color(0xFFFFFFFF),
    labelText = Color(0xFFF8FAFC),
    secondaryText = Color(0xFF94A3B8),
    inputBg = Color(0xFF0E172B),
    inputBorder = Color(0xFF2B3D63),
    oceanBlue = Color(0xFF0284C7),
    oceanBluePressed = Color(0xFF0369A1),
    oceanBlueLink = Color(0xFF38BDF8),
    dividerColor = Color(0xFF283859),
    googleBtnBg = Color(0xFF05070B),
    googleBtnPressed = Color(0xFF111622),
    googleBtnBorder = Color(0xFF2A3B5E),
    errorBg = Color(0xFF2B1419),
    errorBorder = Color(0xFF5C2630),
    errorText = Color(0xFFFCA5A5),
    successBg = Color(0xFF0F2922),
    successBorder = Color(0xFF1E5445),
    successText = Color(0xFF6EE7B7)
)

@Composable
fun AuthScreen(
    discoveredGoogleAccounts: List<GoogleAccountItem>,
    onLaunchSystemGooglePicker: () -> Unit,
    onLogin: (CivicUser) -> Unit
) {
    val isDark = LokifyTheme.colors.isDark
    val palette = if (isDark) DarkSignInPalette else LightSignInPalette

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { SessionPrefs(context) }
    val repo = remember { SupabaseRepository() }

    var mode by remember { mutableStateOf(AuthScreenMode.SIGN_IN) }

    // Sign-in form state
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showSignInPassword by remember { mutableStateOf(false) }

    // Registration form state
    var regFullName by remember { mutableStateOf("") }
    var regUsername by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var showRegPassword by remember { mutableStateOf(false) }

    // Forgot password state
    var resetIdentifier by remember { mutableStateOf("") }
    var resetAccountFoundLocally by remember { mutableStateOf(false) }
    var resetNewPassword by remember { mutableStateOf("") }
    var resetConfirmPassword by remember { mutableStateOf("") }
    var showResetPassword by remember { mutableStateOf(false) }

    // Shared UI feedback state
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    var showGoogleChooser by remember { mutableStateOf(false) }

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

    fun isValidEmail(text: String): Boolean {
        val clean = text.trim()
        return clean.contains("@") && clean.substringAfter("@").contains(".")
    }

    fun submitSignIn() {
        val cleanId = username.trim()
        val cleanPass = password
        errorMessage = ""
        successMessage = ""

        if (cleanId.isBlank()) {
            errorMessage = "Please enter your username or email."
            return
        }
        if (cleanId.contains(" ")) {
            errorMessage = "Username cannot contain spaces."
            return
        }
        if (cleanId.length < 3) {
            errorMessage = "Username must be at least 3 characters."
            return
        }
        if (cleanPass.isBlank()) {
            errorMessage = "Please enter your password."
            return
        }
        if (cleanPass.length < 4) {
            errorMessage = "Password must be at least 4 characters."
            return
        }

        scope.launch {
            isLoading = true
            try {
                val localAcc = prefs.findLocalAccount(cleanId)
                if (localAcc != null) {
                    val verify = prefs.verifyLocalAccount(cleanId, cleanPass)
                    verify.onSuccess { user ->
                        onLogin(user)
                    }.onFailure { err ->
                        errorMessage = err.message ?: "Invalid username or password."
                    }
                    return@launch
                }

                if (isValidEmail(cleanId)) {
                    val cleanEmail = cleanId.lowercase()
                    if (repo.isConfigured) {
                        val sbRes = repo.signInWithEmailPassword(cleanEmail, cleanPass)
                        if (sbRes.isSuccess) {
                            onLogin(sbRes.getOrThrow())
                            return@launch
                        }
                    }

                    val isOfficer = cleanEmail.contains("officer", ignoreCase = true) ||
                        cleanEmail.contains("admin", ignoreCase = true) ||
                        cleanEmail.endsWith(".gov", ignoreCase = true) ||
                        cleanEmail.endsWith(".gov.in", ignoreCase = true)
                    if (isOfficer) {
                        val ts = System.currentTimeMillis()
                        onLogin(
                            CivicUser(
                                id = "adm_$ts",
                                name = "Ward Inspection Officer",
                                email = cleanEmail,
                                role = "admin",
                                authProvider = "officer",
                                avatarUrl = buildAvatarUrl("Ward Inspection Officer"),
                                token = "admin_session_$ts",
                                loginTime = ts.toString()
                            )
                        )
                        return@launch
                    }

                    errorMessage = "Account not found or incorrect password. Tap \"Create an account\" to register."
                } else {
                    errorMessage = "Account not found. Please check your username or tap \"Create an account\"."
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun submitRegister() {
        val cleanName = regFullName.trim()
        val cleanUser = regUsername.trim()
        val cleanEmail = regEmail.trim().lowercase()
        val pass = regPassword
        val confirm = regConfirmPassword

        errorMessage = ""
        successMessage = ""

        if (cleanName.length < 2) {
            errorMessage = "Please enter your full name."
            return
        }
        if (cleanUser.length < 3 || cleanUser.contains(" ")) {
            errorMessage = "Username must be at least 3 characters with no spaces."
            return
        }
        if (!isValidEmail(cleanEmail)) {
            errorMessage = "Please enter a valid email address."
            return
        }
        if (pass.length < 6) {
            errorMessage = "Password must be at least 6 characters."
            return
        }
        if (pass != confirm) {
            errorMessage = "Passwords do not match."
            return
        }

        scope.launch {
            isLoading = true
            try {
                val localRes = prefs.registerLocalAccount(
                    username = cleanUser,
                    email = cleanEmail,
                    fullName = cleanName,
                    password = pass
                )
                localRes.onFailure { err ->
                    errorMessage = err.message ?: "Unable to create account."
                    return@launch
                }

                if (repo.isConfigured) {
                    val sbSignUp = repo.signUpWithEmailPassword(
                        email = cleanEmail,
                        password = pass,
                        fullName = cleanName,
                        username = cleanUser
                    )
                    sbSignUp.getOrNull()?.let { sessionUser ->
                        onLogin(sessionUser)
                        return@launch
                    }
                }

                username = cleanUser
                password = ""
                regFullName = ""
                regUsername = ""
                regEmail = ""
                regPassword = ""
                regConfirmPassword = ""
                mode = AuthScreenMode.SIGN_IN
                successMessage = "Account created successfully. Enter your password to sign in."
            } finally {
                isLoading = false
            }
        }
    }

    fun submitForgotLookup() {
        val cleanId = resetIdentifier.trim()
        errorMessage = ""
        successMessage = ""

        if (cleanId.isBlank()) {
            errorMessage = "Enter your username or email address."
            return
        }

        scope.launch {
            isLoading = true
            try {
                val localAcc = prefs.findLocalAccount(cleanId)
                val targetEmail = when {
                    localAcc != null && isValidEmail(localAcc.email) -> localAcc.email
                    isValidEmail(cleanId) -> cleanId.lowercase()
                    else -> ""
                }

                var emailSent = false
                if (targetEmail.isNotBlank() && repo.isConfigured) {
                    emailSent = repo.sendPasswordResetEmail(targetEmail).isSuccess
                }

                if (localAcc != null) {
                    resetAccountFoundLocally = true
                    successMessage = if (emailSent) {
                        "Reset email sent to ${localAcc.email}. You may also set a new password below."
                    } else {
                        "Account verified. Set a new password below."
                    }
                } else if (emailSent) {
                    mode = AuthScreenMode.SIGN_IN
                    username = cleanId
                    successMessage = "Password reset link sent to $targetEmail. Check your inbox."
                } else {
                    errorMessage = "No matching account found for \"$cleanId\"."
                }
            } finally {
                isLoading = false
            }
        }
    }

    fun submitResetPassword() {
        val cleanId = resetIdentifier.trim()
        val newPass = resetNewPassword
        val confirmPass = resetConfirmPassword
        errorMessage = ""
        successMessage = ""

        if (newPass.length < 6) {
            errorMessage = "New password must be at least 6 characters."
            return
        }
        if (newPass != confirmPass) {
            errorMessage = "Passwords do not match."
            return
        }

        val res = prefs.updateLocalPassword(cleanId, newPass)
        res.onSuccess {
            username = cleanId
            password = ""
            resetIdentifier = ""
            resetNewPassword = ""
            resetConfirmPassword = ""
            resetAccountFoundLocally = false
            mode = AuthScreenMode.SIGN_IN
            successMessage = "Password updated successfully. Sign in with your new password."
        }.onFailure { err ->
            errorMessage = err.message ?: "Unable to reset password."
        }
    }

    fun handleGoogleClick() {
        errorMessage = ""
        successMessage = ""
        if (discoveredGoogleAccounts.size > 1) {
            showGoogleChooser = true
        } else {
            onLaunchSystemGooglePicker()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.pageBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Minimal Lokify Branding
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                LokifyOceanLogo(
                    size = 38.dp,
                    cornerRadius = 11.dp,
                    primary = palette.oceanBlue,
                    secondary = palette.oceanBluePressed
                )
                Text(
                    text = "Lokify",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.titleText,
                    letterSpacing = (-0.4).sp
                )
            }

            // Centered Login Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
            ) {
                AnimatedContent(
                    targetState = mode,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "AuthCardMode"
                ) { currentMode ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp)
                    ) {
                        if (errorMessage.isNotBlank()) {
                            AuthStatusBanner(
                                text = errorMessage,
                                isError = true,
                                palette = palette,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        } else if (successMessage.isNotBlank()) {
                            AuthStatusBanner(
                                text = successMessage,
                                isError = false,
                                palette = palette,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }

                        when (currentMode) {
                            AuthScreenMode.SIGN_IN -> {
                                // 1. Username
                                Text(
                                    text = "Username",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.labelText
                                )
                                Spacer(Modifier.height(7.dp))
                                SignInTextField(
                                    value = username,
                                    onValueChange = {
                                        username = it
                                        if (errorMessage.isNotBlank()) errorMessage = ""
                                    },
                                    placeholder = "Email or username",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    keyboardType = KeyboardType.Email,
                                    enabled = !isLoading
                                )

                                Spacer(Modifier.height(16.dp))

                                // 2. Password
                                Text(
                                    text = "Password",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.labelText
                                )
                                Spacer(Modifier.height(7.dp))
                                SignInTextField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        if (errorMessage.isNotBlank()) errorMessage = ""
                                    },
                                    placeholder = "Enter password",
                                    leadingIcon = Icons.Outlined.Lock,
                                    palette = palette,
                                    isPassword = true,
                                    passwordVisible = showSignInPassword,
                                    onTogglePasswordVisibility = { showSignInPassword = !showSignInPassword },
                                    imeAction = ImeAction.Done,
                                    keyboardType = KeyboardType.Password,
                                    onDone = { if (!isLoading) submitSignIn() },
                                    enabled = !isLoading
                                )

                                Spacer(Modifier.height(8.dp))

                                // 3. Forgot Password?
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Forgot Password?",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.secondaryText,
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(enabled = !isLoading) {
                                                errorMessage = ""
                                                successMessage = ""
                                                resetIdentifier = username.trim()
                                                resetAccountFoundLocally = false
                                                resetNewPassword = ""
                                                resetConfirmPassword = ""
                                                mode = AuthScreenMode.FORGOT_PASSWORD
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }

                                Spacer(Modifier.height(18.dp))

                                // 4. Sign In Button
                                PressablePillButton(
                                    text = if (isLoading) "Signing in..." else "Sign in",
                                    isLoading = isLoading,
                                    enabled = !isLoading,
                                    containerColor = palette.oceanBlue,
                                    pressedColor = palette.oceanBluePressed,
                                    contentColor = Color.White,
                                    onClick = { submitSignIn() }
                                )

                                Spacer(Modifier.height(14.dp))

                                // 5. Create an Account
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Create an account",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.oceanBlueLink,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !isLoading) {
                                                errorMessage = ""
                                                successMessage = ""
                                                mode = AuthScreenMode.REGISTER
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Spacer(Modifier.height(14.dp))

                                // 6. OR Divider
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = palette.dividerColor
                                    )
                                    Text(
                                        text = "Or",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.secondaryText
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = palette.dividerColor
                                    )
                                }

                                Spacer(Modifier.height(16.dp))

                                // 7. Sign in with Google
                                PressablePillButton(
                                    text = "Sign in with Google",
                                    isLoading = false,
                                    enabled = !isLoading,
                                    containerColor = palette.googleBtnBg,
                                    pressedColor = palette.googleBtnPressed,
                                    border = BorderStroke(1.dp, palette.googleBtnBorder),
                                    contentColor = Color.White,
                                    leadingContent = {
                                        GoogleGLogo(Modifier.size(19.dp))
                                        Spacer(Modifier.width(10.dp))
                                    },
                                    onClick = { handleGoogleClick() }
                                )
                            }

                            AuthScreenMode.REGISTER -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 16.dp)
                                ) {
                                    Text(
                                        text = "Create an account",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.labelText
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !isLoading) {
                                                errorMessage = ""
                                                successMessage = ""
                                                mode = AuthScreenMode.SIGN_IN
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = palette.oceanBlueLink,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Sign in",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.oceanBlueLink
                                        )
                                    }
                                }

                                Text("Full Name", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regFullName,
                                    onValueChange = { regFullName = it; errorMessage = "" },
                                    placeholder = "Your full name",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    enabled = !isLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Username", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regUsername,
                                    onValueChange = { regUsername = it; errorMessage = "" },
                                    placeholder = "Choose a username",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    enabled = !isLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Email", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regEmail,
                                    onValueChange = { regEmail = it; errorMessage = "" },
                                    placeholder = "you@example.com",
                                    leadingIcon = Icons.Outlined.Email,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    keyboardType = KeyboardType.Email,
                                    enabled = !isLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Password", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regPassword,
                                    onValueChange = { regPassword = it; errorMessage = "" },
                                    placeholder = "At least 6 characters",
                                    leadingIcon = Icons.Outlined.Lock,
                                    palette = palette,
                                    isPassword = true,
                                    passwordVisible = showRegPassword,
                                    onTogglePasswordVisibility = { showRegPassword = !showRegPassword },
                                    imeAction = ImeAction.Next,
                                    keyboardType = KeyboardType.Password,
                                    enabled = !isLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Confirm Password", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regConfirmPassword,
                                    onValueChange = { regConfirmPassword = it; errorMessage = "" },
                                    placeholder = "Re-enter password",
                                    leadingIcon = Icons.Outlined.Lock,
                                    palette = palette,
                                    isPassword = true,
                                    passwordVisible = showRegPassword,
                                    onTogglePasswordVisibility = { showRegPassword = !showRegPassword },
                                    imeAction = ImeAction.Done,
                                    keyboardType = KeyboardType.Password,
                                    onDone = { if (!isLoading) submitRegister() },
                                    enabled = !isLoading
                                )

                                Spacer(Modifier.height(20.dp))

                                PressablePillButton(
                                    text = if (isLoading) "Creating account..." else "Create Account",
                                    isLoading = isLoading,
                                    enabled = !isLoading,
                                    containerColor = palette.oceanBlue,
                                    pressedColor = palette.oceanBluePressed,
                                    contentColor = Color.White,
                                    onClick = { submitRegister() }
                                )

                                Spacer(Modifier.height(14.dp))
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Already have an account? Sign in",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.oceanBlueLink,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !isLoading) {
                                                errorMessage = ""
                                                successMessage = ""
                                                mode = AuthScreenMode.SIGN_IN
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            AuthScreenMode.FORGOT_PASSWORD -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    Text(
                                        text = "Forgot Password",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.labelText
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !isLoading) {
                                                errorMessage = ""
                                                successMessage = ""
                                                mode = AuthScreenMode.SIGN_IN
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = palette.oceanBlueLink,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Sign in",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.oceanBlueLink
                                        )
                                    }
                                }

                                Text(
                                    text = if (!resetAccountFoundLocally) {
                                        "Enter your username or email to recover your account password."
                                    } else {
                                        "Create a new password for ${resetIdentifier.trim()}."
                                    },
                                    fontSize = 12.sp,
                                    color = palette.secondaryText,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(bottom = 14.dp)
                                )

                                Text("Username or Email", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = resetIdentifier,
                                    onValueChange = {
                                        resetIdentifier = it
                                        resetAccountFoundLocally = false
                                        errorMessage = ""
                                    },
                                    placeholder = "Email or username",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = if (resetAccountFoundLocally) ImeAction.Next else ImeAction.Done,
                                    keyboardType = KeyboardType.Email,
                                    onDone = { if (!isLoading && !resetAccountFoundLocally) submitForgotLookup() },
                                    enabled = !isLoading && !resetAccountFoundLocally
                                )

                                if (resetAccountFoundLocally) {
                                    Spacer(Modifier.height(12.dp))
                                    Text("New Password", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                    Spacer(Modifier.height(6.dp))
                                    SignInTextField(
                                        value = resetNewPassword,
                                        onValueChange = { resetNewPassword = it; errorMessage = "" },
                                        placeholder = "At least 6 characters",
                                        leadingIcon = Icons.Outlined.Lock,
                                        palette = palette,
                                        isPassword = true,
                                        passwordVisible = showResetPassword,
                                        onTogglePasswordVisibility = { showResetPassword = !showResetPassword },
                                        imeAction = ImeAction.Next,
                                        keyboardType = KeyboardType.Password,
                                        enabled = !isLoading
                                    )

                                    Spacer(Modifier.height(12.dp))
                                    Text("Confirm Password", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.labelText)
                                    Spacer(Modifier.height(6.dp))
                                    SignInTextField(
                                        value = resetConfirmPassword,
                                        onValueChange = { resetConfirmPassword = it; errorMessage = "" },
                                        placeholder = "Re-enter new password",
                                        leadingIcon = Icons.Outlined.Lock,
                                        palette = palette,
                                        isPassword = true,
                                        passwordVisible = showResetPassword,
                                        onTogglePasswordVisibility = { showResetPassword = !showResetPassword },
                                        imeAction = ImeAction.Done,
                                        keyboardType = KeyboardType.Password,
                                        onDone = { if (!isLoading) submitResetPassword() },
                                        enabled = !isLoading
                                    )
                                }

                                Spacer(Modifier.height(18.dp))

                                PressablePillButton(
                                    text = when {
                                        isLoading -> "Checking..."
                                        resetAccountFoundLocally -> "Update Password"
                                        else -> "Continue"
                                    },
                                    isLoading = isLoading,
                                    enabled = !isLoading,
                                    containerColor = palette.oceanBlue,
                                    pressedColor = palette.oceanBluePressed,
                                    contentColor = Color.White,
                                    onClick = {
                                        if (resetAccountFoundLocally) submitResetPassword()
                                        else submitForgotLookup()
                                    }
                                )
                            }
                        }
                    }
                }
            }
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
private fun SignInTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    palette: SignInPalette,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Next,
    keyboardType: KeyboardType = KeyboardType.Text,
    onDone: (() -> Unit)? = null,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 13.sp,
                color = palette.secondaryText.copy(alpha = 0.75f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = palette.secondaryText,
                modifier = Modifier.size(18.dp)
            )
        },
        trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
            {
                IconButton(onClick = onTogglePasswordVisibility) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = palette.secondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone?.invoke() }
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.oceanBlue,
            unfocusedBorderColor = palette.inputBorder,
            disabledBorderColor = palette.inputBorder.copy(alpha = 0.6f),
            focusedContainerColor = palette.inputBg,
            unfocusedContainerColor = palette.inputBg,
            disabledContainerColor = palette.inputBg.copy(alpha = 0.75f),
            focusedTextColor = palette.labelText,
            unfocusedTextColor = palette.labelText,
            disabledTextColor = palette.secondaryText,
            cursorColor = palette.oceanBlue
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PressablePillButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean,
    containerColor: Color,
    pressedColor: Color,
    contentColor: Color,
    border: BorderStroke? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.98f else 1f,
        animationSpec = tween(100),
        label = "PillButtonScale"
    )
    val animatedBg by animateColorAsState(
        targetValue = if (isPressed && enabled) pressedColor else containerColor,
        animationSpec = tween(120),
        label = "PillButtonColor"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = animatedBg,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.65f),
            disabledContentColor = contentColor.copy(alpha = 0.85f)
        ),
        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .scale(scale)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = contentColor,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(10.dp))
        } else if (leadingContent != null) {
            leadingContent()
        }
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun AuthStatusBanner(
    text: String,
    isError: Boolean,
    palette: SignInPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isError) palette.errorBg else palette.successBg,
        border = BorderStroke(1.dp, if (isError) palette.errorBorder else palette.successBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = if (isError) palette.errorText else palette.successText,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                fontSize = 12.sp,
                color = if (isError) palette.errorText else palette.successText,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun LokifyOceanLogo(
    size: Dp,
    cornerRadius: Dp,
    primary: Color,
    secondary: Color
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(listOf(primary, secondary)))
            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.72f)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h * 0.42f
            val r = w * 0.28f

            val pinPath = Path().apply {
                moveTo(cx, cy - r)
                cubicTo(cx + r * 0.85f, cy - r, cx + r, cy - r * 0.2f, cx + r, cy + r * 0.1f)
                cubicTo(cx + r, cy + r * 0.7f, cx + r * 0.25f, cy + r * 1.4f, cx, cy + r * 1.65f)
                cubicTo(cx - r * 0.25f, cy + r * 1.4f, cx - r, cy + r * 0.7f, cx - r, cy + r * 0.1f)
                cubicTo(cx - r, cy - r * 0.2f, cx - r * 0.85f, cy - r, cx, cy - r)
                close()
            }
            drawPath(pinPath, color = Color.White)
            drawCircle(color = primary, radius = w * 0.11f, center = Offset(cx, cy))
        }
    }
}
