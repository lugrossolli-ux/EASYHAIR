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
import com.example.myapp1.model.LoginModel
import com.example.myapp1.network.RetrofitClient
import com.example.myapp1.network.model.LoginRequest
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginViewModel : ViewModel() {
    var uiState by mutableStateOf(LoginModel())
        private set

    // Error general: "credenciales incorrectas" no pertenece a un solo campo
    var errorMensaje by mutableStateOf<String?>(null)
        private set

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email, emailError = null)
        errorMensaje = null
    }

    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(password = password, passwordError = null)
        errorMensaje = null
    }

    fun onLoginClick(context: Context, onSuccess: (String) -> Unit) {
        val email = uiState.email.trim().lowercase()
        val password = uiState.password

        // validación por campo
        val emailError = when {
            email.isBlank() -> "Ingresa tu correo."
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "El correo no es válido."
            else -> null
        }
        val passwordError = if (password.isBlank()) "Ingresa tu contraseña." else null

        if (emailError != null || passwordError != null) {
            uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
            return
        }

        viewModelScope.launch {
            try {
                val resp = RetrofitClient.api.login(LoginRequest(correo = email, password = password))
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
                errorMensaje = if (e.code() == 400 || e.code() == 401 || e.code() == 403)
                    "Correo o contraseña incorrectos."
                else "Error del servidor (${e.code()})."
            } catch (e: IOException) {
                errorMensaje = "No se pudo conectar con el servidor."
            }
        }
    }
}