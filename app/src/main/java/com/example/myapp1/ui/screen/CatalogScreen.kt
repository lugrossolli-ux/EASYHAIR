package com.example.myapp1.ui.screen

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapp1.R
import com.example.myapp1.network.model.Servicio
import com.example.myapp1.ui.components.Footer
import com.example.myapp1.viewmodel.CatalogoViewModel
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

data class ItemPrecio(
    val nombre: String,
    val precio: Int,
    @DrawableRes val imagenRes: Int? = null,
    val descripcion: String = "",
    val comoTarjeta: Boolean = false,
    val id: Long? = null
)

data class CategoriaCatalogo(val titulo: String, val items: List<ItemPrecio>)

// Datos fijos: se siguen usando para las fotos y categorías, y en AgendarScreen
// hasta que se conecte la agenda con la API (rama tarea/android-agenda).
val catalogoDemo = listOf(
    CategoriaCatalogo(
        "TRATAMIENTOS CAPILARES",
        listOf(
            ItemPrecio("Lavado + Brushing", 6000),
            ItemPrecio(
                "Masaje Nutritivo", 25000,
                imagenRes = R.drawable.masaje_nutritivo,
                descripcion = "Masaje capilar con productos nutritivos para hidratar y dar brillo.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Biocauterización", 22000,
                imagenRes = R.drawable.biocauterizacion,
                descripcion = "Sella la fibra capilar y reduce el quiebre y las puntas abiertas.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Botox Capilar", 25000,
                imagenRes = R.drawable.botox_capilar,
                descripcion = "Tratamiento que repara y suaviza la fibra capilar.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Plasma Ionix", 25000,
                imagenRes = R.drawable.plasma_ionix,
                descripcion = "Tratamiento de reconstrucción profunda con efecto liso y brillante.",
                comoTarjeta = true
            )
        )
    ),
    CategoriaCatalogo(
        "CORTES DE CABELLO",
        listOf(
            ItemPrecio("Lavado", 1500),   // sin foto: queda como fila compacta

            ItemPrecio(
                "Corte (Niños/as)", 5000,
                imagenRes = R.drawable.corte_ninos,
                descripcion = "Corte para niños y niñas.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Corte y Lavado (Varón)", 5000,
                imagenRes = R.drawable.corte_varon,
                descripcion = "Corte masculino con lavado incluido.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Corte y Lavado (Dama)", 7000,
                imagenRes = R.drawable.corte_dama,
                descripcion = "Corte femenino con lavado incluido.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Lavado, Corte, Masaje Capilar y Brushing (Dama)", 10000,
                imagenRes = R.drawable.corte_completo_dama,
                descripcion = "Servicio completo: lavado, corte, masaje capilar y brushing.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Corte Degradado (Varón)", 6000,   // EJEMPLO: pon tu precio real
                imagenRes = R.drawable.corte_degradado,
                descripcion = "Degradado a máquina con terminación prolija.",
                comoTarjeta = true
            ),
            ItemPrecio(
                "Corte Bob (Dama)", 8000,   // EJEMPLO: pon tu precio real
                imagenRes = R.drawable.corte_bob,
                descripcion = "Corte bob a la altura de la mandíbula.",
                comoTarjeta = true
            )
        )
    )
)

val colorTitulo = Color(0xFF9B1D8F)

fun formatoPrecio(valor: Int): String =
    "$ " + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor)

// ---------- Conexión con la API ----------

private const val CATEGORIA_OTROS = "OTROS SERVICIOS"

private data class ExtraLocal(val categoria: String, val item: ItemPrecio)

// nombre del servicio -> categoría y foto guardadas en la app
private val extrasLocales: Map<String, ExtraLocal> by lazy {
    catalogoDemo.flatMap { cat -> cat.items.map { it.nombre to ExtraLocal(cat.titulo, it) } }
        .toMap()
}

/**
 * Convierte los servicios de la API en categorías para la pantalla.
 * La API no manda foto ni categoría: se buscan por nombre en catalogoDemo.
 * Si el nombre no coincide, el servicio sale en "OTROS SERVICIOS" sin foto.
 */
