package reservas_ms.controller

import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException

@RestControllerAdvice
class ManejadorErrores {

    @ExceptionHandler(ResponseStatusException::class)
    fun manejar(e: ResponseStatusException): ResponseEntity<Map<String, Any?>> =
        ResponseEntity.status(e.statusCode).body(
            mapOf(
                "status" to e.statusCode.value(),
                "message" to e.reason
            )
        )
}