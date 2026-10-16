package com.example.myapp1.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

// Cambia estos datos por los reales de la peluquería
const val PELUQUERIA_LAT = -33.508761787179694
const val PELUQUERIA_LNG = -70.75827290859414
const val PELUQUERIA_NOMBRE = "EasyHair"
const val PELUQUERIA_DIRECCION = "Chacabuco 65, Maipú"

fun tienePermisoUbicacion(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

// Lee el GPS del teléfono
@SuppressLint("MissingPermission")
fun obtenerUbicacion(context: Context, onResult: (Double, Double) -> Unit) {
    if (!tienePermisoUbicacion(context)) return
    LocationServices.getFusedLocationProviderClient(context)
        .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
        .addOnSuccessListener { loc ->
            if (loc != null) onResult(loc.latitude, loc.longitude)
        }
}

// Distancia en km entre dos puntos
fun distanciaKm(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Float {
    val r = FloatArray(1)
    Location.distanceBetween(lat1, lng1, lat2, lng2, r)
    return r[0] / 1000f
}

// Abre Google Maps con la ruta (si no hay origen, usa la ubicación actual)
fun abrirGoogleMaps(context: Context, origenLat: Double?, origenLng: Double?) {
    val origen = if (origenLat != null && origenLng != null) "&origin=$origenLat,$origenLng" else ""
    val destino = Uri.encode("Chacabuco 65, Maipú, Santiago, Chile")
    val uri = Uri.parse(
        "https://www.google.com/maps/dir/?api=1$origen" +
                "&destination=$destino&travelmode=driving"
    )
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}