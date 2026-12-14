package reservas_ms.controller

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException

// Todas las respuestas de error salen con la misma forma: {"status": 400, "message": "..."}
// (es la que lee la app Android en ErrorApi).
@RestControllerAdvice
class ManejadorErrores {

    // Cubre ResponseStatusException y toda la jerarquía ErrorNegocio (400, 401, 403, 404 y 409)
    @ExceptionHandler(ResponseStatusException::class)
    fun manejar(e: ResponseStatusException): ResponseEntity<Map<String, Any?>> =
        ResponseEntity.status(e.statusCode).body(
            mapOf(
                "status" to e.statusCode.value(),
                "message" to e.reason
            )
        )

    // JSON mal formado o con un tipo equivocado (por ejemplo texto donde va un número)
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun manejarJsonInvalido(e: HttpMessageNotReadableException): ResponseEntity<Map<String, Any?>> =
        respuesta(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido")

    // Última barrera si dos peticiones simultáneas rompen una restricción única (correo repetido)
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun manejarDatoDuplicado(e: DataIntegrityViolationException): ResponseEntity<Map<String, Any?>> =
        respuesta(HttpStatus.CONFLICT, "El dato ya existe o entra en conflicto con otro registro")

    private fun respuesta(estado: HttpStatus, mensaje: String): ResponseEntity<Map<String, Any?>> =
        ResponseEntity.status(estado).body(mapOf("status" to estado.value(), "message" to mensaje))
}
