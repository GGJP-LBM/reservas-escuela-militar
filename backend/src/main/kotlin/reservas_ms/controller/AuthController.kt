package reservas_ms.controller

import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import reservas_ms.service.AuthService

// Cuentas y sesiones. Registro, login y recuperar clave son públicos; el resto exige el token.
@RestController
@RequestMapping("/api/auth")
class AuthController(private val service: AuthService) {

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    fun registrar(@RequestBody datos: RegistroRequest): UsuarioResponse =
        service.registrar(datos.nombre, datos.correo, datos.clave, datos.palabraSecreta, datos.rol).aRespuesta()

    @PostMapping("/login")
    fun iniciarSesion(@RequestBody datos: LoginRequest): LoginResponse {
        val sesion = service.iniciarSesion(datos.correo, datos.clave)
        return LoginResponse(token = sesion.token, usuario = sesion.usuario.aRespuesta())
    }

    @PostMapping("/recuperar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun recuperarClave(@RequestBody datos: RecuperarClaveRequest) =
        service.recuperarClave(datos.correo, datos.palabraSecreta, datos.nuevaClave)

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cerrarSesion(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?
    ) = service.cerrarSesion(autorizacion)

    @GetMapping("/perfil")
    fun perfil(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?
    ): UsuarioResponse = service.autenticar(autorizacion).aRespuesta()

    @PutMapping("/perfil")
    fun actualizarPerfil(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) autorizacion: String?,
        @RequestBody datos: PerfilRequest
    ): UsuarioResponse {
        val usuario = service.autenticar(autorizacion)
        return service.actualizarPerfil(usuario, datos.nombre, datos.claveActual, datos.nuevaClave).aRespuesta()
    }
}
