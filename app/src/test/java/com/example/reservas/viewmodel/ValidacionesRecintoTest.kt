// RESPONSABLE: Bastián Henríquez
// PRUEBAS UNITARIAS de ValidacionesRecinto (formulario de "Gestionar recintos"). Es lógica pura, sin mocks.
package com.example.reservas.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesRecintoTest {

    @Test
    fun `el nombre es obligatorio y debe tener al menos 3 letras`() {
        assertEquals("El nombre es obligatorio", ValidacionesRecinto.validarNombre(""))
        assertEquals("El nombre es obligatorio", ValidacionesRecinto.validarNombre("   "))
        assertEquals("Debe tener al menos 3 letras", ValidacionesRecinto.validarNombre(" ab "))
        assertNull(ValidacionesRecinto.validarNombre("Tatami"))
    }

    @Test
    fun `el tipo es obligatorio`() {
        assertEquals("El tipo es obligatorio", ValidacionesRecinto.validarTipo(" "))
        assertNull(ValidacionesRecinto.validarTipo("Combate"))
    }

    @Test
    fun `la capacidad es obligatoria y debe ser un numero`() {
        assertEquals("Indica la capacidad", ValidacionesRecinto.validarCapacidad(""))
        assertEquals("Debe ser un número", ValidacionesRecinto.validarCapacidad("veinte"))
        assertEquals("Debe ser un número", ValidacionesRecinto.validarCapacidad("12.5"))
    }

    @Test
    fun `la capacidad debe estar entre 1 y 1000`() {
        assertEquals("Debe ser mayor a 0", ValidacionesRecinto.validarCapacidad("0"))
        assertEquals("Debe ser mayor a 0", ValidacionesRecinto.validarCapacidad("-5"))
        assertEquals("Máximo 1000 personas", ValidacionesRecinto.validarCapacidad("1001"))
        assertNull(ValidacionesRecinto.validarCapacidad("1"))
        assertNull(ValidacionesRecinto.validarCapacidad(" 1000 "))
    }
}
