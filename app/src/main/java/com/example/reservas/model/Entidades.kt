// RESPONSABLE: Luis Romero
// MODEL: las "tablas" de la base de datos. Cada data class con @Entity es una tabla de Room.
package com.example.reservas.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val correo: String,
    val clave: String,
    val esAdmin: Boolean = false,
    val fotoPath: String? = null
)

@Entity(tableName = "recintos")
data class Recinto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tipo: String,
    val capacidad: Int
)

@Entity(tableName = "reservas")
data class Reserva(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int,
    val recintoId: Int,
    val recintoNombre: String,
    val fecha: String,      // formato dd/MM/yyyy
    val bloque: String,     // por ejemplo "08:00 - 10:00"
    val motivo: String,
    val personas: Int,
    val estado: String = "PENDIENTE"   // PENDIENTE, APROBADA o RECHAZADA
)
