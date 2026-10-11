package com.example.myapp1.model

import com.example.myapp1.data.local.entity.ReservaEntity

data class AgendaModel(
    val servicio: String = "",
    val precio: Int = 0,
    val fecha: String = "",
    val hora: String = "",
    val horasOcupadas: List<String> = emptyList(),
    val misReservas: List<ReservaEntity> = emptyList(),
    // mensajes de error
    val servicioError: String? = null,
    val fechaError: String? = null,
    val horaError: String? = null
)
