package com.lttbdt.homnayangi.core.utils

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Unwraps a Context (e.g., from a Compose Dialog ContextWrapper) to find the host Activity.
 */
fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

/**
 * Checks whether coordinates fall within Vietnam's territory
 * (approx. latitude 8.0..24.0, longitude 102.0..110.0).
 * Emulator default coordinates in the US (~37.42, -122.08) return false.
 */
fun isWithinVietnam(lat: Double, lng: Double): Boolean {
    return lat in 8.0..24.0 && lng in 102.0..110.0
}

fun hasLocationPermission(context: Context): Boolean {
    val fineGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return fineGranted || coarseGranted
}

/**
 * Reads the freshest cached location synchronously without blocking or waiting on GPS fix.
 * Returns null immediately if location permission is not granted or no cached fix exists.
 */
@SuppressLint("MissingPermission")
fun getImmediateLastKnownLocation(context: Context): Location? {
    if (!hasLocationPermission(context)) return null
    return try {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        var bestLocation: Location? = null
        for (provider in providers) {
            val loc = try {
                locationManager.getLastKnownLocation(provider)
            } catch (_: Exception) {
                null
            }
            if (loc != null) {
                if (bestLocation == null || loc.time > bestLocation.time) {
                    bestLocation = loc
                }
            }
        }
        bestLocation
    } catch (_: Exception) {
        null
    }
}

/**
 * Composable launcher wrapper that opens Google Maps (or browser fallback) immediately on click.
 */
@Composable
fun rememberNearbyMapsLauncher(): (foodName: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { foodName: String ->
            openNearbyMapsForFood(context = context, foodName = foodName)
        }
    }
}

/**
 * Immediately opens Google Maps to search for restaurants serving [foodName] nearby,
 * without waiting for an asynchronous GPS lock:
 * - Uses cached GPS coordinates if available and inside Vietnam; otherwise searches directly
 *   with `"quán <foodName> gần đây"` via `geo:0,0?q=...`.
 * - Prioritizes the Google Maps app (`com.google.android.apps.maps`), then any `geo:` handler,
 *   and guarantees fallback to web browser (`https://www.google.com/maps/search/?api=1&query=...`).
 */
fun openNearbyMapsForFood(context: Context, foodName: String) {
    val cleanName = foodName.trim().ifBlank { "ăn ngon" }
    val query = "quán $cleanName gần đây"

    val lastLocation = getImmediateLastKnownLocation(context)
    val geoUri = if (lastLocation != null && isWithinVietnam(lastLocation.latitude, lastLocation.longitude)) {
        Uri.parse("geo:${lastLocation.latitude},${lastLocation.longitude}?q=" + Uri.encode(query))
    } else {
        Uri.parse("geo:0,0?q=" + Uri.encode(query))
    }

    openMapsUriWithBrowserFallback(
        context = context,
        geoUri = geoUri,
        webQuery = query
    )
}

fun launchMapsNearCoordinates(
    context: Context,
    lat: Double,
    lng: Double,
    foodName: String
) {
    val cleanName = foodName.trim().ifBlank { "ăn ngon" }
    val query = "quán $cleanName gần đây"
    val geoUri = if (isWithinVietnam(lat, lng)) {
        Uri.parse("geo:$lat,$lng?q=" + Uri.encode(query))
    } else {
        Uri.parse("geo:0,0?q=" + Uri.encode(query))
    }

    openMapsUriWithBrowserFallback(
        context = context,
        geoUri = geoUri,
        webQuery = query
    )
}

private fun openMapsUriWithBrowserFallback(
    context: Context,
    geoUri: Uri,
    webQuery: String
) {
    val activity = context.findActivity()
    val targetContext = activity ?: context

    // 1. Priority: Open directly in Google Maps app
    try {
        val googleMapsIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            setPackage("com.google.android.apps.maps")
            if (activity == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        targetContext.startActivity(googleMapsIntent)
        return
    } catch (_: ActivityNotFoundException) {
        // Google Maps app not installed or disabled -> try generic geo / browser fallback
    } catch (_: Exception) {
    }

    // 2. Secondary: Open with any installed map application supporting `geo:` scheme
    try {
        val genericGeoIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            if (activity == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        targetContext.startActivity(genericGeoIntent)
        return
    } catch (_: ActivityNotFoundException) {
        // No app handles `geo:` -> fall through to mandatory web browser fallback
    } catch (_: Exception) {
    }

    // 3. Mandatory Fallback: Open Google Maps Search directly in the web browser
    val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=" + Uri.encode(webQuery))
    try {
        val browserIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            if (activity == null) {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        targetContext.startActivity(browserIntent)
    } catch (_: Exception) {
        try {
            val plainWebIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.applicationContext.startActivity(plainWebIntent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Không thể mở Google Maps hoặc trình duyệt web.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
