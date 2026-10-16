package com.example.myapp1.viewmodel

import android.content.Context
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

    var errorMensaje by mutableStateOf<String?>(null)
        private set

    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(nombre = nombre)
        errorMensaje = null
    }

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email)
        errorMensaje = null
    }

    fun onContraseñaChanged(contraseña: String) {
        uiState = uiState.copy(contraseña = contraseña)
        errorMensaje = null
    }

    fun onConfirmarContraseñaChanged(confirmarcontraseña: String) {
        uiState = uiState.copy(confirmarcontraseña = confirmarcontraseña)
        errorMensaje = null
    }

    fun onRegisterClick(context: Context, onSuccess: () -> Unit) {
        val nombre = uiState.nombre.trim()
        val email = uiState.email.trim().lowercase()
        val contraseña = uiState.contraseña
        val confirmarcontraseña = uiState.confirmarcontraseña

        if (nombre.isBlank() || email.isBlank() || contraseña.isBlank() || confirmarcontraseña.isBlank()) {
            errorMensaje = "Ingresa los datos correspondientes."
            return
        }

        if (contraseña != confirmarcontraseña) {
            errorMensaje = "Las contraseñas no coinciden."
            return
        }

        viewModelScope.launch {
            val dao = AppDatabase.getDatabase(context).usuarioDao()
            val existente = dao.getUserByEmail(email)

            if (existente != null) {
                errorMensaje = "El correo ya está registrado."
            } else {
                dao.registerUser(
                    UsuarioEntity(name = nombre, email = email, password = contraseña)
                )
                errorMensaje = null
                onSuccess()
            }
        }
    }
}