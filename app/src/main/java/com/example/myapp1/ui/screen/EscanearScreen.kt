package com.example.myapp1.ui.screen

import com.example.myapp1.ui.components.Footer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.util.vibrar
import com.example.myapp1.viewmodel.EscanearViewModel
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun EscanearScreen(viewModel: EscanearViewModel = viewModel()) {
    val context = LocalContext.current

    val reserva = viewModel.reserva

    // animación de temblor (como el ejemplo de vibración de clases)
    var temblando by remember { mutableStateOf(false) }
    val transicion = rememberInfiniteTransition(label = "temblor")
    val desplazamiento by transicion.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(50), RepeatMode.Reverse),
        label = "desplazamiento"
    )

    // cuando llega una reserva nueva: vibra y la tarjeta tiembla un momento
    LaunchedEffect(reserva?.id) {
        if (reserva != null) {
            vibrar(context, 300)
            temblando = true
            delay(300)
            temblando = false
        }
    }

    // abre la cámara y recibe el texto del QR
    val lector = rememberLauncherForActivityResult(ScanContract()) { resultado ->
        val texto = resultado.contents
        if (texto == null) {
            Toast.makeText(context, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
        } else {
            viewModel.onQrEscaneado(texto)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Escanear reserva", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = Paleta.Texto)
        Spacer(Modifier.height(8.dp))
        Text("Escanea el QR que muestra el cliente para confirmar su hora.", color = Color.Gray)
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                val opciones = ScanOptions()
                    .setPrompt("Apunta al QR de la reserva")
                    .setBeepEnabled(true)
                    .setOrientationLocked(false)
                lector.launch(opciones)
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Paleta.Morado)
        ) {
            Text("ABRIR CÁMARA", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))

        // mientras se busca la reserva en el servidor
        if (viewModel.cargando) {
            CircularProgressIndicator(color = Paleta.Morado)
            Spacer(Modifier.height(16.dp))
        }

        // reserva encontrada: aparece con animación y tiembla al validarla
        AnimatedVisibility(visible = reserva != null) {
            if (reserva != null) {
                val pendiente = reserva.estado == "PENDIENTE"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(if (temblando) desplazamiento.roundToInt() else 0, 0) }
                        .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    if (viewModel.atendida) {
                        Text("✅ Reserva atendida", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    } else if (pendiente) {
                        Text("✅ Reserva válida", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    } else {
                        Text(
                            "⚠️ Esta reserva está ${estadoLegible(reserva.estado).lowercase()}",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB26A00)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Reserva #${reserva.id}", fontWeight = FontWeight.Bold, color = Paleta.Texto)
                    reserva.nombreCliente?.let { Text("Cliente: $it", color = Paleta.Texto) }
                    Text(reserva.servicios, color = Paleta.Texto)
                    Text("${reserva.fecha} a las ${reserva.hora}", color = Paleta.Texto)
                    reserva.nombrePeluquero?.let { Text("Peluquero/a: $it", color = Paleta.Texto) }
                    Text(
                        "Total: ${formatoPrecio((reserva.total ?: 0.0).roundToInt())}",
                        color = Paleta.Texto
                    )
                    Text("Estado: ${estadoLegible(reserva.estado)}", color = Paleta.Texto)

                    // solo se puede atender si está pendiente y todavía no se atendió aquí
                    if (pendiente && !viewModel.atendida) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.atender() },
                            enabled = !viewModel.atendiendo,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Paleta.Morado)
                        ) {
                            Text(
                                if (viewModel.atendiendo) "GUARDANDO..." else "MARCAR COMO ATENDIDA",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // errores: QR que no es de EasyHair, sin conexión, reserva ya atendida, etc.
        viewModel.error?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = Color.Red)
        }

        // pie de página reutilizable (ui/components/Footer.kt)
        Spacer(Modifier.height(32.dp))
        Footer()
    }
}

private fun estadoLegible(estado: String): String = when (estado) {
    "PENDIENTE" -> "Pendiente"
    "ATENDIDA" -> "Atendida"
    "CANCELADA" -> "Cancelada"
    "NO_ASISTIO" -> "No asistió"
    else -> estado
}