package com.example.myapp1.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapp1.model.DiaOpcion
import com.example.myapp1.model.StaffModel
import com.example.myapp1.network.RetrofitClient
import com.example.myapp1.network.model.Bloqueo
import com.example.myapp1.network.model.CancelarRequest
import com.example.myapp1.network.model.ConsumoRequest
import com.example.myapp1.network.model.ReservaResponse
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// Un solo ViewModel para las pantallas del staff: así el peluquero se busca una vez
class StaffViewModel(application: Application) : AndroidViewModel(application) {

    var uiState by mutableStateOf(StaffModel())
        private set

    private val zona = TimeZone.getTimeZone("America/Santiago")

    // datos del staff que inició sesión (vienen de Room)
    private var correoStaff = ""
    private var usuarioId = 0
    private var nombreStaff = ""

    // horario de atención: el mismo de reservas-service
    val horas = listOf("10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00", "17:00", "18:00")

    // turnos: hoy y los próximos días, sin domingos
    val diasTurnos: List<DiaOpcion> = generarDias()

    private val sinConexion = "No se pudo conectar con el servidor."

    private fun formato(patron: String, locale: Locale = Locale.US) =
        SimpleDateFormat(patron, locale).apply { timeZone = zona }

    fun hoy(): String = formato("yyyy-MM-dd").format(Calendar.getInstance(zona).time)

    // ej: "jueves 12 de noviembre"
    fun hoyLegible(): String =
        formato("EEEE d 'de' MMMM", Locale.forLanguageTag("es-CL")).format(Calendar.getInstance(zona).time)

    private fun generarDias(): List<DiaOpcion> {
        val calendario = Calendar.getInstance(zona)
        val nombres = arrayOf("Dom", "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb")
        val lista = mutableListOf<DiaOpcion>()
        val fechaHoy = hoy()
        while (lista.size < 7) {
            val diaSemana = calendario.get(Calendar.DAY_OF_WEEK)
            if (diaSemana != Calendar.SUNDAY) {
                val fecha = formato("yyyy-MM-dd").format(calendario.time)
                val etiqueta = if (fecha == fechaHoy) "Hoy" else
                    "${nombres[diaSemana - 1]} ${calendario.get(Calendar.DAY_OF_MONTH)}/${calendario.get(Calendar.MONTH) + 1}"
                lista.add(DiaOpcion(fecha, etiqueta))
            }
            calendario.add(Calendar.DAY_OF_YEAR, 1)
        }
        return lista
    }

    // Se llama desde NavGraph cuando hay un staff con sesión.
    // Busca qué peluquero es, usando el correo con el que inició sesión.
    fun iniciar(correo: String, id: Int, nombre: String) {
        if (correo == correoStaff && uiState.peluqueroId != null) return

        correoStaff = correo
        usuarioId = id
        nombreStaff = nombre
        uiState = StaffModel(cargando = true)

        viewModelScope.launch {
            try {
                val peluquero = RetrofitClient.api.getPeluqueroPorCorreo(correo)
                uiState = uiState.copy(
                    peluqueroId = peluquero.id,
                    peluqueroNombre = peluquero.nombre,
                    cargando = false
                )
            } catch (e: HttpException) {
                uiState = uiState.copy(
                    cargando = false,
                    errorMensaje = if (e.code() == 404) {
                        "Tu cuenta de staff no está asociada a un peluquero. Pídele al administrador que te agregue."
                    } else {
                        mensajeDe(e)
                    }
                )
            } catch (e: IOException) {
                uiState = uiState.copy(cargando = false, errorMensaje = sinConexion)
            }
        }
    }

    fun limpiarMensajes() {
        uiState = uiState.copy(errorMensaje = null, mensajeExito = null)
    }

    // ---------- mi agenda ----------

    fun onFechaAgendaSelected(fecha: String) {
        uiState = uiState.copy(fechaAgenda = fecha, errorMensaje = null, mensajeExito = null)
        cargarAgenda()
    }

