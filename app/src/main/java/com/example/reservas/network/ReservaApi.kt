package com.example.reservas.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ReservaApi {

    @GET("api/reservas")
    suspend fun listar(): List<ReservaDto>

    @GET("api/reservas/{id}")
    suspend fun obtener(@Path("id") id: Long): ReservaDto

    @GET("api/reservas/usuario/{usuarioId}")
    suspend fun porUsuario(@Path("usuarioId") usuarioId: Long): List<ReservaDto>

    @POST("api/reservas")
    suspend fun crear(@Body reserva: ReservaDto): ReservaDto

    @PUT("api/reservas/{id}")
    suspend fun modificar(@Path("id") id: Long, @Body reserva: ReservaDto): ReservaDto

    // Responde 204 sin cuerpo, por eso se usa Response<Unit> (así podemos revisar el código)
    @DELETE("api/reservas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    // Aprobar y rechazar son dos endpoints distintos y no llevan cuerpo
    @PATCH("api/reservas/{id}/aprobar")
    suspend fun aprobar(@Path("id") id: Long): ReservaDto

    @PATCH("api/reservas/{id}/rechazar")
    suspend fun rechazar(@Path("id") id: Long): ReservaDto
}