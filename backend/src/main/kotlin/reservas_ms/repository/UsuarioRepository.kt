package reservas_ms.repository

import org.springframework.data.jpa.repository.JpaRepository
import reservas_ms.model.Usuario

interface UsuarioRepository : JpaRepository<Usuario, Long> {
    fun findByCorreo(correo: String): Usuario?
    fun existsByCorreo(correo: String): Boolean
}
