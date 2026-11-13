package com.example.myapp1.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp1.network.model.Bloqueo
import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.ui.components.ChipOpcion
import com.example.myapp1.ui.components.EtiquetaEstado
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.viewmodel.StaffViewModel
import kotlin.math.roundToInt

private val rojo = Color(0xFFC62828)

// Mi agenda (staff): reservas y bloqueos del día elegido, con "No asistió" y "Cancelar"
@Composable
fun AgendaHoyScreen(
    viewModel: StaffViewModel,
    onHistorial: () -> Unit,
    onTurnos: () -> Unit
) {
    val state = viewModel.uiState
    val esHoy = state.fechaAgenda.isBlank() || state.fechaAgenda == viewModel.hoy()

    // reserva que se va a marcar como "No asistió" o cancelar (null = sin diálogo)
    var noAsistioId by remember { mutableStateOf<Long?>(null) }
    var cancelarId by remember { mutableStateOf<Long?>(null) }
    var motivo by remember { mutableStateOf("") }

    // se recarga al entrar (por si se atendió a alguien con el QR) y cuando se sabe el peluquero
    LaunchedEffect(state.peluqueroId) {
        viewModel.limpiarMensajes()
        viewModel.cargarAgenda()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Mi agenda", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Paleta.Texto)
        if (state.peluqueroNombre.isNotBlank()) {
            Text("${state.peluqueroNombre} · hoy es ${viewModel.hoyLegible()}", color = Color.Gray)
        }
        Spacer(Modifier.height(16.dp))

        // día: hoy y los próximos días
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.diasTurnos) { dia ->
                ChipOpcion(
                    texto = dia.etiqueta,
                    seleccionado = state.fechaAgenda == dia.fecha || (state.fechaAgenda.isBlank() && dia.etiqueta == "Hoy"),
                    onClick = { viewModel.onFechaAgendaSelected(dia.fecha) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // resumen del día elegido
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DatoResumen("Reservas", "${state.agendaDia.count { it.estado != "CANCELADA" }}")
            DatoResumen("Atendidas", "${state.agendaDia.count { it.estado == "ATENDIDA" }}")
            DatoResumen("Bloqueos", "${state.bloqueosDia.size}")
            DatoResumen(if (esHoy) "Vendido hoy" else "Vendido", formatoPrecio(state.totalDia))
        }
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onHistorial,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado)
            ) { Text("Mis ventas") }
            OutlinedButton(
                onClick = onTurnos,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado)
            ) { Text("Mis turnos") }
        }
        Spacer(Modifier.height(20.dp))

        if (state.cargando) {
            CircularProgressIndicator(color = Paleta.Morado, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(12.dp))
        } else if (state.agendaDia.isEmpty() && state.bloqueosDia.isEmpty() && state.errorMensaje == null && state.peluqueroId != null) {
            Text("No tienes reservas ni bloqueos este día.", color = Color.Gray)
        }

        // reservas y bloqueos juntos, ordenados por hora
        val horas = (state.agendaDia.map { it.hora } + state.bloqueosDia.map { it.hora }).distinct().sorted()
        horas.forEach { hora ->
            state.bloqueosDia.filter { it.hora == hora }.forEach { bloqueo ->
                TarjetaBloqueo(bloqueo)
                Spacer(Modifier.height(10.dp))
            }
            state.agendaDia.filter { it.hora == hora }.forEach { reserva ->
                TarjetaReserva(
                    reserva = reserva,
                    puedeNoAsistio = esHoy,
                    onNoAsistio = { noAsistioId = reserva.id },
                    onCancelar = {
                        motivo = ""
                        cancelarId = reserva.id
                    }
                )
                Spacer(Modifier.height(10.dp))
            }
        }

        AnimatedVisibility(visible = state.mensajeExito != null) {
            Text(state.mensajeExito.orEmpty(), color = Color(0xFF2E7D32))
        }
        state.errorMensaje?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color.Red)
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { viewModel.cargarAgenda() }) {
            Text("Actualizar", color = Paleta.Morado)
        }
        Spacer(Modifier.height(24.dp))
    }

    // confirmación antes de marcar "No asistió" (no se puede deshacer)
    noAsistioId?.let { id ->
        AlertDialog(
            onDismissRequest = { noAsistioId = null },
            title = { Text("¿El cliente no asistió?") },
            text = { Text("La reserva #$id quedará como \"No asistió\" y ya no se podrá atender.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.marcarNoAsistio(id)
                    noAsistioId = null
                }) { Text("Sí, marcar", color = rojo) }
            },
            dismissButton = {
                TextButton(onClick = { noAsistioId = null }) { Text("Volver") }
            }
        )
    }

    // cancelar con motivo: el cliente lo verá en "Mis horas agendadas"
    cancelarId?.let { id ->
        AlertDialog(
            onDismissRequest = { cancelarId = null },
            title = { Text("Cancelar reserva #$id") },
            text = {
                Column {
                    Text("El cliente verá este motivo en su app.", color = Color.Gray)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motivo,
                        onValueChange = { motivo = it.take(120) },
                        label = { Text("Motivo") },
                        placeholder = { Text("Ej: me enfermé, emergencia familiar") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelarComoStaff(id, motivo)
                        cancelarId = null
                    },
                    enabled = motivo.isNotBlank()
                ) { Text("Cancelar reserva", color = if (motivo.isNotBlank()) rojo else Color.Gray) }
            },
            dismissButton = {
                TextButton(onClick = { cancelarId = null }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun DatoResumen(titulo: String, valor: String) {
    Column {
        Text(titulo, color = Color.Gray, fontSize = 12.sp)
        Text(valor, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Paleta.Texto)
    }
}

@Composable
private fun TarjetaReserva(
    reserva: ReservaResponse,
    puedeNoAsistio: Boolean,
    onNoAsistio: () -> Unit,
    onCancelar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Paleta.MoradoSuave, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(reserva.hora, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Paleta.Morado)
            EtiquetaEstado(reserva.estado)
        }
        Spacer(Modifier.height(4.dp))
        Text(reserva.nombreCliente ?: "Cliente", fontWeight = FontWeight.Bold, color = Paleta.Texto)
        reserva.correoCliente?.let { Text(it, color = Color.Gray, fontSize = 12.sp) }
        Text(reserva.servicios, color = Paleta.Texto)
        Text(formatoPrecio((reserva.total ?: 0.0).roundToInt()), color = Color.Gray)

        // si se canceló, quién y por qué
        if (reserva.estado == "CANCELADA") {
            val quien = if (reserva.canceladaPor == "STAFF") "la peluquería" else "el cliente"
            Text(
                "Cancelada por $quien" + (reserva.motivoCancelacion?.let { ": $it" } ?: ""),
                color = rojo,
                fontSize = 12.sp
            )
        }

        // solo las pendientes: "No asistió" (el mismo día) y "Cancelar"
        if (reserva.estado == "PENDIENTE") {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (puedeNoAsistio) {
                    OutlinedButton(
                        onClick = onNoAsistio,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB26A00))
                    ) { Text("No asistió") }
                }
                OutlinedButton(
                    onClick = onCancelar,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = rojo)
                ) { Text("Cancelar") }
            }
        }
    }
}

@Composable
private fun TarjetaBloqueo(bloqueo: Bloqueo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rojo.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(bloqueo.hora, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = rojo)
        Spacer(Modifier.padding(start = 12.dp))
        Column {
            Text("Hora bloqueada", fontWeight = FontWeight.Bold, color = rojo)
            Text(bloqueo.motivo ?: "Sin motivo", color = Paleta.Texto)
        }
    }
}
