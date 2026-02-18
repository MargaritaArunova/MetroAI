package com.hacaton.metroai.data.location

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class LocationResult(
    val latitude: Double,
    val longitude: Double,
    val metroStation: MetroStation?
)

class LocationHelper(private val context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    suspend fun getLastLocation(): LocationResult? = suspendCancellableCoroutine { cont ->
        val cancelToken = CancellationTokenSource()
        cont.invokeOnCancellation { cancelToken.cancel() }

        fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancelToken.token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val station = StationsDataSource.findNearestStation(location.latitude, location.longitude)
                    cont.resume(
                        LocationResult(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            metroStation = station
                        )
                    )
                } else {
                    cont.resume(null)
                }
            }
            .addOnFailureListener {
                cont.resume(null)
            }
    }
}
