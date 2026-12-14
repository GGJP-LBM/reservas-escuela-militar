// PRUEBAS UNITARIAS del codificador de claves (PBKDF2). No usa mocks: es lógica pura.
package reservas_ms.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CodificadorClavesTest {

    private val codificador = CodificadorClaves()

    @Test
    fun `el hash no contiene la clave original y usa el formato pbkdf2`() {
        val hash = codificador.codificar("Admin123")

        assertFalse(hash.contains("Admin123"))
        val partes = hash.split("$")
        assertEquals(4, partes.size)
        assertEquals("pbkdf2", partes[0])
    }

    @Test
    fun `coincide devuelve true con la clave correcta`() {
        val hash = codificador.codificar("Admin123")
        assertTrue(codificador.coincide("Admin123", hash))
    }

    @Test
    fun `coincide devuelve false con otra clave o distinta mayuscula`() {
        val hash = codificador.codificar("Admin123")
        assertFalse(codificador.coincide("Admin124", hash))
        assertFalse(codificador.coincide("admin123", hash))
    }

    @Test
    fun `la misma clave genera hashes distintos porque la sal es aleatoria`() {
        assertNotEquals(codificador.codificar("Admin123"), codificador.codificar("Admin123"))
    }

    @Test
    fun `un hash alterado o con otro formato nunca coincide`() {
        assertFalse(codificador.coincide("Admin123", ""))
        assertFalse(codificador.coincide("Admin123", "Admin123"))
        assertFalse(codificador.coincide("Admin123", "pbkdf2\$abc\$AAAA\$AAAA"))
        assertFalse(codificador.coincide("Admin123", "pbkdf2\$1000\$%%%\$%%%"))
        assertFalse(codificador.coincide("Admin123", "otro\$1000\$AAAA\$AAAA"))
    }
}
