// PRUEBAS UNITARIAS de ModoTema: qué tema se dibuja según lo elegido y el tema del teléfono.
package com.example.reservas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModoTemaTest {

    @Test
    fun `claro y oscuro no dependen del tema del telefono`() {
        assertFalse(ModoTema.CLARO.usaOscuro(sistemaEnOscuro = true))
        assertFalse(ModoTema.CLARO.usaOscuro(sistemaEnOscuro = false))
        assertTrue(ModoTema.OSCURO.usaOscuro(sistemaEnOscuro = true))
        assertTrue(ModoTema.OSCURO.usaOscuro(sistemaEnOscuro = false))
    }

    @Test
    fun `automatico sigue el tema del telefono`() {
        assertTrue(ModoTema.AUTOMATICO.usaOscuro(sistemaEnOscuro = true))
        assertFalse(ModoTema.AUTOMATICO.usaOscuro(sistemaEnOscuro = false))
    }

    @Test
    fun `desde convierte el texto guardado`() {
        assertEquals(ModoTema.CLARO, ModoTema.desde("CLARO"))
        assertEquals(ModoTema.OSCURO, ModoTema.desde("OSCURO"))
        assertEquals(ModoTema.AUTOMATICO, ModoTema.desde("AUTOMATICO"))
    }

    @Test
    fun `sin nada guardado o con un texto desconocido usa el automatico`() {
        assertEquals(ModoTema.AUTOMATICO, ModoTema.desde(null))
        assertEquals(ModoTema.AUTOMATICO, ModoTema.desde("AZUL"))
    }
}
