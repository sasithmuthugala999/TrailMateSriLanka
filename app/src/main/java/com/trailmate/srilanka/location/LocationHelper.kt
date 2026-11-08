package com.trailmate.srilanka.location

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Returns a fresh GPS fix where possible, then falls back to the last known fix. */
class LocationHelper(context: Context) {
    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission")
    suspend fun currentCoordinates(): Pair<Double, Double>? = suspendCancellableCoroutine { continuation ->
        fun finish(location: android.location.Location?) {
            if (continuation.isActive) continuation.resume(location?.let { it.latitude to it.longitude })
        }
        fun useLastKnown() {
            client.lastLocation
                .addOnSuccessListener { finish(it) }
                .addOnFailureListener { finish(null) }
        }
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location -> if (location != null) finish(location) else useLastKnown() }
            .addOnFailureListener { useLastKnown() }
        continuation.invokeOnCancellation { /* Google Play Services task cannot be cancelled reliably here. */ }
    }
}
