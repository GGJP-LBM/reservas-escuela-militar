// RESPONSABLE: Luis Romero
// REPOSITORY LOCAL: único punto de acceso a Room. Los ViewModel nunca hablan directo con el DAO.
// Solo maneja la copia local del perfil; las credenciales, recintos y reservas van por los
// repositorios remotos (backend).
package com.example.reservas.data

import com.example.reservas.model.Usuario

class Repository(db: AppDatabase) {

    private val usuarioDao = db.usuarioDao()

    suspend fun guardarUsuario(usuario: Usuario) = usuarioDao.guardar(usuario)
    suspend fun buscarUsuarioPorCorreo(correo: String): Usuario? = usuarioDao.buscarPorCorreo(correo)
    suspend fun actualizarUsuario(usuario: Usuario) = usuarioDao.actualizar(usuario)
    suspend fun borrarUsuario(usuario: Usuario) = usuarioDao.borrar(usuario)
}
