package com.example.myapp1.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // 10.0.2.2 = el localhost del PC visto desde el emulador de Android.
    // En un celular físico, reemplazar por la IP local del PC (ej: 192.168.1.20).
    private const val BASE_URL = "http://10.0.2.2:8080/api/v1/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
