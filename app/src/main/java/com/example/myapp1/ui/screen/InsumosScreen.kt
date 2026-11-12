package com.example.myapp1.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp1.network.model.ConsumoResponse
import com.example.myapp1.ui.components.ChipOpcion
import com.example.myapp1.ui.components.EtiquetaEstado
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.viewmodel.StaffViewModel

// El staff registra los insumos que usó. Quedan PENDIENTES hasta que el admin los aprueba
// (recién ahí se descuenta el stock en inventario-service).
@Composable
fun InsumosScreen(viewModel: StaffViewModel) {
    val state = viewModel.uiState
    var menuAbierto by remember { mutableStateOf(false) }

    LaunchedEffect(state.peluqueroId) {
        viewModel.limpiarMensajes()
        viewModel.cargarInsumos()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text("Registrar insumos", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Paleta.Texto)
        Text("Anota el material que usaste. El administrador lo revisa y aprueba.", color = Color.Gray)
        Spacer(Modifier.height(20.dp))

        // 1. material
        Text("1. Material", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Box {
            OutlinedButton(
                onClick = { menuAbierto = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Texto)
            ) {
                Text(
                    state.materialElegido?.let { "${it.nombre} (${it.unidad})" } ?: "Elige un material  ▾"
                )
            }
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                state.materiales.forEach { material ->
                    DropdownMenuItem(
                        text = { Text("${material.nombre} · stock ${material.stock ?: 0} ${material.unidad}") },
                        onClick = {
                            viewModel.onMaterialSelected(material.id)
                            menuAbierto = false
                        }
                    )
                }
            }
        }
        state.materialError?.let { Text(it, color = Color.Red) }
        Spacer(Modifier.height(16.dp))

        // 2. cantidad
        Text("2. Cantidad", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.cantidad,
            onValueChange = { viewModel.onCantidadChanged(it) },
            label = { Text("Cantidad" + (state.materialElegido?.let { " en ${it.unidad}" } ?: "")) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = state.cantidadError != null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        state.cantidadError?.let { Text(it, color = Color.Red) }
        Spacer(Modifier.height(16.dp))

        // 3. reserva (opcional): las de hoy que ya se atendieron
        val atendidasHoy = state.agendaHoy.filter { it.estado == "ATENDIDA" }
        Text("3. ¿En qué reserva? (opcional)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ChipOpcion(
                    texto = "Ninguna",
                    seleccionado = state.reservaId == null,
                    onClick = { viewModel.onReservaSelected(null) }
                )
            }
            items(atendidasHoy) { reserva ->
                ChipOpcion(
                    texto = "${reserva.hora} · ${reserva.nombreCliente ?: "#${reserva.id}"}",
                    seleccionado = state.reservaId == reserva.id,
                    onClick = { viewModel.onReservaSelected(reserva.id) }
                )
            }
        }
        if (atendidasHoy.isEmpty()) {
            Text("Hoy todavía no tienes reservas atendidas.", color = Color.Gray, fontSize = 12.sp)
        }
        Spacer(Modifier.height(16.dp))

        // 4. comentario
        OutlinedTextField(
            value = state.comentario,
            onValueChange = { viewModel.onComentarioChanged(it) },
            label = { Text("Comentario (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { viewModel.registrarConsumo() },
            enabled = !state.guardandoConsumo,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Paleta.Morado)
        ) {
            Text(if (state.guardandoConsumo) "GUARDANDO..." else "REGISTRAR INSUMO", fontWeight = FontWeight.Bold)
        }

        AnimatedVisibility(visible = state.mensajeExito != null) {
            Text(
                state.mensajeExito.orEmpty(),
                color = Color(0xFF2E7D32),
                modifier = Modifier.padding(top = 12.dp)
            )
        }
        state.errorMensaje?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = Color.Red)
        }

        // mis registros con su estado
        Spacer(Modifier.height(28.dp))
        Text("Mis registros", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Paleta.Texto)
        Spacer(Modifier.height(8.dp))
        if (state.cargando) {
            CircularProgressIndicator(color = Paleta.Morado, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (state.misConsumos.isEmpty()) {
            Text("Todavía no registras insumos.", color = Color.Gray)
        }
        state.misConsumos.forEach { consumo ->
            val unidad = state.materiales.firstOrNull { it.id == consumo.materialId }?.unidad ?: ""
            TarjetaConsumo(consumo, unidad)
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun TarjetaConsumo(consumo: ConsumoResponse, unidad: String) {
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
            Text(
                "${consumo.nombreMaterial ?: "Material"} · ${consumo.cantidad} $unidad",
                fontWeight = FontWeight.Bold,
                color = Paleta.Texto,
                modifier = Modifier.weight(1f)
            )
            EtiquetaEstado(consumo.estado)
        }
        // "2026-11-12T10:50:00" -> "2026-11-12 10:50"
        consumo.fechaRegistro?.let {
            Text(it.replace("T", " ").take(16), color = Color.Gray, fontSize = 12.sp)
        }
        consumo.reservaId?.let { Text("Reserva #$it", color = Color.Gray, fontSize = 12.sp) }
        consumo.comentario?.takeIf { it.isNotBlank() }?.let { Text(it, color = Paleta.Texto) }
    }
}
