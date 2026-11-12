package com.example.myapp1.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp1.ui.theme.Paleta

// Piezas que se repiten en las pantallas del staff

// texto que se muestra para cada estado de una reserva o de un consumo
fun textoEstado(estado: String): String = when (estado) {
    "PENDIENTE" -> "Pendiente"
    "ATENDIDA" -> "Atendida"
    "CANCELADA" -> "Cancelada"
    "NO_ASISTIO" -> "No asistió"
    "APROBADO" -> "Aprobado"
    "RECHAZADO" -> "Rechazado"
    else -> estado
}

// verde = listo, naranjo = esperando, rojo = no se concretó
fun colorEstado(estado: String): Color = when (estado) {
    "ATENDIDA", "APROBADO" -> Color(0xFF2E7D32)
    "PENDIENTE" -> Color(0xFFB26A00)
    "CANCELADA", "NO_ASISTIO", "RECHAZADO" -> Color(0xFFC62828)
    else -> Color.Gray
}

// etiqueta redondeada con el estado y su color
@Composable
fun EtiquetaEstado(estado: String) {
    val color = colorEstado(estado)
    Text(
        text = textoEstado(estado),
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

// botón tipo chip: morado si está elegido, con borde si no (igual que en Agendar)
@Composable
fun ChipOpcion(
    texto: String,
    seleccionado: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    if (seleccionado) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Paleta.Morado, contentColor = Color.White)
        ) {
            Text(texto)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Paleta.Morado),
            border = BorderStroke(1.dp, if (enabled) Paleta.Morado else Color.LightGray)
        ) {
            Text(texto)
        }
    }
}
