// SERVICIO de recintos: una función por cada endpoint de /api/recintos del microservicio.
package com.example.reservas.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RecintoApi {

    @GET("api/recintos")
    suspend fun listar(): List<RecintoDto>

    @GET("api/recintos/{id}")
    suspend fun obtener(@Path("id") id: Long): RecintoDto

    @POST("api/recintos")
    suspend fun crear(@Body recinto: RecintoDto): RecintoDto

    @PUT("api/recintos/{id}")
    suspend fun modificar(@Path("id") id: Long, @Body recinto: RecintoDto): RecintoDto

    // Responde 204 sin cuerpo, por eso se usa Response<Unit> (igual que en ReservaApi)
    @DELETE("api/recintos/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}