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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.ui.components.EtiquetaEstado
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.viewmodel.StaffViewModel
import kotlin.math.roundToInt

// Agenda del staff: reservas de hoy, lo vendido y el botón "No asistió"
@Composable
fun AgendaHoyScreen(
    viewModel: StaffViewModel,
    onHistorial: () -> Unit,
    onTurnos: () -> Unit
) {
    val state = viewModel.uiState
    // reserva que se va a marcar como "No asistió" (null = sin diálogo)
    var confirmarId by remember { mutableStateOf<Long?>(null) }

    // se recarga al entrar (por si se atendió a alguien con el QR) y cuando se sabe el peluquero
    LaunchedEffect(state.peluqueroId) {
        viewModel.limpiarMensajes()
        viewModel.cargarAgendaHoy()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Agenda de hoy", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Paleta.Texto)
        if (state.peluqueroNombre.isNotBlank()) {
            Text("${state.peluqueroNombre} · ${viewModel.hoyLegible()}", color = Color.Gray)
        }
        Spacer(Modifier.height(16.dp))

        // resumen del día
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DatoResumen("Reservas", "${state.agendaHoy.size}")
            DatoResumen("Atendidas", "${state.agendaHoy.count { it.estado == "ATENDIDA" }}")
            DatoResumen("Vendido hoy", formatoPrecio(state.totalHoy))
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
        } else if (state.agendaHoy.isEmpty() && state.errorMensaje == null && state.peluqueroId != null) {
            Text("No tienes reservas para hoy.", color = Color.Gray)
        }

        // reservas ordenadas por hora
        state.agendaHoy.forEach { reserva ->
            TarjetaReservaHoy(reserva = reserva, onNoAsistio = { confirmarId = reserva.id })
            Spacer(Modifier.height(10.dp))
        }

        AnimatedVisibility(visible = state.mensajeExito != null) {
            Text(state.mensajeExito.orEmpty(), color = Color(0xFF2E7D32))
        }
        state.errorMensaje?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = Color.Red)
        }

        Spacer(Modifier.height(8.dp))
        TextButton(onClick = { viewModel.cargarAgendaHoy() }) {
            Text("Actualizar", color = Paleta.Morado)
        }

        Spacer(Modifier.height(24.dp))
    }

    // confirmación antes de marcar "No asistió" (no se puede deshacer)
    confirmarId?.let { id ->
        AlertDialog(
            onDismissRequest = { confirmarId = null },
            title = { Text("¿El cliente no asistió?") },
            text = { Text("La reserva #$id quedará como \"No asistió\" y ya no se podrá atender.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.marcarNoAsistio(id)
                    confirmarId = null
                }) { Text("Sí, marcar", color = Color(0xFFC62828)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmarId = null }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun DatoResumen(titulo: String, valor: String) {
    Column {
        Text(titulo, color = Color.Gray, fontSize = 12.sp)
        Text(valor, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Paleta.Texto)
    }
}

@Composable
private fun TarjetaReservaHoy(reserva: ReservaResponse, onNoAsistio: () -> Unit) {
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
        Text(reserva.servicios, color = Paleta.Texto)
        Text(formatoPrecio((reserva.total ?: 0.0).roundToInt()), color = Color.Gray)

        // solo las pendientes se pueden marcar como "No asistió"
        if (reserva.estado == "PENDIENTE") {
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onNoAsistio,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828))
            ) { Text("No asistió") }
        }
    }
}
