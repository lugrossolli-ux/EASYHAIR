package com.example.myapp1.model

import com.example.myapp1.data.local.entity.ReservaEntity
import com.example.myapp1.ui.screen.ItemPrecio

data class AgendaModel(
    val servicios: List<ItemPrecio> = emptyList(),
    val fecha: String = "",
    val hora: String = "",
    val horasOcupadas: List<String> = emptyList(),
    val misReservas: List<ReservaEntity> = emptyList(),
    // mensajes de error
    val servicioError: String? = null,
    val fechaError: String? = null,
    val horaError: String? = null
) {
    val precioTotal: Int get() = servicios.sumOf { it.precio }
}