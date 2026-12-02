// RESPONSABLE: Bastián Henríquez
// RETROFIT: fábrica de clientes HTTP. Se usa tanto para la API externa como para los microservicios.
package com.example.reservas.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    const val BASE_URL_MS = "http://10.0.2.2:8080/"

    // Muestra en Logcat cada petición y respuesta (útil para depurar)
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Cliente HTTP base: si el servidor no responde en 15 s, falla en vez de quedarse colgado
    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // Crea un Retrofit para una dirección base. La baseUrl DEBE terminar en "/"
    fun crear(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}