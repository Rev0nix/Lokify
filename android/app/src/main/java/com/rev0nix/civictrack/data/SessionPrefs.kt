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
import java.security.MessageDigest
import java.util.UUID

data class StoredAuthAccount(
    val id: String,
    val username: String,
    val email: String,
    val fullName: String,
    val role: String,
    val salt: String,
    val passwordHash: String
)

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
            val rawRole = obj.optString("role", "citizen")
            val safeRole = if (rawRole == "admin" && email.equals("officer@lokify.in", ignoreCase = true)) {
                "admin"
            } else {
                "citizen"
            }
            CivicUser(
                id = obj.optString("id"),
                name = obj.optString("name", "Citizen"),
                email = email,
                role = safeRole,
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

    fun isDarkMode(): Boolean = prefs.getBoolean("dark_mode", true)

    fun saveDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean("dark_mode", enabled).apply()
    }

    fun deleteLocalAccount(identifier: String) {
        val clean = identifier.trim()
        if (clean.isBlank()) return
        val remaining = getStoredAccounts().filterNot { acc ->
            acc.email.equals(clean, ignoreCase = true) ||
                acc.username.equals(clean, ignoreCase = true) ||
                acc.id == clean
        }
        saveStoredAccounts(remaining)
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

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun getStoredAccounts(): List<StoredAuthAccount> {
        val raw = prefs.getString("registered_accounts", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val username = obj.optString("username")
                    val email = obj.optString("email")
                    if (username.isNotBlank() || email.isNotBlank()) {
                        add(
                            StoredAuthAccount(
                                id = obj.optString("id"),
                                username = username,
                                email = email,
                                fullName = obj.optString("fullName"),
                                role = obj.optString("role", "citizen"),
                                salt = obj.optString("salt"),
                                passwordHash = obj.optString("passwordHash")
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveStoredAccounts(accounts: List<StoredAuthAccount>) {
        val arr = JSONArray()
        for (acc in accounts) {
            arr.put(
                JSONObject().apply {
                    put("id", acc.id)
                    put("username", acc.username)
                    put("email", acc.email)
                    put("fullName", acc.fullName)
                    put("role", acc.role)
                    put("salt", acc.salt)
                    put("passwordHash", acc.passwordHash)
                }
            )
        }
        prefs.edit().putString("registered_accounts", arr.toString()).apply()
    }

    fun findLocalAccount(identifier: String): StoredAuthAccount? {
        val clean = identifier.trim()
        if (clean.isBlank()) return null
        return getStoredAccounts().firstOrNull { acc ->
            acc.username.equals(clean, ignoreCase = true) ||
                acc.email.equals(clean, ignoreCase = true)
        }
    }

    fun registerLocalAccount(
        username: String,
        email: String,
        fullName: String,
        password: String
    ): Result<CivicUser> {
        val cleanUser = username.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail == "officer@lokify.in" || cleanUser.equals("officer@lokify.in", ignoreCase = true)) {
            return Result.failure(Exception("This account is reserved."))
        }
        val existing = getStoredAccounts()
        if (existing.any { it.username.equals(cleanUser, ignoreCase = true) }) {
            return Result.failure(Exception("This username is already taken."))
        }
        if (existing.any { it.email.equals(cleanEmail, ignoreCase = true) }) {
            return Result.failure(Exception("An account with this email already exists."))
        }

        val salt = UUID.randomUUID().toString().replace("-", "").take(16)
        val ts = System.currentTimeMillis()
        val resolvedName = fullName.trim().ifBlank { cleanUser }
        val role = "citizen"

        val record = StoredAuthAccount(
            id = "usr_${stableAccountHashId(cleanEmail.ifBlank { cleanUser })}",
            username = cleanUser,
            email = cleanEmail,
            fullName = resolvedName,
            role = role,
            salt = salt,
            passwordHash = hashPassword(password, salt)
        )
        saveStoredAccounts(existing + record)

        return Result.success(
            CivicUser(
                id = record.id,
                name = record.fullName,
                email = record.email,
                role = "citizen",
                authProvider = "email",
                avatarUrl = buildAvatarUrl(record.fullName),
                token = "session_$ts",
                loginTime = ts.toString()
            )
        )
    }

    fun verifyLocalAccount(identifier: String, password: String): Result<CivicUser> {
        val acc = findLocalAccount(identifier)
            ?: return Result.failure(Exception("Account not found."))
        if (acc.email.equals("officer@lokify.in", ignoreCase = true)) {
            return Result.failure(Exception("Use the official admin credentials to sign in."))
        }
        val expectedHash = hashPassword(password, acc.salt)
        if (expectedHash != acc.passwordHash) {
            return Result.failure(Exception("Incorrect password. Please try again or reset via Forgot Password?"))
        }
        val ts = System.currentTimeMillis()
        return Result.success(
            CivicUser(
                id = acc.id,
                name = acc.fullName.ifBlank { acc.username },
                email = acc.email,
                role = "citizen",
                authProvider = "email",
                avatarUrl = buildAvatarUrl(acc.fullName.ifBlank { acc.username }),
                token = "session_$ts",
                loginTime = ts.toString()
            )
        )
    }

    fun updateLocalPassword(identifier: String, newPassword: String): Result<String> {
        val clean = identifier.trim()
        val accounts = getStoredAccounts()
        val idx = accounts.indexOfFirst {
            it.username.equals(clean, ignoreCase = true) ||
                it.email.equals(clean, ignoreCase = true)
        }
        if (idx < 0) {
            return Result.failure(Exception("No registered account found for \"$clean\"."))
        }
        val target = accounts[idx]
        val newSalt = UUID.randomUUID().toString().replace("-", "").take(16)
        val updated = target.copy(
            salt = newSalt,
            passwordHash = hashPassword(newPassword, newSalt)
        )
        val nextList = accounts.toMutableList().apply { set(idx, updated) }
        saveStoredAccounts(nextList)
        return Result.success(updated.email.ifBlank { updated.username })
    }
}
