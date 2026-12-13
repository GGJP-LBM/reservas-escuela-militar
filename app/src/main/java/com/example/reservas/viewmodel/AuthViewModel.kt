// RESPONSABLE: Luis Romero
// ViewModel de usuarios: registro (con rol), login, recuperar clave, editar perfil, sesión actual y foto.
// Las validaciones están en ValidacionesUsuario (lógica separada), NO en las pantallas.
package com.example.reservas.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.ReservasApp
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
    val registrado: Boolean = false
)

// Estado de la pantalla de login
data class LoginState(
    val correo: String = "",
    val clave: String = "",
    val errorCorreo: String? = null,
    val errorClave: String? = null,
    val errorGeneral: String? = null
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
    val listo: Boolean = false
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
    val guardado: Boolean = false
)

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as ReservasApp).repository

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
    private val prefsHuella = PreferenciasHuella(app)
    private val _correoHuella = MutableStateFlow(prefsHuella.correoGuardado())
    val correoHuella: StateFlow<String?> = _correoHuella.asStateFlow()

    private val mensajeErrorBd = "No se pudo acceder a la base de datos del teléfono"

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

        viewModelScope.launch {
            try {
                // Regla de negocio: no puede haber dos usuarios con el mismo correo
                if (repo.buscarUsuarioPorCorreo(actual.correo.trim()) != null) {
                    _registro.update { it.copy(errorCorreo = "Este correo ya está registrado") }
                    return@launch
                }
                repo.registrarUsuario(
                    Usuario(
                        nombre = actual.nombre.trim(),
                        correo = actual.correo.trim(),
                        clave = actual.clave,
                        rol = actual.rol.name,
                        palabraSecreta = actual.palabraSecreta.trim()
                    )
                )
                _registro.update { it.copy(registrado = true) }
            } catch (e: SQLiteException) {
                _registro.update { it.copy(errorGeneral = mensajeErrorBd) }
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
        val errorCorreo = if (actual.correo.isBlank()) "Ingresa tu correo" else null
        val errorClave = if (actual.clave.isBlank()) "Ingresa tu clave" else null

        if (errorCorreo != null || errorClave != null) {
            _login.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave) }
            return
        }

        viewModelScope.launch {
            try {
                val usuario = repo.login(actual.correo.trim(), actual.clave)
                if (usuario == null) {
                    _login.update { it.copy(errorGeneral = "Correo o clave incorrectos") }
                } else {
                    _usuarioActual.value = usuario
                    _login.value = LoginState()
                }
            } catch (e: SQLiteException) {
                _login.update { it.copy(errorGeneral = mensajeErrorBd) }
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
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

        viewModelScope.launch {
            try {
                val usuario = repo.buscarUsuarioPorCorreo(actual.correo.trim())
                when {
                    usuario == null ->
                        _recuperar.update { it.copy(errorCorreo = "No existe una cuenta con ese correo") }

                    !ValidacionesUsuario.palabraCoincide(usuario.palabraSecreta, actual.palabraSecreta) ->
                        _recuperar.update { it.copy(errorPalabra = "La palabra secreta no coincide") }

                    else -> {
                        repo.actualizarUsuario(usuario.copy(clave = actual.nuevaClave))
                        _recuperar.update { it.copy(listo = true) }
                    }
                }
            } catch (e: SQLiteException) {
                _recuperar.update { it.copy(errorGeneral = mensajeErrorBd) }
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
        val cambiaClave = actual.nuevaClave.isNotBlank()

        val errorNombre = ValidacionesUsuario.validarNombre(actual.nombre)
        // La clave solo se valida si el usuario quiere cambiarla
        val errorClaveActual = when {
            !cambiaClave -> null
            actual.claveActual.isBlank() -> "Ingresa tu clave actual"
            actual.claveActual != usuario.clave -> "La clave actual no es correcta"
            else -> null
        }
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

        val actualizado = usuario.copy(
            nombre = actual.nombre.trim(),
            clave = if (cambiaClave) actual.nuevaClave else usuario.clave
        )
        viewModelScope.launch {
            try {
                repo.actualizarUsuario(actualizado)
                _usuarioActual.value = actualizado
                _editar.update { it.copy(guardado = true) }
            } catch (e: SQLiteException) {
                _editar.update { it.copy(errorGeneral = mensajeErrorBd) }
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

    // Se llama desde Login, DESPUÉS de que la huella fue reconocida: abre la sesión de la cuenta recordada.
    // No se guarda ni se pide la clave: solo se busca el usuario por su correo en Room.
    fun ingresarConHuella() {
        val correo = _correoHuella.value ?: return
        viewModelScope.launch {
            try {
                val usuario = repo.buscarUsuarioPorCorreo(correo)
                if (usuario == null) {
                    // La cuenta ya no existe: se olvida la huella y se pide la clave normal
                    desactivarHuella()
                    _login.update { it.copy(errorGeneral = "La cuenta de la huella ya no existe. Ingresa con tu clave") }
                } else {
                    _usuarioActual.value = usuario
                    _login.value = LoginState()
                }
            } catch (e: SQLiteException) {
                _login.update { it.copy(errorGeneral = mensajeErrorBd) }
            }
        }
    }

    fun mostrarErrorHuella(mensaje: String) =
        _login.update { it.copy(errorGeneral = mensaje) }

    // ---------- Foto de perfil (la usa la pantalla de Bastián) ----------
    fun actualizarFoto(ruta: String) {
        val usuario = _usuarioActual.value ?: return
        val actualizado = usuario.copy(fotoPath = ruta)
        viewModelScope.launch {
            try {
                repo.actualizarUsuario(actualizado)
                _usuarioActual.value = actualizado
            } catch (e: SQLiteException) {
                // Si falla, se mantiene la foto anterior
            }
        }
    }
}
