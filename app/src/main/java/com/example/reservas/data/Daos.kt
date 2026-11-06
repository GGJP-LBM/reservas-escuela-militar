// RESPONSABLE: Luis Romero
// DAO: interfaces con las consultas SQL. Room genera el código real por nosotros.
package com.example.reservas.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.reservas.model.Recinto
import com.example.reservas.model.Reserva
import com.example.reservas.model.Usuario
import kotlinx.coroutines.flow.Flow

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

@Dao
interface RecintoDao {
    @Query("SELECT * FROM recintos ORDER BY nombre")
    fun todos(): Flow<List<Recinto>>
}

@Dao
interface ReservaDao {
    @Insert
    suspend fun insertar(reserva: Reserva)

    @Query("SELECT * FROM reservas WHERE usuarioId = :usuarioId ORDER BY id DESC")
    fun delUsuario(usuarioId: Int): Flow<List<Reserva>>

    @Query("SELECT * FROM reservas ORDER BY id DESC")
    fun todas(): Flow<List<Reserva>>

    // Cuenta reservas que ya ocupan ese recinto, fecha y bloque (sin contar las rechazadas)
    @Query(
        "SELECT COUNT(*) FROM reservas WHERE recintoId = :recintoId " +
            "AND fecha = :fecha AND bloque = :bloque AND estado != 'RECHAZADA'"
    )
    suspend fun contarChoques(recintoId: Int, fecha: String, bloque: String): Int

    @Query("UPDATE reservas SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstado(id: Int, estado: String)
}
