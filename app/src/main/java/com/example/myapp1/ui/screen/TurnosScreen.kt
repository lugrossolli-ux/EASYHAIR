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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
    // hora libre que se va a bloquear (null = sin diálogo) y su motivo
    var horaABloquear by remember { mutableStateOf<String?>(null) }
    var motivo by remember { mutableStateOf("Colación") }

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
                    val bloqueo = state.bloqueos.firstOrNull { it.hora == hora }
                    BotonTurno(
                        hora = hora,
                        bloqueada = bloqueo != null,
                        reservada = hora in state.horasOcupadas,
                        detalle = bloqueo?.motivo ?: state.nombresTurno[hora],
                        enabled = !state.cargando,
                        onClick = {
                            // bloqueada: se libera al tiro / libre: se pide el motivo
                            if (bloqueo != null) {
                                viewModel.cambiarBloqueo(hora)
                            } else {
                                motivo = "Colación"
                                horaABloquear = hora
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // leyenda
        Spacer(Modifier.height(8.dp))
        Text("Morado: libre · Rojo: bloqueada (con el motivo) · Gris: reservada (con el cliente)", color = Color.Gray, fontSize = 12.sp)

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

    // motivo del bloqueo (se ve en "Mi agenda")
    horaABloquear?.let { hora ->
        AlertDialog(
            onDismissRequest = { horaABloquear = null },
            title = { Text("Bloquear las $hora") },
            text = {
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it.take(60) },
                    label = { Text("Motivo") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.cambiarBloqueo(hora, motivo)
                    horaABloquear = null
                }) { Text("Bloquear") }
            },
            dismissButton = {
                TextButton(onClick = { horaABloquear = null }) { Text("Volver") }
            }
        )
    }
}

@Composable
private fun BotonTurno(
    hora: String,
    bloqueada: Boolean,
    reservada: Boolean,
    // nombre del cliente o motivo del bloqueo
    detalle: String?,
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
            Text("$hora\n${detalle ?: "Reservada"}", textAlign = TextAlign.Center, fontSize = 12.sp, maxLines = 2)
        }

        bloqueada -> Button(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = rojo, contentColor = Color.White)
        ) {
            Text("$hora\n${detalle ?: "Bloqueada"}", textAlign = TextAlign.Center, fontSize = 12.sp, maxLines = 2)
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
