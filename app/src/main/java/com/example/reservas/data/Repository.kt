// RESPONSABLE: Luis Romero
// REPOSITORY: único punto de acceso a los datos. Los ViewModel nunca hablan directo con los DAO.
package com.example.reservas.data

import com.example.reservas.model.Recinto
import com.example.reservas.model.Reserva
import com.example.reservas.model.Usuario
import kotlinx.coroutines.flow.Flow

class Repository(db: AppDatabase) {

    private val usuarioDao = db.usuarioDao()
    private val recintoDao = db.recintoDao()
    private val reservaDao = db.reservaDao()

    // ----- Usuarios -----
    suspend fun registrarUsuario(usuario: Usuario): Long = usuarioDao.insertar(usuario)
    suspend fun buscarUsuarioPorCorreo(correo: String): Usuario? = usuarioDao.buscarPorCorreo(correo)
    suspend fun login(correo: String, clave: String): Usuario? = usuarioDao.login(correo, clave)
    suspend fun actualizarUsuario(usuario: Usuario) = usuarioDao.actualizar(usuario)

    // ----- Recintos -----
    fun recintos(): Flow<List<Recinto>> = recintoDao.todos()

    // ----- Reservas -----
    suspend fun guardarReserva(reserva: Reserva) = reservaDao.insertar(reserva)
    fun reservasDe(usuarioId: Int): Flow<List<Reserva>> = reservaDao.delUsuario(usuarioId)
    fun todasLasReservas(): Flow<List<Reserva>> = reservaDao.todas()
    suspend fun hayChoque(recintoId: Int, fecha: String, bloque: String): Boolean =
        reservaDao.contarChoques(recintoId, fecha, bloque) > 0
    suspend fun cambiarEstado(id: Int, estado: String) = reservaDao.cambiarEstado(id, estado)
}
