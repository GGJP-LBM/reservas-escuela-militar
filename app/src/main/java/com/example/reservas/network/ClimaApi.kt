package com.example.reservas.network

import retrofit2.http.GET
import retrofit2.http.Query

interface ClimaApi {

    //Se pide el clima actual de unas coordenadas
    //se arma esta URL : https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=..

    @GET("v1/forecast")
    suspend fun obtenerClima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") actual: String = "temperature_2m,wind_speed_10m,weather_code"
    ): ClimaResponse
}