package com.example.myapp1.network.model

// Material del inventario (GET materiales)
data class Material(
    val id: Long,
    val nombre: String,
    val unidad: String,
    val stock: Int? = null,
    val stockMinimo: Int? = null,
    val precioUnitario: Int? = null,
    val activo: Boolean? = true
)
