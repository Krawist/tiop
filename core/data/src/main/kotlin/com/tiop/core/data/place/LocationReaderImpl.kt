package com.tiop.core.data.place

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.tiop.core.engine.place.GeoPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val LOCATION_TIMEOUT_MILLIS = 10_000L

/** Default implementation for [LocationReader], on the fused location of Google Play services. */
@Singleton
internal class LocationReaderImpl @Inject constructor(@ApplicationContext private val context: Context) :
    LocationReader {
    // Checked just below: without either permission, nothing is read.
    @SuppressLint("MissingPermission")
    override suspend fun current(): GeoPoint? = if (allowed()) {
        // Without a fix (indoors, GPS off), the request may never answer: after a while there is no position.
        withTimeoutOrNull(LOCATION_TIMEOUT_MILLIS) { read() }
    } else {
        null
    }

    /** Asks the fused location for where the phone is now; `null` when it does not know. */
    // Called by current() only, once the permission is checked.
    @SuppressLint("MissingPermission")
    private suspend fun read(): GeoPoint? = suspendCancellableCoroutine { continuation ->
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { location ->
                continuation.resume(location?.let { GeoPoint(latitude = it.latitude, longitude = it.longitude) })
            }
            // A position that cannot be read is no position: the place stays off the map.
            .addOnFailureListener { continuation.resume(null) }
    }

    /** Returns whether the user allowed Tiop to read where the phone is, precisely or roughly. */
    private fun allowed(): Boolean = listOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
    ).any { ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED }
}
