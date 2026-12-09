package com.rev0nix.civictrack.services

import android.app.Activity
import android.app.DownloadManager
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import androidx.core.content.FileProvider
import com.rev0nix.civictrack.BuildConfig
import com.rev0nix.civictrack.model.AppUpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object NativeUpdaterService {
    private const val TAG = "NativeUpdaterService"
    private const val GITHUB_REPO = "Rev0nix/Lokify"
    private const val APK_FILENAME = "Lokify.apk"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val probeClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    fun getInstalledVersion(context: Context): String {
        return try {
            val pInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(context.packageName, 0)
            }
            pInfo.versionName ?: BuildConfig.VERSION_NAME
        } catch (_: Exception) {
            BuildConfig.VERSION_NAME
        }
    }

    suspend fun checkForAppUpdate(context: Context): AppUpdateInfo = withContext(Dispatchers.IO) {
        val current = getInstalledVersion(context).removePrefix("v")
        val ts = System.currentTimeMillis()
        val sources = listOf(
            "https://api.github.com/repos/$GITHUB_REPO/releases/latest?_t=$ts" to "release",
            "https://api.github.com/repos/$GITHUB_REPO/releases?per_page=5&_t=$ts" to "releases_list",
            "https://raw.githubusercontent.com/$GITHUB_REPO/main/version.json?_t=$ts" to "json",
            "https://cdn.jsdelivr.net/gh/$GITHUB_REPO@main/version.json?_t=$ts" to "json"
        )

        var lastError: String? = null
        var fallbackInfo: AppUpdateInfo? = null
        for ((url, kind) in sources) {
            try {
                val req = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "Lokify-Android/$current")
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) {
                        lastError = "HTTP ${res.code}"
                        return@use
                    }
                    val body = res.body?.string().orEmpty()
                    val parsed = parseUpdateResponse(kind, body, current) ?: return@use
                    if (kind == "json" && parsed.hasUpdate && !isDownloadUrlReachable(parsed.downloadUrl)) {
                        Log.w(TAG, "Skipping unreachable update URL from version.json: ${parsed.downloadUrl}")
                        fallbackInfo = parsed.copy(
                            hasUpdate = false,
                            error = "Latest release APK (${parsed.latestVersion}) is still being published."
                        )
                        return@use
                    }
                    return@withContext parsed
                }
            } catch (e: Exception) {
                lastError = e.message
            }
        }

        fallbackInfo ?: AppUpdateInfo(
            hasUpdate = false,
            currentVersion = "v$current",
            error = lastError ?: "Unable to reach update servers"
        )
    }

    internal fun isDownloadUrlReachable(downloadUrl: String): Boolean {
        if (downloadUrl.isBlank()) return false
        return try {
            val headReq = Request.Builder()
                .url(downloadUrl)
                .head()
                .header("User-Agent", "Lokify-App-Updater")
                .build()
            probeClient.newCall(headReq).execute().use { res ->
                if (res.code in 200..399) return true
                if (res.code != 405) return false
            }

            val rangeReq = Request.Builder()
                .url(downloadUrl)
                .header("Range", "bytes=0-0")
                .header("User-Agent", "Lokify-App-Updater")
                .build()
            probeClient.newCall(rangeReq).execute().use { res ->
                res.code in 200..399
            }
        } catch (e: Exception) {
            Log.w(TAG, "Update APK reachability check failed", e)
            false
        }
    }

    internal fun parseUpdateResponse(kind: String, body: String, current: String): AppUpdateInfo? {
        return try {
            when (kind) {
                "json" -> {
                    val data = JSONObject(body)
                    val latest = data.optString("version", data.optString("tag_name")).trim().removePrefix("v")
                    if (latest.isBlank()) return null
                    val notesArr = data.optJSONArray("changelog")
                    val notes = if (notesArr != null) {
                        (0 until notesArr.length()).joinToString("\n• ", prefix = "• ") { notesArr.optString(it) }
                    } else {
                        data.optString("releaseNotes", "Latest improvements and bug fixes.")
                    }
                    val dl = data.optString("downloadUrl")
                        .ifBlank { "https://github.com/$GITHUB_REPO/releases/download/v$latest/Lokify.apk" }
                    AppUpdateInfo(
                        hasUpdate = isNewerVersion(latest, current),
                        currentVersion = "v$current",
                        latestVersion = "v$latest",
                        releaseName = data.optString("releaseName", "Lokify v$latest"),
                        releaseNotes = notes,
                        downloadUrl = dl,
                        fileSize = data.optString("fileSize", "3.5 MB")
                    )
                }
                "release" -> parseGithubReleaseObject(JSONObject(body), current)
                "releases_list" -> {
                    val arr = JSONArray(body)
                    for (i in 0 until arr.length()) {
                        val rel = arr.optJSONObject(i) ?: continue
                        if (!rel.optBoolean("draft", false)) {
                            val parsed = parseGithubReleaseObject(rel, current)
                            if (parsed != null) return parsed
                        }
                    }
                    null
                }
                else -> null
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseGithubReleaseObject(rel: JSONObject, current: String): AppUpdateInfo? {
        val latest = rel.optString("tag_name").trim().removePrefix("v")
        if (latest.isBlank()) return null
        val assets = rel.optJSONArray("assets")
        var dlUrl = ""
        var fileSize = "3.5 MB"
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                val name = a.optString("name")
                if (name == APK_FILENAME || name.endsWith(".apk", ignoreCase = true)) {
                    dlUrl = a.optString("browser_download_url")
                    val bytes = a.optLong("size", 0L)
                    if (bytes > 0L) {
                        fileSize = String.format("%.1f MB", bytes / (1024f * 1024f))
                    }
                    if (name == APK_FILENAME) break
                }
            }
        }
        if (dlUrl.isBlank()) {
            return null
        }
        return AppUpdateInfo(
            hasUpdate = isNewerVersion(latest, current),
            currentVersion = "v$current",
            latestVersion = "v$latest",
            releaseName = rel.optString("name", "Lokify v$latest"),
            releaseNotes = rel.optString("body", "Latest bug fixes and performance upgrades."),
            downloadUrl = dlUrl,
            fileSize = fileSize
        )
    }

    fun isNewerVersion(latest: String, current: String): Boolean {
        val lParts = latest.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val cParts = current.removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun getTargetApkFile(context: Context): File {
        val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        return if (extDir != null) File(extDir, APK_FILENAME) else File(context.cacheDir, APK_FILENAME)
    }

    suspend fun downloadApk(
        context: Context,
        downloadUrl: String,
        onProgress: (percent: Int, downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val destFile = getTargetApkFile(context)
            if (destFile.exists()) destFile.delete()

            val req = Request.Builder()
                .url(downloadUrl)
                .header("User-Agent", "Lokify-App-Updater")
                .build()

            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    val msg = if (res.code == 404) {
                        "Release APK not published yet (HTTP 404). Wait for the GitHub Release build to finish and try again."
                    } else {
                        "Server returned HTTP ${res.code}"
                    }
                    return@withContext Result.failure(Exception(msg))
                }
                val body = res.body ?: return@withContext Result.failure(Exception("Empty download body"))
                val totalBytes = body.contentLength()
                var downloaded = 0L
                val buffer = ByteArray(8192)

                body.byteStream().use { input ->
                    FileOutputStream(destFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val pct = if (totalBytes > 0) ((downloaded * 100) / totalBytes).toInt().coerceIn(5, 99) else 50
                            onProgress(pct, downloaded, totalBytes)
                        }
                        output.flush()
                    }
                }
                destFile.setReadable(true, false)
                onProgress(100, downloaded, totalBytes)
                Result.success(destFile)
            }
        } catch (e: Exception) {
            Log.e(TAG, "APK download failed", e)
            Result.failure(e)
        }
    }

    fun launchInstaller(activity: Activity, apkFile: File? = null): Pair<Boolean, String> {
        val target = apkFile ?: getTargetApkFile(activity).takeIf { it.exists() && it.length() > 0 }
            ?: File(activity.cacheDir, APK_FILENAME).takeIf { it.exists() && it.length() > 0 }

        if (target == null || !target.exists() || target.length() == 0L) {
            return try {
                val viewDownloads = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(viewDownloads)
                false to "Opened Downloads folder. Tap Lokify.apk to install."
            } catch (_: Exception) {
                false to "Downloaded APK not found. Tap Direct Link to download."
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !activity.packageManager.canRequestPackageInstalls()) {
            val manageIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${activity.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            activity.startActivity(manageIntent)
            return true to "Permission needed: enable 'Allow from this source' in Settings, then tap Install Lokify.apk."
        }

        val contentUri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", target)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(contentUri, "application/vnd.android.package-archive")
            clipData = ClipData.newRawUri(APK_FILENAME, contentUri)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra(Intent.EXTRA_NOT_UNKNOWN_SOURCE, true)
        }

        val packages = listOf(
            "com.google.android.packageinstaller",
            "com.android.packageinstaller",
            "com.samsung.android.packageinstaller",
            "com.miui.packageinstaller",
            "com.coloros.packageinstaller"
        )
        for (pkg in packages) {
            try {
                activity.grantUriPermission(pkg, contentUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
            }
        }
        try {
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activity.packageManager.queryIntentActivities(installIntent, PackageManager.ResolveInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                activity.packageManager.queryIntentActivities(installIntent, 0)
            }
            for (info in resolved) {
                activity.grantUriPermission(info.activityInfo.packageName, contentUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (_: Exception) {
        }

        activity.startActivity(installIntent)
        return false to "Lokify.apk downloaded! Opening package installer..."
    }
}
