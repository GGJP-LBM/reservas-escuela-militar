package com.example.reservas.network

import  com.google.gson.annotations.SerializedName

//Respuesta completa de la API

data class ClimaResponse(
    val latitude: Double?,
    val longitude: Double?,
    val current: ClimaActual?
)

data class  ClimaActual(
    val time: String?,
    @SerializedName("temperature_2m") val temperatura: Double?,
    @SerializedName("wind_speed_10m") val vientoKmh: Double?,
    @SerializedName("weather_code") val codigoClima: Int?
)