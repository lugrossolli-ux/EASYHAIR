package com.example.myapp1.ui.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp1.ui.components.ChipOpcion
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.viewmodel.StaffViewModel

// Turnos del staff: bloquear horas en las que no puede atender (colación, trámite, etc.)
// Una hora bloqueada deja de aparecer como disponible para los clientes.
@Composable
fun TurnosScreen(viewModel: StaffViewModel, onBack: () -> Unit) {
    val state = viewModel.uiState

    // al entrar se elige hoy (o el primer día disponible)
    LaunchedEffect(state.peluqueroId) {
        viewModel.limpiarMensajes()
        val fecha = state.fechaTurnos.ifBlank { viewModel.diasTurnos.first().fecha }
        viewModel.onFechaTurnosSelected(fecha)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Volver", color = Paleta.Morado) }
        Text("Mis turnos", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Paleta.Texto)
        Text("Toca una hora libre para bloquearla, o una bloqueada para liberarla.", color = Color.Gray)
        Spacer(Modifier.height(20.dp))

        Text("Día", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(viewModel.diasTurnos) { dia ->
                ChipOpcion(
                    texto = dia.etiqueta,
                    seleccionado = state.fechaTurnos == dia.fecha,
                    onClick = { viewModel.onFechaTurnosSelected(dia.fecha) }
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        Text("Horas", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (state.cargando) {
            CircularProgressIndicator(color = Paleta.Morado)
            Spacer(Modifier.height(8.dp))
        }

        // 3 horas por fila
        viewModel.horas.chunked(3).forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fila.forEach { hora ->
                    BotonTurno(
                        hora = hora,
                        bloqueada = state.bloqueos.any { it.hora == hora },
                        reservada = hora in state.horasOcupadas,
                        enabled = !state.cargando,
                        onClick = { viewModel.cambiarBloqueo(hora) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // leyenda
        Spacer(Modifier.height(8.dp))
        Text("Morado: libre · Rojo: bloqueada · Gris: ya tiene una reserva", color = Color.Gray, fontSize = 12.sp)

        state.mensajeExito?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = Color(0xFF2E7D32))
        }
        state.errorMensaje?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = Color.Red)
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun BotonTurno(
    hora: String,
    bloqueada: Boolean,
    reservada: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rojo = Color(0xFFC62828)
    when {
        // con reserva: no se puede bloquear
        reservada -> OutlinedButton(
            onClick = {},
            enabled = false,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("$hora\nReservada", textAlign = TextAlign.Center, fontSize = 12.sp)
        }

        bloqueada -> Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = rojo, contentColor = Color.White)
        ) {
            Text("$hora\nBloqueada", textAlign = TextAlign.Center, fontSize = 12.sp)
        }

        else -> OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado),
            border = BorderStroke(1.dp, Paleta.Morado)
        ) {
            Text("$hora\nLibre", textAlign = TextAlign.Center, fontSize = 12.sp)
        }
    }
}
