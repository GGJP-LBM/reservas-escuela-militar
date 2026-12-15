package com.example.reservas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ResumenReservasTest {

    private val hoy = LocalDate.of(2026, 12, 14)

    private fun reserva(id: Int, fecha: String, bloque: String = "10:00 - 12:00", estado: String = "PENDIENTE") =
        Reserva(
            id = id, usuarioId = 3, recintoId = 1, recintoNombre = "Estadio",
            fecha = fecha, bloque = bloque, motivo = "Entrenamiento", personas = 5, estado = estado
        )

    @Test
    fun `sin reservas todo queda en cero y no hay proxima`() {
        val resumen = ResumenReservas.de(emptyList(), hoy)

        assertEquals(0, resumen.total)
        assertNull(resumen.proxima)
    }

    @Test
    fun `cuenta las reservas de cada estado`() {
        val lista = listOf(
            reserva(1, "15/12/2026", estado = "PENDIENTE"),
            reserva(2, "16/12/2026", estado = "PENDIENTE"),
            reserva(3, "17/12/2026", estado = "APROBADA"),
            reserva(4, "18/12/2026", estado = "RECHAZADA")
        )

        val resumen = ResumenReservas.de(lista, hoy)

        assertEquals(2, resumen.pendientes)
        assertEquals(1, resumen.aprobadas)
        assertEquals(1, resumen.rechazadas)
        assertEquals(4, resumen.total)
    }

    @Test
    fun `cantidad entrega el numero de cada filtro`() {
        val resumen = ResumenReservas(pendientes = 2, aprobadas = 1, rechazadas = 3, proxima = null)

        assertEquals(6, resumen.cantidad(null))
        assertEquals(2, resumen.cantidad(EstadoReserva.PENDIENTE))
        assertEquals(1, resumen.cantidad(EstadoReserva.APROBADA))
        assertEquals(3, resumen.cantidad(EstadoReserva.RECHAZADA))
    }

    @Test
    fun `la proxima es la aprobada con la fecha mas cercana`() {
        val lista = listOf(
            reserva(1, "20/12/2026", estado = "APROBADA"),
            reserva(2, "16/12/2026", estado = "APROBADA"),
            reserva(3, "15/12/2026", estado = "PENDIENTE")
        )

        assertEquals(2, ResumenReservas.de(lista, hoy).proxima?.id)
    }

    @Test
    fun `el mismo dia gana el bloque mas temprano`() {
        val lista = listOf(
            reserva(1, "16/12/2026", bloque = "14:00 - 16:00", estado = "APROBADA"),
            reserva(2, "16/12/2026", bloque = "08:00 - 10:00", estado = "APROBADA")
        )

        assertEquals(2, ResumenReservas.de(lista, hoy).proxima?.id)
    }

    @Test
    fun `una aprobada de hoy cuenta como proxima y una de ayer no`() {
        val deAyer = reserva(1, "13/12/2026", estado = "APROBADA")
        val deHoy = reserva(2, "14/12/2026", estado = "APROBADA")

        assertEquals(2, ResumenReservas.de(listOf(deAyer, deHoy), hoy).proxima?.id)
        assertNull(ResumenReservas.de(listOf(deAyer), hoy).proxima)
    }

    @Test
    fun `una fecha mal escrita no rompe el resumen`() {
        val lista = listOf(reserva(1, "no es fecha", estado = "APROBADA"))

        val resumen = ResumenReservas.de(lista, hoy)

        assertEquals(1, resumen.aprobadas)
        assertNull(resumen.proxima)
    }

    @Test
    fun `filtrar sin estado devuelve todas y con estado solo las de ese estado`() {
        val pendiente = reserva(1, "15/12/2026", estado = "PENDIENTE")
        val aprobada = reserva(2, "16/12/2026", estado = "APROBADA")
        val lista = listOf(pendiente, aprobada)

        assertEquals(lista, ResumenReservas.filtrar(lista, null))
        assertEquals(listOf(aprobada), ResumenReservas.filtrar(lista, EstadoReserva.APROBADA))
        assertEquals(emptyList<Reserva>(), ResumenReservas.filtrar(lista, EstadoReserva.RECHAZADA))
    }

    @Test
    fun `fechaDe convierte el formato de la app y rechaza textos invalidos`() {
        assertEquals(LocalDate.of(2026, 12, 15), ResumenReservas.fechaDe("15/12/2026"))
        assertNull(ResumenReservas.fechaDe("2026-12-15"))
        assertNull(ResumenReservas.fechaDe(""))
    }

    @Test
    fun `diaYMes entrega el dia y el mes abreviado en espanol`() {
        assertEquals("17" to "DIC", ResumenReservas.diaYMes("17/12/2026"))
        assertEquals("5" to "ENE", ResumenReservas.diaYMes("05/01/2027"))
    }

    @Test
    fun `diaYMes de un texto invalido es nulo`() {
        assertNull(ResumenReservas.diaYMes("mañana"))
    }
}
