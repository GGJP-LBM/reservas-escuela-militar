// PRUEBAS UNITARIAS de FechaUtil: la conversión entre el DatePicker (milisegundos UTC) y el texto dd/MM/yyyy.
package com.example.reservas.util

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FechaUtilTest {

    // 15/12/2026 a las 00:00 UTC, como lo entrega el DatePicker
    private val quinceDiciembre = 1797292800000L
    private val unDia = 24L * 60 * 60 * 1000

    @Test
    fun `convierte los milisegundos del calendario a texto`() {
        assertEquals("15/12/2026", FechaUtil.desdeMillisUtc(quinceDiciembre))
    }

    @Test
    fun `convierte el texto a milisegundos y vuelve igual`() {
        assertEquals(quinceDiciembre, FechaUtil.aMillisUtc("15/12/2026"))
        assertEquals("01/03/2027", FechaUtil.desdeMillisUtc(FechaUtil.aMillisUtc("01/03/2027")!!))
    }

    @Test
    fun `texto que no es fecha devuelve null`() {
        assertNull(FechaUtil.aMillisUtc(""))
        assertNull(FechaUtil.aMillisUtc("31/02/2027"))
        assertNull(FechaUtil.aMillisUtc("mañana"))
    }

    @Test
    fun `inicio de hoy usa el dia del telefono a medianoche UTC`() {
        val hoy = Calendar.getInstance().apply {
            clear()
            set(2026, Calendar.DECEMBER, 15, 18, 30)   // 15/12/2026 a las 18:30
        }
        assertEquals(quinceDiciembre, FechaUtil.inicioDeHoyUtc(hoy))
    }

    @Test
    fun `solo se pueden elegir hoy y dias futuros`() {
        assertFalse(FechaUtil.esSeleccionable(quinceDiciembre - unDia, hoyUtc = quinceDiciembre))
        assertTrue(FechaUtil.esSeleccionable(quinceDiciembre, hoyUtc = quinceDiciembre))
        assertTrue(FechaUtil.esSeleccionable(quinceDiciembre + unDia, hoyUtc = quinceDiciembre))
    }
}
