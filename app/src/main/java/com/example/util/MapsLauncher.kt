package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

private const val TAG = "MapsLauncher"

object MapsLauncher {

    /**
     * Opens a pinned location on Google Maps (native app if installed, browser fallback otherwise).
     */
    fun openLocationInGoogleMaps(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String
    ): Boolean {
        val encodedLabel = Uri.encode(label)
        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        return launchMapsOrWeb(context, geoUri, webUri)
    }

    /**
     * Searches nearby agricultural services on Google Maps centered on coordinates.
     */
    fun searchNearbyInGoogleMaps(
        context: Context,
        query: String,
        latitude: Double?,
        longitude: Double?
    ): Boolean {
        val encodedQuery = Uri.encode(query)
        val geoUri = if (latitude != null && longitude != null) {
            Uri.parse("geo:$latitude,$longitude?q=$encodedQuery")
        } else {
            Uri.parse("geo:0,0?q=$encodedQuery")
        }
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$encodedQuery")
        return launchMapsOrWeb(context, geoUri, webUri)
    }

    /**
     * Starts turn-by-turn Google Maps directions to coordinates or a place name.
     */
    fun startDirections(
        context: Context,
        latitude: Double?,
        longitude: Double?,
        destinationLabel: String
    ): Boolean {
        val destinationParam = if (latitude != null && longitude != null) {
            "$latitude,$longitude"
        } else {
            Uri.encode(destinationLabel)
        }
        val navUri = Uri.parse("google.navigation:q=$destinationParam")
        val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$destinationParam")
        return launchMapsOrWeb(context, navUri, webUri)
    }

    /**
     * Opens a real-time Google Search query in the user's browser.
     */
    fun openGoogleWebSearch(context: Context, query: String): Boolean {
        val encoded = Uri.encode(query)
        return openUrlSafely(context, "https://www.google.com/search?q=$encoded")
    }

    /**
     * Opens any HTTPS URL safely in the default browser.
     */
    fun openUrlSafely(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            Log.e(TAG, "Unable to open URL: $url", e)
            false
        }
    }

    private fun launchMapsOrWeb(context: Context, mapsUri: Uri, webFallbackUri: Uri): Boolean {
        // Attempt Google Maps package first
        try {
            val mapsIntent = Intent(Intent.ACTION_VIEW, mapsUri).apply {
                setPackage("com.google.android.apps.maps")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (mapsIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapsIntent)
                return true
            }
        } catch (e: Exception) {
            Log.w(TAG, "Google Maps app intent failed, trying generic geo/web fallback", e)
        }

        // Try any installed maps handler
        try {
            val genericGeo = Intent(Intent.ACTION_VIEW, mapsUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (genericGeo.resolveActivity(context.packageManager) != null) {
                context.startActivity(genericGeo)
                return true
            }
        } catch (e: Exception) {
            Log.w(TAG, "Generic maps intent failed, falling back to browser", e)
        }

        // Browser fallback to Google Maps web
        return openUrlSafely(context, webFallbackUri.toString())
    }

    /**
     * Calculates great-circle distance in kilometers using Haversine formula.
     */
    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }
}
