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
import com.example.myapp1.network.RetrofitClient
import com.example.myapp1.network.model.ActualizarUsuarioRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class PerfilViewModel : ViewModel() {

    var uiState by mutableStateOf(PerfilModel())
        private set

    // Error general (servidor caído, sesión vencida, etc.)
    var errorMensaje by mutableStateOf<String?>(null)
        private set

    // true mientras se está guardando (para no apretar el botón dos veces)
    var guardando by mutableStateOf(false)
        private set

    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(nombre = nombre, nombreError = null)
        errorMensaje = null
    }

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email, emailError = null)
        errorMensaje = null
    }

    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(password = password, passwordError = null)
        errorMensaje = null
    }

    fun onConfirmarChanged(confirmar: String) {
        uiState = uiState.copy(confirmar = confirmar, confirmarError = null)
        errorMensaje = null
    }

    // Carga el perfil: primero lo de Room (rápido) y luego lo pide a la API.
    // Si no hay conexión, se queda con lo de Room. También sirve para "Cancelar".
    fun cargarUsuario(context: Context, usuarioId: Int) {
        errorMensaje = null
        viewModelScope.launch {
            val dao = AppDatabase.getDatabase(context).usuarioDao()
            val local = dao.getUserById(usuarioId)
            if (local != null) {
                uiState = PerfilModel(nombre = local.name, email = local.email)
            }

            try {
                val u = RetrofitClient.api.getUsuario(usuarioId.toLong())
                val rol = if (u.rol.equals("STAFF", ignoreCase = true)) "STAFF" else "CLIENTE"
                if (local != null) {
                    dao.actualizarUsuario(local.copy(name = u.nombre, email = u.correo, rol = rol))
                }
                uiState = PerfilModel(nombre = u.nombre, email = u.correo)
            } catch (e: Exception) {
                // sin conexión o error: se deja lo que hay en Room
            }
        }
    }

    fun onGuardarClick(context: Context, usuarioId: Int, onSuccess: () -> Unit) {
        val nombre = uiState.nombre.trim()
        val email = uiState.email.trim().lowercase()
        val password = uiState.password
        val confirmar = uiState.confirmar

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
        // la contraseña es opcional: solo se valida si escribió algo
        val passwordError = when {
            password.isNotEmpty() && password.length < 6 -> "Debe tener al menos 6 caracteres"
            else -> null
        }
        val confirmarError = when {
            password.isNotEmpty() && confirmar != password -> "Las contraseñas no coinciden"
            password.isEmpty() && confirmar.isNotEmpty() -> "Escribe primero la nueva contraseña"
            else -> null
        }

        if (nombreError != null || emailError != null || passwordError != null || confirmarError != null) {
            uiState = uiState.copy(
                nombreError = nombreError,
                emailError = emailError,
                passwordError = passwordError,
                confirmarError = confirmarError
            )
            return
        }

        guardando = true
        errorMensaje = null

        viewModelScope.launch {
            try {
                val u = RetrofitClient.api.actualizarUsuario(
                    usuarioId.toLong(),
                    ActualizarUsuarioRequest(
                        nombre = nombre,
                        correo = email,
                        password = password.ifEmpty { null }
                    )
                )
                val rol = if (u.rol.equals("STAFF", ignoreCase = true)) "STAFF" else "CLIENTE"

                // actualiza Room con lo que devolvió el backend
                val dao = AppDatabase.getDatabase(context).usuarioDao()
                val usuario = dao.getUserById(usuarioId)
                if (usuario != null) {
                    dao.actualizarUsuario(usuario.copy(name = u.nombre, email = u.correo, rol = rol))
                    // si el rol cambió (ej. correo @easyhair.cl), se actualiza también en DataStore
                    if (usuario.rol != rol) {
                        val token = TokenDataStore.getToken(context).first()
                        if (token != null) TokenDataStore.saveToken(context, token, listOf(rol))
                    }
                }

                uiState = PerfilModel(nombre = u.nombre, email = u.correo)
                onSuccess()
            } catch (e: HttpException) {
                when (e.code()) {
                    409 -> uiState = uiState.copy(emailError = "Ese correo ya está en uso")
                    400 -> errorMensaje = leerMensaje(e) ?: "Revisa los datos ingresados"
                    401 -> errorMensaje = "Tu sesión venció. Cierra sesión y vuelve a entrar."
                    404 -> errorMensaje = "No se encontró tu usuario."
                    else -> errorMensaje = "Error del servidor (${e.code()})."
                }
            } catch (e: IOException) {
                errorMensaje = "No se pudo conectar con el servidor."
            } finally {
                guardando = false
            }
        }
    }

    // El backend responde los errores como { "mensaje": "..." }
    private fun leerMensaje(e: HttpException): String? {
        return try {
            val cuerpo = e.response()?.errorBody()?.string()
            if (cuerpo.isNullOrBlank()) null
            else JSONObject(cuerpo).optString("mensaje").takeIf { it.isNotBlank() }
        } catch (ex: Exception) {
            null
        }
    }

    // cerrar sesión: borra el usuario y las reservas guardadas de Room, y el token
    fun logout(context: Context, onDone: () -> Unit) {
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(context)
            db.usuarioDao().borrarTodos()
            db.reservaDao().borrarTodas()
            TokenDataStore.clearToken(context)
            onDone()
        }
    }
}