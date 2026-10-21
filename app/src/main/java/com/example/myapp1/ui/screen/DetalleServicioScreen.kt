package com.example.myapp1.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DetalleServicioScreen(
    item: ItemPrecio,
    onBack: () -> Unit,
    onAgendar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) {
            Text("← Volver", color = colorTitulo)
        }

        FotoServicio(
            imagenRes = item.imagenRes,
            descripcion = item.nombre,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
        )

        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = formatoPrecio(item.precio),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            if (item.descripcion.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(item.descripcion, style = MaterialTheme.typography.bodyMedium)
            }


            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onAgendar,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorTitulo)
            ) {
                Text("Agendar este servicio")
            }
        }
    }
}
