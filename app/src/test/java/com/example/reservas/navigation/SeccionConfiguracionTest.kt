package com.example.reservas.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SeccionConfiguracionTest {

    @Test
    fun `hay tres secciones en el orden en que se muestran`() {
        assertEquals(
            listOf("Apariencia", "Seguridad", "Cuenta"),
            SeccionConfiguracion.entries.map { it.titulo }
        )
    }

    @Test
    fun `cada seccion tiene una ruta distinta`() {
        val rutas = SeccionConfiguracion.entries.map { it.ruta }
        assertEquals(rutas.size, rutas.toSet().size)
    }

    @Test
    fun `ninguna seccion queda sin descripcion`() {
        assertTrue(SeccionConfiguracion.entries.all { it.descripcion.isNotBlank() })
    }
}
