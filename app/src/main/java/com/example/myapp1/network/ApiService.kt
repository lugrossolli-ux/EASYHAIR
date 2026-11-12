package com.example.myapp1.network

import com.example.myapp1.network.model.AuthResponse
import com.example.myapp1.network.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST
import com.example.myapp1.network.model.RegistroRequest

// Rutas relativas a BASE_URL (gateway): http://<host>:8080/api/
interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/registro")
    suspend fun registro(@Body request: RegistroRequest): AuthResponse
}