package com.example.myapp1.network

import com.example.myapp1.network.model.ActualizarUsuarioRequest
import com.example.myapp1.network.model.AuthResponse
import com.example.myapp1.network.model.Bloqueo
import com.example.myapp1.network.model.CancelarRequest
import com.example.myapp1.network.model.ConsumoRequest
import com.example.myapp1.network.model.ConsumoResponse
import com.example.myapp1.network.model.DisponibilidadResponse
import com.example.myapp1.network.model.LoginRequest
import com.example.myapp1.network.model.Material
import com.example.myapp1.network.model.Peluquero
import com.example.myapp1.network.model.RegistroRequest
import com.example.myapp1.network.model.ReprogramarRequest
import com.example.myapp1.network.model.ReservaRequest
import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.network.model.Servicio
import com.example.myapp1.network.model.UsuarioResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Rutas relativas a BASE_URL (gateway): http://<IP de AWS>/api/
interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequest): AuthResponse

    @GET("usuarios/{id}")
    suspend fun getUsuario(@Path("id") id: Long): UsuarioResponse

    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body request: ActualizarUsuarioRequest
    ): UsuarioResponse

    @GET("servicios")
    suspend fun getServicios(): List<Servicio>

    @GET("peluqueros")
    suspend fun getPeluqueros(): List<Peluquero>

    // peluqueroId null = horas con al menos un peluquero libre
    @GET("reservas/disponibilidad")
    suspend fun getDisponibilidad(
        @Query("fecha") fecha: String,
        @Query("peluqueroId") peluqueroId: Long?
    ): DisponibilidadResponse

    @POST("reservas")
    suspend fun crearReserva(@Body request: ReservaRequest): ReservaResponse

    @GET("reservas/{id}")
    suspend fun getReserva(@Path("id") id: Long): ReservaResponse

    @GET("reservas/usuario/{usuarioId}")
    suspend fun getReservasUsuario(@Path("usuarioId") usuarioId: Long): List<ReservaResponse>

    @PUT("reservas/{id}/cancelar")
    suspend fun cancelarReserva(@Path("id") id: Long): ReservaResponse

    // cambia el día y la hora (409 si el nuevo horario no está libre)
    @PUT("reservas/{id}/reprogramar")
    suspend fun reprogramarReserva(
        @Path("id") id: Long,
        @Body request: ReprogramarRequest
    ): ReservaResponse

    // staff: marca la reserva como ATENDIDA (409 si no está PENDIENTE)
    @PUT("reservas/{id}/atender")
    suspend fun atenderReserva(@Path("id") id: Long): ReservaResponse

    // ---------- staff ----------

    // el staff inicia sesión con el mismo correo con el que está registrado como peluquero
    @GET("peluqueros/correo/{correo}")
    suspend fun getPeluqueroPorCorreo(@Path("correo") correo: String): Peluquero

    // reservas de un día de un peluquero (agenda del staff)
    @GET("reservas/agenda")
    suspend fun getAgenda(
        @Query("fecha") fecha: String,
        @Query("peluqueroId") peluqueroId: Long
    ): List<ReservaResponse>

    // el staff cancela una reserva indicando el motivo (400 si no hay motivo)
    @PUT("reservas/{id}/cancelar")
    suspend fun cancelarReservaStaff(
        @Path("id") id: Long,
        @Body request: CancelarRequest
    ): ReservaResponse

    // el cliente no llegó (409 si la reserva no está PENDIENTE)
    @PUT("reservas/{id}/no-asistio")
    suspend fun marcarNoAsistio(@Path("id") id: Long): ReservaResponse

    // historial de ventas: reservas ATENDIDAS del peluquero
    @GET("reservas/peluquero/{peluqueroId}/atendidas")
    suspend fun getAtendidas(@Path("peluqueroId") peluqueroId: Long): List<ReservaResponse>

    @GET("materiales")
    suspend fun getMateriales(): List<Material>

    // el consumo queda PENDIENTE hasta que el admin lo apruebe
    @POST("consumos")
    suspend fun registrarConsumo(@Body request: ConsumoRequest): ConsumoResponse

    @GET("consumos/staff/{staffId}")
    suspend fun getConsumosStaff(@Path("staffId") staffId: Long): List<ConsumoResponse>

    @GET("bloqueos")
    suspend fun getBloqueos(
        @Query("fecha") fecha: String,
        @Query("peluqueroId") peluqueroId: Long
    ): List<Bloqueo>

    // 409 si ya hay una reserva en ese turno
    @POST("bloqueos")
    suspend fun crearBloqueo(@Body bloqueo: Bloqueo): Bloqueo

    // el backend no devuelve nada, por eso se usa Response
    @DELETE("bloqueos/{id}")
    suspend fun eliminarBloqueo(@Path("id") id: Long): Response<Unit>
}
