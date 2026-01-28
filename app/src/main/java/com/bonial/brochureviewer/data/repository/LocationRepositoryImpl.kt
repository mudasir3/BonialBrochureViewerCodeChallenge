package com.bonial.brochureviewer.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.bonial.brochureviewer.domain.model.Location
import com.bonial.brochureviewer.domain.repository.LocationRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Implementation of LocationRepository using Google Play Services.
 * Handles location permissions and provides location updates.
 */
class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) : LocationRepository {

    /**
     * Observes the current user location with continuous updates.
     *
     * @return Flow of Location updates or null if unavailable
     */
    override fun observeLocation(): Flow<Location?> = callbackFlow {
        if (!hasLocationPermission()) {
            Timber.d("Location permission not granted")
            trySend(null)
            close()
            return@callbackFlow
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L // 10 seconds
        ).build()

        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    Timber.d("Location update: ${location.latitude}, ${location.longitude}")
                    trySend(
                        Location(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                    )
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                null
            )
        } catch (e: SecurityException) {
            Timber.e(e, "Failed to request location updates")
            trySend(null)
        }

        awaitClose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    /**
     * Gets the current user location as a single value.
     *
     * @return Current location or null if unavailable
     */
    override suspend fun getCurrentLocation(): Location? {
        if (!hasLocationPermission()) {
            Timber.d("Location permission not granted")
            return null
        }

        return suspendCancellableCoroutine { continuation ->
            try {
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            Timber.d("Got current location: ${location.latitude}, ${location.longitude}")
                            continuation.resume(
                                Location(
                                    latitude = location.latitude,
                                    longitude = location.longitude
                                )
                            )
                        } else {
                            Timber.d("Current location is null")
                            continuation.resume(null)
                        }
                    }
                    .addOnFailureListener { exception ->
                        Timber.e(exception, "Failed to get current location")
                        continuation.resume(null)
                    }
            } catch (e: SecurityException) {
                Timber.e(e, "Security exception when getting location")
                continuation.resume(null)
            }
        }
    }

    /**
     * Checks if location permission is granted.
     *
     * @return true if permission is granted
     */
    override suspend fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
    }
}
