package com.example.myapp1.network.model

// Mismo formato que AuthResponse de auth-service
data class AuthResponse(
    val token: String,
    val tipoToken: String,
    val correo: String,
    val rol: String
)
