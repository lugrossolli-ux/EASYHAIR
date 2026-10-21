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
import com.example.myapp1.model.LoginModel
import kotlinx.coroutines.launch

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
            val user = AppDatabase.getDatabase(context).usuarioDao().getUserByEmail(email)
            if (user != null && user.password == password) {
                errorMensaje = null
                //si el correo es de la peluqueria es staff, si no es cliente (esto será temporal para probar la camara y qr)
                val rol = if (email.endsWith("@easyhair.cl")) "STAFF" else "CLIENTE"
                TokenDataStore.saveToken(context, "local-${user.id}", listOf(rol))
                onSuccess(rol)
            } else {
                errorMensaje = "Correo o contraseña incorrectos."
            }
        }
    }
}