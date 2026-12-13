package reservas_ms.model

import jakarta.persistence.*

enum class EstadoReserva { PENDIENTE, APROBADA, RECHAZADA }

@Entity
@Table(name = "reservas")
class Reserva(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var usuarioId: Long = 0,

    @Column(nullable = false)
    var recintoId: Long = 0,

    @Column(nullable = false)
    var recintoNombre: String = "",

    @Column(nullable = false)
    var fecha: String = "",

    @Column(nullable = false)
    var bloque: String = "",

    @Column(nullable = false)
    var motivo: String = "",

    @Column(nullable = false)
    var personas: Int = 0,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var estado: EstadoReserva = EstadoReserva.PENDIENTE,

    // Quién pidió la reserva (los usuarios viven en la app, así que el nombre y el rol vienen en la solicitud).
    // Son opcionales para no romper reservas antiguas que no los tienen.
    var usuarioNombre: String? = null,

    var rolUsuario: String? = null
)