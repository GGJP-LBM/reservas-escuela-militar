// PRUEBAS UNITARIAS de EstadoReserva: conversión del texto que envía el microservicio.
package com.example.reservas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EstadoReservaTest {

    @Test
    fun `convierte los tres textos que envia el microservicio`() {
        assertEquals(EstadoReserva.PENDIENTE, EstadoReserva.desde("PENDIENTE"))
        assertEquals(EstadoReserva.APROBADA, EstadoReserva.desde("APROBADA"))
        assertEquals(EstadoReserva.RECHAZADA, EstadoReserva.desde("RECHAZADA"))
    }

    @Test
    fun `un texto desconocido o nulo se trata como pendiente`() {
        assertEquals(EstadoReserva.PENDIENTE, EstadoReserva.desde("OTRO"))
        assertEquals(EstadoReserva.PENDIENTE, EstadoReserva.desde(""))
        assertEquals(EstadoReserva.PENDIENTE, EstadoReserva.desde(null))
    }

    @Test
    fun `cada estado tiene etiqueta y descripcion para mostrar y para el lector de pantalla`() {
        assertEquals("Aprobada", EstadoReserva.APROBADA.etiqueta)
        assertEquals("Pendiente", EstadoReserva.PENDIENTE.etiqueta)
        assertEquals("Rechazada", EstadoReserva.RECHAZADA.etiqueta)
        assertTrue(EstadoReserva.entries.all { it.descripcion.isNotBlank() })
    }
}
