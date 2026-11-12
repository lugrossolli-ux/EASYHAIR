package com.example.myapp1.network.model

// Lo que se envía a POST consumos (queda PENDIENTE hasta que el admin lo revise)
data class ConsumoRequest(
    val materialId: Long,
    val cantidad: Int,
    // reserva en la que se usó el material (opcional)
    val reservaId: Long? = null,
    val staffId: Long,
    val nombreStaff: String,
    val comentario: String? = null
)

// Consumo que devuelve la API (estado: PENDIENTE, APROBADO o RECHAZADO)
data class ConsumoResponse(
    val id: Long,
    val materialId: Long,
    val nombreMaterial: String?,
    val cantidad: Int,
    val reservaId: Long?,
    val staffId: Long,
    val nombreStaff: String?,
    val comentario: String?,
    val estado: String,
    val fechaRegistro: String?,
    val fechaRevision: String?
)
