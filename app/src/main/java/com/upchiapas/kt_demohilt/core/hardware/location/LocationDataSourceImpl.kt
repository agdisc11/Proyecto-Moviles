package com.upchiapas.kt_demohilt.core.hardware.location

import android.util.Log
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationAvailability
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import jakarta.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@Singleton
class LocationDataSourceImpl @Inject constructor(
    private val fusedLocationClient: FusedLocationProviderClient,
) : LocationDataSource {

    // Scope de vida de la app: garantiza un único productor subyacente compartido
    // entre todos los recolectores (sin listeners duplicados).
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val locationUpdates: Flow<LocationPoint> = callbackFlow {
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    trySend(location.toLocationPoint())
                }
            }
        }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2_000L)
            .setMinUpdateDistanceMeters(1f)
            .build()

        try {
            fusedLocationClient.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper(),
            )
        } catch (e: SecurityException) {
            close(e)
        }

        awaitClose {
            fusedLocationClient.removeLocationUpdates(callback)
        }
    }
        // Sin esto, el error rompe el scope de shareIn y cierra la app entera.
        .catch { e -> Log.w("LocationDataSource", "Ubicación no disponible: ${e.message}") }
        .shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    override suspend fun getCurrentLocation(): Result<LocationPoint> =
        suspendCancellableCoroutine { continuation ->
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    val location = result.lastLocation ?: return
                    fusedLocationClient.removeLocationUpdates(this)
                    continuation.resume(Result.success(location.toLocationPoint()))
                }

                override fun onLocationAvailability(availability: LocationAvailability) {
                    if (!availability.isLocationAvailable && continuation.isActive) {
                        fusedLocationClient.removeLocationUpdates(this)
                        continuation.resume(Result.failure(Exception("Ubicación no disponible")))
                    }
                }
            }

            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 0L).build()

            try {
                fusedLocationClient.requestLocationUpdates(
                    request,
                    callback,
                    Looper.getMainLooper(),
                )
            } catch (e: SecurityException) {
                continuation.resume(Result.failure(e))
                return@suspendCancellableCoroutine
            }

            continuation.invokeOnCancellation {
                fusedLocationClient.removeLocationUpdates(callback)
            }
        }
}
