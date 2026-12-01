package com.rev0nix.civictrack.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.rev0nix.civictrack.BuildConfig
import com.rev0nix.civictrack.model.CivicIssue
import com.rev0nix.civictrack.model.mapToDbCategoryId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

class SupabaseRepository {
    companion object {
        private const val TAG = "SupabaseRepository"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val baseUrl: String get() = BuildConfig.SUPABASE_URL.trimEnd('/')
    private val anonKey: String get() = BuildConfig.SUPABASE_ANON_KEY

    val isConfigured: Boolean
        get() = baseUrl.startsWith("http") && anonKey.isNotBlank() && !anonKey.contains("your-supabase")

    private fun Request.Builder.addSupabaseHeaders(): Request.Builder = apply {
        header("apikey", anonKey)
        header("Authorization", "Bearer $anonKey")
        header("Content-Type", "application/json")
    }

    suspend fun fetchIssues(): Result<List<CivicIssue>> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.success(emptyList())
        try {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/issues?select=*&order=created_at.desc")
                .addSupabaseHeaders()
                .get()
                .build()

            client.newCall(req).execute().use { res ->
                val bodyStr = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${res.code}: $bodyStr"))
                }
                val arr = JSONArray(bodyStr)
                val list = buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        add(parseIssue(obj))
                    }
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Log.w(TAG, "fetchIssues error", e)
            Result.failure(e)
        }
    }

    suspend fun uploadCompressedPhoto(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext null
        try {
            val bytes = compressUriToJpeg(context, uri) ?: return@withContext null
            val filePath = "lokify_${System.currentTimeMillis()}.jpg"
            val req = Request.Builder()
                .url("$baseUrl/storage/v1/object/issue-photos/$filePath")
                .header("apikey", anonKey)
                .header("Authorization", "Bearer $anonKey")
                .header("Content-Type", "image/jpeg")
                .header("x-upsert", "true")
                .post(bytes.toRequestBody("image/jpeg".toMediaType()))
                .build()

            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) {
                    "$baseUrl/storage/v1/object/public/issue-photos/$filePath"
                } else {
                    Log.w(TAG, "Photo upload failed HTTP ${res.code}: ${res.body?.string()}")
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Photo upload exception", e)
            null
        }
    }

    suspend fun createIssue(
        title: String,
        description: String,
        categoryId: Int,
        userEmail: String,
        photoUrl: String?,
        latitude: Double,
        longitude: Double,
        deviceId: String,
        priority: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) {
            return@withContext Result.failure(Exception("Supabase is not configured in BuildConfig."))
        }

        val pointLocation = "POINT($longitude $latitude)"
        val dbCategoryId = mapToDbCategoryId(categoryId)

        fun buildPayload(catId: Int) = JSONObject().apply {
            put("title", title)
            put("user_email", userEmail)
            put("description", description)
            if (photoUrl != null) put("photo_url", photoUrl) else put("photo_url", JSONObject.NULL)
            put("location", pointLocation)
            put("category_id", catId)
            put("status", "Submitted")
            put("device_id", deviceId)
            put("upvotes", 0)
            put("priority", priority)
        }.toString()

        try {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/issues")
                .addSupabaseHeaders()
                .header("Prefer", "return=minimal")
                .post(buildPayload(dbCategoryId).toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) return@withContext Result.success(Unit)
                val errBody = res.body?.string().orEmpty()
                if (errBody.contains("issues_category_id_fkey") || errBody.contains("23503")) {
                    val retryReq = Request.Builder()
                        .url("$baseUrl/rest/v1/issues")
                        .addSupabaseHeaders()
                        .header("Prefer", "return=minimal")
                        .post(buildPayload(1).toRequestBody("application/json".toMediaType()))
                        .build()
                    client.newCall(retryReq).execute().use { retryRes ->
                        if (retryRes.isSuccessful) return@withContext Result.success(Unit)
                        return@withContext Result.failure(Exception("Insert failed: ${retryRes.body?.string()}"))
                    }
                }
                Result.failure(Exception("Insert failed (${res.code}): $errBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upvoteIssue(issueId: String, newVotes: Int): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.success(Unit)
        try {
            val payload = JSONObject().put("upvotes", newVotes).toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/issues?id=eq.$issueId")
                .addSupabaseHeaders()
                .patch(payload.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Upvote failed (${res.code})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateIssueStatus(issueId: String, newStatus: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(Exception("Supabase not configured"))
        try {
            val payload = JSONObject().put("status", newStatus).toString()
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/issues?id=eq.$issueId")
                .addSupabaseHeaders()
                .patch(payload.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Status update failed (${res.code})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteIssue(issueId: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext Result.failure(Exception("Supabase not configured"))
        try {
            val req = Request.Builder()
                .url("$baseUrl/rest/v1/issues?id=eq.$issueId")
                .addSupabaseHeaders()
                .delete()
                .build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Delete failed (${res.code})"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendResolutionEmail(userEmail: String, issueTitle: String, status: String) = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("service_id", "service_7v8m16b")
                put("template_id", "template_vtc51wn")
                put("user_id", "hIQcr3HDUS9AFupsd")
                put(
                    "template_params",
                    JSONObject().apply {
                        put("email", userEmail)
                        put("issue_title", issueTitle)
                        put("status", status)
                    }
                )
            }.toString()

            val req = Request.Builder()
                .url("https://api.emailjs.com/api/v1.0/email/send")
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().close()
        } catch (e: Exception) {
            Log.w(TAG, "EmailJS send skipped: ${e.message}")
        }
    }

    private fun compressUriToJpeg(context: Context, uri: Uri): ByteArray? {
        val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
        val original = BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return raw
        val maxDim = 1200f
        val scale = minOf(maxDim / original.width, maxDim / original.height, 1f)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 76, out)
        if (scaled !== original) scaled.recycle()
        original.recycle()
        return out.toByteArray()
    }

    private fun parseIssue(obj: JSONObject): CivicIssue {
        val id = obj.opt("id")?.toString().orEmpty()
        val rawLoc = obj.opt("location")
        var lat = obj.optDouble("latitude").takeIf { !it.isNaN() }
        var lng = obj.optDouble("longitude").takeIf { !it.isNaN() }

        val locString = when (rawLoc) {
            is JSONObject -> {
                val coords = rawLoc.optJSONArray("coordinates")
                if (coords != null && coords.length() >= 2) {
                    lng = coords.optDouble(0)
                    lat = coords.optDouble(1)
                } else if (rawLoc.has("lat") && rawLoc.has("lng")) {
                    lat = rawLoc.optDouble("lat")
                    lng = rawLoc.optDouble("lng")
                }
                rawLoc.toString()
            }
            else -> rawLoc?.toString()?.takeIf { it != "null" }
        }

        if ((lat == null || lng == null) && !locString.isNullOrBlank()) {
            val match = Regex("""POINT\s*\(\s*([-\d.]+)\s+([-\d.]+)\s*\)""", RegexOption.IGNORE_CASE)
                .find(locString)
            if (match != null) {
                lng = match.groupValues[1].toDoubleOrNull()
                lat = match.groupValues[2].toDoubleOrNull()
            } else if (locString.contains(",")) {
                val parts = locString.split(",")
                if (parts.size == 2) {
                    val p1 = parts[0].trim().toDoubleOrNull()
                    val p2 = parts[1].trim().toDoubleOrNull()
                    if (p1 != null && p2 != null) {
                        lat = p1
                        lng = p2
                    }
                }
            }
        }

        return CivicIssue(
            id = id,
            title = obj.optString("title", "Civic Issue"),
            description = obj.optString("description", "").takeIf { it != "null" }.orEmpty(),
            categoryId = obj.optInt("category_id", 1),
            status = obj.optString("status", "Submitted").takeIf { it != "null" && it.isNotBlank() } ?: "Submitted",
            priority = obj.optString("priority", "Low").takeIf { it != "null" && it.isNotBlank() },
            photoUrl = obj.optString("photo_url", "").takeIf { it != "null" && it.isNotBlank() },
            userEmail = obj.optString("user_email", "").takeIf { it != "null" && it.isNotBlank() },
            deviceId = obj.optString("device_id", "").takeIf { it != "null" && it.isNotBlank() },
            upvotes = obj.optInt("upvotes", 0),
            latitude = lat,
            longitude = lng,
            locationRaw = locString,
            createdAt = obj.optString("created_at", "").takeIf { it != "null" && it.isNotBlank() }
        )
    }
}
