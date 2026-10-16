package com.example.myapp1.viewmodel

import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.data.local.database.AppDatabase
import com.example.myapp1.data.local.entity.UsuarioEntity
import com.example.myapp1.model.RegisterModel
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    var uiState by mutableStateOf(RegisterModel())
        private set

    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(nombre = nombre, nombreError = null)
    }

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email, emailError = null)
    }

    fun onContraseñaChanged(contraseña: String) {
        uiState = uiState.copy(contraseña = contraseña, contraseñaError = null)
    }

    fun onConfirmarContraseñaChanged(confirmarcontraseña: String) {
        uiState = uiState.copy(confirmarcontraseña = confirmarcontraseña, confirmarError = null)
    }

    fun onRegisterClick(context: Context, onSuccess: () -> Unit) {
        val nombre = uiState.nombre.trim()
        val email = uiState.email.trim().lowercase()
        val contraseña = uiState.contraseña
        val confirmar = uiState.confirmarcontraseña

        // validación por campo
        val nombreError = if (nombre.isBlank()) "Ingresa tu nombre." else null
        val emailError = when {
            email.isBlank() -> "Ingresa tu correo."
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "El correo no es válido."
            else -> null
        }
        val contraseñaError = when {
            contraseña.isBlank() -> "Ingresa una contraseña."
            contraseña.length < 6 -> "Debe tener al menos 6 caracteres."
            else -> null
        }
        val confirmarError = when {
            confirmar.isBlank() -> "Repite la contraseña."
            contraseña != confirmar -> "Las contraseñas no coinciden."
            else -> null
        }

        if (nombreError != null || emailError != null || contraseñaError != null || confirmarError != null) {
            uiState = uiState.copy(
                nombreError = nombreError,
                emailError = emailError,
                contraseñaError = contraseñaError,
                confirmarError = confirmarError
            )
            return
        }

        viewModelScope.launch {
            val dao = AppDatabase.getDatabase(context).usuarioDao()
            val existente = dao.getUserByEmail(email)
            if (existente != null) {
                uiState = uiState.copy(emailError = "El correo ya está registrado.")
            } else {
                dao.registerUser(
                    UsuarioEntity(name = nombre, email = email, password = contraseña)
                )
                onSuccess()
            }
        }
    }
}