package reservas_ms.controller

import reservas_ms.model.Usuario

// Cuerpos JSON del contrato de autenticación entre la app Android y el backend.
// Los campos tienen valor por defecto para que un JSON incompleto llegue a las validaciones
// del servicio (que responden 400 con un mensaje claro) en vez de fallar al leerlo.

class RegistroRequest(
    var nombre: String = "",
    var correo: String = "",
    var clave: String = "",
    var palabraSecreta: String = "",
    var rol: String? = null
)

class LoginRequest(
    var correo: String = "",
    var clave: String = ""
)

class RecuperarClaveRequest(
    var correo: String = "",
    var palabraSecreta: String = "",
    var nuevaClave: String = ""
)

class PerfilRequest(
    var nombre: String = "",
    var claveActual: String? = null,
    var nuevaClave: String? = null
)

// Lo único de la cuenta que viaja a la app: nunca incluye la clave ni su hash
class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

class LoginResponse(
    val token: String,
    val usuario: UsuarioResponse
)

fun Usuario.aRespuesta() = UsuarioResponse(id = id, nombre = nombre, correo = correo, rol = rol.name)
