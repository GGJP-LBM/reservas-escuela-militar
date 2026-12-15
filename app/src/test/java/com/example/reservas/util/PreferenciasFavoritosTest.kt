// PRUEBAS UNITARIAS de PreferenciasFavoritos. El Context y SharedPreferences se reemplazan por mocks (MockK)
// respaldados por un mapa en memoria.
package com.example.reservas.util

import android.content.Context
import android.content.SharedPreferences
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PreferenciasFavoritosTest {

    private val guardado = mutableMapOf<String, String?>()
    private val editor = mockk<SharedPreferences.Editor>()
    private val prefs = mockk<SharedPreferences>()
    private val contexto = mockk<Context>()

    @Before
    fun setUp() {
        every { contexto.applicationContext } returns contexto
        every { contexto.getSharedPreferences("favoritos_prefs", Context.MODE_PRIVATE) } returns prefs
        every { prefs.getString(any(), any()) } answers { guardado[firstArg<String>()] ?: secondArg<String?>() }
        every { prefs.edit() } returns editor
        every { editor.putString(any(), any()) } answers {
            guardado[firstArg<String>()] = secondArg<String?>()
            editor
        }
        every { editor.apply() } just Runs
    }

    @Test
    fun `sin nada guardado no hay favoritos`() {
        assertTrue(PreferenciasFavoritos(contexto).favoritosDe(3).isEmpty())
    }

    @Test
    fun `guardar recuerda los favoritos del usuario`() {
        PreferenciasFavoritos(contexto).guardar(3, setOf(7, 1, 4))

        assertEquals(setOf(1, 4, 7), PreferenciasFavoritos(contexto).favoritosDe(3))
        assertEquals("1,4,7", guardado["favoritos_3"])
    }

    @Test
    fun `cada usuario tiene su propia lista`() {
        val preferencias = PreferenciasFavoritos(contexto)

        preferencias.guardar(3, setOf(1))
        preferencias.guardar(8, setOf(2, 5))

        assertEquals(setOf(1), preferencias.favoritosDe(3))
        assertEquals(setOf(2, 5), preferencias.favoritosDe(8))
    }

    @Test
    fun `guardar una lista vacia quita todos los favoritos`() {
        val preferencias = PreferenciasFavoritos(contexto)
        preferencias.guardar(3, setOf(1, 2))

        preferencias.guardar(3, emptySet())

        assertTrue(preferencias.favoritosDe(3).isEmpty())
    }

    @Test
    fun `deTexto ignora espacios y valores que no son numeros`() {
        assertEquals(setOf(1, 4), PreferenciasFavoritos.deTexto(" 1, x ,4,,"))
        assertTrue(PreferenciasFavoritos.deTexto(null).isEmpty())
    }
}
