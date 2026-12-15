// RESPONSABLE: Luis Romero
// REPOSITORY de autenticación: coordina las tres fuentes de datos de una cuenta.
// - Backend (AuthRemoteRepository): cuentas y credenciales. Es quien decide si la clave es correcta.
// - Room (Repository): copia local del perfil y ruta de la foto.
// - AlmacenSesion: token de la sesión, cifrado en el teléfono.
// El AuthViewModel solo conversa con esta clase y siempre recibe un Result (nunca excepciones).
package com.example.reservas.data

import android.database.sqlite.SQLiteException
import com.example.reservas.model.Rol
import com.example.reservas.model.Usuario
import com.example.reservas.network.SesionActiva

class AuthRepository(
    private val remoto: AuthRemoteRepository,
    private val local: Repository,
    private val almacen: AlmacenSesion
) {

    suspend fun registrar(
        nombre: String, correo: String, clave: String, palabraSecreta: String, rol: Rol
    ): Result<Unit> = remoto.registrar(nombre, correo, clave, palabraSecreta, rol).map { }

    // Comprueba correo y clave en el backend. Si son correctos guarda el token cifrado y el perfil local.
    suspend fun iniciarSesion(correo: String, clave: String): Result<Usuario> =
        remoto.iniciarSesion(correo, clave).map { sesion ->
            almacen.guardarToken(sesion.token)
            SesionActiva.token = sesion.token
            guardarPerfilLocal(sesion.usuario)
        }

    // Reabre la sesión guardada en el teléfono (ingreso con huella). El backend confirma que el token
    // sigue vigente y que pertenece a la cuenta esperada; si no, la sesión guardada se descarta.
    suspend fun restaurarSesion(correoEsperado: String): Result<Usuario> {
        val token = almacen.leerToken()
            ?: return Result.failure(ErrorServidor(401, MENSAJE_SESION_VENCIDA))
        SesionActiva.token = token
        val resultado = remoto.perfil()
        val usuario = resultado.getOrNull()
        return when {
            usuario != null && usuario.correo.equals(correoEsperado, ignoreCase = true) ->
                Result.success(guardarPerfilLocal(usuario))

            usuario != null -> {
                // El token guardado es de otra cuenta: no se abre la sesión con la huella
                SesionActiva.token = null
                Result.failure(ErrorServidor(401, MENSAJE_SESION_VENCIDA))
            }

            else -> {
                SesionActiva.token = null
                val error = resultado.exceptionOrNull()
                if (error is ErrorServidor && error.codigo == 401) {
                    // El backend ya no reconoce el token: se borra del teléfono
                    almacen.borrarToken()
                    Result.failure(ErrorServidor(401, MENSAJE_SESION_VENCIDA))
                } else {
                    Result.failure(error ?: Exception("No se pudo restaurar la sesión"))
                }
            }
        }
    }

    suspend fun recuperarClave(correo: String, palabraSecreta: String, nuevaClave: String): Result<Unit> =
        remoto.recuperarClave(correo, palabraSecreta, nuevaClave)

    // Cambia el nombre (y la clave, si llega nuevaClave) en el backend y actualiza la copia local
    suspend fun actualizarPerfil(
        actual: Usuario, nombre: String, claveActual: String?, nuevaClave: String?
    ): Result<Usuario> =
        remoto.actualizarPerfil(nombre, claveActual, nuevaClave).map { delServidor ->
            val actualizado = delServidor.copy(fotoPath = actual.fotoPath)
            try {
                local.actualizarUsuario(actualizado)
            } catch (e: SQLiteException) {
                // El cambio ya quedó en el backend; la copia local se corrige en el próximo inicio de sesión
            }
            actualizado
        }

    // La foto de perfil solo existe en este teléfono: se guarda su ruta en Room.
    // Con ruta = null el perfil queda sin foto.
    suspend fun actualizarFoto(usuario: Usuario, ruta: String?): Result<Usuario> {
        val actualizado = usuario.copy(fotoPath = ruta)
        return try {
            local.actualizarUsuario(actualizado)
            Result.success(actualizado)
        } catch (e: SQLiteException) {
            Result.failure(Exception(MENSAJE_ERROR_BD))
        }
    }

    // conservarParaHuella = true: la sesión queda guardada (cifrada) para volver a entrar con la huella.
    // conservarParaHuella = false: se avisa al backend para que invalide el token y se borra del teléfono.
    suspend fun cerrarSesion(conservarParaHuella: Boolean) {
        if (!conservarParaHuella) {
            // Si no hay conexión el token igual se borra del teléfono; en el backend vence solo
            remoto.cerrarSesion()
            almacen.borrarToken()
        }
        SesionActiva.token = null
    }

    // Guarda en Room el perfil que entregó el backend, conservando la foto que ya tenía ese correo
    // (incluida la de las cuentas antiguas que venían de la versión 2 de la base).
    private suspend fun guardarPerfilLocal(delServidor: Usuario): Usuario =
        try {
            val previo = local.buscarUsuarioPorCorreo(delServidor.correo)
            val combinado = delServidor.copy(fotoPath = previo?.fotoPath)
            if (previo != null && previo.id != combinado.id) local.borrarUsuario(previo)
            local.guardarUsuario(combinado)
            combinado
        } catch (e: SQLiteException) {
            // Si Room falla la sesión igual se abre con los datos del backend (sin foto local)
            delServidor
        }

    companion object {
        const val MENSAJE_SESION_VENCIDA = "La sesión guardada venció. Ingresa con tu clave"
        const val MENSAJE_ERROR_BD = "No se pudo acceder a la base de datos del teléfono"
    }
}
