// RESPONSABLE: Luis Romero
// REPOSITORY REMOTO de autenticación: único punto de acceso a /api/auth del backend.
// Hereda de RepositorioRemoto la traducción de errores de red/HTTP a Result.
package com.example.reservas.data

import com.example.reservas.model.Rol
import com.example.reservas.model.Usuario
import com.example.reservas.network.AuthApi
import com.example.reservas.network.LoginRequest
import com.example.reservas.network.PerfilRequest
import com.example.reservas.network.RecuperarClaveRequest
import com.example.reservas.network.RegistroRequest
import com.example.reservas.network.RetrofitClient
import com.example.reservas.network.UsuarioDto

// Lo que devuelve un inicio de sesión correcto
data class SesionRemota(val token: String, val usuario: Usuario)

class AuthRemoteRepository(
    // Por defecto usa la API real. En las pruebas unitarias se le pasa una API falsa (mock).
    private val api: AuthApi = RetrofitClient
        .crear(RetrofitClient.BASE_URL_MS)
        .create(AuthApi::class.java)
) : RepositorioRemoto() {

    // POST /api/auth/registro
    suspend fun registrar(
        nombre: String, correo: String, clave: String, palabraSecreta: String, rol: Rol
    ): Result<Usuario> = llamar {
        api.registrar(RegistroRequest(nombre, correo, clave, palabraSecreta, rol.name)).aUsuario()
    }

    // POST /api/auth/login
    suspend fun iniciarSesion(correo: String, clave: String): Result<SesionRemota> = llamar {
        val respuesta = api.iniciarSesion(LoginRequest(correo, clave))
        SesionRemota(respuesta.token, respuesta.usuario.aUsuario())
    }

    // POST /api/auth/recuperar (responde 204 sin cuerpo)
    suspend fun recuperarClave(correo: String, palabraSecreta: String, nuevaClave: String): Result<Unit> =
        llamar { exigirExito(api.recuperarClave(RecuperarClaveRequest(correo, palabraSecreta, nuevaClave))) }

    // GET /api/auth/perfil (sirve para comprobar que el token guardado sigue vigente)
    suspend fun perfil(): Result<Usuario> = llamar { api.perfil().aUsuario() }

    // PUT /api/auth/perfil
    suspend fun actualizarPerfil(nombre: String, claveActual: String?, nuevaClave: String?): Result<Usuario> =
        llamar { api.actualizarPerfil(PerfilRequest(nombre, claveActual, nuevaClave)).aUsuario() }

    // POST /api/auth/logout (responde 204 sin cuerpo)
    suspend fun cerrarSesion(): Result<Unit> = llamar { exigirExito(api.cerrarSesion()) }
}

// Convierte la cuenta del servidor (id Long) en la que usa la app (id Int). La foto es solo local.
fun UsuarioDto.aUsuario() = Usuario(
    id = id.toInt(),
    nombre = nombre,
    correo = correo,
    rol = rol
)