    // reservas y bloqueos del día elegido (por defecto hoy)
    fun cargarAgenda() {
        val peluqueroId = uiState.peluqueroId ?: return
        val fecha = uiState.fechaAgenda.ifBlank { hoy() }
        uiState = uiState.copy(fechaAgenda = fecha, cargando = true, errorMensaje = null)
        llamar {
            val reservas = RetrofitClient.api.getAgenda(fecha, peluqueroId).sortedBy { it.hora }
            val bloqueos = RetrofitClient.api.getBloqueos(fecha, peluqueroId).sortedBy { it.hora }
            // si el staff cambió de día mientras tanto, se ignora
            uiState = if (uiState.fechaAgenda == fecha) {
                uiState.copy(
                    agendaDia = reservas,
                    bloqueosDia = bloqueos,
                    agendaHoy = if (fecha == hoy()) reservas else uiState.agendaHoy,
                    cargando = false
                )
            } else {
                uiState.copy(cargando = false)
            }
        }
    }

    // el cliente no llegó: la reserva pasa a NO_ASISTIO
    fun marcarNoAsistio(reservaId: Long) {
        llamar {
            RetrofitClient.api.marcarNoAsistio(reservaId)
            uiState = uiState.copy(mensajeExito = "La reserva #$reservaId quedó como \"No asistió\".")
            cargarAgenda()
        }
    }

    // la peluquería cancela la hora (el cliente verá el motivo en "Mis horas agendadas")
    fun cancelarComoStaff(reservaId: Long, motivo: String) {
        if (motivo.isBlank()) {
            uiState = uiState.copy(errorMensaje = "Indica el motivo de la cancelación.")
            return
        }
        uiState = uiState.copy(errorMensaje = null, mensajeExito = null)
        llamar {
            RetrofitClient.api.cancelarReservaStaff(reservaId, CancelarRequest(motivo.trim()))
            uiState = uiState.copy(mensajeExito = "Se canceló la reserva #$reservaId.")
            cargarAgenda()
        }
    }

    // ---------- historial de ventas ----------

    fun cargarHistorial() {
        val peluqueroId = uiState.peluqueroId ?: return
        uiState = uiState.copy(cargando = true, errorMensaje = null)
        llamar {
            val lista = RetrofitClient.api.getAtendidas(peluqueroId)
            // las más nuevas primero
            val ordenadas = lista.sortedWith(
                compareByDescending<ReservaResponse> { it.fecha }.thenByDescending { it.hora }
            )
            uiState = uiState.copy(atendidas = ordenadas, cargando = false)
        }
    }

    // ---------- insumos ----------

    // materiales para el formulario, mis registros y las reservas de hoy (para asociarlas)
    fun cargarInsumos() {
        val peluqueroId = uiState.peluqueroId ?: return
        uiState = uiState.copy(cargando = true, errorMensaje = null)
        llamar {
            val materiales = RetrofitClient.api.getMateriales().filter { it.activo != false }
            val consumos = RetrofitClient.api.getConsumosStaff(usuarioId.toLong())
            val agenda = RetrofitClient.api.getAgenda(hoy(), peluqueroId)
            uiState = uiState.copy(
                materiales = materiales,
                misConsumos = consumos.sortedByDescending { it.id },
                agendaHoy = agenda.sortedBy { it.hora },
                cargando = false
            )
        }
    }

    fun onMaterialSelected(id: Long) {
        uiState = uiState.copy(materialId = id, materialError = null, mensajeExito = null)
    }

    // solo números, máximo 5 dígitos
    fun onCantidadChanged(valor: String) {
        uiState = uiState.copy(
            cantidad = valor.filter { it.isDigit() }.take(5),
            cantidadError = null,
            mensajeExito = null
        )
    }

    fun onReservaSelected(id: Long?) {
        uiState = uiState.copy(reservaId = id)
    }

    fun onComentarioChanged(valor: String) {
        uiState = uiState.copy(comentario = valor.take(150))
    }

