package com.example.myapp1.viewmodel

import android.content.Context
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.data.TokenDataStore
import com.example.myapp1.data.local.database.AppDatabase
import com.example.myapp1.model.PerfilModel
import kotlinx.coroutines.launch

class PerfilViewModel : ViewModel() {

    var uiState by mutableStateOf(PerfilModel())
        private set

    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(nombre = nombre, nombreError = null)
    }

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email, emailError = null)
    }

    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(password = password, passwordError = null)
    }

    fun onConfirmarChanged(confirmar: String) {
        uiState = uiState.copy(confirmar = confirmar, confirmarError = null)
    }

    // carga los datos guardados (también sirve para "Cancelar")
    fun cargarUsuario(context: Context, usuarioId: Int) {
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(context)
            val usuario = db.usuarioDao().getUserById(usuarioId)

            if (usuario != null) {
                uiState = PerfilModel(nombre = usuario.name, email = usuario.email)
            }
        }
    }

    fun onGuardarClick(context: Context, usuarioId: Int, onSuccess: () -> Unit) {
        val nombre = uiState.nombre.trim()
        val email = uiState.email.trim().lowercase()

        // validación por campo
        val nombreError = when {
            nombre.isBlank() -> "El nombre es obligatorio"
            nombre.length < 3 -> "El nombre debe tener al menos 3 letras"
            else -> null
        }
        val emailError = when {
            email.isBlank() -> "El correo es obligatorio"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "El correo no es válido"
            else -> null
        }

        if (nombreError != null || emailError != null) {
            uiState = uiState.copy(nombreError = nombreError, emailError = emailError)
            return
        }

        viewModelScope.launch {
            val dao = AppDatabase.getDatabase(context).usuarioDao()

            // el correo no puede ser de otro usuario
            val otro = dao.getUserByEmail(email)
            if (otro != null && otro.id != usuarioId) {
                uiState = uiState.copy(emailError = "Ese correo ya está en uso")
            } else {
                val usuario = dao.getUserById(usuarioId)
                if (usuario != null) {
                    dao.actualizarUsuario(usuario.copy(name = nombre, email = email))
                    uiState = uiState.copy(password = "", confirmar = "")
                    onSuccess()
                }
            }
        }
    }

    // cerrar sesión: borra el usuario de Room y el token guardado
    fun logout(context: Context, onDone: () -> Unit) {
        viewModelScope.launch {
            AppDatabase.getDatabase(context).usuarioDao().borrarTodos()
            TokenDataStore.clearToken(context)
            onDone()
        }
    }
}