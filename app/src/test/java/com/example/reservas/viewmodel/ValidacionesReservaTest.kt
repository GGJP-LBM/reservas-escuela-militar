// PRUEBAS UNITARIAS de las validaciones de reservas y recintos.
// La fecha de "hoy" se fija en el test para que el resultado no dependa del día en que se corre.
package com.example.reservas.viewmodel

import com.example.reservas.model.Rol
import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesReservaTest {

    // "Hoy" para las pruebas: 15/12/2026 a las 00:00
    private val hoy = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, 15)
    }.time

    @Test
    fun `fecha vacia mal escrita o inexistente da error`() {
        assertEquals("La fecha es obligatoria", ValidacionesReserva.validarFecha("", hoy))
        assertEquals("Usa el formato dd/mm/aaaa", ValidacionesReserva.validarFecha("2026-12-20", hoy))
        assertEquals("La fecha no existe", ValidacionesReserva.validarFecha("31/02/2027", hoy))
    }

    @Test
    fun `fecha pasada da error y hoy o futura es valida`() {
        assertEquals("La fecha no puede ser pasada", ValidacionesReserva.validarFecha("14/12/2026", hoy))
        assertNull(ValidacionesReserva.validarFecha("15/12/2026", hoy))
        assertNull(ValidacionesReserva.validarFecha("20/01/2027", hoy))
        assertNull(ValidacionesReserva.validarFecha("13/02/2027", hoy))
        assertEquals("Máximo 60 días de anticipación", ValidacionesReserva.validarFecha("14/02/2027", hoy))
    }

    @Test
    fun `motivo corto da error`() {
        assertEquals("El motivo es obligatorio", ValidacionesReserva.validarMotivo("  "))
        assertEquals("Describe el motivo (mínimo 5 letras)", ValidacionesReserva.validarMotivo("abc"))
        assertNull(ValidacionesReserva.validarMotivo("Entrenamiento de rugby"))
    }

    @Test
    fun `personas respeta la capacidad del recinto`() {
        assertEquals("Indica la cantidad de personas", ValidacionesReserva.validarPersonas("", 50, Rol.ALUMNO))
        assertEquals("Debe ser un número", ValidacionesReserva.validarPersonas("diez", 50, Rol.ALUMNO))
        assertEquals("Debe ser mayor a 0", ValidacionesReserva.validarPersonas("0", 50, Rol.ALUMNO))
        assertEquals(
            "Máximo 50 personas en este recinto",
            ValidacionesReserva.validarPersonas("60", 50, Rol.ENCARGADO_RAMA)
        )
    }

    @Test
    fun `personas respeta el limite de cada rol`() {
        assertEquals(
            "Como Alumno puedes reservar para máximo 20 personas",
            ValidacionesReserva.validarPersonas("21", 200, Rol.ALUMNO)
        )
        assertEquals(
            "Como Externo puedes reservar para máximo 10 personas",
            ValidacionesReserva.validarPersonas("11", 200, Rol.EXTERNO)
        )
        assertNull(ValidacionesReserva.validarPersonas("200", 200, Rol.ENCARGADO_RAMA))
        assertNull(ValidacionesReserva.validarPersonas("20", 200, Rol.ALUMNO))
    }

    @Test
    fun `validaciones del formulario de recintos`() {
        assertEquals("El nombre es obligatorio", ValidacionesRecinto.validarNombre(""))
        assertEquals("El tipo es obligatorio", ValidacionesRecinto.validarTipo(" "))
        assertEquals("Debe ser un número", ValidacionesRecinto.validarCapacidad("muchos"))
        assertEquals("Debe ser mayor a 0", ValidacionesRecinto.validarCapacidad("-5"))
        assertEquals("Máximo 1000 personas", ValidacionesRecinto.validarCapacidad("5000"))
        assertNull(ValidacionesRecinto.validarCapacidad("40"))
    }
}
