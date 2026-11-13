package com.example.myapp1.network.model

data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class AuthResponse(
    val usuario: UsuarioResponse,
    val token: String
)