package reservas_ms.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import reservas_ms.excepcion.ConflictoException
import reservas_ms.excepcion.DatosInvalidosException
import reservas_ms.excepcion.NoAutenticadoException
import reservas_ms.excepcion.SinPermisoException
import reservas_ms.model.PoliticaReserva
import reservas_ms.model.RolUsuario
import reservas_ms.model.Sesion
import reservas_ms.model.Usuario
import reservas_ms.repository.SesionRepository
import reservas_ms.repository.UsuarioRepository
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

// Resultado de un inicio de sesión: el token (solo se entrega esta vez) y la cuenta
class SesionIniciada(val token: String, val usuario: Usuario)

// Cuentas y sesiones. Es el único lugar que sabe quién está haciendo cada petición:
// los controladores le entregan la cabecera Authorization y reciben el usuario verificado.
// El rol SIEMPRE sale de la base de datos del servidor, nunca de lo que envía la app.
@Service
class AuthService(
    private val usuarios: UsuarioRepository,
    private val sesiones: SesionRepository,
    private val codificador: CodificadorClaves
) {

    private val aleatorio = SecureRandom()
    private val formatoCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    // ---------- Registro ----------
    fun registrar(nombre: String, correo: String, clave: String, palabraSecreta: String, rol: String?): Usuario {
        val correoLimpio = normalizarCorreo(correo)
        validarNombre(nombre)
        if (!formatoCorreo.matches(correoLimpio)) throw DatosInvalidosException("Correo no válido")
        validarClave(clave)
        if (palabraSecreta.trim().length < 4) {
            throw DatosInvalidosException("La palabra secreta debe tener al menos 4 letras")
        }
        // Si la app no indica rol se registra como alumno (igual que el valor por defecto de la app)
        val rolElegido = if (rol == null) RolUsuario.ALUMNO else
            RolUsuario.entries.firstOrNull { it.name == rol }
                ?: throw DatosInvalidosException("Rol de usuario no válido")
        if (!PoliticaReserva.para(rolElegido).puedeRegistrarse) {
            throw SinPermisoException("Ese rol no se puede elegir al registrarse")
        }
        if (usuarios.existsByCorreo(correoLimpio)) {
            throw ConflictoException("Este correo ya está registrado")
        }
        return usuarios.save(
            Usuario(
                nombre = nombre.trim(),
                correo = correoLimpio,
                claveHash = codificador.codificar(clave),
                palabraSecretaHash = codificador.codificar(normalizarPalabra(palabraSecreta)),
                rol = rolElegido
            )
        )
    }

    // ---------- Inicio y cierre de sesión ----------
    fun iniciarSesion(correo: String, clave: String): SesionIniciada {
        val usuario = usuarios.findByCorreo(normalizarCorreo(correo))
        // Mismo mensaje si el correo no existe o si la clave es incorrecta: no se revela cuál falló
        if (usuario == null || !codificador.coincide(clave, usuario.claveHash)) {
            throw NoAutenticadoException("Correo o clave incorrectos")
        }
        val token = nuevoToken()
        sesiones.save(
            Sesion(
                tokenHash = hashDeToken(token),
                usuarioId = usuario.id,
                expiraEn = System.currentTimeMillis() + DURACION_SESION_MS
            )
        )
        return SesionIniciada(token, usuario)
    }

    fun cerrarSesion(cabecera: String?) {
        val token = tokenDe(cabecera) ?: return
        sesiones.findByTokenHash(hashDeToken(token))?.let { sesiones.delete(it) }
    }

    // Devuelve el usuario dueño del token, o lanza 401 si no hay token, no existe o ya venció.
    // La cabecera debe venir como "Authorization: Bearer <token>".
    fun autenticar(cabecera: String?): Usuario {
        val token = tokenDe(cabecera) ?: throw NoAutenticadoException()
        val sesion = sesiones.findByTokenHash(hashDeToken(token))
            ?: throw NoAutenticadoException("La sesión no es válida. Vuelve a iniciar sesión")
        if (sesion.expiraEn <= System.currentTimeMillis()) {
            sesiones.delete(sesion)
            throw NoAutenticadoException("La sesión venció. Vuelve a iniciar sesión")
        }
        return usuarios.findById(sesion.usuarioId).orElseThrow {
            NoAutenticadoException("La cuenta de esta sesión ya no existe")
        }
    }

    // ---------- Recuperar clave ----------
    @Transactional
    fun recuperarClave(correo: String, palabraSecreta: String, nuevaClave: String) {
        validarClave(nuevaClave)
        val usuario = usuarios.findByCorreo(normalizarCorreo(correo))
        // Mismo mensaje para "no existe la cuenta" y "palabra incorrecta": no se revela cuál falló
        if (usuario == null ||
            !codificador.coincide(normalizarPalabra(palabraSecreta), usuario.palabraSecretaHash)
        ) {
            throw DatosInvalidosException("El correo o la palabra secreta no coinciden")
        }
        usuario.claveHash = codificador.codificar(nuevaClave)
        usuarios.save(usuario)
        // Al cambiar la clave se cierran todas las sesiones abiertas de esa cuenta
        sesiones.deleteAll(sesiones.findByUsuarioId(usuario.id))
    }

    // ---------- Editar perfil ----------
    // La clave solo cambia si llega nuevaClave, y en ese caso se exige la clave actual
    fun actualizarPerfil(usuario: Usuario, nombre: String, claveActual: String?, nuevaClave: String?): Usuario {
        validarNombre(nombre)
        if (!nuevaClave.isNullOrBlank()) {
            if (claveActual.isNullOrBlank() || !codificador.coincide(claveActual, usuario.claveHash)) {
                throw DatosInvalidosException("La clave actual no es correcta")
            }
            validarClave(nuevaClave)
            usuario.claveHash = codificador.codificar(nuevaClave)
        }
        usuario.nombre = nombre.trim()
        return usuarios.save(usuario)
    }

    // ---------- Reglas de los datos (las mismas que valida la app en ValidacionesUsuario) ----------
    private fun validarNombre(nombre: String) {
        if (nombre.trim().length < 3) throw DatosInvalidosException("El nombre debe tener al menos 3 letras")
    }

    private fun validarClave(clave: String) {
        val valida = clave.length >= 6 && clave.any { it.isDigit() } && clave.any { it.isLetter() }
        if (!valida) {
            throw DatosInvalidosException("La clave debe tener al menos 6 caracteres, con letras y números")
        }
    }

    private fun normalizarCorreo(correo: String) = correo.trim().lowercase()

    // La palabra secreta se compara sin importar mayúsculas ni espacios al inicio o al final
    private fun normalizarPalabra(palabra: String) = palabra.trim().lowercase()

    // ---------- Tokens ----------
    // 32 bytes aleatorios (256 bits): imposible de adivinar por fuerza bruta
    private fun nuevoToken(): String {
        val bytes = ByteArray(32).also { aleatorio.nextBytes(it) }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun tokenDe(cabecera: String?): String? {
        if (cabecera == null || !cabecera.startsWith(PREFIJO_BEARER)) return null
        return cabecera.removePrefix(PREFIJO_BEARER).trim().ifEmpty { null }
    }

    private fun hashDeToken(token: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(token.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val PREFIJO_BEARER = "Bearer "
        const val DURACION_SESION_MS = 30L * 24 * 60 * 60 * 1000   // 30 días
    }
}
