// PRUEBAS UNITARIAS de las validaciones de cuenta (registro, recuperar clave y editar perfil).
// No necesitan mocks: son funciones puras que reciben texto y devuelven un error o null.
package com.example.reservas.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesUsuarioTest {

    @Test
    fun `nombre vacio o muy corto da error`() {
        assertEquals("El nombre es obligatorio", ValidacionesUsuario.validarNombre("   "))
        assertEquals("Debe tener al menos 3 letras", ValidacionesUsuario.validarNombre("Al"))
        assertNull(ValidacionesUsuario.validarNombre("Luis Romero"))
    }

    @Test
    fun `correo con formato invalido da error`() {
        assertEquals("El correo es obligatorio", ValidacionesUsuario.validarCorreo(""))
        assertEquals("Correo no válido", ValidacionesUsuario.validarCorreo("luis@duoc"))
        assertEquals("Correo no válido", ValidacionesUsuario.validarCorreo("luisduoc.cl"))
        assertNull(ValidacionesUsuario.validarCorreo("lu.romerol@duocuc.cl"))
    }

    @Test
    fun `clave debe tener 6 caracteres con letras y numeros`() {
        assertEquals("La clave es obligatoria", ValidacionesUsuario.validarClave(""))
        assertEquals("Debe tener al menos 6 caracteres", ValidacionesUsuario.validarClave("ab12"))
        assertEquals("Debe incluir al menos un número", ValidacionesUsuario.validarClave("abcdefg"))
        assertEquals("Debe incluir al menos una letra", ValidacionesUsuario.validarClave("123456"))
        assertNull(ValidacionesUsuario.validarClave("Alumno123"))
    }

    @Test
    fun `confirmacion distinta da error`() {
        assertEquals("Repite la clave", ValidacionesUsuario.validarConfirmacion("Clave123", ""))
        assertEquals("Las claves no coinciden", ValidacionesUsuario.validarConfirmacion("Clave123", "Clave124"))
        assertNull(ValidacionesUsuario.validarConfirmacion("Clave123", "Clave123"))
    }

    @Test
    fun `palabra secreta corta da error`() {
        assertEquals("La palabra secreta es obligatoria", ValidacionesUsuario.validarPalabraSecreta(" "))
        assertEquals("Debe tener al menos 4 letras", ValidacionesUsuario.validarPalabraSecreta("ola"))
        assertNull(ValidacionesUsuario.validarPalabraSecreta("escuela"))
    }

    @Test
    fun `palabra secreta se compara sin importar mayusculas ni espacios`() {
        assertTrue(ValidacionesUsuario.palabraCoincide("escuela", "  Escuela "))
        assertFalse(ValidacionesUsuario.palabraCoincide("escuela", "escuelas"))
    }
}
