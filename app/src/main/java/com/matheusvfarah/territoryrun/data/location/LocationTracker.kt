package com.matheusvfarah.territoryrun.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** GPS real via FusedLocationProviderClient. So pede atualizacao enquanto alguem coleta o Flow. */
class LocationTracker(context: Context) : FonteDePontos {

    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    @SuppressLint("MissingPermission") // a permissao e pedida antes de chegar aqui
    override fun pontos(): Flow<PontoGps> = callbackFlow {
        val pedido = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000L)
            .setMinUpdateIntervalMillis(500L)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(resultado: LocationResult) {
                for (l in resultado.locations) {
                    trySend(PontoGps(l.latitude, l.longitude, l.accuracy, l.time))
                }
            }
        }

        client.requestLocationUpdates(pedido, callback, Looper.getMainLooper())
        awaitClose { client.removeLocationUpdates(callback) }
    }
}
