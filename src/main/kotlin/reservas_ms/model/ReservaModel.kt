package reservas_ms.model

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalTime

enum class EstadoReserva {
    PENDIENTE, APROBADA, RECHAZADA
}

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
    var fecha: LocalDate = LocalDate.now(),

    @Column(nullable = false)
    var horaInicio: LocalTime = LocalTime.of(8, 0),

    @Column(nullable = false)
    var horaFin: LocalTime = LocalTime.of(9, 0),

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var estado: EstadoReserva = EstadoReserva.PENDIENTE
)