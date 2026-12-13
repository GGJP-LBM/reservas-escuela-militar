// RESPONSABLE: Bastián Henríquez
// Huella dactilar: revisa si el teléfono puede leer huellas y muestra el diálogo del sistema (BiometricPrompt).
// La lógica "pura" (estadoDesdeCodigo y mensajeErrorHuella) está separada para poder probarla con tests unitarios.
package com.example.reservas.util

import android.content.Context
import android.content.ContextWrapper
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

// Qué tan listo está el teléfono para usar huella
enum class EstadoHuella {
    DISPONIBLE,
    SIN_SENSOR,
    SIN_HUELLA_REGISTRADA,
    NO_DISPONIBLE
}

// Traduce el código que devuelve Android a nuestro estado (lógica pura, se prueba en BiometriaTest)
fun estadoDesdeCodigo(codigo: Int): EstadoHuella = when (codigo) {
    BiometricManager.BIOMETRIC_SUCCESS -> EstadoHuella.DISPONIBLE
    BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> EstadoHuella.SIN_SENSOR
    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> EstadoHuella.SIN_HUELLA_REGISTRADA
    else -> EstadoHuella.NO_DISPONIBLE
}

// Pregunta a Android si este teléfono puede autenticar con huella
fun estadoHuella(contexto: Context): EstadoHuella {
    val codigo = BiometricManager.from(contexto)
        .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
    return estadoDesdeCodigo(codigo)
}

// Decide qué mensaje mostrar cuando el diálogo termina con error.
// Devuelve null si el usuario solo canceló (no hay que mostrar nada).
fun mensajeErrorHuella(codigo: Int, textoSistema: String): String? = when (codigo) {
    BiometricPrompt.ERROR_USER_CANCELED,
    BiometricPrompt.ERROR_NEGATIVE_BUTTON,
    BiometricPrompt.ERROR_CANCELED -> null

    BiometricPrompt.ERROR_LOCKOUT,
    BiometricPrompt.ERROR_LOCKOUT_PERMANENT ->
        "Demasiados intentos con la huella. Ingresa con tu clave"

    else -> textoSistema
}

// En Compose el contexto puede venir "envuelto"; esto busca la Activity real que necesita BiometricPrompt
fun Context.buscarActivity(): FragmentActivity? {
    var actual: Context = this
    while (actual is ContextWrapper) {
        if (actual is FragmentActivity) return actual
        actual = actual.baseContext
    }
    return null
}

// Muestra el diálogo del sistema para leer la huella.
// alExito: la huella fue reconocida. alError: mensaje para mostrar en pantalla.
// Si la huella no coincide, el propio diálogo deja reintentar solo.
fun pedirHuella(
    activity: FragmentActivity,
    titulo: String,
    subtitulo: String,
    alExito: () -> Unit,
    alError: (String) -> Unit
) {
    val ejecutor = ContextCompat.getMainExecutor(activity)

    val respuesta = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            alExito()
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            mensajeErrorHuella(errorCode, errString.toString())?.let(alError)
        }
    }

    val datosDialogo = BiometricPrompt.PromptInfo.Builder()
        .setTitle(titulo)
        .setSubtitle(subtitulo)
        .setNegativeButtonText("Usar clave")
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        .build()

    BiometricPrompt(activity, ejecutor, respuesta).authenticate(datosDialogo)
}
