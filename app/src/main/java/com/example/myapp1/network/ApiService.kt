package com.example.myapp1.network

import com.example.myapp1.network.model.ActualizarUsuarioRequest
import com.example.myapp1.network.model.AuthResponse
import com.example.myapp1.network.model.DisponibilidadResponse
import com.example.myapp1.network.model.LoginRequest
import com.example.myapp1.network.model.Peluquero
import com.example.myapp1.network.model.RegistroRequest
import com.example.myapp1.network.model.ReservaRequest
import com.example.myapp1.network.model.ReservaResponse
import com.example.myapp1.network.model.Servicio
import com.example.myapp1.network.model.UsuarioResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Rutas relativas a BASE_URL (gateway): http://<host>:8080/api/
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

    // staff: marca la reserva como ATENDIDA (409 si no está PENDIENTE)
    @PUT("reservas/{id}/atender")
    suspend fun atenderReserva(@Path("id") id: Long): ReservaResponse
}