package com.example.myapp1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.network.RetrofitClient
import com.example.myapp1.network.model.Peluquero
import com.example.myapp1.network.model.Servicio
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class CatalogoViewModel : ViewModel() {

    private val _servicios = MutableStateFlow<List<Servicio>>(emptyList())
    val servicios: StateFlow<List<Servicio>> = _servicios.asStateFlow()

    private val _peluqueros = MutableStateFlow<List<Peluquero>>(emptyList())
    val peluqueros: StateFlow<List<Peluquero>> = _peluqueros.asStateFlow()

    private val _cargando = MutableStateFlow(true)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _servicios.value = RetrofitClient.api.getServicios()
                    .filter { it.activo != false }
                _peluqueros.value = RetrofitClient.api.getPeluqueros()
                    .filter { it.activo != false }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                _error.value = "Error del servidor (${e.code()})."
            } catch (e: IOException) {
                _error.value = "No se pudo conectar con el servidor."
            } catch (e: Exception) {
                _error.value = "No se pudo leer la respuesta del servidor."
            }
            _cargando.value = false
        }
    }
}