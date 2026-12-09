package com.rev0nix.civictrack.model

import androidx.compose.ui.graphics.Color
import com.rev0nix.civictrack.theme.DarkLokifyPalette
import com.rev0nix.civictrack.theme.LightLokifyPalette
import com.rev0nix.civictrack.theme.LokifyPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class CivicUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "citizen", // "citizen" | "admin"
    val authProvider: String = "email",
    val avatarUrl: String = "",
    val token: String = "",
    val loginTime: String = ""
) {
    val isAdmin: Boolean
        get() = role == "admin" && email.equals("officer@lokify.in", ignoreCase = true)
    val isGoogleUser: Boolean get() = authProvider.contains("google", ignoreCase = true)
}

data class GoogleAccountItem(
    val id: String,
    val email: String,
    val displayName: String,
    val photoUrl: String = "",
    val idToken: String = "",
    val authProvider: String = "google-native"
)

data class CivicIssue(
    val id: String,
    val title: String,
    val description: String = "",
    val categoryId: Int = 1,
    val status: String = "Submitted",
    val priority: String? = "Low",
    val photoUrl: String? = null,
    val userEmail: String? = null,
    val deviceId: String? = null,
    val upvotes: Int = 0,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationRaw: String? = null,
    val createdAt: String? = null
)

data class ActivityAlert(
    val id: String,
    val issueId: String? = null,
    val type: String = "acknowledged",
    val title: String,
    val description: String,
    val status: String? = null,
    val createdAt: String,
    val read: Boolean = false
)

data class LocationResult(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float = 10f,
    val locality: String = "Current Location",
    val city: String = "Local Area",
    val fullAddress: String = ""
)

enum class LocationUiState {
    LOCATING,
    FOUND,
    PERMISSION_DENIED,
    UNAVAILABLE
}

data class AppUpdateInfo(
    val hasUpdate: Boolean,
    val currentVersion: String,
    val latestVersion: String = "",
    val releaseName: String = "",
    val releaseNotes: String = "",
    val downloadUrl: String = "",
    val fileSize: String = "3.5 MB",
    val error: String? = null
)

enum class MapLayerType(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val badge: String
) {
    SATELLITE("satellite", "Satellite", "High-res aerial imagery", "SATELLITE"),
    HYBRID("hybrid", "Hybrid", "Satellite with street labels", "HYBRID"),
    STANDARD("standard", "Standard Map", "Streets, localities & places", "OSM"),
    TERRAIN("terrain", "Terrain", "Topography & elevation contours", "TERRAIN")
}

data class CivicCategory(
    val id: String,
    val label: String,
    val sublabel: String
)

val CIVIC_CATEGORIES = listOf(
    CivicCategory("all", "All", "All issues"),
    CivicCategory("1", "Pothole", "Roads & Potholes"),
    CivicCategory("2", "Streetlight", "Lighting"),
    CivicCategory("3", "Garbage", "Sanitation"),
    CivicCategory("4", "Water & Sewage", "Water"),
    CivicCategory("5", "Drainage", "Drainage"),
    CivicCategory("6", "Road Damage", "Infrastructure"),
    CivicCategory("7", "Public Safety", "Safety"),
    CivicCategory("8", "Other", "General")
)

data class StatusStyle(
    val label: String,
    val textColor: Color,
    val bgColor: Color,
    val borderColor: Color,
    val dotColor: Color,
    val markerHex: Int
)

fun getStatusStyle(status: String?, palette: LokifyPalette = LightLokifyPalette): StatusStyle = when (status) {
    "Resolved" -> StatusStyle(
        "Resolved",
        palette.successText,
        palette.successSoft,
        palette.successBorder,
        palette.success,
        0xFF16A765.toInt()
    )
    "In Progress" -> StatusStyle(
        "In Progress",
        palette.warningText,
        palette.warningSoft,
        palette.warningBorder,
        palette.warning,
        0xFFEAB64B.toInt()
    )
    "Assigned" -> StatusStyle(
        "Assigned",
        palette.skyText,
        palette.skySoft,
        palette.skyBorder,
        palette.sky,
        0xFF00A878.toInt()
    )
    "Acknowledged" -> StatusStyle(
        "Acknowledged",
        palette.primary,
        palette.lightLavender,
        palette.lavenderBorder,
        palette.primary,
        0xFF00A878.toInt()
    )
    "Reopened" -> StatusStyle(
        "Reopened",
        palette.errorText,
        palette.errorSoft,
        palette.errorBorder,
        palette.error,
        0xFFD98E98.toInt()
    )
    else -> StatusStyle(
        "Open",
        palette.secondaryText,
        palette.bgSecondary,
        palette.border,
        palette.mutedText,
        if (palette == DarkLokifyPalette) 0xFF777777.toInt() else 0xFF778091.toInt()
    )
}

