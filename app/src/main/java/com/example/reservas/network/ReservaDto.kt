// MODELOS del microservicio reservas-ms: copian el JSON que recibe y devuelve el servidor.
package com.example.reservas.network

// Una reserva tal como viaja por la red.
// Los ids son Long porque así los maneja Spring Boot (en Room son Int).
data class ReservaDto(
    val id: Long? = null,             // el servidor lo ignora al crear
    val usuarioId: Long,
    val recintoId: Long,
    val recintoNombre: String,
    val fecha: String,                // formato "dd/MM/yyyy"
    val bloque: String,               // por ejemplo "08:00 - 10:00"
    val motivo: String,
    val personas: Int,
    val estado: String? = null,       // PENDIENTE, APROBADA o RECHAZADA (el servidor lo fija en PENDIENTE al crear)
    val usuarioNombre: String? = null, // quién pide la reserva (los usuarios viven en la app)
    val rolUsuario: String? = null     // rol de quien pide: el servidor valida el máximo de personas por rol
)

// Forma del error que devuelve el servidor, por ejemplo {"status":409,"message":"..."}
data class ErrorApi(
    val status: Int?,
    val message: String?
)