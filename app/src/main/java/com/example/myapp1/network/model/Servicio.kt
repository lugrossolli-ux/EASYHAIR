package com.example.myapp1.network.model

data class Servicio(
    val id: Long,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Double,
    val duracion: Int? = null,
    val activo: Boolean? = true
)