package com.example.studentlink.data.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    private const val BASE_URL = "https://studentmgmt-fastapi.onrender.com/"

    // Client HTTP con configuraciones de timeout
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    // Instancia de Retrofit
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient) // Agregar el cliente configurado
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Instancia del ApiService
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}