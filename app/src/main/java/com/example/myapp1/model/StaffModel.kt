package com.example.myapp1.model

import com.example.myapp1.network.model.Bloqueo
import com.example.myapp1.network.model.ConsumoResponse
import com.example.myapp1.network.model.Material
import com.example.myapp1.network.model.ReservaResponse
import kotlin.math.roundToInt

// Estado de las pantallas del staff (agenda, insumos, historial y turnos)
data class StaffModel(
    // peluquero que corresponde al staff que inició sesión
    val peluqueroId: Long? = null,
    val peluqueroNombre: String = "",
    val cargando: Boolean = false,

    // reservas de hoy (las usa Insumos para asociar el material a una reserva)
    val agendaHoy: List<ReservaResponse> = emptyList(),

    // mi agenda: el día elegido con sus reservas y bloqueos
    val fechaAgenda: String = "",
    val agendaDia: List<ReservaResponse> = emptyList(),
    val bloqueosDia: List<Bloqueo> = emptyList(),

    // historial de ventas
    val atendidas: List<ReservaResponse> = emptyList(),

    // insumos
    val materiales: List<Material> = emptyList(),
    val misConsumos: List<ConsumoResponse> = emptyList(),
    val materialId: Long? = null,
    val cantidad: String = "",
    // reserva en la que se usó el material (null = ninguna)
    val reservaId: Long? = null,
    val comentario: String = "",
    val guardandoConsumo: Boolean = false,

    // turnos
    val fechaTurnos: String = "",
    val bloqueos: List<Bloqueo> = emptyList(),
    val horasOcupadas: List<String> = emptyList(),
    // hora -> nombre del cliente que la reservó
    val nombresTurno: Map<String, String> = emptyMap(),

    // mensajes
    val errorMensaje: String? = null,
    val mensajeExito: String? = null,
    val materialError: String? = null,
    val cantidadError: String? = null
) {
    // lo vendido hoy = reservas de hoy que ya se atendieron
    val totalHoy: Int
        get() = agendaHoy.filter { it.estado == "ATENDIDA" }.sumOf { (it.total ?: 0.0).roundToInt() }

    // lo atendido en el día elegido en "Mi agenda"
    val totalDia: Int
        get() = agendaDia.filter { it.estado == "ATENDIDA" }.sumOf { (it.total ?: 0.0).roundToInt() }

    val totalHistorial: Int
        get() = atendidas.sumOf { (it.total ?: 0.0).roundToInt() }

    val materialElegido: Material?
        get() = materiales.firstOrNull { it.id == materialId }
}
