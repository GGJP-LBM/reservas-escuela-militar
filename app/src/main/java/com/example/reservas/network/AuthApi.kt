// RESPONSABLE: Luis Romero
// SERVICIO de autenticación: una función por cada endpoint de /api/auth del backend.
// La cabecera Authorization la agrega RetrofitClient con el token de SesionActiva.
package com.example.reservas.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApi {

    @POST("api/auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioDto

    @POST("api/auth/login")
    suspend fun iniciarSesion(@Body datos: LoginRequest): LoginResponse

    // Responde 204 sin cuerpo
    @POST("api/auth/recuperar")
    suspend fun recuperarClave(@Body datos: RecuperarClaveRequest): Response<Unit>

    // Responde 204 sin cuerpo
    @POST("api/auth/logout")
    suspend fun cerrarSesion(): Response<Unit>

    @GET("api/auth/perfil")
    suspend fun perfil(): UsuarioDto

    @PUT("api/auth/perfil")
    suspend fun actualizarPerfil(@Body datos: PerfilRequest): UsuarioDto
}
