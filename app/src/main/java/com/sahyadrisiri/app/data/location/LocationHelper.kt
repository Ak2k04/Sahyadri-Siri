package com.sahyadrisiri.app.data.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

data class LatLng(val lat: Double, val lng: Double)

@Singleton
class LocationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val client = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Result<LatLng> = runCatching {
        // 1. Request fresh location with Balanced Accuracy (uses Wi-Fi / Cell towers, fast, works indoors, fresh)
        val cts1 = CancellationTokenSource()
        val balancedLoc = client.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            cts1.token
        ).await()
        if (balancedLoc != null) {
            return@runCatching LatLng(balancedLoc.latitude, balancedLoc.longitude)
        }

        // 2. Request fresh location with High Accuracy (GPS, fresh)
        val cts2 = CancellationTokenSource()
        val highLoc = client.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cts2.token
        ).await()
        if (highLoc != null) {
            return@runCatching LatLng(highLoc.latitude, highLoc.longitude)
        }

        // 3. Last resort: Try last known location (cached, instant, but can be stale)
        val lastLoc = client.lastLocation.await()
        if (lastLoc != null) {
            return@runCatching LatLng(lastLoc.latitude, lastLoc.longitude)
        }
        
        throw Exception("Could not retrieve location. Please make sure location services / GPS are enabled on your device.")
    }
}