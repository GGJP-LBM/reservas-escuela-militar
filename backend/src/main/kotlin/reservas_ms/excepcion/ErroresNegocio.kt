package reservas_ms.excepcion

import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException

// Jerarquía de errores del negocio (herencia): todas heredan de ErrorNegocio y cada subclase
// fija su propio código HTTP. Como ErrorNegocio hereda de ResponseStatusException, el
// ManejadorErrores las convierte en {"status": ..., "message": ...} sin tratarlas una por una
// (polimorfismo): le basta con preguntar el statusCode y el reason de la excepción que llegue.
open class ErrorNegocio(estado: HttpStatus, mensaje: String) : ResponseStatusException(estado, mensaje)

// 400: el dato enviado no cumple una regla (capacidad, fecha, formato...)
class DatosInvalidosException(mensaje: String) : ErrorNegocio(HttpStatus.BAD_REQUEST, mensaje)

// 401: no hay sesión, el token no existe o ya venció, o las credenciales son incorrectas
class NoAutenticadoException(mensaje: String = "Debes iniciar sesión") :
    ErrorNegocio(HttpStatus.UNAUTHORIZED, mensaje)

// 403: hay sesión válida, pero el rol o el dueño no permiten la operación
class SinPermisoException(mensaje: String = "No tienes permiso para realizar esta operación") :
    ErrorNegocio(HttpStatus.FORBIDDEN, mensaje)

// 404: el recurso pedido no existe
class NoEncontradoException(mensaje: String) : ErrorNegocio(HttpStatus.NOT_FOUND, mensaje)

// 409: la operación choca con el estado actual (horario ocupado, nombre o correo repetido...)
class ConflictoException(mensaje: String) : ErrorNegocio(HttpStatus.CONFLICT, mensaje)
