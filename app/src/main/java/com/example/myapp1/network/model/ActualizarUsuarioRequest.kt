package com.example.myapp1.network.model

// Lo que se envía a PUT usuarios/{id}. Si password es null, no se manda y no cambia.
data class ActualizarUsuarioRequest(
    val nombre: String,
    val correo: String,
    val password: String? = null
)