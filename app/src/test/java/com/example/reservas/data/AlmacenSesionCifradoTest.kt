// RESPONSABLE: Luis Romero
// PRUEBAS UNITARIAS del almacén cifrado del token. SharedPreferences se reemplaza por un mock (MockK)
// respaldado por un mapa en memoria, y en vez del Android Keystore se usa una llave AES de la JVM:
// el cifrado AES-GCM que se ejecuta es el real.
package com.example.reservas.data

import android.content.SharedPreferences
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import java.security.KeyStoreException
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class AlmacenSesionCifradoTest {

    private val guardado = mutableMapOf<String, String?>()
    private val editor = mockk<SharedPreferences.Editor>()
    private val prefs = mockk<SharedPreferences>()

    private fun nuevaLlave(): SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
    private val llave = nuevaLlave()

    @Before
    fun setUp() {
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

    private fun almacen(obtenerLlave: () -> SecretKey = { llave }) = AlmacenSesionCifrado(prefs, obtenerLlave)

    @Test
    fun `sin token guardado devuelve null`() {
        assertNull(almacen().leerToken())
    }

    @Test
    fun `el token se recupera igual despues de guardarlo`() {
        almacen().guardarToken("token-secreto-123")

        assertEquals("token-secreto-123", almacen().leerToken())
    }

    @Test
    fun `lo que queda en SharedPreferences no contiene el token en claro`() {
        almacen().guardarToken("token-secreto-123")

        assertEquals(1, guardado.size)
        assertFalse(guardado.values.first()!!.contains("token-secreto-123"))
    }

    @Test
    fun `guardar dos veces el mismo token produce textos cifrados distintos`() {
        almacen().guardarToken("token-secreto-123")
        val primero = guardado.values.first()
        almacen().guardarToken("token-secreto-123")

        assertNotEquals(primero, guardado.values.first())
    }

    @Test
    fun `con otra llave el token no se puede leer`() {
        almacen().guardarToken("token-secreto-123")
        val otraLlave = nuevaLlave()

        assertNull(almacen { otraLlave }.leerToken())
    }

    @Test
    fun `un valor alterado o con otro formato devuelve null`() {
        almacen().guardarToken("token-secreto-123")
        val clave = guardado.keys.first()

        guardado[clave] = "sin-separador"
        assertNull(almacen().leerToken())

        guardado[clave] = "%%%:%%%"
        assertNull(almacen().leerToken())

        guardado[clave] = "AAAA:AAAA"
        assertNull(almacen().leerToken())
    }

    @Test
    fun `si el Keystore no esta disponible no se guarda nada en claro`() {
        val sinKeystore = almacen { throw KeyStoreException("no disponible") }

        sinKeystore.guardarToken("token-secreto-123")

        assertEquals(0, guardado.size)
        assertNull(sinKeystore.leerToken())
    }

    @Test
    fun `borrarToken elimina el token guardado`() {
        almacen().guardarToken("token-secreto-123")

        almacen().borrarToken()

        assertNull(almacen().leerToken())
    }
}
