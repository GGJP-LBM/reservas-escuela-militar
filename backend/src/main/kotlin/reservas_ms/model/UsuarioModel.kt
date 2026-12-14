package reservas_ms.model

import jakarta.persistence.*

// Cuenta de usuario. Vive en el backend para que el servidor pueda comprobar quién hace cada operación.
// Nunca se guarda la clave ni la palabra secreta: solo su hash (ver CodificadorClaves).
// Esta entidad NO se devuelve por la API; los controladores responden con UsuarioResponse.
@Entity
@Table(name = "usuarios")
class Usuario(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0,

    @Column(nullable = false)
    var nombre: String = "",

    // Se guarda en minúsculas y sin espacios para que no existan dos cuentas con el mismo correo
    @Column(nullable = false, unique = true)
    var correo: String = "",

    @Column(nullable = false, length = 200)
    var claveHash: String = "",

    @Column(nullable = false, length = 200)
    var palabraSecretaHash: String = "",

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var rol: RolUsuario = RolUsuario.ALUMNO
) {
    // Política de reserva y permisos que corresponden al rol de esta cuenta
    fun politica(): PoliticaReserva = PoliticaReserva.para(rol)
}
