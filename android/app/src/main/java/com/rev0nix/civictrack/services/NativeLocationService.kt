package com.rev0nix.civictrack.services

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.rev0nix.civictrack.BuildConfig
import com.rev0nix.civictrack.model.LocationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

object NativeLocationService {
    private const val TAG = "NativeLocationService"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    suspend fun getAccurateLocation(context: Context): Result<LocationResult> {
        if (!hasLocationPermission(context)) {
            return Result.failure(SecurityException("Location permission denied"))
        }

        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.failure(IllegalStateException("LocationManager unavailable"))

        val gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val networkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        if (!gpsEnabled && !networkEnabled) {
            return Result.failure(IllegalStateException("Location providers disabled"))
        }

        var lastKnown: Location? = null
        if (gpsEnabled) lastKnown = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        if (lastKnown == null && networkEnabled) {
            lastKnown = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        }

        val now = System.currentTimeMillis()
        val chosenLocation: Location = if (lastKnown != null && (now - lastKnown.time) < 45_000L) {
            lastKnown
        } else {
            val fresh = withTimeoutOrNull(7_000L) {
                requestSingleFix(locationManager, gpsEnabled, networkEnabled)
            }
            fresh ?: lastKnown ?: return Result.failure(Exception("GPS fix timed out"))
        }

        val result = reverseGeocodeLocation(context, chosenLocation.latitude, chosenLocation.longitude, chosenLocation.accuracy)
        return Result.success(result)
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleFix(
        locationManager: LocationManager,
        gpsEnabled: Boolean,
        networkEnabled: Boolean
    ): Location? = suspendCancellableCoroutine { cont ->
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                locationManager.removeUpdates(this)
                if (cont.isActive) cont.resume(location)
            }

            @Deprecated("Deprecated in Android API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        try {
            if (gpsEnabled) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, listener, Looper.getMainLooper())
            }
            if (networkEnabled) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0L, 0f, listener, Looper.getMainLooper())
            }
        } catch (e: Exception) {
            Log.w(TAG, "requestSingleFix failed", e)
            if (cont.isActive) cont.resume(null)
        }

        cont.invokeOnCancellation {
            try {
                locationManager.removeUpdates(listener)
            } catch (_: Exception) {
            }
        }
    }

    suspend fun reverseGeocodeAddress(context: Context, lat: Double, lng: Double): String =
        reverseGeocodeLocation(context, lat, lng, 10f).fullAddress

    private suspend fun reverseGeocodeLocation(
        context: Context,
        lat: Double,
        lng: Double,
        accuracy: Float
    ): LocationResult = withContext(Dispatchers.IO) {
        var subLocality: String? = null
        var locality: String? = null
        var subAdminArea: String? = null
        var adminArea: String? = null
        var fullAddress: String? = null

        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses: List<Address>? = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                subLocality = addr.subLocality
                locality = addr.locality
                subAdminArea = addr.subAdminArea
                adminArea = addr.adminArea
                fullAddress = addr.getAddressLine(0)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Native Geocoder lookup failed: ${e.message}")
        }

        var cleanLocality = when {
            !subLocality.isNullOrBlank() && !locality.isNullOrBlank() -> "$subLocality, $locality"
            !subLocality.isNullOrBlank() -> subLocality
            !locality.isNullOrBlank() -> locality
            !subAdminArea.isNullOrBlank() -> subAdminArea
            !adminArea.isNullOrBlank() -> adminArea
            else -> ""
        }

        if (cleanLocality.isBlank()) {
            // REST fallback 1: BigDataCloud
            try {
                val req = Request.Builder()
                    .url("https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$lat&longitude=$lng&localityLanguage=en")
                    .build()
                httpClient.newCall(req).execute().use { res ->
                    if (res.isSuccessful) {
                        val json = JSONObject(res.body?.string().orEmpty())
                        val sub = json.optString("locality")
                        val city = json.optString("city").ifBlank { json.optString("principalSubdivision") }
                        cleanLocality = when {
                            sub.isNotBlank() && city.isNotBlank() && sub != city -> "$sub, $city"
                            sub.isNotBlank() -> sub
                            city.isNotBlank() -> city
                            else -> ""
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (cleanLocality.isBlank() && BuildConfig.GOOGLE_MAPS_API_KEY.isNotBlank()) {
            try {
                val req = Request.Builder()
                    .url("https://maps.googleapis.com/maps/api/geocode/json?latlng=$lat,$lng&key=${BuildConfig.GOOGLE_MAPS_API_KEY}")
                    .build()
                httpClient.newCall(req).execute().use { res ->
                    if (res.isSuccessful) {
                        val json = JSONObject(res.body?.string().orEmpty())
                        val results = json.optJSONArray("results")
                        if (results != null && results.length() > 0) {
                            val formatted = results.getJSONObject(0).optString("formatted_address")
                            if (formatted.isNotBlank()) {
                                fullAddress = fullAddress ?: formatted
                                cleanLocality = extractLocality(formatted, lat, lng)
                            }
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        if (cleanLocality.isBlank()) {
            try {
                val req = Request.Builder()
                    .url("https://nominatim.openstreetmap.org/reverse?lat=$lat&lon=$lng&format=json")
                    .header("User-Agent", "LokifyAndroid/${BuildConfig.VERSION_NAME}")
                    .build()
                httpClient.newCall(req).execute().use { res ->
                    if (res.isSuccessful) {
                        val json = JSONObject(res.body?.string().orEmpty())
                        val display = json.optString("display_name")
                        if (display.isNotBlank()) {
                            fullAddress = fullAddress ?: display
                            cleanLocality = extractLocality(display, lat, lng)
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }

        val finalLocality = cleanLocality.ifBlank {
            "Near ${String.format(Locale.US, "%.3f, %.3f", lat, lng)}"
        }

        LocationResult(
            latitude = lat,
            longitude = lng,
            accuracy = accuracy,
            locality = finalLocality,
            city = locality ?: subAdminArea ?: "Local Area",
            fullAddress = fullAddress ?: "GPS: ${String.format(Locale.US, "%.5f, %.5f", lat, lng)}"
        )
    }

    fun extractLocality(address: String?, fallbackLat: Double?, fallbackLng: Double?): String {
        if (address.isNullOrBlank()) {
            return if (fallbackLat != null && fallbackLng != null) {
                "Near ${String.format(Locale.US, "%.3f, %.3f", fallbackLat, fallbackLng)}"
            } else {
                "Current Location"
            }
        }

        if (address.length < 35 && !address.first().isDigit() && !address.contains("+")) {
            return address
        }

        val filtered = address.split(",")
            .map { it.trim() }
            .filter { part ->
                part.isNotBlank() &&
                    !Regex("""^\d+([-/]\d+)*[a-zA-Z]?$""").matches(part) &&
                    !Regex("""^\d{5,6}$""").matches(part) &&
                    !Regex("""^[A-Z0-9]{4,8}\+[A-Z0-9]{2,4}""").matches(part) &&
                    !part.equals("unnamed road", ignoreCase = true) &&
                    !part.equals("india", ignoreCase = true)
            }

        return when {
            filtered.size >= 2 -> "${filtered[0]}, ${filtered[1]}"
            filtered.size == 1 -> filtered[0]
            fallbackLat != null && fallbackLng != null -> "Near ${String.format(Locale.US, "%.3f, %.3f", fallbackLat, fallbackLng)}"
            else -> "Current Location"
        }
    }
}
