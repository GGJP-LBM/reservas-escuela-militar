// RESPONSABLE: Luis Romero
// ViewModel de usuarios: registro (con rol), login, recuperar clave, editar perfil, sesión actual y foto.
// Las validaciones están en ValidacionesUsuario (lógica separada), NO en las pantallas.
// Las credenciales se comprueban en el backend a través de AuthRepository: este ViewModel nunca
// compara claves ni las guarda, solo las envía una vez y recibe un Result.
package com.example.reservas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.ReservasApp
import com.example.reservas.data.AuthRepository
import com.example.reservas.data.ErrorServidor
import com.example.reservas.model.Rol
import com.example.reservas.model.Usuario
import com.example.reservas.util.PreferenciasHuella
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Estado de la pantalla de registro (todo lo que la pantalla necesita dibujar)
data class RegistroState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val palabraSecreta: String = "",
    val rol: Rol = Rol.ALUMNO,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorPalabra: String? = null,
    val errorGeneral: String? = null,
    val registrado: Boolean = false,
    val cargando: Boolean = false   // true mientras se espera la respuesta del backend
)

// Estado de la pantalla de login
data class LoginState(
    val correo: String = "",
    val clave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorGeneral: String? = null,
    val cargando: Boolean = false   // true mientras se espera la respuesta del backend
)

// Estado de la pantalla "Recuperar clave"
data class RecuperarState(
    val correo: String = "",
    val palabraSecreta: String = "",
    val nuevaClave: String = "",
    val confirmacion: String = "",
    val errorCorreo: String? = null,
    val errorPalabra: String? = null,
    val errorClave: String? = null,
    val errorConfirmacion: String? = null,
    val errorGeneral: String? = null,
    val listo: Boolean = false,
    val cargando: Boolean = false   // true mientras se espera la respuesta del backend
)

// Estado de la pantalla "Editar perfil"
data class EditarPerfilState(
    val nombre: String = "",
    val claveActual: String = "",
    val nuevaClave: String = "",
    val errorNombre: String? = null,
    val errorClaveActual: String? = null,
    val errorNuevaClave: String? = null,
    val errorGeneral: String? = null,
    val guardado: Boolean = false,
    val cargando: Boolean = false   // true mientras se espera la respuesta del backend
)

