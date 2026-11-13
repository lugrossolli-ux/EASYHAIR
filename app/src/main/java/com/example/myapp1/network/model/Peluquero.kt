package com.example.myapp1.network.model

data class Peluquero(
    val id: Long,
    val nombre: String,
    val correo: String? = null,
    val activo: Boolean? = true
)