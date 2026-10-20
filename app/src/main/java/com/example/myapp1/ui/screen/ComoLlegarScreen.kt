package com.example.myapp1.ui.screen

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.util.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun ComoLlegarScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val destino = remember { GeoPoint(PELUQUERIA_LAT, PELUQUERIA_LNG) }
    var miUbicacion by remember { mutableStateOf<GeoPoint?>(null) }

    val cargarUbicacion = {
        obtenerUbicacion(context) { lat, lng -> miUbicacion = GeoPoint(lat, lng) }
    }

    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) cargarUbicacion()
    }

    // Al entrar a la pantalla: lee el GPS (o pide el permiso la primera vez)
    LaunchedEffect(Unit) {
        if (tienePermisoUbicacion(context)) cargarUbicacion()
        else permisoLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val distancia = miUbicacion?.let {
        distanciaKm(it.latitude, it.longitude, PELUQUERIA_LAT, PELUQUERIA_LNG)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paleta.Crema)
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Volver", color = Paleta.Morado, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Cómo llegar",
            color = Paleta.Texto,
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .width(60.dp)
                .height(2.dp)
                .background(Paleta.Dorado)
        )
        Spacer(Modifier.height(20.dp))

        // Tarjeta con el mapa
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
        ) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                factory = { ctx ->
                    Configuration.getInstance().userAgentValue = "EasyHair/1.0 (proyecto academico)"
                    MapView(ctx).apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(16.0)
                        controller.setCenter(destino)
                    }
                },
                update = { map ->
                    map.overlays.clear()

                    map.overlays.add(Marker(map).apply {
                        position = destino
                        title = PELUQUERIA_NOMBRE
                    })

                    val origen = miUbicacion
                    if (origen != null) {
                        map.overlays.add(Polyline().apply {
                            setPoints(listOf(origen, destino))
                            outlinePaint.color = android.graphics.Color.BLUE
                            outlinePaint.strokeWidth = 10f
                        })
                        map.overlays.add(Marker(map).apply {
                            position = origen
                            title = "Tú estás aquí"
                        })
                        // Encuadra los dos puntos (espera a que el mapa tenga tamaño)
                        map.post {
                            map.zoomToBoundingBox(
                                BoundingBox.fromGeoPoints(listOf(origen, destino)),
                                false,
                                100
                            )
                        }
                    }
                    map.invalidate()
                },
                onRelease = { it.onDetach() }
            )

            Column(Modifier.padding(16.dp)) {
                Text(PELUQUERIA_NOMBRE, fontWeight = FontWeight.Bold, color = Paleta.Texto)
                Text(PELUQUERIA_DIRECCION, color = Color.DarkGray)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (distancia != null) "Estás a %.1f km".format(distancia)
                    else "Activa tu ubicación para ver la distancia",
                    color = Paleta.Morado,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { abrirGoogleMaps(context, miUbicacion?.latitude, miUbicacion?.longitude) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Paleta.Morado,
                contentColor = Color.White
            )
        ) {
            Text(
                "ABRIR RUTA EN GOOGLE MAPS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}