package com.example.myapp1.network.model

// Lo que se envía a POST reservas (peluqueroId null = sin preferencia)
data class ReservaRequest(
    val usuarioId: Long,
    val nombreCliente: String,
    val correoCliente: String,
    val peluqueroId: Long? = null,
    val nombrePeluquero: String? = null,
    val servicios: String,
    val total: Int,
    val fecha: String,
    val hora: String
)

// Reserva que devuelve la API
data class ReservaResponse(
    val id: Long,
    val usuarioId: Long,
    val nombreCliente: String?,
    val correoCliente: String?,
    val peluqueroId: Long?,
    val nombrePeluquero: String?,
    val servicios: String,
    val total: Double?,
    val fecha: String,
    val hora: String,
    val estado: String,
    val fechaCreacion: String?
)

// Respuesta de GET reservas/disponibilidad
data class DisponibilidadResponse(
    val fecha: String?,
    val peluqueroId: Long?,
    val horasDisponibles: List<String>?
)

// Lo que se envía a PUT reservas/{id}/reprogramar
data class ReprogramarRequest(
    val fecha: String,
    val hora: String
)
