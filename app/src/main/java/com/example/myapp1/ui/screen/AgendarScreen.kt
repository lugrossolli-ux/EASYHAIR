package com.example.myapp1.ui.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp1.viewmodel.AgendaViewModel
import com.example.myapp1.util.vibrar
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import com.example.myapp1.util.mostrarNotificacion

@Composable
fun AgendarScreen(
    usuarioId: Int,
    onReservaExitosa: () -> Unit,
    viewModel: AgendaViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    //pide el permiso de notificaciones (solo existe desde Android 13)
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
            Text("Agendar hora", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(16.dp))
            Text("1. Elige uno o más servicios", style = MaterialTheme.typography.titleMedium)
        }

        // servicio
        items(catalogoDemo) { categoria ->
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .background(Color(0xFF9B1D8F), RoundedCornerShape(4.dp))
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
                        onCheckedChange = { viewModel.onServicioToggled(item) }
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
                    if (state.fecha == dia) {
                        Button(onClick = { viewModel.onFechaSelected(context, dia) }) {
                            Text(dia)
                        }
                    } else {
                        OutlinedButton(onClick = { viewModel.onFechaSelected(context, dia) }) {
                            Text(dia)
                        }
                    }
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
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(viewModel.horas) { hora ->
                        // las horas ocupadas quedan desactivadas
                        val libre = !state.horasOcupadas.contains(hora)
                        if (state.hora == hora) {
                            Button(onClick = { viewModel.onHoraSelected(hora) }, enabled = libre) {
                                Text(hora)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.onHoraSelected(hora) },
                                enabled = libre
                            ) {
                                Text(hora)
                            }
                        }
                    }
                }
            }
            if (state.horaError != null) {
                Text(state.horaError, color = Color.Red)
            }
            Spacer(Modifier.height(24.dp))

            // resumen y total
            if (state.servicios.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3E5F5))
                        .padding(16.dp)
                ) {
                    Text("Resumen", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(
                        "Servicios: ${state.servicios.joinToString { it.nombre }}",
                        color = Color.Black
                    )
                    Text("Día: ${state.fecha}", color = Color.Black)
                    Text("Hora: ${state.hora}", color = Color.Black)
                    Text(
                        "Total: ${formatoPrecio(state.precioTotal)}",
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
                Spacer(Modifier.height(16.dp))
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agendar hora")
            }
            Spacer(Modifier.height(32.dp))

            // mis horas agendadas
            Text("Mis horas agendadas", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = { viewModel.cargarMisReservas(context, usuarioId) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver mis horas agendadas")
            }
            Spacer(Modifier.height(8.dp))
        }

        items(state.misReservas) { reserva ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Color(0xFFF3E5F5))
                    .padding(12.dp)
            ) {
                Text(reserva.servicio, fontWeight = FontWeight.Bold, color = Color.Black)
                Text("${reserva.fecha} a las ${reserva.hora}", color = Color.Black)
                Text(formatoPrecio(reserva.precio), color = Color.Black)
            }
        }
    }
}