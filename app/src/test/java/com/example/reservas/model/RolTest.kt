// PRUEBAS UNITARIAS de los roles: que cada rol tenga los permisos y límites correctos.
package com.example.reservas.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolTest {

    @Test
    fun `hay cuatro roles y el administrador no se puede elegir al registrarse`() {
        assertEquals(4, Rol.entries.size)
        assertFalse(Rol.registrables.contains(Rol.ADMINISTRADOR))
    }

    @Test
    fun `solo el administrador resuelve solicitudes y gestiona recintos`() {
        Rol.entries.forEach { rol ->
            assertEquals(rol == Rol.ADMINISTRADOR, rol.puedeResolverSolicitudes)
            assertEquals(rol == Rol.ADMINISTRADOR, rol.puedeGestionarRecintos)
        }
    }

    @Test
    fun `administrador y encargado de rama ven la agenda`() {
        assertTrue(Rol.ADMINISTRADOR.puedeVerAgenda)
        assertTrue(Rol.ENCARGADO_RAMA.puedeVerAgenda)
        assertFalse(Rol.ALUMNO.puedeVerAgenda)
        assertFalse(Rol.EXTERNO.puedeVerAgenda)
    }

    @Test
    fun `el limite de personas depende del rol y de la capacidad`() {
        // Recinto grande (capacidad 200)
        assertEquals(200, Rol.ENCARGADO_RAMA.limitePersonas(200))
        assertEquals(20, Rol.ALUMNO.limitePersonas(200))
        assertEquals(10, Rol.EXTERNO.limitePersonas(200))
        // Recinto chico (capacidad 8): nadie puede pasar la capacidad
        assertEquals(8, Rol.ALUMNO.limitePersonas(8))
        assertEquals(8, Rol.EXTERNO.limitePersonas(8))
    }

    @Test
    fun `un texto desconocido se trata como alumno`() {
        assertEquals(Rol.EXTERNO, Rol.desde("EXTERNO"))
        assertEquals(Rol.ALUMNO, Rol.desde("CUALQUIER_COSA"))
        assertEquals(Rol.ALUMNO, Rol.desde(null))
    }
}
