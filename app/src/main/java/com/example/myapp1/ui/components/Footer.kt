package com.example.myapp1.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapp1.ui.theme.Paleta

// Pie de página: una línea dorada fina y el texto en gris, sobre el mismo fondo crema de la app
@Composable
fun Footer(
    copyrightText: String = "© 2026 EasyHair. Todos los derechos reservados.",
    textColor: Color = Color.Gray
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(0.4f),
            thickness = 1.dp,
            color = Paleta.Dorado
        )
        Text(
            text = copyrightText,
            color = textColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}
