// RESPONSABLE: Luis Romero
// MODEL: datos de la app.
// - Usuario es la única tabla de Room (almacenamiento LOCAL). Desde la versión 3 de la base ya NO guarda
//   la clave ni la palabra secreta: las cuentas y sus credenciales viven en el backend (solo como hash).
//   Room guarda una copia del perfil de quien inició sesión en este teléfono y la ruta de su foto.
// - Recinto y Reserva no son tablas de Room: vienen del microservicio (almacenamiento EXTERNO)
//   y aquí son solo las clases que usan las pantallas.
package com.example.reservas.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    // El id lo asigna el backend, por eso aquí no es autogenerado
    @PrimaryKey val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String = Rol.ALUMNO.name,      // se guarda el nombre del enum Rol
    val fotoPath: String? = null             // la foto de perfil solo existe en este teléfono
)

// Rol del usuario como enum (en Room se guarda como texto)
fun Usuario.rolActual(): Rol = Rol.desde(rol)

data class Recinto(
    val id: Int = 0,
    val nombre: String,
    val tipo: String,
    val capacidad: Int
)

data class Reserva(
    val id: Int = 0,
    val usuarioId: Int,
    val recintoId: Int,
    val recintoNombre: String,
    val fecha: String,      // formato dd/MM/yyyy
    val bloque: String,     // por ejemplo "08:00 - 10:00"
    val motivo: String,
    val personas: Int,
    val estado: String = "PENDIENTE",  // PENDIENTE, APROBADA o RECHAZADA
    val usuarioNombre: String = "",    // quién la pidió
    val rolUsuario: String = ""        // rol de quien la pidió (nombre del enum Rol)
)
