package reservas_ms.model

import jakarta.persistence.*

@Entity
@Table(name = "recintos")
class Recinto(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var nombre: String = "",

    @Column(nullable = false)
    var tipo: String = "",

    @Column(nullable = false)
    var capacidad: Int = 0
)