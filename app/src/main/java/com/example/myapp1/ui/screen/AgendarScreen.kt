package com.example.myapp1.ui.screen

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import com.example.myapp1.viewmodel.CatalogoViewModel
import androidx.compose.foundation.Image
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.util.generarQr
import kotlin.math.roundToInt

@Composable
fun AgendarScreen(
    usuarioId: Int,
    onReservaExitosa: () -> Unit,
    viewModel: AgendaViewModel = viewModel(),
    catalogoViewModel: CatalogoViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    // servicios y peluqueros vienen de la API
    val servicios by catalogoViewModel.servicios.collectAsState()
    val peluqueros by catalogoViewModel.peluqueros.collectAsState()
    val cargandoCatalogo by catalogoViewModel.cargando.collectAsState()
    val errorCatalogo by catalogoViewModel.error.collectAsState()
    val categorias = remember(servicios) { construirCatalogo(servicios) }

    // reserva que el usuario quiere cancelar (para pedir confirmación)
    var reservaACancelar by remember { mutableStateOf<ReservaResponse?>(null) }

    // pide el permiso de notificaciones (solo existe desde Android 13)
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // carga las reservas del usuario al entrar a la pantalla
    LaunchedEffect(usuarioId) {
        viewModel.cargarMisReservas(usuarioId)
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

        // mientras no hay servicios: cargando, error o lista vacía
        if (categorias.isEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                when {
                    cargandoCatalogo -> CircularProgressIndicator(color = Paleta.Morado)
                    errorCatalogo != null -> {
                        Text(errorCatalogo ?: "", color = Color.Red)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { catalogoViewModel.cargar() },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Paleta.Morado)
                        ) {
                            Text("Reintentar")
                        }
                    }
                    else -> Text("Por ahora no hay servicios disponibles.", color = Color.Gray)
                }
            }
        }

        // servicio
        items(categorias) { categoria ->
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

            // peluquero
            Text("2. Elige peluquero", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OpcionChip(
                        texto = "Sin preferencia",
                        seleccionado = state.peluqueroId == null,
                        onClick = { viewModel.onPeluqueroSelected(null, "") }
                    )
                }
                items(peluqueros) { p ->
                    OpcionChip(
                        texto = p.nombre,
                        seleccionado = state.peluqueroId == p.id,
                        onClick = { viewModel.onPeluqueroSelected(p.id, p.nombre) }
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            // día
            Text("3. Elige el día", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viewModel.dias) { dia ->
                    OpcionChip(
                        texto = dia.etiqueta,
                        seleccionado = state.fecha == dia.fecha,
                        onClick = { viewModel.onFechaSelected(dia.fecha) }
                    )
                }
            }
            if (state.fechaError != null) {
                Text(state.fechaError, color = Color.Red)
            }
            Spacer(Modifier.height(24.dp))

            // hora
            Text("4. Elige la hora", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            if (state.fecha.isBlank()) {
                Text("Primero elige un día.", color = Color.Gray)
            }
            // las horas aparecen con animación cuando se elige un día
            AnimatedVisibility(visible = state.fecha.isNotBlank()) {
                Column {
                    if (state.cargandoHoras) {
                        Text("Buscando horas libres...", color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                    } else if (state.horasDisponibles.isEmpty()) {
                        Text("No hay horas libres ese día.", color = Color.Gray)
                        Spacer(Modifier.height(8.dp))
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(viewModel.horas) { hora ->
                            // solo se pueden elegir las horas que la API dice que están libres
                            val libre = state.horasDisponibles.contains(hora)
                            OpcionChip(
                                texto = hora,
                                seleccionado = state.hora == hora,
                                enabled = libre && !state.cargandoHoras,
                                onClick = { viewModel.onHoraSelected(hora) }
                            )
                        }
                    }
                }
            }
            if (state.horaError != null) {
                Text(state.horaError, color = Color.Red)
            }
            Spacer(Modifier.height(24.dp))

            // texto del día elegido (ej. "Lun 20/11")
            val diaTexto = viewModel.dias.firstOrNull { it.fecha == state.fecha }?.etiqueta ?: state.fecha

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
                        Text(
                            "Peluquero: ${state.peluqueroNombre.ifBlank { "Sin preferencia" }}",
                            color = Paleta.Texto
                        )
                        Text("Día: $diaTexto", color = Paleta.Texto)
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

            // error general (sin conexión, sesión vencida, etc.)
            if (state.errorMensaje != null) {
                Text(state.errorMensaje, color = Color.Red)
                Spacer(Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    val mensaje = "$diaTexto a las ${state.hora}"
                    viewModel.onAgendarClick(context, usuarioId) {
                        Toast.makeText(context, "¡Hora agendada!", Toast.LENGTH_SHORT).show()
                        vibrar(context, 500)
                        mostrarNotificacion(context, "Hora agendada", mensaje)
                        onReservaExitosa()
                    }
                },
                enabled = !state.guardando,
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
                    if (state.guardando) "AGENDANDO..." else "AGENDAR HORA",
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
                onClick = { viewModel.cargarMisReservas(usuarioId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado),
                border = BorderStroke(1.dp, Paleta.Morado)
            ) {
                Text("Actualizar mis horas", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
        }

        items(state.misReservas) { reserva ->
            val pendiente = reserva.estado == "PENDIENTE"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(reserva.servicios, fontWeight = FontWeight.Bold, color = Paleta.Texto)
                Text("${reserva.fecha} a las ${reserva.hora}", color = Paleta.Texto)
                reserva.nombrePeluquero?.let {
                    Text("Peluquero/a: $it", color = Paleta.Texto)
                }
                Text(formatoPrecio((reserva.total ?: 0.0).roundToInt()), color = Paleta.Texto)
                Text(
                    "Estado: ${textoEstado(reserva.estado)}",
                    fontWeight = FontWeight.Bold,
                    color = Paleta.Texto
                )
                // si la canceló la peluquería, el cliente ve el motivo
                if (reserva.estado == "CANCELADA" && reserva.canceladaPor == "STAFF") {
                    Text(
                        "Cancelada por la peluquería: ${reserva.motivoCancelacion ?: "sin motivo"}",
                        color = Color.Red
                    )
                }

                // el QR y el botón de cancelar solo se muestran si la reserva está pendiente
                if (pendiente) {
                    Spacer(Modifier.height(8.dp))
                    // QR de la reserva (se genera una sola vez por reserva)
                    val qr = remember(reserva.id) {
                        generarQr("EASYHAIR|${reserva.id}|${reserva.servicios}|${reserva.fecha}|${reserva.hora}")
                    }
                    Image(
                        bitmap = qr.asImageBitmap(),
                        contentDescription = "QR de la reserva",
                        modifier = Modifier
                            .size(160.dp)
                            .align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.abrirReprogramar(reserva) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado),
                        border = BorderStroke(1.dp, Paleta.Morado)
                    ) {
                        Text("Reprogramar")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { reservaACancelar = reserva },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        border = BorderStroke(1.dp, Color.Red)
                    ) {
                        Text("Cancelar reserva")
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }

        // diálogo para cambiar el día y la hora de una reserva pendiente
        item {
            viewModel.reservaAReprogramar?.let { r ->
                AlertDialog(
                    onDismissRequest = { viewModel.cerrarReprogramar() },
                    title = { Text("Reprogramar hora") },
                    text = {
                        Column {
                            Text("Actual: ${r.fecha} a las ${r.hora}", color = Color.Gray)
                            Spacer(Modifier.height(12.dp))
                            Text("Nuevo día", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(viewModel.dias) { dia ->
                                    OpcionChip(
                                        texto = dia.etiqueta,
                                        seleccionado = viewModel.nuevaFecha == dia.fecha,
                                        onClick = { viewModel.onFechaReprogramar(dia.fecha) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            if (viewModel.nuevaFecha.isNotBlank()) {
                                Text("Nueva hora", fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                if (viewModel.cargandoReprogramar) {
                                    Text("Buscando horas libres...", color = Color.Gray)
                                } else if (viewModel.horasReprogramar.isEmpty()) {
                                    Text("No quedan horas libres ese día.", color = Color.Gray)
                                } else {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(viewModel.horasReprogramar) { hora ->
                                            OpcionChip(
                                                texto = hora,
                                                seleccionado = viewModel.nuevaHora == hora,
                                                onClick = { viewModel.onHoraReprogramar(hora) }
                                            )
                                        }
                                    }
                                }
                            }
                            viewModel.errorReprogramar?.let {
                                Spacer(Modifier.height(8.dp))
                                Text(it, color = Color.Red)
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { viewModel.confirmarReprogramar(usuarioId) },
                            enabled = !viewModel.cargandoReprogramar
                        ) {
                            Text("Guardar cambio")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.cerrarReprogramar() }) {
                            Text("Volver")
                        }
                    }
                )
            }
        }

        // confirmación antes de cancelar una reserva
        item {
            reservaACancelar?.let { r ->
                AlertDialog(
                    onDismissRequest = { reservaACancelar = null },
                    title = { Text("Cancelar reserva") },
                    text = { Text("¿Seguro que quieres cancelar tu hora del ${r.fecha} a las ${r.hora}?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.cancelarReserva(r.id, usuarioId)
                            reservaACancelar = null
                        }) {
                            Text("Sí, cancelar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { reservaACancelar = null }) {
                            Text("No")
                        }
                    }
                )
            }
        }
    }
}

private fun textoEstado(estado: String): String = when (estado) {
    "PENDIENTE" -> "Pendiente"
    "ATENDIDA" -> "Atendida"
    "CANCELADA" -> "Cancelada"
    "NO_ASISTIO" -> "No asistió"
    else -> estado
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