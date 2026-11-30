package com.example.reservas.data

import com.example.reservas.network.ClimaActual
import com.example.reservas.network.ClimaApi
import com.example.reservas.network.RetrofitClient

class ClimaRepository(
    //mock
    private val api: ClimaApi = RetrofitClient
        .crear("https://api.open-meteo.com/")
        .create(ClimaApi::class.java)

) {

    //devuelve el clima actual, o un error si falla el internet o si la API no responde bien
    suspend fun obtenerClima(latitud: Double, longitud: Double): Result<ClimaActual>{
        return try {
            val respuesta = api.obtenerClima(latitud, longitud)
            val actual = respuesta.current
            if (actual !=null) {
                Result.success(actual)
            }else{
                Result.failure(Exception("La API no devolvió el clima actual"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}