class AuthViewModel(
    app: Application,
    // Se reciben por constructor para poder reemplazarlos por mocks en las pruebas unitarias
    private val repo: AuthRepository,
    private val prefsHuella: PreferenciasHuella
) : AndroidViewModel(app) {

    // Constructor que usa la app real (lo encuentra viewModel() en MainActivity)
    constructor(app: Application) : this(app, (app as ReservasApp).authRepository, PreferenciasHuella(app))

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _registro = MutableStateFlow(RegistroState())
    val registro: StateFlow<RegistroState> = _registro.asStateFlow()

    private val _login = MutableStateFlow(LoginState())
    val login: StateFlow<LoginState> = _login.asStateFlow()

    private val _recuperar = MutableStateFlow(RecuperarState())
    val recuperar: StateFlow<RecuperarState> = _recuperar.asStateFlow()

    private val _editar = MutableStateFlow(EditarPerfilState())
    val editar: StateFlow<EditarPerfilState> = _editar.asStateFlow()

    // Huella dactilar: correo de la cuenta que activó la huella en este teléfono (null = nadie)
    private val _correoHuella = MutableStateFlow(prefsHuella.correoGuardado())
    val correoHuella: StateFlow<String?> = _correoHuella.asStateFlow()

    private val mensajeErrorGenerico = "No se pudo completar la operación. Inténtalo de nuevo"

    // ---------- Registro ----------
    fun onNombreChange(valor: String) = _registro.update { it.copy(nombre = valor, errorNombre = null) }
    fun onCorreoRegistroChange(valor: String) = _registro.update { it.copy(correo = valor, errorCorreo = null) }
    fun onClaveRegistroChange(valor: String) = _registro.update { it.copy(clave = valor, errorClave = null) }
    fun onPalabraRegistroChange(valor: String) = _registro.update { it.copy(palabraSecreta = valor, errorPalabra = null) }
    fun onRolChange(valor: Rol) = _registro.update { it.copy(rol = valor) }

    fun limpiarRegistro() {
        _registro.value = RegistroState()
    }

    fun registrar() {
        val actual = _registro.value
        if (actual.cargando) return   // evita enviar dos veces si se toca el botón rápido
        val errorNombre = ValidacionesUsuario.validarNombre(actual.nombre)
        val errorCorreo = ValidacionesUsuario.validarCorreo(actual.correo)
        val errorClave = ValidacionesUsuario.validarClave(actual.clave)
        val errorPalabra = ValidacionesUsuario.validarPalabraSecreta(actual.palabraSecreta)

        if (errorNombre != null || errorCorreo != null || errorClave != null || errorPalabra != null) {
            _registro.update {
                it.copy(
                    errorNombre = errorNombre,
                    errorCorreo = errorCorreo,
                    errorClave = errorClave,
                    errorPalabra = errorPalabra
                )
            }
            return
        }

        _registro.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            repo.registrar(
                nombre = actual.nombre.trim(),
                correo = actual.correo.trim(),
                clave = actual.clave,
                palabraSecreta = actual.palabraSecreta.trim(),
                rol = actual.rol
            )
                .onSuccess {
                    // La clave no se deja en memoria después de enviarla
                    _registro.update { it.copy(cargando = false, clave = "", palabraSecreta = "", registrado = true) }
                }
                .onFailure { e ->
                    // Regla de negocio del backend: no puede haber dos cuentas con el mismo correo (409)
                    if (e is ErrorServidor && e.codigo == 409) {
                        _registro.update { it.copy(cargando = false, errorCorreo = e.message) }
                    } else {
                        _registro.update { it.copy(cargando = false, errorGeneral = e.message ?: mensajeErrorGenerico) }
                    }
                }
        }
    }

    // ---------- Login ----------
    fun onCorreoLoginChange(valor: String) =
        _login.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }

    fun onClaveLoginChange(valor: String) =
        _login.update { it.copy(clave = valor, errorClave = null, errorGeneral = null) }

    fun ingresar() {
        val actual = _login.value
        if (actual.cargando) return
        val errorCorreo = if (actual.correo.isBlank()) "Ingresa tu correo" else null
        val errorClave = if (actual.clave.isBlank()) "Ingresa tu clave" else null

        if (errorCorreo != null || errorClave != null) {
            _login.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave) }
            return
        }

        _login.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            repo.iniciarSesion(actual.correo.trim(), actual.clave)
                .onSuccess { usuario ->
                    // Si la huella estaba activada para OTRA cuenta, se desactiva: la sesión guardada
                    // en el teléfono ahora es de quien acaba de entrar con su clave
                    val correoConHuella = _correoHuella.value
                    if (correoConHuella != null && !correoConHuella.equals(usuario.correo, ignoreCase = true)) {
                        desactivarHuella()
                    }
                    _usuarioActual.value = usuario
                    _login.value = LoginState()
                }
                .onFailure { e ->
                    // Se borra la clave escrita y se muestra el mensaje ("Correo o clave incorrectos", sin conexión...)
                    _login.update { it.copy(cargando = false, clave = "", errorGeneral = e.message ?: mensajeErrorGenerico) }
                }
        }
    }

    fun cerrarSesion() {
        val usuario = _usuarioActual.value ?: return
        // Con la huella activada la sesión queda guardada (cifrada) para volver a entrar con la huella
        val conservar = _correoHuella.value.equals(usuario.correo, ignoreCase = true)
        _usuarioActual.value = null
        viewModelScope.launch { repo.cerrarSesion(conservarParaHuella = conservar) }
    }

    // ---------- Recuperar clave ----------
    fun onCorreoRecuperarChange(valor: String) =
        _recuperar.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }

    fun onPalabraRecuperarChange(valor: String) =
        _recuperar.update { it.copy(palabraSecreta = valor, errorPalabra = null, errorGeneral = null) }

    fun onNuevaClaveRecuperarChange(valor: String) =
        _recuperar.update { it.copy(nuevaClave = valor, errorClave = null) }

    fun onConfirmacionRecuperarChange(valor: String) =
        _recuperar.update { it.copy(confirmacion = valor, errorConfirmacion = null) }

    fun limpiarRecuperar() {
        _recuperar.value = RecuperarState()
    }

    fun recuperarClave() {
        val actual = _recuperar.value
        if (actual.cargando) return
        val errorCorreo = ValidacionesUsuario.validarCorreo(actual.correo)
        val errorPalabra = if (actual.palabraSecreta.isBlank()) "Ingresa tu palabra secreta" else null
        val errorClave = ValidacionesUsuario.validarClave(actual.nuevaClave)
        val errorConfirmacion = ValidacionesUsuario.validarConfirmacion(actual.nuevaClave, actual.confirmacion)

        if (errorCorreo != null || errorPalabra != null || errorClave != null || errorConfirmacion != null) {
            _recuperar.update {
                it.copy(
                    errorCorreo = errorCorreo,
                    errorPalabra = errorPalabra,
                    errorClave = errorClave,
                    errorConfirmacion = errorConfirmacion
                )
            }
            return
        }

        _recuperar.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            // El backend compara la palabra secreta contra su hash. Por seguridad responde el mismo
            // mensaje si el correo no existe o si la palabra no coincide.
            repo.recuperarClave(actual.correo.trim(), actual.palabraSecreta, actual.nuevaClave)
                .onSuccess {
                    _recuperar.update {
                        it.copy(cargando = false, palabraSecreta = "", nuevaClave = "", confirmacion = "", listo = true)
                    }
                }
                .onFailure { e ->
                    _recuperar.update { it.copy(cargando = false, errorGeneral = e.message ?: mensajeErrorGenerico) }
                }
        }
    }

    // ---------- Editar perfil ----------
    // Se llama al abrir la pantalla: parte con el nombre actual
    fun cargarEdicion() {
        _editar.value = EditarPerfilState(nombre = _usuarioActual.value?.nombre ?: "")
    }

    fun onNombreEditarChange(valor: String) =
        _editar.update { it.copy(nombre = valor, errorNombre = null, errorGeneral = null) }

    fun onClaveActualChange(valor: String) =
        _editar.update { it.copy(claveActual = valor, errorClaveActual = null) }

    fun onNuevaClaveEditarChange(valor: String) =
        _editar.update { it.copy(nuevaClave = valor, errorNuevaClave = null) }

    fun guardarPerfil() {
        val usuario = _usuarioActual.value ?: return
        val actual = _editar.value
        if (actual.cargando) return
        val cambiaClave = actual.nuevaClave.isNotBlank()

        val errorNombre = ValidacionesUsuario.validarNombre(actual.nombre)
        // La clave solo se valida si el usuario quiere cambiarla.
        // Que la clave actual sea la correcta lo comprueba el backend (la app ya no conoce la clave).
        val errorClaveActual = if (cambiaClave && actual.claveActual.isBlank()) "Ingresa tu clave actual" else null
        val errorNuevaClave = if (cambiaClave) ValidacionesUsuario.validarClave(actual.nuevaClave) else null

        if (errorNombre != null || errorClaveActual != null || errorNuevaClave != null) {
            _editar.update {
                it.copy(
                    errorNombre = errorNombre,
                    errorClaveActual = errorClaveActual,
                    errorNuevaClave = errorNuevaClave
                )
            }
            return
        }

        _editar.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            repo.actualizarPerfil(
                actual = usuario,
                nombre = actual.nombre.trim(),
                claveActual = if (cambiaClave) actual.claveActual else null,
                nuevaClave = if (cambiaClave) actual.nuevaClave else null
            )
                .onSuccess { actualizado ->
                    _usuarioActual.value = actualizado
                    _editar.update { it.copy(cargando = false, claveActual = "", nuevaClave = "", guardado = true) }
                }
                .onFailure { e ->
                    // Al cambiar la clave, un 400 del backend significa que la clave actual no es correcta
                    if (cambiaClave && e is ErrorServidor && e.codigo == 400) {
                        _editar.update { it.copy(cargando = false, errorClaveActual = e.message) }
                    } else {
                        _editar.update { it.copy(cargando = false, errorGeneral = e.message ?: mensajeErrorGenerico) }
                    }
                }
        }
    }

    // ---------- Huella dactilar (la usan Login y Perfil) ----------
    // Se llama desde Perfil, DESPUÉS de que la huella fue reconocida: recuerda esta cuenta
    fun activarHuella() {
        val usuario = _usuarioActual.value ?: return
        prefsHuella.guardar(usuario.correo)
        _correoHuella.value = usuario.correo
    }

    fun desactivarHuella() {
        prefsHuella.borrar()
        _correoHuella.value = null
    }

    // Se llama desde Login, DESPUÉS de que la huella fue reconocida: reabre la sesión guardada en el teléfono.
    // No se guarda ni se pide la clave: se usa el token cifrado y el backend confirma que sigue vigente.
    fun ingresarConHuella() {
        val correo = _correoHuella.value ?: return
        if (_login.value.cargando) return
        _login.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            repo.restaurarSesion(correo)
                .onSuccess { usuario ->
                    _usuarioActual.value = usuario
                    _login.value = LoginState()
                }
                .onFailure { e ->
                    // Si la sesión guardada ya no sirve (401) se olvida la huella y se pide la clave normal
                    if (e is ErrorServidor && e.codigo == 401) desactivarHuella()
                    _login.update { it.copy(cargando = false, errorGeneral = e.message ?: mensajeErrorGenerico) }
                }
        }
    }

    fun mostrarErrorHuella(mensaje: String) =
        _login.update { it.copy(errorGeneral = mensaje) }

    // ---------- Foto de perfil (la usa la pantalla de Bastián) ----------
    fun actualizarFoto(ruta: String) {
        val usuario = _usuarioActual.value ?: return
        viewModelScope.launch {
            // Si falla, se mantiene la foto anterior
            repo.actualizarFoto(usuario, ruta).onSuccess { actualizado -> _usuarioActual.value = actualizado }
        }
    }

    // Deja el perfil sin foto. Si la base local falla, se mantiene la foto que había
    fun quitarFoto() {
        val usuario = _usuarioActual.value ?: return
        if (usuario.fotoPath == null) return
        viewModelScope.launch {
            repo.actualizarFoto(usuario, null).onSuccess { actualizado -> _usuarioActual.value = actualizado }
        }
    }
}
