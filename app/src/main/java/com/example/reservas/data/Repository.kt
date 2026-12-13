// RESPONSABLE: Luis Romero
// REPOSITORY LOCAL: único punto de acceso a Room. Los ViewModel nunca hablan directo con el DAO.
// Solo maneja usuarios; recintos y reservas van por los repositorios remotos (microservicio).
package com.example.reservas.data

import com.example.reservas.model.Usuario

class Repository(db: AppDatabase) {

    private val usuarioDao = db.usuarioDao()

    suspend fun registrarUsuario(usuario: Usuario): Long = usuarioDao.insertar(usuario)
    suspend fun buscarUsuarioPorCorreo(correo: String): Usuario? = usuarioDao.buscarPorCorreo(correo)
    suspend fun login(correo: String, clave: String): Usuario? = usuarioDao.login(correo, clave)
    suspend fun actualizarUsuario(usuario: Usuario) = usuarioDao.actualizar(usuario)
}
