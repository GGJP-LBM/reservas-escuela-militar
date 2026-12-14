// RESPONSABLE: Luis Romero
// MODELOS del contrato de autenticación: copian el JSON que recibe y devuelve /api/auth del backend.
package com.example.reservas.network

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val clave: String,
    val palabraSecreta: String,
    val rol: String                    // nombre del enum Rol (el backend no acepta ADMINISTRADOR)
)

data class LoginRequest(
    val correo: String,
    val clave: String
)

data class RecuperarClaveRequest(
    val correo: String,
    val palabraSecreta: String,
    val nuevaClave: String
)

data class PerfilRequest(
    val nombre: String,
    val claveActual: String? = null,   // solo se envían si el usuario quiere cambiar la clave
    val nuevaClave: String? = null
)

// La cuenta tal como la devuelve el backend: nunca incluye la clave
data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

data class LoginResponse(
    val token: String,
    val usuario: UsuarioDto
)
