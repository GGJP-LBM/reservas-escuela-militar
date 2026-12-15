package com.example.reservas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TamanoTextoTest {

    @Test
    fun `desde reconoce cada tamano por su nombre`() {
        TamanoTexto.entries.forEach { assertEquals(it, TamanoTexto.desde(it.name)) }
    }

    @Test
    fun `desde usa el tamano normal si no hay nada guardado o el texto no existe`() {
        assertEquals(TamanoTexto.NORMAL, TamanoTexto.desde(null))
        assertEquals(TamanoTexto.NORMAL, TamanoTexto.desde("GIGANTE"))
    }

    @Test
    fun `el tamano normal no cambia la letra y los demas la agrandan en orden`() {
        assertEquals(1.0f, TamanoTexto.NORMAL.factor, 0.0001f)
        assertTrue(TamanoTexto.GRANDE.factor > TamanoTexto.NORMAL.factor)
        assertTrue(TamanoTexto.MUY_GRANDE.factor > TamanoTexto.GRANDE.factor)
    }
}
