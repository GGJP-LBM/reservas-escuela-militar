// PRUEBAS UNITARIAS de las políticas de reserva por rol (herencia y polimorfismo).
package reservas_ms.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PoliticaReservaTest {

    @Test
    fun `cada rol recibe su propia politica`() {
        assertTrue(PoliticaReserva.para(RolUsuario.ADMINISTRADOR) is PoliticaAdministrador)
        assertTrue(PoliticaReserva.para(RolUsuario.ENCARGADO_RAMA) is PoliticaEncargadoRama)
        assertTrue(PoliticaReserva.para(RolUsuario.ALUMNO) is PoliticaAlumno)
        assertTrue(PoliticaReserva.para(RolUsuario.EXTERNO) is PoliticaExterno)
    }

    @Test
    fun `administrador y encargado pueden usar toda la capacidad del recinto`() {
        assertEquals(200, PoliticaReserva.para(RolUsuario.ADMINISTRADOR).maximoPersonas(200))
        assertEquals(60, PoliticaReserva.para(RolUsuario.ENCARGADO_RAMA).maximoPersonas(60))
    }

    @Test
    fun `alumno tiene tope de 20 y externo de 10 personas`() {
        assertEquals(20, PoliticaReserva.para(RolUsuario.ALUMNO).maximoPersonas(200))
        assertEquals(10, PoliticaReserva.para(RolUsuario.EXTERNO).maximoPersonas(200))
    }

    @Test
    fun `el tope nunca supera la capacidad del recinto`() {
        assertEquals(15, PoliticaReserva.para(RolUsuario.ALUMNO).maximoPersonas(15))
        assertEquals(8, PoliticaReserva.para(RolUsuario.EXTERNO).maximoPersonas(8))
    }

    @Test
    fun `errorDeCantidad devuelve el mensaje del rol cuando se supera el maximo`() {
        assertEquals(
            "Como Alumno puedes reservar para máximo 20 personas",
            PoliticaReserva.para(RolUsuario.ALUMNO).errorDeCantidad(21, 50)
        )
        assertEquals(
            "Como Externo puedes reservar para máximo 10 personas",
            PoliticaReserva.para(RolUsuario.EXTERNO).errorDeCantidad(11, 50)
        )
    }

    @Test
    fun `errorDeCantidad devuelve null en el limite exacto`() {
        assertNull(PoliticaReserva.para(RolUsuario.ALUMNO).errorDeCantidad(20, 50))
        assertNull(PoliticaReserva.para(RolUsuario.EXTERNO).errorDeCantidad(10, 50))
        assertNull(PoliticaReserva.para(RolUsuario.ADMINISTRADOR).errorDeCantidad(50, 50))
    }

    @Test
    fun `solo el administrador resuelve solicitudes y gestiona recintos`() {
        val admin = PoliticaReserva.para(RolUsuario.ADMINISTRADOR)
        assertTrue(admin.puedeResolverSolicitudes)
        assertTrue(admin.puedeGestionarRecintos)

        listOf(RolUsuario.ENCARGADO_RAMA, RolUsuario.ALUMNO, RolUsuario.EXTERNO).forEach { rol ->
            val politica = PoliticaReserva.para(rol)
            assertFalse(politica.puedeResolverSolicitudes, "resolver: $rol")
            assertFalse(politica.puedeGestionarRecintos, "gestionar: $rol")
        }
    }

    @Test
    fun `administrador y encargado ven todas las reservas y alumno y externo no`() {
        assertTrue(PoliticaReserva.para(RolUsuario.ADMINISTRADOR).puedeVerTodasLasReservas)
        assertTrue(PoliticaReserva.para(RolUsuario.ENCARGADO_RAMA).puedeVerTodasLasReservas)
        assertFalse(PoliticaReserva.para(RolUsuario.ALUMNO).puedeVerTodasLasReservas)
        assertFalse(PoliticaReserva.para(RolUsuario.EXTERNO).puedeVerTodasLasReservas)
    }

    @Test
    fun `el administrador es el unico rol que no se puede registrar`() {
        assertFalse(PoliticaReserva.para(RolUsuario.ADMINISTRADOR).puedeRegistrarse)
        assertTrue(PoliticaReserva.para(RolUsuario.ENCARGADO_RAMA).puedeRegistrarse)
        assertTrue(PoliticaReserva.para(RolUsuario.ALUMNO).puedeRegistrarse)
        assertTrue(PoliticaReserva.para(RolUsuario.EXTERNO).puedeRegistrarse)
    }

    @Test
    fun `el usuario entrega la politica de su rol`() {
        val usuario = Usuario(id = 3, nombre = "Alumno", correo = "alumno@em.cl", rol = RolUsuario.ALUMNO)
        assertEquals(RolUsuario.ALUMNO, usuario.politica().rol)
        assertEquals(20, usuario.politica().maximoPersonas(100))
    }
}
