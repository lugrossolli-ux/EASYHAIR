package com.example.myapp1.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.data.local.database.AppDatabase
import com.example.myapp1.data.local.entity.ReservaEntity
import com.example.myapp1.model.AgendaModel
import com.example.myapp1.model.DiaOpcion
import com.example.myapp1.network.RetrofitClient
import com.example.myapp1.network.model.ReprogramarRequest
import com.example.myapp1.network.model.ReservaRequest
import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.ui.screen.ItemPrecio
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

class AgendaViewModel(application: Application) : AndroidViewModel(application) {

    var uiState by mutableStateOf(AgendaModel())
        private set

    // próximos 7 días desde mañana, sin domingos
    val dias: List<DiaOpcion> = generarDias()

    // horario de atención: 10:00 a 19:00, bloques de 1 hora (última hora 18:00)
    val horas = listOf("10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00")

    private val mensajeSinConexionConCache =
        "Sin conexión: mostrando tus últimas reservas guardadas."

    private fun generarDias(): List<DiaOpcion> {
        val zona = TimeZone.getTimeZone("America/Santiago")
        val calendario = Calendar.getInstance(zona)
        val formatoIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = zona }
        val nombres = arrayOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")
        val lista = mutableListOf<DiaOpcion>()
        while (lista.size < 7) {
            calendario.add(Calendar.DAY_OF_YEAR, 1)
            val diaSemana = calendario.get(Calendar.DAY_OF_WEEK)
            if (diaSemana != Calendar.SUNDAY) {
                val etiqueta = "${nombres[diaSemana - 1]} " +
                        "${calendario.get(Calendar.DAY_OF_MONTH)}/${calendario.get(Calendar.MONTH) + 1}"
                lista.add(DiaOpcion(formatoIso.format(calendario.time), etiqueta))
            }
        }
        return lista
    }

    // ---------- conversión entre la API y Room ----------

    private fun ReservaResponse.aEntidad() = ReservaEntity(
        id = id,
        usuarioId = usuarioId.toInt(),
        servicio = servicios,
        precio = (total ?: 0.0).roundToInt(),
        fecha = fecha,
        hora = hora,
        estado = estado,
        nombrePeluquero = nombrePeluquero
    )

    private fun ReservaEntity.aRespuesta() = ReservaResponse(
        id = id,
        usuarioId = usuarioId.toLong(),
        nombreCliente = null,
        correoCliente = null,
        peluqueroId = null,
        nombrePeluquero = nombrePeluquero,
        servicios = servicio,
        total = precio.toDouble(),
        fecha = fecha,
        hora = hora,
        estado = estado,
        fechaCreacion = null
    )

    fun onServicioToggled(item: ItemPrecio) {
        val actuales = uiState.servicios
        val nuevos = if (actuales.contains(item)) actuales - item else actuales + item
        uiState = uiState.copy(servicios = nuevos, servicioError = null, errorMensaje = null)
    }

    // id null = sin preferencia
    fun onPeluqueroSelected(id: Long?, nombre: String) {
        uiState = uiState.copy(peluqueroId = id, peluqueroNombre = nombre, hora = "", errorMensaje = null)
        cargarDisponibilidad()
    }

    fun onFechaSelected(fecha: String) {
        uiState = uiState.copy(fecha = fecha, hora = "", fechaError = null, errorMensaje = null)
        cargarDisponibilidad()
    }

    fun onHoraSelected(hora: String) {
        uiState = uiState.copy(hora = hora, horaError = null, errorMensaje = null)
    }

    // pide a la API las horas libres del día (y del peluquero, si eligió uno)
    private fun cargarDisponibilidad() {
        val fecha = uiState.fecha
        val peluqueroId = uiState.peluqueroId
        if (fecha.isBlank()) return

        uiState = uiState.copy(cargandoHoras = true, horasDisponibles = emptyList())
        viewModelScope.launch {
            try {
                val resp = RetrofitClient.api.getDisponibilidad(fecha, peluqueroId)
                // si el usuario cambió el día o el peluquero mientras tanto, se ignora
                if (uiState.fecha == fecha && uiState.peluqueroId == peluqueroId) {
                    uiState = uiState.copy(
                        horasDisponibles = resp.horasDisponibles.orEmpty(),
                        cargandoHoras = false
                    )
                }
            } catch (e: HttpException) {
                uiState = uiState.copy(
                    cargandoHoras = false,
                    errorMensaje = leerMensaje(e) ?: "Error del servidor (${e.code()})."
                )
            } catch (e: IOException) {
                uiState = uiState.copy(
                    cargandoHoras = false,
                    errorMensaje = "No se pudo conectar con el servidor."
                )
            }
        }
    }

    // Carga las reservas desde la API y las guarda en Room.
    // Si no hay conexión, muestra las últimas que quedaron guardadas.
    fun cargarMisReservas(usuarioId: Int) {
        viewModelScope.launch {
            val dao = AppDatabase.getDatabase(getApplication()).reservaDao()
            try {
                val lista = RetrofitClient.api.getReservasUsuario(usuarioId.toLong())
                // las más nuevas primero
                val ordenadas = lista.sortedWith(
                    compareByDescending<ReservaResponse> { it.fecha }
                        .thenByDescending { it.hora }
                )

                // actualiza la caché de este usuario
                dao.borrarDeUsuario(usuarioId)
                dao.guardarReservas(ordenadas.map { it.aEntidad() })

                // si estaba el aviso de "sin conexión", se quita
                val limpiarAviso = uiState.errorMensaje == mensajeSinConexionConCache
                uiState = uiState.copy(
                    misReservas = ordenadas,
                    errorMensaje = if (limpiarAviso) null else uiState.errorMensaje
                )
            } catch (e: HttpException) {
                uiState = uiState.copy(
                    errorMensaje = leerMensaje(e) ?: "Error del servidor (${e.code()})."
                )
            } catch (e: IOException) {
                val guardadas = dao.reservasGuardadas(usuarioId).map { it.aRespuesta() }
                uiState = uiState.copy(
                    misReservas = guardadas,
                    errorMensaje = if (guardadas.isEmpty()) {
                        "No se pudo conectar con el servidor."
                    } else {
                        mensajeSinConexionConCache
                    }
                )
            }
        }
    }

    fun onAgendarClick(context: Context, usuarioId: Int, onSuccess: () -> Unit) {
        val state = uiState
        if (state.guardando) return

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

        uiState = state.copy(guardando = true, errorMensaje = null)

        viewModelScope.launch {
            try {
                // nombre y correo del cliente vienen de Room
                val usuario = AppDatabase.getDatabase(context).usuarioDao().getUserById(usuarioId)
                if (usuario == null) {
                    uiState = uiState.copy(errorMensaje = "No se encontró tu sesión. Vuelve a iniciar sesión.")
                    return@launch
                }

                RetrofitClient.api.crearReserva(
                    ReservaRequest(
                        usuarioId = usuarioId.toLong(),
                        nombreCliente = usuario.name,
                        correoCliente = usuario.email,
                        peluqueroId = state.peluqueroId,
                        nombrePeluquero = state.peluqueroNombre.ifBlank { null },
                        servicios = state.servicios.joinToString(", ") { it.nombre },
                        total = state.precioTotal,
                        fecha = state.fecha,
                        hora = state.hora
                    )
                )

                // limpia el formulario y recarga la lista (esto también actualiza la caché)
                uiState = AgendaModel(misReservas = uiState.misReservas)
                cargarMisReservas(usuarioId)
                onSuccess()
            } catch (e: HttpException) {
                when (e.code()) {
                    409 -> {
                        uiState = uiState.copy(
                            hora = "",
                            horaError = "Esa hora ya fue tomada, elige otra."
                        )
                        cargarDisponibilidad()
                    }
                    400 -> uiState = uiState.copy(
                        errorMensaje = leerMensaje(e) ?: "Revisa los datos ingresados"
                    )
                    401 -> uiState = uiState.copy(
                        errorMensaje = "Tu sesión venció. Cierra sesión y vuelve a entrar."
                    )
                    else -> uiState = uiState.copy(errorMensaje = "Error del servidor (${e.code()}).")
                }
            } catch (e: IOException) {
                uiState = uiState.copy(errorMensaje = "No se pudo conectar con el servidor.")
            } finally {
                uiState = uiState.copy(guardando = false)
            }
        }
    }

    fun cancelarReserva(reservaId: Long, usuarioId: Int) {
        viewModelScope.launch {
            try {
                RetrofitClient.api.cancelarReserva(reservaId)
                uiState = uiState.copy(errorMensaje = null)
                // recarga la lista (esto también actualiza la caché)
                cargarMisReservas(usuarioId)
                // la hora cancelada vuelve a quedar libre
                if (uiState.fecha.isNotBlank()) cargarDisponibilidad()
            } catch (e: HttpException) {
                when (e.code()) {
                    409 -> uiState = uiState.copy(errorMensaje = "Esta reserva ya no se puede cancelar.")
                    404 -> uiState = uiState.copy(errorMensaje = "No se encontró la reserva.")
                    401 -> uiState = uiState.copy(
                        errorMensaje = "Tu sesión venció. Cierra sesión y vuelve a entrar."
                    )
                    else -> uiState = uiState.copy(errorMensaje = "Error del servidor (${e.code()}).")
                }
            } catch (e: IOException) {
                uiState = uiState.copy(errorMensaje = "No se pudo conectar con el servidor.")
            }
        }
    }

    // ---------- reprogramar ----------

    // reserva que se está reprogramando (null = diálogo cerrado)
    var reservaAReprogramar by mutableStateOf<ReservaResponse?>(null)
        private set
    var nuevaFecha by mutableStateOf("")
        private set
    var nuevaHora by mutableStateOf("")
        private set
    var horasReprogramar by mutableStateOf<List<String>>(emptyList())
        private set
    var cargandoReprogramar by mutableStateOf(false)
        private set
    var errorReprogramar by mutableStateOf<String?>(null)
        private set

    fun abrirReprogramar(reserva: ReservaResponse) {
        reservaAReprogramar = reserva
        nuevaFecha = ""
        nuevaHora = ""
        horasReprogramar = emptyList()
        errorReprogramar = null
    }

    fun cerrarReprogramar() {
        reservaAReprogramar = null
    }

    // horas libres del nuevo día con el mismo peluquero de la reserva
    fun onFechaReprogramar(fecha: String) {
        val reserva = reservaAReprogramar ?: return
        nuevaFecha = fecha
        nuevaHora = ""
        errorReprogramar = null
        cargandoReprogramar = true
        viewModelScope.launch {
            try {
                val resp = RetrofitClient.api.getDisponibilidad(fecha, reserva.peluqueroId)
                if (nuevaFecha == fecha) horasReprogramar = resp.horasDisponibles.orEmpty()
            } catch (e: HttpException) {
                errorReprogramar = leerMensaje(e) ?: "Error del servidor (${e.code()})."
            } catch (e: IOException) {
                errorReprogramar = "No se pudo conectar con el servidor."
            } finally {
                cargandoReprogramar = false
            }
        }
    }

    fun onHoraReprogramar(hora: String) {
        nuevaHora = hora
        errorReprogramar = null
    }

    fun confirmarReprogramar(usuarioId: Int) {
        val reserva = reservaAReprogramar ?: return
        if (nuevaFecha.isBlank() || nuevaHora.isBlank()) {
            errorReprogramar = "Elige el nuevo día y la hora."
            return
        }
        cargandoReprogramar = true
        viewModelScope.launch {
            try {
                RetrofitClient.api.reprogramarReserva(reserva.id, ReprogramarRequest(nuevaFecha, nuevaHora))
                reservaAReprogramar = null
                // recarga la lista (esto también actualiza la caché)
                cargarMisReservas(usuarioId)
                if (uiState.fecha.isNotBlank()) cargarDisponibilidad()
            } catch (e: HttpException) {
                val mensaje = when (e.code()) {
                    409 -> leerMensaje(e) ?: "Esa hora ya no está libre, elige otra."
                    401 -> "Tu sesión venció. Cierra sesión y vuelve a entrar."
                    else -> leerMensaje(e) ?: "Error del servidor (${e.code()})."
                }
                // la hora pudo haberse ocupado: se vuelven a pedir las libres
                if (e.code() == 409) onFechaReprogramar(nuevaFecha)
                errorReprogramar = mensaje
            } catch (e: IOException) {
                errorReprogramar = "No se pudo conectar con el servidor."
            } finally {
                cargandoReprogramar = false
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