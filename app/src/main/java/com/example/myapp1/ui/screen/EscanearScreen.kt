package com.example.myapp1.ui.screen

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.util.leerQr
import com.example.myapp1.util.vibrar
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun EscanearScreen() {
    val context = LocalContext.current

    // resultado del último QR escaneado
    var reserva by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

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

        // reserva válida
        if (reserva != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Paleta.MoradoSuave, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text("✅ Reserva válida", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                Spacer(Modifier.height(8.dp))
                Text(reserva!!, color = Paleta.Texto)
            }
        }

        // QR que no es de EasyHair
        if (error != null) {
            Text(error!!, color = Color.Red)
        }
    }
}