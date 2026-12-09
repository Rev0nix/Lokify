package com.rev0nix.civictrack.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rev0nix.civictrack.data.SessionPrefs
import com.rev0nix.civictrack.data.SupabaseRepository
import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.theme.LokifyPalette
import com.rev0nix.civictrack.theme.LokifyTheme
import com.rev0nix.civictrack.ui.components.GoogleGLogo
import com.rev0nix.civictrack.ui.components.LokifyLogo
import kotlinx.coroutines.launch

private enum class AuthScreenMode {
    SIGN_IN,
    REGISTER,
    FORGOT_PASSWORD
}

@Composable
fun AuthScreen(
    isGoogleLoading: Boolean,
    externalError: String = "",
    onClearExternalError: () -> Unit = {},
    onContinueWithGoogle: () -> Unit,
    onLogin: (CivicUser) -> Unit
) {
    val palette = LokifyTheme.colors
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

    val activeError = errorMessage.ifBlank { externalError }
    val anyLoading = isLoading || isGoogleLoading

    fun clearBanners() {
        errorMessage = ""
        successMessage = ""
        onClearExternalError()
    }

    fun isValidEmail(text: String): Boolean {
        val clean = text.trim()
        return clean.contains("@") && clean.substringAfter("@").contains(".")
    }

    fun submitSignIn() {
        val cleanId = username.trim()
        val cleanPass = password
        clearBanners()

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
                if (cleanId.equals("officer@lokify.in", ignoreCase = true)) {
                    if (cleanPass == "lokify1623") {
                        val ts = System.currentTimeMillis()
                        onLogin(
                            CivicUser(
                                id = "adm_officer_lokify",
                                name = "Ward Inspection Officer",
                                email = "officer@lokify.in",
                                role = "admin",
                                authProvider = "officer",
                                avatarUrl = buildAvatarUrl("Ward Inspection Officer"),
                                token = "admin_session_$ts",
                                loginTime = ts.toString()
                            )
                        )
                    } else {
                        errorMessage = "Incorrect password for officer@lokify.in."
                    }
                    return@launch
                }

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
        clearBanners()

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
        if (cleanEmail == "officer@lokify.in" || cleanUser.equals("officer@lokify.in", ignoreCase = true)) {
            errorMessage = "This account is reserved."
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
        clearBanners()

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
        clearBanners()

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgMain)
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
            // Lokify Branding + Tagline
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LokifyLogo(
                        size = 44.dp,
                        cornerRadius = 13.dp
                    )
                    Text(
                        text = "Lokify",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.primaryText,
                        letterSpacing = (-0.5).sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Report civic issues. Track real fixes.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.secondaryText,
                    textAlign = TextAlign.Center
                )
            }

            // Centered Auth Card
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.border),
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
                            .padding(horizontal = 22.dp, vertical = 24.dp)
                    ) {
                        if (activeError.isNotBlank()) {
                            AuthStatusBanner(
                                text = activeError,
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
                                // Native Google Sign-In via Credential Manager + Firebase Auth
                                PressablePillButton(
                                    text = if (isGoogleLoading) "Connecting to Google..." else "Continue with Google",
                                    isLoading = isGoogleLoading,
                                    enabled = !anyLoading,
                                    containerColor = palette.elevatedSurface,
                                    pressedColor = palette.bgSecondary,
                                    border = BorderStroke(1.dp, palette.border),
                                    contentColor = palette.primaryText,
                                    leadingContent = {
                                        GoogleGLogo(Modifier.size(19.dp))
                                        Spacer(Modifier.width(10.dp))
                                    },
                                    onClick = {
                                        clearBanners()
                                        onContinueWithGoogle()
                                    }
                                )

                                Spacer(Modifier.height(18.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = palette.divider
                                    )
                                    Text(
                                        text = "or sign in with email",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.mutedText
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.weight(1f),
                                        color = palette.divider
                                    )
                                }

                                Spacer(Modifier.height(18.dp))

                                Text(
                                    text = "Username or Email",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.primaryText
                                )
                                Spacer(Modifier.height(7.dp))
                                SignInTextField(
                                    value = username,
                                    onValueChange = {
                                        username = it
                                        if (activeError.isNotBlank()) clearBanners()
                                    },
                                    placeholder = "Email or username",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    keyboardType = KeyboardType.Email,
                                    enabled = !anyLoading
                                )

                                Spacer(Modifier.height(14.dp))

                                Text(
                                    text = "Password",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.primaryText
                                )
                                Spacer(Modifier.height(7.dp))
                                SignInTextField(
                                    value = password,
                                    onValueChange = {
                                        password = it
                                        if (activeError.isNotBlank()) clearBanners()
                                    },
                                    placeholder = "Enter password",
                                    leadingIcon = Icons.Outlined.Lock,
                                    palette = palette,
                                    isPassword = true,
                                    passwordVisible = showSignInPassword,
                                    onTogglePasswordVisibility = { showSignInPassword = !showSignInPassword },
                                    imeAction = ImeAction.Done,
                                    keyboardType = KeyboardType.Password,
                                    onDone = { if (!anyLoading) submitSignIn() },
                                    enabled = !anyLoading
                                )

                                Spacer(Modifier.height(8.dp))

                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Forgot Password?",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.secondaryText,
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable(enabled = !anyLoading) {
                                                clearBanners()
                                                resetIdentifier = username.trim()
                                                resetAccountFoundLocally = false
                                                resetNewPassword = ""
                                                resetConfirmPassword = ""
                                                mode = AuthScreenMode.FORGOT_PASSWORD
                                            }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }

                                Spacer(Modifier.height(16.dp))

                                PressablePillButton(
                                    text = if (isLoading) "Signing in..." else "Sign in",
                                    isLoading = isLoading,
                                    enabled = !anyLoading,
                                    containerColor = palette.primary,
                                    pressedColor = palette.primaryHover,
                                    contentColor = Color.White,
                                    onClick = { submitSignIn() }
                                )

                                Spacer(Modifier.height(14.dp))

                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Create an account",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !anyLoading) {
                                                clearBanners()
                                                mode = AuthScreenMode.REGISTER
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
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
                                        color = palette.primaryText
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !anyLoading) {
                                                clearBanners()
                                                mode = AuthScreenMode.SIGN_IN
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = palette.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Sign in",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.primary
                                        )
                                    }
                                }

                                Text("Full Name", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regFullName,
                                    onValueChange = { regFullName = it; clearBanners() },
                                    placeholder = "Your full name",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    enabled = !anyLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Username", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regUsername,
                                    onValueChange = { regUsername = it; clearBanners() },
                                    placeholder = "Choose a username",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    enabled = !anyLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Email", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regEmail,
                                    onValueChange = { regEmail = it; clearBanners() },
                                    placeholder = "you@example.com",
                                    leadingIcon = Icons.Outlined.Email,
                                    palette = palette,
                                    imeAction = ImeAction.Next,
                                    keyboardType = KeyboardType.Email,
                                    enabled = !anyLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regPassword,
                                    onValueChange = { regPassword = it; clearBanners() },
                                    placeholder = "At least 6 characters",
                                    leadingIcon = Icons.Outlined.Lock,
                                    palette = palette,
                                    isPassword = true,
                                    passwordVisible = showRegPassword,
                                    onTogglePasswordVisibility = { showRegPassword = !showRegPassword },
                                    imeAction = ImeAction.Next,
                                    keyboardType = KeyboardType.Password,
                                    enabled = !anyLoading
                                )

                                Spacer(Modifier.height(12.dp))
                                Text("Confirm Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = regConfirmPassword,
                                    onValueChange = { regConfirmPassword = it; clearBanners() },
                                    placeholder = "Re-enter password",
                                    leadingIcon = Icons.Outlined.Lock,
                                    palette = palette,
                                    isPassword = true,
                                    passwordVisible = showRegPassword,
                                    onTogglePasswordVisibility = { showRegPassword = !showRegPassword },
                                    imeAction = ImeAction.Done,
                                    keyboardType = KeyboardType.Password,
                                    onDone = { if (!anyLoading) submitRegister() },
                                    enabled = !anyLoading
                                )

                                Spacer(Modifier.height(20.dp))

                                PressablePillButton(
                                    text = if (isLoading) "Creating account..." else "Create Account",
                                    isLoading = isLoading,
                                    enabled = !anyLoading,
                                    containerColor = palette.primary,
                                    pressedColor = palette.primaryHover,
                                    contentColor = Color.White,
                                    onClick = { submitRegister() }
                                )

                                Spacer(Modifier.height(14.dp))
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Already have an account? Sign in",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = palette.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !anyLoading) {
                                                clearBanners()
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
                                        color = palette.primaryText
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable(enabled = !anyLoading) {
                                                clearBanners()
                                                mode = AuthScreenMode.SIGN_IN
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = palette.primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "Sign in",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.primary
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

                                Text("Username or Email", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                Spacer(Modifier.height(6.dp))
                                SignInTextField(
                                    value = resetIdentifier,
                                    onValueChange = {
                                        resetIdentifier = it
                                        resetAccountFoundLocally = false
                                        clearBanners()
                                    },
                                    placeholder = "Email or username",
                                    leadingIcon = Icons.Outlined.Person,
                                    palette = palette,
                                    imeAction = if (resetAccountFoundLocally) ImeAction.Next else ImeAction.Done,
                                    keyboardType = KeyboardType.Email,
                                    onDone = { if (!anyLoading && !resetAccountFoundLocally) submitForgotLookup() },
                                    enabled = !anyLoading && !resetAccountFoundLocally
                                )

                                if (resetAccountFoundLocally) {
                                    Spacer(Modifier.height(12.dp))
                                    Text("New Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                    Spacer(Modifier.height(6.dp))
                                    SignInTextField(
                                        value = resetNewPassword,
                                        onValueChange = { resetNewPassword = it; clearBanners() },
                                        placeholder = "At least 6 characters",
                                        leadingIcon = Icons.Outlined.Lock,
                                        palette = palette,
                                        isPassword = true,
                                        passwordVisible = showResetPassword,
                                        onTogglePasswordVisibility = { showResetPassword = !showResetPassword },
                                        imeAction = ImeAction.Next,
                                        keyboardType = KeyboardType.Password,
                                        enabled = !anyLoading
                                    )

                                    Spacer(Modifier.height(12.dp))
                                    Text("Confirm Password", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.primaryText)
                                    Spacer(Modifier.height(6.dp))
                                    SignInTextField(
                                        value = resetConfirmPassword,
                                        onValueChange = { resetConfirmPassword = it; clearBanners() },
                                        placeholder = "Re-enter new password",
                                        leadingIcon = Icons.Outlined.Lock,
                                        palette = palette,
                                        isPassword = true,
                                        passwordVisible = showResetPassword,
                                        onTogglePasswordVisibility = { showResetPassword = !showResetPassword },
                                        imeAction = ImeAction.Done,
                                        keyboardType = KeyboardType.Password,
                                        onDone = { if (!anyLoading) submitResetPassword() },
                                        enabled = !anyLoading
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
                                    enabled = !anyLoading,
                                    containerColor = palette.primary,
                                    pressedColor = palette.primaryHover,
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
}

@Composable
private fun SignInTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    palette: LokifyPalette,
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
                color = palette.mutedText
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
            focusedBorderColor = palette.primary,
            unfocusedBorderColor = palette.border,
            disabledBorderColor = palette.border.copy(alpha = 0.6f),
            focusedContainerColor = palette.bgSecondary,
            unfocusedContainerColor = palette.bgSecondary,
            disabledContainerColor = palette.bgSecondary.copy(alpha = 0.75f),
            focusedTextColor = palette.primaryText,
            unfocusedTextColor = palette.primaryText,
            disabledTextColor = palette.secondaryText,
            cursorColor = palette.primary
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
            .height(50.dp)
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
    palette: LokifyPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isError) palette.errorSoft else palette.successSoft,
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
