package com.example.myapp1.ui.screen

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.viewmodel.StaffViewModel
import kotlin.math.roundToInt

// Historial de ventas del staff: todas sus reservas ATENDIDAS y el total
@Composable
fun HistorialVentasScreen(viewModel: StaffViewModel, onBack: () -> Unit) {
    val state = viewModel.uiState

    LaunchedEffect(state.peluqueroId) {
        viewModel.limpiarMensajes()
        viewModel.cargarHistorial()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Volver", color = Paleta.Morado) }
        Text("Mis ventas", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Paleta.Texto)
        Text("Servicios que ya atendiste.", color = Color.Gray)
        Spacer(Modifier.height(16.dp))

        // resumen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Atenciones", color = Color.Gray, fontSize = 12.sp)
                Text("${state.atendidas.size}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Paleta.Texto)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Total vendido", color = Color.Gray, fontSize = 12.sp)
                Text(formatoPrecio(state.totalHistorial), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Paleta.Morado)
            }
        }
        Spacer(Modifier.height(16.dp))

        if (state.cargando) {
            CircularProgressIndicator(color = Paleta.Morado, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else if (state.atendidas.isEmpty() && state.errorMensaje == null) {
            Text("Todavía no tienes ventas registradas.", color = Color.Gray)
        }

        // las más nuevas primero
        state.atendidas.forEach { reserva ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.dp, Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${reserva.fecha} · ${reserva.hora}", color = Color.Gray, fontSize = 12.sp)
                    Text(reserva.servicios, fontWeight = FontWeight.Bold, color = Paleta.Texto)
                    reserva.nombreCliente?.let { Text(it, color = Paleta.Texto) }
                }
                Text(
                    formatoPrecio((reserva.total ?: 0.0).roundToInt()),
                    fontWeight = FontWeight.Bold,
                    color = Paleta.Texto
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        state.errorMensaje?.let { Text(it, color = Color.Red) }

        Spacer(Modifier.height(24.dp))
    }
}
