package com.rev0nix.civictrack

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.google.android.gms.common.api.ApiException
import com.rev0nix.civictrack.data.SessionPrefs
import com.rev0nix.civictrack.data.SupabaseRepository
import com.rev0nix.civictrack.model.ActivityAlert
import com.rev0nix.civictrack.model.AppUpdateInfo
import com.rev0nix.civictrack.model.CivicIssue
import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.model.GoogleAccountItem
import com.rev0nix.civictrack.model.LocationUiState
import com.rev0nix.civictrack.model.analyzePriority
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.model.formatDisplayNameFromEmail
import com.rev0nix.civictrack.services.NativeGoogleAuthHelper
import com.rev0nix.civictrack.services.NativeLocationService
import com.rev0nix.civictrack.services.NativeUpdaterService
import com.rev0nix.civictrack.theme.LokifyTheme
import com.rev0nix.civictrack.ui.components.LokifyBottomNav
import com.rev0nix.civictrack.ui.components.MobileTopHeader
import com.rev0nix.civictrack.ui.screens.AlertsScreen
import com.rev0nix.civictrack.ui.screens.AuthScreen
import com.rev0nix.civictrack.ui.screens.CivicMapView
import com.rev0nix.civictrack.ui.screens.FeedScreen
import com.rev0nix.civictrack.ui.screens.InAppUpdateDialog
import com.rev0nix.civictrack.ui.screens.IssueDetailSheet
import com.rev0nix.civictrack.ui.screens.LokAiScreen
import com.rev0nix.civictrack.ui.screens.MyReportsScreen
import com.rev0nix.civictrack.ui.screens.ProfileScreen
import com.rev0nix.civictrack.ui.screens.ReportIssueSheet
import com.rev0nix.civictrack.ui.screens.WelcomeSplashScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ToastNotice(
    val title: String,
    val message: String,
    val type: String = "info" // "success" | "error" | "info"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        val initialDark = SessionPrefs(this).isDarkMode()
        enableEdgeToEdge(
            statusBarStyle = if (initialDark) {
                SystemBarStyle.dark(AndroidColor.parseColor("#191E2B"))
            } else {
                SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
            },
            navigationBarStyle = if (initialDark) {
                SystemBarStyle.dark(AndroidColor.parseColor("#191E2B"))
            } else {
                SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
            }
        )
        setContent {
            val prefs = remember { SessionPrefs(this) }
            var isDarkMode by remember { mutableStateOf(prefs.isDarkMode()) }

            SideEffect {
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(AndroidColor.parseColor("#191E2B"))
                    } else {
                        SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
                    },
                    navigationBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(AndroidColor.parseColor("#191E2B"))
                    } else {
                        SystemBarStyle.light(AndroidColor.WHITE, AndroidColor.WHITE)
                    }
                )
            }

            LokifyTheme(darkTheme = isDarkMode) {
                LokifyApp(
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = { enabled ->
                        isDarkMode = enabled
                        prefs.saveDarkMode(enabled)
                    }
                )
            }
        }
    }
}

