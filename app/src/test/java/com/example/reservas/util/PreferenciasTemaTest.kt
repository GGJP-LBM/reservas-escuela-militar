// PRUEBAS UNITARIAS de PreferenciasTema. El Context y SharedPreferences se reemplazan por mocks (MockK)
// respaldados por un mapa en memoria.
package com.example.reservas.util

import android.content.Context
import android.content.SharedPreferences
import com.example.reservas.model.ModoTema
import com.example.reservas.model.TamanoTexto
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PreferenciasTemaTest {

    private val guardado = mutableMapOf<String, String?>()
    private val editor = mockk<SharedPreferences.Editor>()
    private val prefs = mockk<SharedPreferences>()
    private val contexto = mockk<Context>()

    @Before
    fun setUp() {
        every { contexto.applicationContext } returns contexto
        every { contexto.getSharedPreferences("tema_prefs", Context.MODE_PRIVATE) } returns prefs
        every { prefs.getString(any(), any()) } answers { guardado[firstArg<String>()] ?: secondArg<String?>() }
        every { prefs.edit() } returns editor
        every { editor.putString(any(), any()) } answers {
            guardado[firstArg<String>()] = secondArg<String?>()
            editor
        }
        every { editor.apply() } just Runs
    }

    @Test
    fun `sin nada guardado el texto es normal y las animaciones no estan reducidas`() {
        val preferencias = PreferenciasTema(contexto)

        assertEquals(TamanoTexto.NORMAL, preferencias.tamanoGuardado())
        assertFalse(preferencias.animacionesReducidas())
    }

    @Test
    fun `guardarTamano recuerda el tamano elegido`() {
        val preferencias = PreferenciasTema(contexto)

        preferencias.guardarTamano(TamanoTexto.GRANDE)

        assertEquals(TamanoTexto.GRANDE, PreferenciasTema(contexto).tamanoGuardado())
    }

    @Test
    fun `guardarAnimacionesReducidas recuerda la preferencia y permite volver atras`() {
        val preferencias = PreferenciasTema(contexto)

        preferencias.guardarAnimacionesReducidas(true)
        assertTrue(preferencias.animacionesReducidas())

        preferencias.guardarAnimacionesReducidas(false)
        assertFalse(preferencias.animacionesReducidas())
    }

    @Test
    fun `cada preferencia se guarda por separado`() {
        val preferencias = PreferenciasTema(contexto)

        preferencias.guardar(ModoTema.OSCURO)
        preferencias.guardarTamano(TamanoTexto.MUY_GRANDE)

        assertEquals(ModoTema.OSCURO, preferencias.modoGuardado())
        assertEquals(TamanoTexto.MUY_GRANDE, preferencias.tamanoGuardado())
    }

    @Test
    fun `sin nada guardado el tema es automatico`() {
        assertEquals(ModoTema.AUTOMATICO, PreferenciasTema(contexto).modoGuardado())
    }

    @Test
    fun `guardar recuerda el tema elegido`() {
        val preferencias = PreferenciasTema(contexto)

        preferencias.guardar(ModoTema.OSCURO)

        assertEquals(ModoTema.OSCURO, preferencias.modoGuardado())
        assertEquals(listOf("OSCURO"), guardado.values.toList())
    }

    @Test
    fun `el tema guardado sobrevive a una nueva instancia`() {
        PreferenciasTema(contexto).guardar(ModoTema.CLARO)

        assertEquals(ModoTema.CLARO, PreferenciasTema(contexto).modoGuardado())
    }
}
