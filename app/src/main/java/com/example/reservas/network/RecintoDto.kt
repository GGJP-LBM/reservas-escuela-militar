
// MODELO del microservicio de recintos: copia el JSON que envía y recibe /api/recintos.
package com.example.reservas.network


// Un recinto tal como viaja por la red.
// El id es Long porque así lo maneja Spring Boot (en Room es Int).
data class RecintoDto(
    val id: Long? = null,     // el servidor lo ignora al crear
    val nombre: String,
    val tipo: String,
    val capacidad: Int
)