@Composable
fun LokifyApp(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val colors = LokifyTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val prefs = remember { SessionPrefs(context) }
    val repo = remember { SupabaseRepository() }
    val deviceId = remember { prefs.getOrCreateDeviceId() }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(prefs.getUser()) }
    var discoveredAccounts by remember { mutableStateOf(NativeGoogleAuthHelper.discoverAccounts(context, prefs)) }

    var activeTab by remember { mutableStateOf("feed") }
    var previousTab by remember { mutableStateOf("feed") }

    var issues by remember { mutableStateOf<List<CivicIssue>>(emptyList()) }
    val addresses = remember { mutableStateMapOf<String, String>() }

    var userLat by remember { mutableStateOf<Double?>(null) }
    var userLng by remember { mutableStateOf<Double?>(null) }
    var currentLocality by remember { mutableStateOf(prefs.getLastLocality()) }
    var locationState by remember { mutableStateOf(LocationUiState.FOUND) }
    var preferredLayer by remember { mutableStateOf(prefs.getMapLayer()) }

    var upvotedIds by remember { mutableStateOf(prefs.getUpvotedIssueIds()) }
    var followedIds by remember { mutableStateOf(prefs.getFollowedIssueIds()) }
    var alerts by remember { mutableStateOf(prefs.getAlerts()) }

    var selectedIssue by remember { mutableStateOf<CivicIssue?>(null) }
    var showReportSheet by remember { mutableStateOf(false) }
    var updateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var toast by remember { mutableStateOf<ToastNotice?>(null) }
    var duplicateWarningIssue by remember { mutableStateOf<Pair<CivicIssue, Int>?>(null) }
    var deleteConfirmIssue by remember { mutableStateOf<CivicIssue?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    fun showToast(message: String, type: String = "info", title: String? = null) {
        val resolvedTitle = title ?: when (type) {
            "success" -> "Success"
            "error" -> "Notice"
            else -> "Notification"
        }
        toast = ToastNotice(resolvedTitle, message, type)
    }

    fun isoNow(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    fun addAlert(alert: ActivityAlert) {
        val next = listOf(alert) + alerts
        alerts = next
        prefs.saveAlerts(next)
    }

    suspend fun refreshIssues() {
        val res = repo.fetchIssues()
        res.onSuccess { list ->
            issues = list
            for (item in list.take(25)) {
                if (!addresses.containsKey(item.id) && item.latitude != null && item.longitude != null) {
                    val addr = NativeLocationService.reverseGeocodeAddress(context, item.latitude, item.longitude)
                    addresses[item.id] = addr
                }
            }
        }
    }

    suspend fun acquireGps() {
        locationState = LocationUiState.LOCATING
        val res = NativeLocationService.getAccurateLocation(context)
        res.onSuccess { loc ->
            userLat = loc.latitude
            userLng = loc.longitude
            currentLocality = loc.locality
            prefs.saveLastLocality(loc.locality)
            locationState = LocationUiState.FOUND
        }.onFailure { err ->
            locationState = if (err is SecurityException) {
                LocationUiState.PERMISSION_DENIED
            } else {
                LocationUiState.FOUND
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch { acquireGps() }
        } else {
            locationState = LocationUiState.PERMISSION_DENIED
        }
    }

    fun triggerLocationAcquisition() {
        if (NativeLocationService.hasLocationPermission(context)) {
            scope.launch { acquireGps() }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Native Google Account Pickers (Play Services + OS AccountManager fallback)
    fun completeGoogleSignIn(account: GoogleAccountItem) {
        prefs.saveCachedGoogleAccount(account)
        discoveredAccounts = NativeGoogleAuthHelper.discoverAccounts(context, prefs)
        val ts = System.currentTimeMillis()
        val user = CivicUser(
            id = account.id,
            name = account.displayName.ifBlank { formatDisplayNameFromEmail(account.email) },
            email = account.email,
            role = "citizen",
            authProvider = account.authProvider,
            avatarUrl = account.photoUrl.ifBlank { buildAvatarUrl(account.displayName) },
            token = account.idToken.ifBlank { "google_session_$ts" },
            loginTime = ts.toString()
        )
        currentUser = user
        prefs.saveUser(user)
        showToast("Welcome ${user.name}!", "success")
    }

    val systemPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val acc = NativeGoogleAuthHelper.parseSystemPickerResult(result.data)
            if (acc != null) {
                completeGoogleSignIn(acc)
            }
        }
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        try {
            val acc = NativeGoogleAuthHelper.parsePlayServicesResult(result.data)
            if (acc != null) {
                completeGoogleSignIn(acc)
                return@rememberLauncherForActivityResult
            }
        } catch (e: ApiException) {
            if (e.statusCode == 12501) return@rememberLauncherForActivityResult
            // Status 10 / 12500 -> fallback to OS Google Account Chooser
            systemPickerLauncher.launch(NativeGoogleAuthHelper.buildSystemAccountPickerIntent())
            return@rememberLauncherForActivityResult
        } catch (_: Exception) {
        }
        if (result.resultCode == Activity.RESULT_OK) {
            val acc = NativeGoogleAuthHelper.parseSystemPickerResult(result.data)
            if (acc != null) completeGoogleSignIn(acc)
        }
    }

    fun launchSystemGooglePicker() {
        val (intent, isPlayServices) = NativeGoogleAuthHelper.buildGoogleSignInIntent(context)
        if (isPlayServices) {
            googleSignInLauncher.launch(intent)
        } else {
            systemPickerLauncher.launch(intent)
        }
    }

    // Initial load
    LaunchedEffect(Unit) {
        refreshIssues()
    }

    // Periodic background refresh
    LaunchedEffect(currentUser) {
        while (true) {
            delay(30_000)
            refreshIssues()
        }
    }

    // Acquire GPS & check updates after splash ends
    LaunchedEffect(showSplash) {
        if (!showSplash) {
            triggerLocationAcquisition()
            delay(700)
            val upd = NativeUpdaterService.checkForAppUpdate(context)
            if (upd.hasUpdate) {
                updateInfo = upd
            }
        }
    }

    fun shareIssue(issue: CivicIssue) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, issue.title)
            putExtra(
                Intent.EXTRA_TEXT,
                "Lokify Municipal Report: ${issue.title}\nStatus: ${issue.status}\nReport ID: #${issue.id}"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Civic Report"))
    }

    fun exportCsv() {
        if (issues.isEmpty()) {
            showToast("No reports available to export.", "error")
            return
        }
        try {
            val csvFile = File(context.cacheDir, "lokify_reports.csv")
            val sb = StringBuilder("ID,Title,Citizen Email,Category ID,Status,Priority,Upvotes,Created At\n")
            for (i in issues) {
                val safeTitle = i.title.replace("\"", "\"\"")
                val safeEmail = (i.userEmail ?: "").replace("\"", "\"\"")
                sb.append("${i.id},\"$safeTitle\",\"$safeEmail\",${i.categoryId},${i.status},${i.priority ?: "Low"},${i.upvotes},${i.createdAt ?: ""}\n")
            }
            csvFile.writeText(sb.toString())
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", csvFile)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Export Municipal CSV"))
        } catch (e: Exception) {
            showToast("CSV export failed: ${e.message}", "error")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgMain)
    ) {
        val activeUser = currentUser
        if (activeUser == null) {
            AuthScreen(
                discoveredGoogleAccounts = discoveredAccounts,
                onLaunchSystemGooglePicker = { launchSystemGooglePicker() },
                onLogin = { user ->
                    currentUser = user
                    prefs.saveUser(user)
                    if (user.isGoogleUser) {
                        prefs.saveCachedGoogleAccount(
                            GoogleAccountItem(
                                id = user.id,
                                email = user.email,
                                displayName = user.name,
                                photoUrl = user.avatarUrl,
                                idToken = user.token,
                                authProvider = user.authProvider
                            )
                        )
                        discoveredAccounts = NativeGoogleAuthHelper.discoverAccounts(context, prefs)
                    }
                    showToast("Welcome ${user.name}!", "success")
                }
            )
        } else {
            val unreadCount = alerts.count { !it.read }
            val myIssuesCount = issues.count {
                it.deviceId == deviceId || it.userEmail.equals(activeUser.email, ignoreCase = true)
            }

            Scaffold(
                containerColor = colors.bgMain,
                topBar = {
                    MobileTopHeader(
                        currentLocality = currentLocality,
                        locationState = locationState,
                        unreadAlertsCount = unreadCount,
                        onRefreshLocation = { triggerLocationAcquisition() },
                        onOpenAlerts = {
                            if (activeTab != "alerts") previousTab = activeTab
                            activeTab = "alerts"
                        }
                    )
                },
                bottomBar = {
                    LokifyBottomNav(
                        activeTab = activeTab,
                        onTabChange = { tab ->
                            if (activeTab != "alerts") previousTab = activeTab
                            activeTab = tab
                        },
                        onOpenReport = { showReportSheet = true }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        "feed" -> FeedScreen(
                            issues = issues,
                            addresses = addresses,
                            userLat = userLat,
                            userLng = userLng,
                            upvotedIds = upvotedIds,
                            isAdmin = activeUser.isAdmin,
                            preferredLayer = preferredLayer,
                            onLayerChanged = { layer ->
                                preferredLayer = layer
                                prefs.saveMapLayer(layer)
                            },
                            onRefreshLocation = { triggerLocationAcquisition() },
                            onSelectIssue = { selectedIssue = it },
                            onUpvote = { issue ->
                                if (upvotedIds.contains(issue.id)) {
                                    showToast("You already supported this issue.", "info")
                                } else {
                                    val nextVotes = issue.upvotes + 1
                                    val nextSet = upvotedIds + issue.id
                                    upvotedIds = nextSet
                                    prefs.saveUpvotedIssueIds(nextSet)
                                    issues = issues.map { if (it.id == issue.id) it.copy(upvotes = nextVotes) else it }
                                    if (selectedIssue?.id == issue.id) {
                                        selectedIssue = selectedIssue?.copy(upvotes = nextVotes)
                                    }
                                    scope.launch { repo.upvoteIssue(issue.id, nextVotes) }
                                    showToast("Vote registered! Elevated community priority.", "success")
                                }
                            },
                            onShareIssue = { shareIssue(it) },
                            onExportCsv = { exportCsv() },
                            onExitAdmin = { showLogoutConfirm = true }
                        )

                        "map" -> CivicMapView(
                            userLat = userLat,
                            userLng = userLng,
                            issues = issues,
                            addresses = addresses,
                            initialLayer = preferredLayer,
                            onLayerChanged = { layer ->
                                preferredLayer = layer
                                prefs.saveMapLayer(layer)
                            },
                            onSelectIssue = { selectedIssue = it },
                            onRefreshLocation = { triggerLocationAcquisition() },
                            modifier = Modifier.fillMaxSize()
                        )

                        "my-issues" -> MyReportsScreen(
                            issues = issues,
                            addresses = addresses,
                            currentDeviceId = deviceId,
                            currentUserEmail = activeUser.email,
                            onSelectIssue = { selectedIssue = it },
                            onOpenReport = { showReportSheet = true }
                        )

                        "alerts" -> AlertsScreen(
                            alerts = alerts,
                            onMarkAllRead = {
                                val updated = alerts.map { it.copy(read = true) }
                                alerts = updated
                                prefs.saveAlerts(updated)
                                showToast("All alerts marked as read", "info")
                            },
                            onMarkRead = { alertId ->
                                val updated = alerts.map { if (it.id == alertId) it.copy(read = true) else it }
                                alerts = updated
                                prefs.saveAlerts(updated)
                            },
                            onSelectAlert = { alert ->
                                val match = alert.issueId?.let { aid -> issues.firstOrNull { it.id == aid } }
                                if (match != null) selectedIssue = match
                            },
                            onBack = { activeTab = previousTab.ifBlank { "feed" } }
                        )

                        "lok-ai" -> LokAiScreen(
                            issues = issues,
                            currentUserEmail = activeUser.email,
                            currentDeviceId = deviceId,
                            currentLocality = currentLocality,
                            onOpenReport = { showReportSheet = true }
                        )

                        "profile" -> ProfileScreen(
                            user = activeUser,
                            userLocality = currentLocality,
                            issues = issues,
                            followedIds = followedIds,
                            myIssuesCount = myIssuesCount,
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = onToggleDarkMode,
                            onSelectIssue = { selectedIssue = it },
                            onNavigateTab = { tab ->
                                if (activeTab != "alerts") previousTab = activeTab
                                activeTab = tab
                            },
                            onLogout = { showLogoutConfirm = true },
                            onCheckUpdate = {
                                scope.launch {
                                    val ver = NativeUpdaterService.getInstalledVersion(context)
                                    val info = NativeUpdaterService.checkForAppUpdate(context)
                                    if (info.hasUpdate) {
                                        updateInfo = info
                                    } else if (!info.error.isNullOrBlank()) {
                                        showToast("Update check failed: ${info.error}", "error")
                                    } else {
                                        showToast("Lokify is up to date (v$ver)!", "success")
                                    }
                                }
                            },
                            onShowMessage = { title, msg -> showToast(msg, "info", title) },
                            onUpdateProfile = { name, email, locality ->
                                val updatedUser = activeUser.copy(name = name, email = email)
                                currentUser = updatedUser
                                prefs.saveUser(updatedUser)
                                currentLocality = locality
                                prefs.saveLastLocality(locality)
                                showToast("Profile updated!", "success")
                            }
                        )
                    }
                }
            }

            if (showReportSheet) {
                ReportIssueSheet(
                    initialEmail = activeUser.email,
                    currentLat = userLat,
                    currentLng = userLng,
                    onRefreshLocation = { triggerLocationAcquisition() },
                    onDismiss = { showReportSheet = false },
                    onSubmit = { title, categoryId, description, email, photoUri, lat, lng ->
                        // Check 100m duplicate
                        val dup = issues.firstOrNull { existing ->
                            existing.categoryId == categoryId &&
                                existing.latitude != null &&
                                existing.longitude != null &&
                                CivicNativeBridge.isDuplicateLocation(lat, lng, existing.latitude, existing.longitude)
                        }
                        if (dup != null && duplicateWarningIssue?.first?.id != dup.id) {
                            val dist = CivicNativeBridge.calculateDistanceMeters(lat, lng, dup.latitude!!, dup.longitude!!).toInt()
                            duplicateWarningIssue = dup to dist
                            return@ReportIssueSheet Result.failure(Exception("Similar report \"${dup.title}\" found ~${dist}m away. Tap Submit again to post anyway."))
                        }
                        duplicateWarningIssue = null

                        val uploadedUrl = repo.uploadCompressedPhoto(context, photoUri)
                        val priority = analyzePriority(title, description)
                        val res = repo.createIssue(
                            title = title,
                            description = description,
                            categoryId = categoryId,
                            userEmail = email.ifBlank { activeUser.email },
                            photoUrl = uploadedUrl,
                            latitude = lat,
                            longitude = lng,
                            deviceId = deviceId,
                            priority = priority
                        )
                        res.onSuccess {
                            refreshIssues()
                            addAlert(
                                ActivityAlert(
                                    id = "alt_${System.currentTimeMillis()}",
                                    type = "acknowledged",
                                    title = "Report Submitted",
                                    description = "Your issue \"$title\" has been registered.",
                                    status = "Open",
                                    createdAt = isoNow(),
                                    read = false
                                )
                            )
                            showToast("Report posted successfully! Live tracking active.", "success")
                        }
                        res
                    }
                )
            }

            val detailIssue = selectedIssue
            if (detailIssue != null) {
                IssueDetailSheet(
                    issue = detailIssue,
                    addressText = addresses[detailIssue.id],
                    isUpvoted = upvotedIds.contains(detailIssue.id),
                    isFollowed = followedIds.contains(detailIssue.id),
                    isAdmin = activeUser.isAdmin,
                    onDismiss = { selectedIssue = null },
                    onUpvote = { issue ->
                        if (upvotedIds.contains(issue.id)) {
                            showToast("You already supported this issue.", "info")
                        } else {
                            val nextVotes = issue.upvotes + 1
                            val nextSet = upvotedIds + issue.id
                            upvotedIds = nextSet
                            prefs.saveUpvotedIssueIds(nextSet)
                            issues = issues.map { if (it.id == issue.id) it.copy(upvotes = nextVotes) else it }
                            selectedIssue = issue.copy(upvotes = nextVotes)
                            scope.launch { repo.upvoteIssue(issue.id, nextVotes) }
                            showToast("Vote registered! Elevated community priority.", "success")
                        }
                    },
                    onToggleFollow = { id ->
                        val next = if (followedIds.contains(id)) followedIds - id else followedIds + id
                        followedIds = next
                        prefs.saveFollowedIssueIds(next)
                    },
                    onShare = { shareIssue(it) },
                    onConfirmFixed = { isFixed ->
                        showToast(
                            if (isFixed) "Confirmed! Marked as community-verified fixed."
                            else "Dispute logged! Ward team will reinspect.",
                            if (isFixed) "success" else "info"
                        )
                    },
                    onUpdateStatus = { issue, newStatus ->
                        if (issue.status != newStatus) {
                            scope.launch {
                                val res = repo.updateIssueStatus(issue.id, newStatus)
                                res.onSuccess {
                                    issues = issues.map { if (it.id == issue.id) it.copy(status = newStatus) else it }
                                    selectedIssue = issue.copy(status = newStatus)
                                    addAlert(
                                        ActivityAlert(
                                            id = "alt_${System.currentTimeMillis()}",
                                            issueId = issue.id,
                                            type = if (newStatus == "Resolved") "resolved" else "work_started",
                                            title = "Report \"${issue.title}\" updated",
                                            description = "Status changed to $newStatus by municipal officials.",
                                            status = newStatus,
                                            createdAt = isoNow(),
                                            read = false
                                        )
                                    )
                                    if (newStatus == "Resolved" && !issue.userEmail.isNullOrBlank()) {
                                        repo.sendResolutionEmail(issue.userEmail, issue.title, newStatus)
                                    }
                                    showToast("Status updated to \"$newStatus\"", "success")
                                }.onFailure { err ->
                                    showToast("Error updating status: ${err.message}", "error")
                                }
                            }
                        }
                    },
                    onDeleteIssue = { issue -> deleteConfirmIssue = issue }
                )
            }
        }

        // In-App Update Modal
        val activeUpdate = updateInfo
        if (activeUpdate != null) {
            InAppUpdateDialog(
                updateInfo = activeUpdate,
                onDismiss = { updateInfo = null }
            )
        }

        // Delete Confirmation Dialog
        val toDelete = deleteConfirmIssue
        if (toDelete != null) {
            AlertDialog(
                onDismissRequest = { deleteConfirmIssue = null },
                containerColor = colors.cardBg,
                title = { Text("Delete Report?", fontWeight = FontWeight.Bold, color = colors.primaryText) },
                text = { Text("Are you sure you want to delete \"${toDelete.title}\"?", color = colors.secondaryText) },
                confirmButton = {
                    Button(
                        onClick = {
                            deleteConfirmIssue = null
                            scope.launch {
                                val res = repo.deleteIssue(toDelete.id)
                                res.onSuccess {
                                    issues = issues.filterNot { it.id == toDelete.id }
                                    if (selectedIssue?.id == toDelete.id) selectedIssue = null
                                    showToast("Report deleted successfully.", "info")
                                }.onFailure { err ->
                                    showToast("Failed to delete report: ${err.message}", "error")
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.error,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deleteConfirmIssue = null }) {
                        Text("Cancel", color = colors.secondaryText)
                    }
                }
            )
        }

        // Logout Confirmation Dialog
        if (showLogoutConfirm) {
            AlertDialog(
                onDismissRequest = { showLogoutConfirm = false },
                containerColor = colors.cardBg,
                title = { Text("Sign Out", fontWeight = FontWeight.Bold, color = colors.primaryText) },
                text = { Text("Sign out of your Lokify session?", color = colors.secondaryText) },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutConfirm = false
                            currentUser = null
                            prefs.saveUser(null)
                            NativeGoogleAuthHelper.signOut(context)
                            showToast("Signed out successfully.", "info")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Sign Out")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutConfirm = false }) {
                        Text("Cancel", color = colors.secondaryText)
                    }
                }
            )
        }

        // Centered Notification Modal Popup
        val activeToast = toast
        if (activeToast != null) {
            Dialog(onDismissRequest = { toast = null }) {
                val (bg, border, tint, icon) = when (activeToast.type) {
                    "success" -> listOf(colors.successSoft, colors.successBorder, colors.success, Icons.Default.CheckCircle)
                    "error" -> listOf(colors.errorSoft, colors.errorBorder, colors.error, Icons.Default.Warning)
                    else -> listOf(colors.lightLavender, colors.lavenderBorder, colors.primary, Icons.Default.Notifications)
                }
                @Suppress("UNCHECKED_CAST")
                val iconVec = icon as androidx.compose.ui.graphics.vector.ImageVector
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = colors.cardBg,
                    border = BorderStroke(1.dp, border as Color),
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(bg as Color),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(iconVec, contentDescription = null, tint = tint as Color, modifier = Modifier.size(24.dp))
                        }
                        Text(activeToast.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.primaryText)
                        Text(
                            text = activeToast.message,
                            fontSize = 12.sp,
                            color = colors.secondaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = { toast = null },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(vertical = 11.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("OK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Welcome Splash Overlay
        if (showSplash) {
            WelcomeSplashScreen(onFinish = { showSplash = false })
        }
    }
}
