package reservas_ms.model

import jakarta.persistence.*

// Sesión abierta por un usuario. El token real solo lo conoce la app: aquí se guarda su hash SHA-256,
// así que aunque alguien lea la base de datos no puede reutilizar las sesiones.
@Entity
@Table(name = "sesiones")
class Sesion(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false, unique = true, length = 64)
    var tokenHash: String = "",

    @Column(nullable = false)
    var usuarioId: Long = 0,

    // Momento en que vence, en milisegundos desde 1970 (System.currentTimeMillis)
    @Column(nullable = false)
    var expiraEn: Long = 0
)
