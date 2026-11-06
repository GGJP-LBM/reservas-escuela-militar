// RESPONSABLE: Luis Romero
// ViewModel de usuarios: registro, login, sesión actual y foto de perfil.
// Todas las validaciones están aquí (lógica), NO en las pantallas.
package com.example.reservas.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reservas.ReservasApp
import com.example.reservas.model.Usuario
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
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorClave: String? = null,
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

class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as ReservasApp).repository

    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    private val _registro = MutableStateFlow(RegistroState())
    val registro: StateFlow<RegistroState> = _registro.asStateFlow()

    private val _login = MutableStateFlow(LoginState())
    val login: StateFlow<LoginState> = _login.asStateFlow()

    // ---------- Registro ----------
    fun onNombreChange(valor: String) = _registro.update { it.copy(nombre = valor, errorNombre = null) }
    fun onCorreoRegistroChange(valor: String) = _registro.update { it.copy(correo = valor, errorCorreo = null) }
    fun onClaveRegistroChange(valor: String) = _registro.update { it.copy(clave = valor, errorClave = null) }

    fun limpiarRegistro() {
        _registro.value = RegistroState()
    }

    fun registrar() {
        val actual = _registro.value
        val errorNombre = validarNombre(actual.nombre)
        val errorCorreo = validarCorreo(actual.correo)
        val errorClave = validarClave(actual.clave)

        if (errorNombre != null || errorCorreo != null || errorClave != null) {
            _registro.update {
                it.copy(errorNombre = errorNombre, errorCorreo = errorCorreo, errorClave = errorClave)
            }
            return
        }

        viewModelScope.launch {
            // Regla de negocio: no puede haber dos usuarios con el mismo correo
            if (repo.buscarUsuarioPorCorreo(actual.correo.trim()) != null) {
                _registro.update { it.copy(errorCorreo = "Este correo ya está registrado") }
                return@launch
            }
            repo.registrarUsuario(
                Usuario(
                    nombre = actual.nombre.trim(),
                    correo = actual.correo.trim(),
                    clave = actual.clave
                )
            )
            _registro.update { it.copy(registrado = true) }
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
            val usuario = repo.login(actual.correo.trim(), actual.clave)
            if (usuario == null) {
                _login.update { it.copy(errorGeneral = "Correo o clave incorrectos") }
            } else {
                _usuarioActual.value = usuario
                _login.value = LoginState()
            }
        }
    }

    fun cerrarSesion() {
        _usuarioActual.value = null
    }

    // ---------- Foto de perfil (la usa la pantalla de Bastián) ----------
    fun actualizarFoto(ruta: String) {
        val usuario = _usuarioActual.value ?: return
        val actualizado = usuario.copy(fotoPath = ruta)
        viewModelScope.launch {
            repo.actualizarUsuario(actualizado)
            _usuarioActual.value = actualizado
        }
    }

    // ---------- Funciones de validación ----------
    private fun validarNombre(nombre: String): String? = when {
        nombre.isBlank() -> "El nombre es obligatorio"
        nombre.trim().length < 3 -> "Debe tener al menos 3 letras"
        else -> null
    }

    private fun validarCorreo(correo: String): String? = when {
        correo.isBlank() -> "El correo es obligatorio"
        !Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Correo no válido"
        else -> null
    }

    private fun validarClave(clave: String): String? = when {
        clave.isBlank() -> "La clave es obligatoria"
        clave.length < 6 -> "Debe tener al menos 6 caracteres"
        !clave.any { it.isDigit() } -> "Debe incluir al menos un número"
        else -> null
    }
}
