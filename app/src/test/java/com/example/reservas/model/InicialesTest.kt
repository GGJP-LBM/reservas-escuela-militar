package com.example.reservas.model

import org.junit.Assert.assertEquals
import org.junit.Test

class InicialesTest {

    @Test
    fun `usa la primera y la ultima palabra del nombre`() {
        assertEquals("AP", inicialesDe("Alumno de Prueba"))
        assertEquals("LR", inicialesDe("Luis Romero"))
    }

    @Test
    fun `un nombre de una palabra da una sola inicial`() {
        assertEquals("M", inicialesDe("martin"))
    }

    @Test
    fun `ignora espacios de mas y pasa a mayusculas`() {
        assertEquals("BH", inicialesDe("  bastian   henriquez "))
    }

    @Test
    fun `un nombre vacio muestra un signo de pregunta`() {
        assertEquals("?", inicialesDe(""))
        assertEquals("?", inicialesDe("   "))
    }
}
