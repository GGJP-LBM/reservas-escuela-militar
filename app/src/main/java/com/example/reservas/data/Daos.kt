// RESPONSABLE: Luis Romero
// DAO: interfaz con las consultas SQL de la tabla usuarios. Room genera el código real por nosotros.
// Recintos y reservas ya no tienen DAO porque se guardan en el microservicio.
package com.example.reservas.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.reservas.model.Usuario

@Dao
interface UsuarioDao {
    @Insert
    suspend fun insertar(usuario: Usuario): Long

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE correo = :correo AND clave = :clave LIMIT 1")
    suspend fun login(correo: String, clave: String): Usuario?

    @Update
    suspend fun actualizar(usuario: Usuario)
}
