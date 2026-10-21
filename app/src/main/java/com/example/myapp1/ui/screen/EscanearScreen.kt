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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.util.leerQr
import com.example.myapp1.util.vibrar
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun EscanearScreen() {
    val context = LocalContext.current

    // resultado del último QR escaneado
    var reserva by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    // animación de temblor (como el ejemplo de vibración de clases)
    var temblando by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val transicion = rememberInfiniteTransition(label = "temblor")
    val desplazamiento by transicion.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(50), RepeatMode.Reverse),
        label = "desplazamiento"
    )

    // abre la cámara y recibe el texto del QR
    val lector = rememberLauncherForActivityResult(ScanContract()) { resultado ->
        val texto = resultado.contents
        if (texto == null) {
            Toast.makeText(context, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
        } else {
            val mensaje = leerQr(texto)
            if (mensaje != null) {
                reserva = mensaje
                error = null
                vibrar(context, 300)
                // la tarjeta tiembla mientras vibra
                temblando = true
                scope.launch {
                    delay(300)
                    temblando = false
                }
            } else {
                reserva = null
                error = "Este QR no es una reserva de EasyHair."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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

        // reserva válida: aparece con animación y tiembla al validarla
        AnimatedVisibility(visible = reserva != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(if (temblando) desplazamiento.roundToInt() else 0, 0) }
                    .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text("✅ Reserva válida", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                Spacer(Modifier.height(8.dp))
                Text(reserva ?: "", color = Paleta.Texto)
            }
        }

        // QR que no es de EasyHair
        AnimatedVisibility(visible = error != null) {
            Text(error ?: "", color = Color.Red)
        }

        // pie de página reutilizable: weight(1f) empuja el Footer al final de la pantalla
        Spacer(Modifier.weight(1f))
        Footer()
    }
}