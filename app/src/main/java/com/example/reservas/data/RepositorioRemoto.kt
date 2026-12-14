// RESPONSABLE: Luis Romero
// Clase base de los repositorios que hablan con el backend (herencia).
// Antes ReservaRemoteRepository y RecintoRemoteRepository repetían el mismo código para traducir
// errores. Ahora ese código vive aquí una sola vez y lo heredan los tres repositorios remotos
// (reservas, recintos y autenticación).
package com.example.reservas.data

import com.example.reservas.network.ErrorApi
import com.google.gson.Gson
import com.google.gson.JsonParseException
import java.io.IOException
import retrofit2.HttpException
import retrofit2.Response

// Error que respondió el backend, con su código HTTP (401 = sin sesión, 403 = sin permiso, 409 = choque...)
class ErrorServidor(val codigo: Int, mensaje: String) : Exception(mensaje)

abstract class RepositorioRemoto {

    // Cada repositorio puede cambiar este mensaje si lo necesita
    protected open val mensajeSinConexion: String = "No se pudo conectar con el servidor"

    // Ejecuta la llamada y convierte las excepciones en un Result con un mensaje legible,
    // para que los ViewModel no tengan que manejar excepciones de red.
    protected suspend fun <T> llamar(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: HttpException) {
            Result.failure(ErrorServidor(e.code(), mensajeDelServidor(e)))
        } catch (e: IOException) {
            Result.failure(Exception(mensajeSinConexion))
        } catch (e: JsonParseException) {
            Result.failure(Exception("El servidor envió una respuesta inesperada"))
        }

    // Para los endpoints que responden 204 sin cuerpo (Response<Unit>)
    protected fun exigirExito(respuesta: Response<*>) {
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    // El backend responde errores como {"status":409,"message":"..."}
    private fun mensajeDelServidor(e: HttpException): String =
        try {
            val cuerpo = e.response()?.errorBody()?.string()
            Gson().fromJson(cuerpo, ErrorApi::class.java)?.message ?: "Error ${e.code()}"
        } catch (ex: JsonParseException) {
            // El cuerpo del error no era el JSON esperado
            "Error ${e.code()}"
        } catch (ex: IOException) {
            // No se pudo leer el cuerpo del error
            "Error ${e.code()}"
        }
}
