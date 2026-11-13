package com.example.myapp1.network.model

// Turno que el staff bloquea para que no se pueda reservar (colación, trámite, etc.)
data class Bloqueo(
    val id: Long? = null,
    val peluqueroId: Long,
    val fecha: String,
    val hora: String,
    val motivo: String? = null
)