    fun registrarConsumo() {
        val state = uiState
        if (state.guardandoConsumo) return

        // validaciones
        val cantidad = state.cantidad.toIntOrNull()
        val materialError = if (state.materialId == null) "Elige un material." else null
        val cantidadError = if (cantidad == null || cantidad <= 0) "Ingresa una cantidad mayor a 0." else null
        if (materialError != null || cantidadError != null) {
            uiState = state.copy(materialError = materialError, cantidadError = cantidadError)
            return
        }
        val materialId = state.materialId ?: return
        val cantidadOk = cantidad ?: return

        uiState = state.copy(guardandoConsumo = true, errorMensaje = null, mensajeExito = null)
        llamar {
            RetrofitClient.api.registrarConsumo(
                ConsumoRequest(
                    materialId = materialId,
                    cantidad = cantidadOk,
                    reservaId = state.reservaId,
                    staffId = usuarioId.toLong(),
                    nombreStaff = state.peluqueroNombre.ifBlank { nombreStaff },
                    comentario = state.comentario.ifBlank { null }
                )
            )
            val consumos = RetrofitClient.api.getConsumosStaff(usuarioId.toLong())
            // limpia el formulario y actualiza "Mis registros"
            uiState = uiState.copy(
                materialId = null,
                cantidad = "",
                reservaId = null,
                comentario = "",
                guardandoConsumo = false,
                misConsumos = consumos.sortedByDescending { it.id },
                mensajeExito = "Registro enviado. Queda pendiente hasta que el administrador lo apruebe."
            )
        }
    }

    // ---------- turnos ----------

    fun onFechaTurnosSelected(fecha: String) {
        uiState = uiState.copy(fechaTurnos = fecha, errorMensaje = null, mensajeExito = null)
        cargarTurnos()
    }

    // bloqueos del día y horas que ya tienen una reserva (esas no se pueden bloquear)
    fun cargarTurnos() {
        val peluqueroId = uiState.peluqueroId ?: return
        val fecha = uiState.fechaTurnos
        if (fecha.isBlank()) return
        uiState = uiState.copy(cargando = true)
        llamar {
            val bloqueos = RetrofitClient.api.getBloqueos(fecha, peluqueroId)
            val reservas = RetrofitClient.api.getAgenda(fecha, peluqueroId)
            val activas = reservas.filter { it.estado == "PENDIENTE" || it.estado == "ATENDIDA" }
            val ocupadas = activas.map { it.hora }
            val nombres = activas.associate { it.hora to (it.nombreCliente ?: "Cliente") }
            // si el staff cambió de día mientras tanto, se ignora
            uiState = if (uiState.fechaTurnos == fecha) {
                uiState.copy(bloqueos = bloqueos, horasOcupadas = ocupadas, nombresTurno = nombres, cargando = false)
            } else {
                uiState.copy(cargando = false)
            }
        }
    }

    // si la hora está bloqueada la libera, si está libre la bloquea con el motivo
    fun cambiarBloqueo(hora: String, motivo: String = "No disponible") {
        val peluqueroId = uiState.peluqueroId ?: return
        val fecha = uiState.fechaTurnos
        if (fecha.isBlank()) return
        val existente = uiState.bloqueos.firstOrNull { it.hora == hora }

        uiState = uiState.copy(errorMensaje = null, mensajeExito = null)
        llamar {
            val idBloqueo = existente?.id
            if (idBloqueo != null) {
                val respuesta = RetrofitClient.api.eliminarBloqueo(idBloqueo)
                if (!respuesta.isSuccessful) throw HttpException(respuesta)
                uiState = uiState.copy(mensajeExito = "Se liberó el turno de las $hora.")
            } else {
                RetrofitClient.api.crearBloqueo(
                    Bloqueo(peluqueroId = peluqueroId, fecha = fecha, hora = hora, motivo = motivo.ifBlank { "No disponible" })
                )
                uiState = uiState.copy(mensajeExito = "Se bloqueó el turno de las $hora.")
            }
            cargarTurnos()
        }
    }

    // ---------- errores ----------

    // ejecuta una llamada a la API y, si falla, deja el mensaje en pantalla
    private fun llamar(bloque: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                bloque()
            } catch (e: HttpException) {
                uiState = uiState.copy(cargando = false, guardandoConsumo = false, errorMensaje = mensajeDe(e))
            } catch (e: IOException) {
                uiState = uiState.copy(cargando = false, guardandoConsumo = false, errorMensaje = sinConexion)
            }
        }
    }

    private fun mensajeDe(e: HttpException): String = when (e.code()) {
        401 -> "Tu sesión venció. Cierra sesión y vuelve a entrar."
        else -> leerMensaje(e) ?: "Error del servidor (${e.code()})."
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