fun construirCatalogo(servicios: List<Servicio>): List<CategoriaCatalogo> {
    val itemsConCategoria = servicios.map { s ->
        val local = extrasLocales[s.nombre]
        val imagen = local?.item?.imagenRes
        val categoria = local?.categoria ?: CATEGORIA_OTROS
        categoria to ItemPrecio(
            nombre = s.nombre,
            precio = s.precio.roundToInt(),
            imagenRes = imagen,
            descripcion = s.descripcion?.takeIf { it.isNotBlank() }
                ?: local?.item?.descripcion.orEmpty(),
            comoTarjeta = imagen != null,
            id = s.id
        )
    }

    val orden = catalogoDemo.map { it.titulo } + CATEGORIA_OTROS
    return orden.mapNotNull { titulo ->
        val delGrupo = itemsConCategoria.filter { it.first == titulo }.map { it.second }
        if (delGrupo.isEmpty()) null else CategoriaCatalogo(titulo, delGrupo)
    }
}

@Composable
fun CatalogScreen(
    onItemClick: (ItemPrecio) -> Unit = {},
    onComoLlegar: () -> Unit = {},
    viewModel: CatalogoViewModel = viewModel()
) {
    val servicios by viewModel.servicios.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.error.collectAsState()

    val categorias = remember(servicios) { construirCatalogo(servicios) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        if (categorias.isEmpty()) {
            item {
                EstadoCatalogo(
                    cargando = cargando,
                    error = error,
                    onReintentar = { viewModel.cargar() }
                )
            }
        }

        items(categorias) { categoria ->
            val tarjetas = categoria.items.filter { it.comoTarjeta }
            val filas = categoria.items.filter { !it.comoTarjeta }

            Column {
                Box(
                    modifier = Modifier
                        .background(colorTitulo, RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = categoria.titulo,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Grilla de 2 columnas
                tarjetas.chunked(2).forEach { par ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        par.forEach { item ->
                            TarjetaServicio(
                                item = item,
                                onClick = { onItemClick(item) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (par.size == 1) Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                }

                // Filas compactas (servicios sin foto)
                filas.forEach { item ->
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

        item {
            SeccionNosotros(onComoLlegar = onComoLlegar)
        }

        // pie de página reutilizable (ui/components/Footer.kt)
        item {
            Footer()
        }
    }
}

/** Lo que se ve mientras no hay servicios: cargando, error o lista vacía. */
@Composable
private fun EstadoCatalogo(
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when {
            cargando -> CircularProgressIndicator(color = colorTitulo)

            error != null -> {
                Text(text = error, color = Color.Red, fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onReintentar,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colorTitulo)
                ) {
                    Text("Reintentar")
                }
            }

            else -> Text(
                text = "Por ahora no hay servicios disponibles.",
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun TarjetaServicio(
    item: ItemPrecio,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // al entrar al catálogo la tarjeta parte invisible y luego aparece
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { alto -> alto / 3 }
    ) {
        Card(
            modifier = Modifier.clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        )  {
            FotoServicio(
                imagenRes = item.imagenRes,
                descripcion = item.nombre,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                Text(text = item.nombre, fontSize = 14.sp)
                Text(
                    text = formatoPrecio(item.precio),
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

/** Foto del servicio; si no hay imagen muestra un placeholder. */
@Composable
fun FotoServicio(
    @DrawableRes imagenRes: Int?,
    descripcion: String,
    modifier: Modifier = Modifier
) {
    if (imagenRes != null) {
        Image(
            painter = painterResource(imagenRes),
            contentDescription = descripcion,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(colorTitulo.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "✂", fontSize = 32.sp, color = colorTitulo)
        }
    }
}

@Composable
private fun SeccionNosotros(onComoLlegar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = colorTitulo.copy(alpha = 0.08f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = "Más de 20 años cuidando tu cabello",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = colorTitulo
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Somos una peluquería con 20 años de experiencia y un equipo de " +
                        "peluqueros especializados, que se toman el tiempo de escucharte " +
                        "para lograr el look que buscas.",
                fontSize = 15.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Te esperamos en Chacabuco 65, Maipú.",
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onComoLlegar,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorTitulo)
            ) {
                Text("📍 ¿Cómo llegar? Ver mapa")
            }
        }
    }
}