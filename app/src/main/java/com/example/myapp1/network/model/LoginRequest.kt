package com.example.myapp1.network.model

// Mismo formato que LoginRequest de auth-service: POST /api/v1/auth/login
data class LoginRequest(
    val correo: String,
    val password: String
)
