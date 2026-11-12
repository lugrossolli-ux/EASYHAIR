package com.example.myapp1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// El id es el mismo de la API (Long), por eso ya no se autogenera
@Entity(tableName = "reservas")
data class ReservaEntity(
    @PrimaryKey val id: Long = 0,
    val usuarioId: Int,
    val servicio: String,
    val precio: Int,
    val fecha: String,
    val hora: String,
    val estado: String = "PENDIENTE",
    val nombrePeluquero: String? = null
)