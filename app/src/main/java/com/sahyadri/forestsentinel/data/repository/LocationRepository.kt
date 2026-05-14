package com.sahyadri.forestsentinel.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class LocationResult(val lat: Double, val lng: Double, val accuracy: Float)

class LocationRepository(
    private val client: FusedLocationProviderClient,
    private val context: Context
) {
    fun updates(): Flow<LocationResult> = callbackFlow {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            close(SecurityException("Location permission not granted")); return@callbackFlow
        }
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L).build()
        val cb = object : LocationCallback() {
            override fun onLocationResult(r: com.google.android.gms.location.LocationResult) {
                r.lastLocation?.let { trySend(LocationResult(it.latitude, it.longitude, it.accuracy)) }
            }
        }
        client.requestLocationUpdates(req, cb, Looper.getMainLooper())
        awaitClose { client.removeLocationUpdates(cb) }
    }
}
