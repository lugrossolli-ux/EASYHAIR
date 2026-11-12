package com.example.myapp1.model

import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.ui.screen.ItemPrecio

// Un día elegible: fecha en formato yyyy-MM-dd y el texto que ve el usuario
data class DiaOpcion(val fecha: String, val etiqueta: String)

data class AgendaModel(
    val servicios: List<ItemPrecio> = emptyList(),
    val fecha: String = "",
    val hora: String = "",
    // null = sin preferencia
    val peluqueroId: Long? = null,
    val peluqueroNombre: String = "",
    val horasDisponibles: List<String> = emptyList(),
    val cargandoHoras: Boolean = false,
    val guardando: Boolean = false,
    val misReservas: List<ReservaResponse> = emptyList(),
    // mensajes de error
    val errorMensaje: String? = null,
    val servicioError: String? = null,
    val fechaError: String? = null,
    val horaError: String? = null
) {
    val precioTotal: Int get() = servicios.sumOf { it.precio }
}