package com.example.myapp1.ui.screen

import com.example.myapp1.ui.components.Footer
import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.util.mostrarNotificacion
import com.example.myapp1.util.vibrar
import com.example.myapp1.viewmodel.AgendaViewModel
import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import com.example.myapp1.util.generarQr
import com.example.myapp1.util.textoQr

@Composable
fun AgendarScreen(
    usuarioId: Int,
    onReservaExitosa: () -> Unit,
    viewModel: AgendaViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    // pide el permiso de notificaciones (solo existe desde Android 13)
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text(
                "Agendar hora",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Paleta.Texto
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(60.dp)
                    .height(2.dp)
                    .background(Paleta.Dorado)
            )
            Spacer(Modifier.height(20.dp))
            Text("1. Elige uno o más servicios", style = MaterialTheme.typography.titleMedium)
        }

        // servicio
        items(catalogoDemo) { categoria ->
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .background(Paleta.Morado, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    categoria.titulo,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            categoria.items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onServicioToggled(item) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = state.servicios.contains(item),
                        onCheckedChange = { viewModel.onServicioToggled(item) },
                        colors = CheckboxDefaults.colors(checkedColor = Paleta.Morado)
                    )
                    Text(item.nombre, modifier = Modifier.weight(1f))
                    Text(formatoPrecio(item.precio), fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            if (state.servicioError != null) {
                Text(state.servicioError, color = Color.Red)
            }
            Spacer(Modifier.height(24.dp))

            // día
            Text("2. Elige el día", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viewModel.dias) { dia ->
                    OpcionChip(
                        texto = dia,
                        seleccionado = state.fecha == dia,
                        onClick = { viewModel.onFechaSelected(context, dia) }
                    )
                }
            }
            if (state.fechaError != null) {
                Text(state.fechaError, color = Color.Red)
            }
            Spacer(Modifier.height(24.dp))

            // hora
            Text("3. Elige la hora", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (state.fecha.isBlank()) {
                Text("Primero elige un día.", color = Color.Gray)
            }
            // las horas aparecen con animación cuando se elige un día
            AnimatedVisibility(visible = state.fecha.isNotBlank()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.horas) { hora ->
                        // las horas ocupadas quedan desactivadas
                        val libre = !state.horasOcupadas.contains(hora)
                        OpcionChip(
                            texto = hora,
                            seleccionado = state.hora == hora,
                            enabled = libre,
                            onClick = { viewModel.onHoraSelected(hora) }
                        )
                    }
                }
            }
            if (state.horaError != null) {
                Text(state.horaError, color = Color.Red)
            }
            Spacer(Modifier.height(24.dp))

            // resumen y total: aparece animado y crece suave al agregar servicios
            AnimatedVisibility(visible = state.servicios.isNotEmpty()) {
              Column {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Text("Resumen", fontWeight = FontWeight.Bold, color = Paleta.Texto)
                    Text(
                        "Servicios: ${state.servicios.joinToString { it.nombre }}",
                        color = Paleta.Texto
                    )
                    Text("Día: ${state.fecha}", color = Paleta.Texto)
                    Text("Hora: ${state.hora}", color = Paleta.Texto)
                    // el total cambia con animación cada vez que sube o baja
                    AnimatedContent(targetState = state.precioTotal, label = "total") { total ->
                        Text(
                            "Total: ${formatoPrecio(total)}",
                            fontWeight = FontWeight.Bold,
                            color = Paleta.Texto
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
              }
            }

            Button(
                onClick = {
                    val mensaje = "${state.fecha} a las ${state.hora}"
                    viewModel.onAgendarClick(context, usuarioId) {
                        Toast.makeText(context, "¡Hora agendada!", Toast.LENGTH_SHORT).show()
                        vibrar(context, 500)
                        mostrarNotificacion(context, "Hora agendada", mensaje)
                        onReservaExitosa()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Paleta.Morado,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "AGENDAR HORA",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
            Spacer(Modifier.height(32.dp))

            // mis horas agendadas
            Text("Mis horas agendadas", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { viewModel.cargarMisReservas(context, usuarioId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado),
                border = BorderStroke(1.dp, Paleta.Morado)
            ) {
                Text("Ver mis horas agendadas", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
        }

        items(state.misReservas) { reserva ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(reserva.servicio, fontWeight = FontWeight.Bold, color = Paleta.Texto)
                Text("${reserva.fecha} a las ${reserva.hora}", color = Paleta.Texto)
                Text(formatoPrecio(reserva.precio), color = Paleta.Texto)

                Spacer(Modifier.height(8.dp))
                //QR de la reserva (se genera una sola vez por reserva)
                val qr = remember(reserva.id) { generarQr(textoQr(reserva))}
                Image(
                    bitmap = qr.asImageBitmap(),
                    contentDescription = "QR de la reserva",
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }

        // pie de página reutilizable (ui/components/Footer.kt)
        item {
            Spacer(Modifier.height(24.dp))
            Footer()
        }
    }
}

/** Botón de día u hora: relleno morado si está elegido, borde morado si no. */
@Composable
private fun OpcionChip(
    texto: String,
    seleccionado: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    if (seleccionado) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Paleta.Morado,
                contentColor = Color.White
            )
        ) {
            Text(texto)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado),
            border = BorderStroke(1.dp, if (enabled) Paleta.Morado else Color.LightGray)
        ) {
            Text(texto)
        }
    }
}