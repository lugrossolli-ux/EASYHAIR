package com.example.myapp1.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.data.local.database.AppDatabase
import com.example.myapp1.data.local.entity.ReservaEntity
import com.example.myapp1.model.AgendaModel
import kotlinx.coroutines.launch
import com.example.myapp1.ui.screen.ItemPrecio

class AgendaViewModel : ViewModel() {

    var uiState by mutableStateOf(AgendaModel())
        private set

    val dias = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado")

    // horario de atención
    val horas = listOf("10:00", "11:00", "12:00", "13:00", "15:00", "16:00", "17:00", "18:00", "19:00")

    fun onServicioToggled(item: ItemPrecio) {
        val actuales = uiState.servicios
        val nuevos = if (actuales.contains(item)) actuales - item else actuales + item
        uiState = uiState.copy(servicios = nuevos, servicioError = null)
    }

    fun onFechaSelected(context: Context, fecha: String) {
        uiState = uiState.copy(fecha = fecha, hora = "", fechaError = null)
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(context)
            val ocupadas = db.reservaDao().horasOcupadas(fecha)
            uiState = uiState.copy(horasOcupadas = ocupadas)
        }
    }

    fun onHoraSelected(hora: String) {
        uiState = uiState.copy(hora = hora, horaError = null)
    }

    fun cargarMisReservas(context: Context, usuarioId: Int) {
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(context)
            val reservas = db.reservaDao().reservasDeUsuario(usuarioId)
            uiState = uiState.copy(misReservas = reservas)
        }
    }

    fun onAgendarClick(context: Context, usuarioId: Int, onSuccess: () -> Unit) {
        val state = uiState

        // validaciones
        val servicioError = if (state.servicios.isEmpty()) "Selecciona al menos un servicio." else null
        val fechaError = if (state.fecha.isBlank()) "Selecciona un día." else null
        val horaError = if (state.hora.isBlank()) "Selecciona una hora." else null

        if (servicioError != null || fechaError != null || horaError != null) {
            uiState = state.copy(
                servicioError = servicioError,
                fechaError = fechaError,
                horaError = horaError
            )
            return
        }

        // método asíncrono en SQLite con Room
        viewModelScope.launch {
            val dao = AppDatabase.getDatabase(context).reservaDao()
            val ocupadas = dao.horasOcupadas(state.fecha)

            if (ocupadas.contains(state.hora)) {
                uiState = uiState.copy(
                    hora = "",
                    horasOcupadas = ocupadas,
                    horaError = "Esa hora ya fue tomada, elige otra."
                )
            } else {
                dao.insertarReserva(
                    ReservaEntity(
                        usuarioId = usuarioId,
                        servicio = state.servicios.joinToString(", ") { it.nombre },
                        precio = state.precioTotal,
                        fecha = state.fecha,
                        hora = state.hora
                    )
                )
                // limpia el formulario
                uiState = AgendaModel(misReservas = dao.reservasDeUsuario(usuarioId))
                onSuccess()
            }
        }
    }
}
