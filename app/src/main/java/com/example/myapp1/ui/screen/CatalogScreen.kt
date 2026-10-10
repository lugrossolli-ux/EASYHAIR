package com.example.myapp1.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

data class ItemPrecio(val nombre: String, val precio: Int)
data class CategoriaCatalogo(val titulo: String, val items: List<ItemPrecio>)

private val catalogoDemo = listOf(
    CategoriaCatalogo(
        "TRATAMIENTOS CAPILARES",
        listOf(
            ItemPrecio("Lavado + Brushing", 6000),
            ItemPrecio("Masaje Nutritivo", 25000),
            ItemPrecio("Biocauterización", 22000),
            ItemPrecio("Botox Capilar", 25000),
            ItemPrecio("Plasma Ionix", 25000)
        )
    ),
    CategoriaCatalogo(
        "CORTES DE CABELLO",
        listOf(
            ItemPrecio("Lavado", 1500),
            ItemPrecio("Corte (Niños/as)", 5000),
            ItemPrecio("Corte y Lavado (Varón)", 5000),
            ItemPrecio("Corte y Lavado (Dama)", 7000),
            ItemPrecio("Lavado, Corte, Masaje Capilar y Brushing (Dama)", 10000)
        )
    )
)

private val colorTitulo = Color(0xFF9B1D8F)

private fun formatoPrecio(valor: Int): String =
    "$ " + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor)

@Composable
fun CatalogScreen() {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        items(catalogoDemo) { categoria ->
            Column {
                // Título tipo "pastilla" como en la imagen
                Box(
                    modifier = Modifier
                        .background(colorTitulo, RoundedCornerShape(4.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = categoria.titulo,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(8.dp))

                categoria.items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.nombre,
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = formatoPrecio(item.precio),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    HorizontalDivider(color = colorTitulo.copy(alpha = 0.6f))
                }
            }
        }
    }
}