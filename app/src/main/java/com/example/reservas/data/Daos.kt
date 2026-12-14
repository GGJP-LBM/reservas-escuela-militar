// RESPONSABLE: Luis Romero
// DAO: interfaz con las consultas SQL de la tabla usuarios. Room genera el código real por nosotros.
// Ya no existe la consulta de login por correo y clave: la clave se comprueba en el backend.
// Recintos y reservas no tienen DAO porque se guardan en el microservicio.
package com.example.reservas.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.reservas.model.Usuario

@Dao
interface UsuarioDao {
    // Guarda el perfil que entregó el backend. Si ya existe ese id, lo reemplaza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun buscarPorCorreo(correo: String): Usuario?

    @Update
    suspend fun actualizar(usuario: Usuario)

    @Delete
    suspend fun borrar(usuario: Usuario)
}
