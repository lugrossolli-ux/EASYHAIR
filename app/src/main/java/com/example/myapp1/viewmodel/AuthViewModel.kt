package com.example.myapp1.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.data.TokenDataStore
import com.example.myapp1.data.local.database.AppDatabase
import com.example.myapp1.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val roles: List<String>) : AuthState()
    object Registered : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    private val dao = AppDatabase.getDatabase(application).usuarioDao()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Ingresa correo y contraseña.")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val user = dao.getUserByEmail(email.trim().lowercase())
            if (user != null && user.password == password) {
                val roles = listOf("CLIENTE")
                // El "token" es solo una marca de sesión local
                TokenDataStore.saveToken(getApplication(), "local-${user.id}", roles)
                _authState.value = AuthState.Success(roles)
            } else {
                _authState.value = AuthState.Error("Correo o contraseña incorrectos.")
            }
        }
    }

    fun register(name: String, email: String, password: String, confirm: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Por favor completa todos los campos.")
            return
        }
        if (password != confirm) {
            _authState.value = AuthState.Error("Las contraseñas no coinciden.")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            if (dao.getUserByEmail(email.trim().lowercase()) != null) {
                _authState.value = AuthState.Error("El correo ya está registrado.")
            } else {
                dao.registerUser(
                    UsuarioEntity(name = name.trim(), email = email.trim().lowercase(), password = password)
                )
                _authState.value = AuthState.Registered
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            TokenDataStore.clearToken(getApplication())
            _authState.value = AuthState.Idle
        }
    }
}