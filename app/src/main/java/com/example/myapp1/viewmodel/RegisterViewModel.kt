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
import com.example.myapp1.data.local.entity.UsuarioEntity
import com.example.myapp1.model.RegisterModel
import com.example.myapp1.network.RetrofitClient
import com.example.myapp1.network.model.RegistroRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class RegisterViewModel : ViewModel() {
    var uiState by mutableStateOf(RegisterModel())
        private set

    // Error general (servidor caído, validación del backend, etc.)
    var errorMensaje by mutableStateOf<String?>(null)
        private set

    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(nombre = nombre, nombreError = null)
        errorMensaje = null
    }

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email, emailError = null)
        errorMensaje = null
    }

    fun onContraseñaChanged(contraseña: String) {
        uiState = uiState.copy(contraseña = contraseña, contraseñaError = null)
        errorMensaje = null
    }

    fun onConfirmarContraseñaChanged(confirmarcontraseña: String) {
        uiState = uiState.copy(confirmarcontraseña = confirmarcontraseña, confirmarError = null)
        errorMensaje = null
    }

    fun onRegisterClick(context: Context, onSuccess: (String) -> Unit) {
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
            try {
                val resp = RetrofitClient.api.registro(
                    RegistroRequest(nombre = nombre, correo = email, password = contraseña)
                )
                errorMensaje = null
                val u = resp.usuario
                val rol = if (u.rol.equals("STAFF", ignoreCase = true)) "STAFF" else "CLIENTE"

                // guarda el usuario del backend en Room (sin contraseña)
                val dao = AppDatabase.getDatabase(context).usuarioDao()
                dao.borrarTodos()
                dao.guardarUsuario(
                    UsuarioEntity(id = u.id.toInt(), name = u.nombre, email = u.correo, rol = rol)
                )

                // guarda el token
                TokenDataStore.saveToken(context, resp.token, listOf(rol))
                onSuccess(rol)
            } catch (e: HttpException) {
                when (e.code()) {
                    409 -> uiState = uiState.copy(emailError = "Ya existe una cuenta con ese correo")
                    400 -> errorMensaje = e.response()?.errorBody()?.string()
                        ?.takeIf { it.isNotBlank() } ?: "Revisa los datos ingresados"
                    else -> errorMensaje = "Error del servidor (${e.code()})."
                }
            } catch (e: IOException) {
                errorMensaje = "No se pudo conectar con el servidor."
            }
        }
    }
}