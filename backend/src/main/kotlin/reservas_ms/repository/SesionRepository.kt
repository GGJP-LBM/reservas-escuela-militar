package reservas_ms.repository

import org.springframework.data.jpa.repository.JpaRepository
import reservas_ms.model.Sesion

interface SesionRepository : JpaRepository<Sesion, Long> {
    fun findByTokenHash(tokenHash: String): Sesion?
    fun findByUsuarioId(usuarioId: Long): List<Sesion>
}
