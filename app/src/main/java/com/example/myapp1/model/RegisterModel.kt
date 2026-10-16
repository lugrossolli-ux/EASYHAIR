package com.example.myapp1.model

data class RegisterModel(
    val nombre: String = "",
    val email: String = "",
    val contraseña: String = "",
    val confirmarcontraseña: String = ""
)
