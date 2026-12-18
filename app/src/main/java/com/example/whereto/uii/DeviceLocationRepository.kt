
package com.example.whereto.uii

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

object DeviceLocationRepository {

    suspend fun getCurrentLocation(
        context: Context
    ): Result<Location> = runCatching {

        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        check(fineGranted || coarseGranted) {
            "Нет разрешения на определение местоположения"
        }

        val client =
            LocationServices.getFusedLocationProviderClient(context)

        val cancellationToken = CancellationTokenSource()

        try {
            val currentLocation = client.getCurrentLocation(
                if (fineGranted) {
                    Priority.PRIORITY_HIGH_ACCURACY
                } else {
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY
                },
                cancellationToken.token
            ).await()

            currentLocation
                ?: client.lastLocation.await()
                ?: throw IllegalStateException(
                    "Не удалось определить координаты. Включи геолокацию и попробуй ещё раз."
                )

        } finally {
            cancellationToken.cancel()
        }
    }
}
