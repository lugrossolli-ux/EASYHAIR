package com.example.myapp1.network

import com.example.myapp1.network.model.AuthResponse
import com.example.myapp1.network.model.LoginRequest
import com.example.myapp1.network.model.Peluquero
import com.example.myapp1.network.model.RegistroRequest
import com.example.myapp1.network.model.Servicio
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Rutas relativas a BASE_URL (gateway): http://<host>:8080/api/
interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequest): AuthResponse

    // Públicos: no piden token
    @GET("servicios")
    suspend fun getServicios(): List<Servicio>

    @GET("peluqueros")
    suspend fun getPeluqueros(): List<Peluquero>
}