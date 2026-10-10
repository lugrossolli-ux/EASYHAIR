package com.example.myapp1.network

import com.example.myapp1.network.model.AuthResponse
import com.example.myapp1.network.model.LoginRequest
import retrofit2.http.Body
import retrofit2.http.POST

// Rutas relativas a BASE_URL (gateway): http://<host>:8080/api/v1/
interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse
}
