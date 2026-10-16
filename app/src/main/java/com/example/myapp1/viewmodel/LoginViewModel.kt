package com.example.myapp1.viewmodel

import android.content.Context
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

    var errorMensaje by mutableStateOf<String?>(null)
        private set

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email)
        errorMensaje = null
    }

    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(password = password)
        errorMensaje = null
    }

    fun onLoginClick(context: Context, onSuccess: () -> Unit) {
        val email = uiState.email.trim().lowercase()
        val password = uiState.password

        if (email.isBlank() || password.isBlank()) {
            errorMensaje = "Ingresa correo y contraseña."
            return
        }

        viewModelScope.launch {
            val user = AppDatabase.getDatabase(context).usuarioDao().getUserByEmail(email)
            if (user != null && user.password == password) {
                errorMensaje = null
                TokenDataStore.saveToken(context, "local-${user.id}", listOf("CLIENTE"))
                onSuccess()
            } else {
                errorMensaje = "Correo o contraseña incorrectos."
            }
        }
    }
}