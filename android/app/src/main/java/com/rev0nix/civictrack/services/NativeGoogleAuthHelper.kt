package com.rev0nix.civictrack.services

import android.accounts.AccountManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.rev0nix.civictrack.BuildConfig
import com.rev0nix.civictrack.data.SessionPrefs
import com.rev0nix.civictrack.model.GoogleAccountItem
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.model.formatDisplayNameFromEmail
import com.rev0nix.civictrack.model.stableAccountHashId

@Suppress("DEPRECATION")
object NativeGoogleAuthHelper {
    private const val TAG = "NativeGoogleAuthHelper"

    fun discoverAccounts(context: Context, prefs: SessionPrefs): List<GoogleAccountItem> {
        val seen = linkedMapOf<String, GoogleAccountItem>()

        for (cached in prefs.getCachedGoogleAccounts()) {
            seen[cached.email.lowercase()] = cached
        }

        try {
            val last = GoogleSignIn.getLastSignedInAccount(context)
            if (last != null && !last.email.isNullOrBlank()) {
                val item = fromGoogleSignInAccount(last)
                seen[item.email.lowercase()] = item
            }
        } catch (e: Exception) {
            Log.w(TAG, "GoogleSignIn last account check skipped: ${e.message}")
        }

        try {
            val am = AccountManager.get(context)
            val accounts = am.getAccountsByType("com.google")
            for (acc in accounts) {
                val email = acc.name?.trim().orEmpty()
                if (email.contains("@")) {
                    val key = email.lowercase()
                    if (!seen.containsKey(key)) {
                        val name = formatDisplayNameFromEmail(email)
                        seen[key] = GoogleAccountItem(
                            id = stableAccountHashId(email),
                            email = email,
                            displayName = name,
                            photoUrl = buildAvatarUrl(name),
                            authProvider = "google-device"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "AccountManager discovery skipped: ${e.message}")
        }

        return seen.values.toList()
    }

    fun buildGoogleSignInIntent(context: Context): Pair<Intent, Boolean> {
        val webClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        if (webClientId.isNotEmpty() && !webClientId.contains("placeholder")) {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .requestProfile()
                .requestIdToken(webClientId)
                .build()
            val client = GoogleSignIn.getClient(context, gso)
            return client.signInIntent to true
        }
        return buildSystemAccountPickerIntent() to false
    }

    fun buildSystemAccountPickerIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                null,
                null,
                null,
                null
            )
        } else {
            AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                false,
                null,
                null,
                null,
                null
            )
        }
    }

    fun parsePlayServicesResult(data: Intent?): GoogleAccountItem? {
        val task = GoogleSignIn.getSignedInAccountFromIntent(data)
        val account = task.getResult(ApiException::class.java)
        return if (account != null && !account.email.isNullOrBlank()) {
            fromGoogleSignInAccount(account)
        } else {
            null
        }
    }

    fun parseSystemPickerResult(data: Intent?): GoogleAccountItem? {
        val email = data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)?.trim().orEmpty()
        if (email.isBlank()) return null
        val name = formatDisplayNameFromEmail(email)
        return GoogleAccountItem(
            id = stableAccountHashId(email),
            email = email,
            displayName = name,
            photoUrl = buildAvatarUrl(name),
            authProvider = "google-native"
        )
    }

    private fun fromGoogleSignInAccount(account: GoogleSignInAccount): GoogleAccountItem {
        val email = account.email.orEmpty()
        val name = account.displayName?.takeIf { it.isNotBlank() } ?: formatDisplayNameFromEmail(email)
        val photo = account.photoUrl?.toString()?.takeIf { it.isNotBlank() } ?: buildAvatarUrl(name)
        return GoogleAccountItem(
            id = account.id ?: stableAccountHashId(email),
            email = email,
            displayName = name,
            photoUrl = photo,
            idToken = account.idToken.orEmpty(),
            authProvider = "google-native"
        )
    }

    fun signOut(context: Context) {
        try {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
            GoogleSignIn.getClient(context, gso).signOut()
        } catch (_: Exception) {
        }
    }
}
