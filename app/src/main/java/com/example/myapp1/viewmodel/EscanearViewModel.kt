package com.example.myapp1.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.network.RetrofitClient
import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.util.idReservaDeQr
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class EscanearViewModel : ViewModel() {

    // reserva que se acaba de escanear (null = ninguna)
    var reserva by mutableStateOf<ReservaResponse?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var atendiendo by mutableStateOf(false)
        private set

    // true cuando la reserva se marcó como atendida en esta pantalla
    var atendida by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    // se llama con el texto que leyó la cámara
    fun onQrEscaneado(texto: String) {
        val id = idReservaDeQr(texto)
        if (id == null) {
            reserva = null
            atendida = false
            error = "Este QR no es una reserva de EasyHair."
            return
        }

        cargando = true
        error = null
        atendida = false
        reserva = null

        viewModelScope.launch {
            try {
                reserva = RetrofitClient.api.getReserva(id)
            } catch (e: HttpException) {
                error = when (e.code()) {
                    404 -> "No se encontró esa reserva."
                    401 -> "Tu sesión venció. Cierra sesión y vuelve a entrar."
                    else -> leerMensaje(e) ?: "Error del servidor (${e.code()})."
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con el servidor."
            } finally {
                cargando = false
            }
        }
    }

    // marca la reserva como atendida
    fun atender() {
        val actual = reserva ?: return
        if (atendiendo) return

        atendiendo = true
        error = null

        viewModelScope.launch {
            try {
                reserva = RetrofitClient.api.atenderReserva(actual.id)
                atendida = true
            } catch (e: HttpException) {
                error = when (e.code()) {
                    409 -> "Esta reserva ya no está pendiente (ya fue atendida o cancelada)."
                    404 -> "No se encontró esa reserva."
                    401 -> "Tu sesión venció. Cierra sesión y vuelve a entrar."
                    else -> leerMensaje(e) ?: "Error del servidor (${e.code()})."
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con el servidor."
            } finally {
                atendiendo = false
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
}