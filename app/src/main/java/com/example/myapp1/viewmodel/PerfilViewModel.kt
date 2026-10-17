package com.example.myapp1.viewmodel

import android.content.Context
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

    fun onNombreChanged(nombre : String){

        uiState = uiState.copy(nombre = nombre, nombreError = null)

    }

    fun cargarUsuario(context : Context, usuarioId: Int){
        viewModelScope.launch{
            val db = AppDatabase.getDatabase(context)
            val usuario = db.usuarioDao().getUserById(usuarioId)

            if (usuario != null){
                uiState = uiState.copy(nombre = usuario.name, email = usuario.email)
            }
        }
    }
    fun onGuardarClick(context: Context, usuarioId: Int, onSuccess: () -> Unit) {
        val nombre = uiState.nombre.trim()

        // validaciones
        if (nombre.isBlank()) {
            uiState = uiState.copy(nombreError = "El nombre es obligatorio")
            return
        }
        if (nombre.length < 3) {
            uiState = uiState.copy(nombreError = "El nombre debe tener al menos 3 letras")
            return
        }

        viewModelScope.launch {
            val dao = AppDatabase.getDatabase(context).usuarioDao()
            val usuario = dao.getUserById(usuarioId)

            if (usuario != null) {
                dao.actualizarUsuario(usuario.copy(name = nombre))
                onSuccess()
            }
        }
    }

    // cerrar sesión: borra el token guardado
    fun logout(context: Context, onDone: () -> Unit) {
        viewModelScope.launch {
            TokenDataStore.clearToken(context)
            onDone()
        }
    }
}
