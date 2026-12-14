// RESPONSABLE: Bastián Henríquez
// RETROFIT: fábrica de clientes HTTP. Se usa tanto para la API externa como para el backend.
package com.example.reservas.network

import com.example.reservas.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Agrega "Authorization: Bearer <token>" SOLO a las peticiones que van al backend propio.
// A la API externa del clima (Open-Meteo) nunca se le envía el token de la sesión.
// Está separada del objeto RetrofitClient para poder probarla con pruebas unitarias.
internal fun conTokenDeSesion(peticion: Request, token: String?, hostBackend: String): Request {
    if (token.isNullOrBlank() || peticion.url.host != hostBackend) return peticion
    return peticion.newBuilder()
        .header("Authorization", "Bearer $token")
        .build()
}

object RetrofitClient {
    const val BASE_URL_MS = "http://10.0.2.2:8080/"

    private val hostBackend = BASE_URL_MS.toHttpUrl().host

    // Registro de peticiones en Logcat, solo en la versión de depuración y sin el cuerpo:
    // el cuerpo del login lleva la clave y no debe quedar escrito en los registros.
    // La cabecera Authorization (token) se oculta siempre.
    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        redactHeader("Authorization")
    }

    // Pone el token de la sesión abierta (SesionActiva) en cada petición al backend
    private val autorizacion = Interceptor { cadena ->
        cadena.proceed(conTokenDeSesion(cadena.request(), SesionActiva.token, hostBackend))
    }

    // Cliente HTTP base: si el servidor no responde en 15 s, falla en vez de quedarse colgado
    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(autorizacion)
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