fun formatIssueId(rawId: String?): String {
    if (rawId.isNullOrBlank()) return "LK-0001"
    val digits = rawId.filter { it.isDigit() }
    if (digits.isEmpty()) return "LK-${rawId.take(4).uppercase()}"
    val numVal = digits.toLongOrNull() ?: return "LK-${rawId.take(4).uppercase()}"
    return if (numVal < 1000) "LK-${2400 + numVal}" else "LK-$numVal"
}

fun getCategoryName(categoryId: Int): String =
    CIVIC_CATEGORIES.firstOrNull { it.id == categoryId.toString() }?.label ?: "Municipal Issue"

fun mapToDbCategoryId(catId: Int): Int = when (catId) {
    1, 6 -> 1
    2, 7 -> 2
    3, 8 -> 3
    4, 5 -> 4
    else -> if (catId in 1..4) catId else 1
}

private val CATEGORY_TAG_REGEX = Regex("""\s*\[cat:(\d+)]\s*$""")

fun encodeCategoryFallbackDescription(description: String, categoryId: Int): String {
    val clean = CATEGORY_TAG_REGEX.replace(description.trim(), "").trim()
    if (categoryId !in 5..8) return clean
    return if (clean.isEmpty()) "[cat:$categoryId]" else "$clean\n[cat:$categoryId]"
}

fun extractCategoryAndCleanDescription(rawDescription: String, dbCategoryId: Int): Pair<Int, String> {
    val match = CATEGORY_TAG_REGEX.find(rawDescription)
    if (match != null) {
        val parsedCat = match.groupValues[1].toIntOrNull()
        val cleaned = CATEGORY_TAG_REGEX.replace(rawDescription, "").trim()
        if (parsedCat != null && parsedCat in 1..8) {
            return parsedCat to cleaned
        }
    }
    return dbCategoryId to rawDescription
}

fun getCategoryIllustrationUrl(categoryId: Int): String = when (categoryId) {
    1 -> "https://images.unsplash.com/photo-1515162816999-a0c47dc192f7?auto=format&fit=crop&w=800&q=80"
    2 -> "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?auto=format&fit=crop&w=800&q=80"
    3 -> "https://images.unsplash.com/photo-1611284446314-60a58ac0deb9?auto=format&fit=crop&w=800&q=80"
    4, 5 -> "https://images.unsplash.com/photo-1541888946425-d0fbb18086f6?auto=format&fit=crop&w=800&q=80"
    6 -> "https://images.unsplash.com/photo-1578328819058-b69f3a3b0f6b?auto=format&fit=crop&w=800&q=80"
    else -> "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=800&q=80"
}

fun analyzePriority(title: String, description: String): String {
    val text = "$title $description".lowercase()
    return when {
        listOf("danger", "accident", "burst", "severe", "live wire", "overflow").any { text.contains(it) } -> "Critical"
        listOf("broken", "damaged", "leak", "dark").any { text.contains(it) } -> "Medium"
        else -> "Low"
    }
}

fun formatDisplayNameFromEmail(email: String): String {
    val username = email.substringBefore("@")
    if (username.isBlank()) return "Citizen"
    return username.split(".", "_", "-")
        .filter { it.isNotBlank() }
        .joinToString(" ") { part ->
            part.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }.ifBlank { "Citizen" }
}

fun buildAvatarUrl(name: String): String =
    "https://ui-avatars.com/api/?name=${name.trim().replace(" ", "+")}&background=00A878&color=fff&bold=true"

fun parseIsoTimestampMillis(dateInput: String?): Long {
    if (dateInput.isNullOrBlank()) return 0L
    val normalized = dateInput.trim()
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd HH:mm:ss"
    )
    for (p in patterns) {
        try {
            val sdf = SimpleDateFormat(p, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val parsed = sdf.parse(normalized)
            if (parsed != null) return parsed.time
        } catch (_: Exception) {
        }
    }
    return 0L
}

fun getRelativeTime(dateInput: String?): String {
    val pastMs = parseIsoTimestampMillis(dateInput)
    if (pastMs <= 0L) return "Recently"
    val diffSec = ((System.currentTimeMillis() - pastMs) / 1000L).coerceAtLeast(0L)
    if (diffSec < 60) return "Just now"
    val diffMin = diffSec / 60
    if (diffMin < 60) return "${diffMin}m ago"
    val diffHour = diffMin / 60
    if (diffHour < 24) return "${diffHour}h ago"
    val diffDays = diffHour / 24
    if (diffDays == 1L) return "Yesterday"
    if (diffDays < 7) return "$diffDays days ago"
    val outFmt = SimpleDateFormat("MMM d", Locale.getDefault())
    return outFmt.format(Date(pastMs))
}

fun stableAccountHashId(email: String): String =
    "g_" + abs(email.lowercase().hashCode())
