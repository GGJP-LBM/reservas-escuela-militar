// RESPONSABLE: Bastián Henríquez
// Pruebas de la lógica de huella: se prueba SOLO la decisión (qué estado y qué mensaje),
// sin necesitar un teléfono ni un sensor real.
package com.example.reservas.util

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BiometriaTest {

    @Test
    fun codigoExito_esDisponible() {
        assertEquals(EstadoHuella.DISPONIBLE, estadoDesdeCodigo(BiometricManager.BIOMETRIC_SUCCESS))
    }

    @Test
    fun sinHuellaRegistrada_seDetecta() {
        assertEquals(
            EstadoHuella.SIN_HUELLA_REGISTRADA,
            estadoDesdeCodigo(BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED)
        )
    }

    @Test
    fun sinSensor_seDetecta() {
        assertEquals(
            EstadoHuella.SIN_SENSOR,
            estadoDesdeCodigo(BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE)
        )
    }

    @Test
    fun sensorNoDisponible_esNoDisponible() {
        assertEquals(
            EstadoHuella.NO_DISPONIBLE,
            estadoDesdeCodigo(BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE)
        )
    }

    @Test
    fun cancelarElDialogo_noMuestraError() {
        assertNull(mensajeErrorHuella(BiometricPrompt.ERROR_USER_CANCELED, "cancelado"))
        assertNull(mensajeErrorHuella(BiometricPrompt.ERROR_NEGATIVE_BUTTON, "usar clave"))
    }

    @Test
    fun demasiadosIntentos_pideUsarLaClave() {
        val mensaje = mensajeErrorHuella(BiometricPrompt.ERROR_LOCKOUT, "bloqueado")
        assertNotNull(mensaje)
        assertEquals("Demasiados intentos con la huella. Ingresa con tu clave", mensaje)
    }

    @Test
    fun otroError_muestraElTextoDelSistema() {
        assertEquals("Fallo raro", mensajeErrorHuella(BiometricPrompt.ERROR_HW_UNAVAILABLE, "Fallo raro"))
    }
}
