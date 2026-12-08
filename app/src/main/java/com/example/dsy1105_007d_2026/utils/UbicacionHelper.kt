package com.example.dsy1105_007d_2026.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

object UbicacionHelper {

    fun tienePermiso(context: Context): Boolean {
        val fina = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val aproximada = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fina == PackageManager.PERMISSION_GRANTED || aproximada == PackageManager.PERMISSION_GRANTED
    }

    // Obtiene la ubicación actual y la convierte en el nombre de la comuna. Devuelve null si falla.
    @SuppressLint("MissingPermission")
    suspend fun obtenerComuna(context: Context): String? = withContext(Dispatchers.IO) {
        try {
            val cliente = LocationServices.getFusedLocationProviderClient(context)

            val ubicacion: Location = suspendCancellableCoroutine { cont ->
                cliente.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resume(null) }
            } ?: return@withContext null

            @Suppress("DEPRECATION")
            val direccion = Geocoder(context, Locale("es", "CL"))
                .getFromLocation(ubicacion.latitude, ubicacion.longitude, 1)
                ?.firstOrNull()

            direccion?.locality ?: direccion?.subAdminArea
        } catch (e: Exception) {
            null
        }
    }
}

