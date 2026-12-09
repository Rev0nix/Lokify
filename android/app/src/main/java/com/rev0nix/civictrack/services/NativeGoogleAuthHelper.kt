package com.rev0nix.civictrack.services

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.rev0nix.civictrack.BuildConfig
import com.rev0nix.civictrack.model.CivicUser
import com.rev0nix.civictrack.model.buildAvatarUrl
import com.rev0nix.civictrack.model.formatDisplayNameFromEmail
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

sealed class GoogleAuthResult {
    data class Success(val user: CivicUser) : GoogleAuthResult()
    data object Cancelled : GoogleAuthResult()
    data class NoCredentials(val message: String) : GoogleAuthResult()
    data class Error(val message: String) : GoogleAuthResult()
}

object NativeGoogleAuthHelper {
    private const val TAG = "NativeGoogleAuthHelper"

    fun resolveWebClientId(context: Context): String {
        val buildCfg = BuildConfig.GOOGLE_WEB_CLIENT_ID.trim()
        if (buildCfg.isNotEmpty() && !buildCfg.contains("placeholder", ignoreCase = true)) {
            return buildCfg
        }
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) {
            val fromRes = runCatching { context.getString(resId).trim() }.getOrDefault("")
            if (fromRes.isNotEmpty() && !fromRes.contains("placeholder", ignoreCase = true)) {
                return fromRes
            }
        }
        return ""
    }

    suspend fun signInWithGoogle(context: Context): GoogleAuthResult {
        val serverClientId = resolveWebClientId(context)
        if (serverClientId.isBlank()) {
            return GoogleAuthResult.Error(
                "Google Sign-In is missing the Web Client ID. Enable Google in Firebase Auth and update google-services.json."
            )
        }

        val credentialManager = CredentialManager.create(context)

        val response: GetCredentialResponse = try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            credentialManager.getCredential(context = context, request = request)
        } catch (_: NoCredentialException) {
            try {
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId)
                    .build()

                val fallbackRequest = GetCredentialRequest.Builder()
                    .addCredentialOption(signInWithGoogleOption)
                    .build()

                credentialManager.getCredential(context = context, request = fallbackRequest)
            } catch (_: GetCredentialCancellationException) {
                return GoogleAuthResult.Cancelled
            } catch (_: NoCredentialException) {
                return GoogleAuthResult.NoCredentials(
                    "No Google account is signed in on this device. Add a Google account to continue."
                )
            } catch (e: GetCredentialException) {
                Log.w(TAG, "Credential Manager fallback failed", e)
                return GoogleAuthResult.Error(friendlyCredentialError(e))
            }
        } catch (_: GetCredentialCancellationException) {
            return GoogleAuthResult.Cancelled
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Credential Manager sign-in failed", e)
            return GoogleAuthResult.Error(friendlyCredentialError(e))
        } catch (e: Exception) {
            Log.w(TAG, "Unexpected Credential Manager failure", e)
            return GoogleAuthResult.Error(e.localizedMessage ?: "Unable to start Google Sign-In.")
        }

        val credential = response.credential
        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return GoogleAuthResult.Error("Unsupported credential type returned by Google.")
        }

        val googleIdTokenCredential = try {
            GoogleIdTokenCredential.createFrom(credential.data)
        } catch (e: GoogleIdTokenParsingException) {
            Log.w(TAG, "Invalid Google ID token response", e)
            return GoogleAuthResult.Error("Could not parse Google account credentials. Please try again.")
        }

        val idToken = googleIdTokenCredential.idToken
        if (idToken.isBlank()) {
            return GoogleAuthResult.Error("Google did not return an ID token. Check your Firebase Web Client ID.")
        }

        return try {
            val firebaseCredential: AuthCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = awaitTask(Firebase.auth.signInWithCredential(firebaseCredential))
            val firebaseUser = authResult.user
                ?: return GoogleAuthResult.Error("Firebase authentication returned no user profile.")

            GoogleAuthResult.Success(
                mapFirebaseUser(
                    firebaseUser = firebaseUser,
                    fallbackEmail = googleIdTokenCredential.id,
                    fallbackName = googleIdTokenCredential.displayName,
                    fallbackAvatar = googleIdTokenCredential.profilePictureUri?.toString(),
                    idToken = idToken
                )
            )
        } catch (e: FirebaseNetworkException) {
            Log.w(TAG, "Firebase network error", e)
            GoogleAuthResult.Error("Network error while signing in. Please check your internet connection.")
        } catch (e: FirebaseAuthException) {
            Log.w(TAG, "FirebaseAuthException during Google sign-in", e)
            GoogleAuthResult.Error(e.localizedMessage ?: "Firebase Google authentication failed.")
        } catch (e: IOException) {
            Log.w(TAG, "Network IOException during Google sign-in", e)
            GoogleAuthResult.Error("Network connection failed. Please try again.")
        } catch (e: Exception) {
            Log.w(TAG, "Firebase sign-in failed", e)
            GoogleAuthResult.Error(e.localizedMessage ?: "Authentication failed. Please try again.")
        }
    }

    fun buildAddGoogleAccountIntent(): Intent =
        Intent(Settings.ACTION_ADD_ACCOUNT).apply {
            putExtra(Settings.EXTRA_ACCOUNT_TYPES, arrayOf("com.google"))
        }

    fun currentFirebaseUser(): CivicUser? {
        val user = Firebase.auth.currentUser ?: return null
        return mapFirebaseUser(firebaseUser = user)
    }

    suspend fun signOut(context: Context) {
        runCatching { Firebase.auth.signOut() }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    suspend fun deleteCurrentFirebaseAccount(context: Context): Result<Unit> {
        val current = Firebase.auth.currentUser
        if (current != null) {
            try {
                awaitTask(current.delete())
            } catch (e: FirebaseAuthRecentLoginRequiredException) {
                return Result.failure(
                    Exception("For security, please sign out and sign back in with Google before deleting your account.")
                )
            } catch (e: FirebaseNetworkException) {
                return Result.failure(
                    Exception("Network error while deleting your account. Please check your connection.")
                )
            } catch (e: Exception) {
                return Result.failure(
                    Exception(e.localizedMessage ?: "Unable to delete Firebase account.")
                )
            }
        }
        signOut(context)
        return Result.success(Unit)
    }

    private fun mapFirebaseUser(
        firebaseUser: FirebaseUser,
        fallbackEmail: String? = null,
        fallbackName: String? = null,
        fallbackAvatar: String? = null,
        idToken: String = ""
    ): CivicUser {
        val email = (firebaseUser.email ?: fallbackEmail.orEmpty()).trim().lowercase()
        val displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
            ?: fallbackName?.takeIf { it.isNotBlank() }
            ?: formatDisplayNameFromEmail(email)
        val avatar = firebaseUser.photoUrl?.toString()?.takeIf { it.isNotBlank() }
            ?: fallbackAvatar?.takeIf { it.isNotBlank() }
            ?: buildAvatarUrl(displayName)
        val role = "citizen"
        val ts = System.currentTimeMillis()
        return CivicUser(
            id = firebaseUser.uid,
            name = displayName,
            email = email,
            role = role,
            authProvider = "firebase-google",
            avatarUrl = avatar,
            token = idToken.ifBlank { "firebase_${firebaseUser.uid}" },
            loginTime = ts.toString()
        )
    }

    private fun friendlyCredentialError(e: GetCredentialException): String {
        val msg = e.localizedMessage.orEmpty()
        return when {
            msg.contains("network", ignoreCase = true) ->
                "Network failure while contacting Google. Please check your connection."
            msg.contains("developer", ignoreCase = true) || msg.contains("10", ignoreCase = true) ->
                "Google Sign-In configuration error. Verify SHA-1/SHA-256 and Web Client ID in Firebase."
            msg.isNotBlank() -> msg
            else -> "Could not sign in with Google. Please try again."
        }
    }

    private suspend fun <T> awaitTask(task: Task<T>): T =
        suspendCancellableCoroutine { cont ->
            task.addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }.addOnFailureListener { exc ->
                if (cont.isActive) cont.resumeWithException(exc)
            }.addOnCanceledListener {
                if (cont.isActive) cont.cancel()
            }
        }
}
