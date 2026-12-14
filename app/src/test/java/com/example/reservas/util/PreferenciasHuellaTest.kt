// RESPONSABLE: Bastián Henríquez
// PRUEBAS UNITARIAS de PreferenciasHuella. El Context y SharedPreferences se reemplazan por mocks (MockK)
// respaldados por un mapa en memoria.
package com.example.reservas.util

import android.content.Context
import android.content.SharedPreferences
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class PreferenciasHuellaTest {

    private val guardado = mutableMapOf<String, String?>()
    private val editor = mockk<SharedPreferences.Editor>()
    private val prefs = mockk<SharedPreferences>()
    private val contexto = mockk<Context>()

    @Before
    fun setUp() {
        every { contexto.applicationContext } returns contexto
        every { contexto.getSharedPreferences("huella_prefs", Context.MODE_PRIVATE) } returns prefs
        every { prefs.getString(any(), any()) } answers { guardado[firstArg<String>()] ?: secondArg<String?>() }
        every { prefs.edit() } returns editor
        every { editor.putString(any(), any()) } answers {
            guardado[firstArg<String>()] = secondArg<String?>()
            editor
        }
        every { editor.remove(any()) } answers {
            guardado.remove(firstArg<String>())
            editor
        }
        every { editor.apply() } just Runs
    }

    @Test
    fun `sin huella activada no hay correo guardado`() {
        assertNull(PreferenciasHuella(contexto).correoGuardado())
    }

    @Test
    fun `guardar recuerda el correo de la cuenta`() {
        val preferencias = PreferenciasHuella(contexto)

        preferencias.guardar("alumno@em.cl")

        assertEquals("alumno@em.cl", preferencias.correoGuardado())
    }

    @Test
    fun `solo se guarda el correo y nunca una clave`() {
        PreferenciasHuella(contexto).guardar("alumno@em.cl")

        assertEquals(listOf("alumno@em.cl"), guardado.values.toList())
    }

    @Test
    fun `borrar olvida la cuenta`() {
        val preferencias = PreferenciasHuella(contexto)
        preferencias.guardar("alumno@em.cl")

        preferencias.borrar()

        assertNull(preferencias.correoGuardado())
    }
}
