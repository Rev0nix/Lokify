package com.rev0nix.civictrack.data

import android.content.Context
import android.content.SharedPreferences
import com.rev0nix.civictrack.model.ActivityAlert
import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.model.GoogleAccountItem
import com.rev0nix.civictrack.model.MapLayerType
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.model.formatDisplayNameFromEmail
import com.rev0nix.civictrack.model.stableAccountHashId
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SessionPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("lokify_prefs", Context.MODE_PRIVATE)

    fun getOrCreateDeviceId(): String {
        val existing = prefs.getString("device_id", null)
        if (!existing.isNullOrBlank()) return existing
        val generated = "lk_and_" + UUID.randomUUID().toString().replace("-", "").take(10)
        prefs.edit().putString("device_id", generated).apply()
        return generated
    }

    fun getUser(): CivicUser? {
        val raw = prefs.getString("auth_session", null) ?: return null
        return try {
            val obj = JSONObject(raw)
            val email = obj.optString("email")
            if (email.isBlank()) return null
            CivicUser(
                id = obj.optString("id"),
                name = obj.optString("name", "Citizen"),
                email = email,
                role = obj.optString("role", "citizen"),
                authProvider = obj.optString("authProvider", "email"),
                avatarUrl = obj.optString("avatarUrl", ""),
                token = obj.optString("token", ""),
                loginTime = obj.optString("loginTime", "")
            )
        } catch (_: Exception) {
            null
        }
    }

    fun saveUser(user: CivicUser?) {
        if (user == null) {
            prefs.edit().remove("auth_session").apply()
            return
        }
        val obj = JSONObject().apply {
            put("id", user.id)
            put("name", user.name)
            put("email", user.email)
            put("role", user.role)
            put("authProvider", user.authProvider)
            put("avatarUrl", user.avatarUrl)
            put("token", user.token)
            put("loginTime", user.loginTime)
        }
        prefs.edit().putString("auth_session", obj.toString()).apply()
    }

    fun getCachedGoogleAccounts(): List<GoogleAccountItem> {
        val raw = prefs.getString("google_accounts", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val email = obj.optString("email")
                    if (email.isNotBlank()) {
                        val name = obj.optString("displayName").ifBlank { formatDisplayNameFromEmail(email) }
                        add(
                            GoogleAccountItem(
                                id = obj.optString("id").ifBlank { stableAccountHashId(email) },
                                email = email,
                                displayName = name,
                                photoUrl = obj.optString("photoUrl").ifBlank { buildAvatarUrl(name) },
                                idToken = obj.optString("idToken"),
                                authProvider = obj.optString("authProvider", "google-native")
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCachedGoogleAccount(account: GoogleAccountItem) {
        val emailLower = account.email.trim().lowercase()
        if (emailLower.isBlank()) return
        val existing = getCachedGoogleAccounts().filterNot { it.email.equals(emailLower, ignoreCase = true) }
        val updated = (listOf(account.copy(email = emailLower)) + existing).take(5)
        val arr = JSONArray()
        for (item in updated) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("email", item.email)
                    put("displayName", item.displayName)
                    put("photoUrl", item.photoUrl)
                    put("idToken", item.idToken)
                    put("authProvider", item.authProvider)
                }
            )
        }
        prefs.edit().putString("google_accounts", arr.toString()).apply()
    }

    fun getUpvotedIssueIds(): Set<String> =
        prefs.getStringSet("upvoted_ids", emptySet())?.toSet() ?: emptySet()

    fun saveUpvotedIssueIds(ids: Set<String>) {
        prefs.edit().putStringSet("upvoted_ids", ids).apply()
    }

    fun getFollowedIssueIds(): Set<String> =
        prefs.getStringSet("followed_ids", emptySet())?.toSet() ?: emptySet()

    fun saveFollowedIssueIds(ids: Set<String>) {
        prefs.edit().putStringSet("followed_ids", ids).apply()
    }

    fun getLastLocality(): String =
        prefs.getString("last_locality", null) ?: "Current Location"

    fun saveLastLocality(locality: String) {
        if (locality.isNotBlank() && locality != "Locating...") {
            prefs.edit().putString("last_locality", locality).apply()
        }
    }

    fun getMapLayer(): MapLayerType {
        val id = prefs.getString("map_layer", MapLayerType.SATELLITE.id)
        return MapLayerType.entries.firstOrNull { it.id == id } ?: MapLayerType.SATELLITE
    }

    fun saveMapLayer(layer: MapLayerType) {
        prefs.edit().putString("map_layer", layer.id).apply()
    }

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", false)

    fun saveDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun getAlerts(): List<ActivityAlert> {
        val raw = prefs.getString("alerts", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id")
                    if (id.startsWith("alt-")) continue
                    add(
                        ActivityAlert(
                            id = id,
                            issueId = obj.optString("issueId").takeIf { it.isNotBlank() },
                            type = obj.optString("type", "acknowledged"),
                            title = obj.optString("title"),
                            description = obj.optString("description"),
                            status = obj.optString("status").takeIf { it.isNotBlank() },
                            createdAt = obj.optString("createdAt"),
                            read = obj.optBoolean("read", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAlerts(alerts: List<ActivityAlert>) {
        val arr = JSONArray()
        for (a in alerts.take(50)) {
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("issueId", a.issueId ?: "")
                    put("type", a.type)
                    put("title", a.title)
                    put("description", a.description)
                    put("status", a.status ?: "")
                    put("createdAt", a.createdAt)
                    put("read", a.read)
                }
            )
        }
        prefs.edit().putString("alerts", arr.toString()).apply()
    }
}
