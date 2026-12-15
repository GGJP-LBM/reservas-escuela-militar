// RESPONSABLE: Luis Romero
// PRUEBAS UNITARIAS de AuthViewModel. El AuthRepository y las preferencias de huella se reemplazan por mocks (MockK).
package com.example.reservas.viewmodel

import android.app.Application
import com.example.reservas.data.AuthRepository
import com.example.reservas.data.ErrorServidor
import com.example.reservas.model.Rol
import com.example.reservas.model.Usuario
import com.example.reservas.util.PreferenciasHuella
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val app = mockk<Application>(relaxed = true)
    private val repo = mockk<AuthRepository>()
    private val huella = mockk<PreferenciasHuella>(relaxed = true)

    // No ejecuta las corrutinas hasta que se lo pedimos: así se puede ver el estado "cargando"
    private val dispatcher = StandardTestDispatcher()

    private val alumno = Usuario(id = 3, nombre = "Alumno de Prueba", correo = "alumno@em.cl", rol = "ALUMNO")

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { huella.correoGuardado() } returns null
        coEvery { repo.cerrarSesion(any()) } just Runs
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun crearVm() = AuthViewModel(app, repo, huella)

    private fun esperar() = dispatcher.scheduler.advanceUntilIdle()

    // Deja una sesión abierta con el alumno de prueba
    private fun vmConSesion(): AuthViewModel {
        coEvery { repo.iniciarSesion("alumno@em.cl", "Alumno123") } returns Result.success(alumno)
        val vm = crearVm()
        vm.onCorreoLoginChange("alumno@em.cl")
        vm.onClaveLoginChange("Alumno123")
        vm.ingresar()
        esperar()
        return vm
    }

    // ---------- Login ----------
    @Test
    fun `ingresar con campos vacios muestra los errores y no llama al backend`() {
        val vm = crearVm()

        vm.ingresar()
        esperar()

        assertEquals("Ingresa tu correo", vm.login.value.errorCorreo)
        assertEquals("Ingresa tu clave", vm.login.value.errorClave)
        coVerify(exactly = 0) { repo.iniciarSesion(any(), any()) }
    }

    @Test
    fun `ingresar marca cargando mientras espera y luego abre la sesion`() {
        coEvery { repo.iniciarSesion("alumno@em.cl", "Alumno123") } returns Result.success(alumno)
        val vm = crearVm()
        vm.onCorreoLoginChange("  alumno@em.cl ")
        vm.onClaveLoginChange("Alumno123")

        vm.ingresar()
        assertTrue(vm.login.value.cargando)
        assertNull(vm.usuarioActual.value)

        esperar()
        assertEquals(alumno, vm.usuarioActual.value)
        // El formulario queda limpio: la clave no permanece en memoria
        assertEquals(LoginState(), vm.login.value)
    }

    @Test
    fun `ingresar dos veces seguidas envia una sola peticion`() {
        coEvery { repo.iniciarSesion(any(), any()) } returns Result.success(alumno)
        val vm = crearVm()
        vm.onCorreoLoginChange("alumno@em.cl")
        vm.onClaveLoginChange("Alumno123")

        vm.ingresar()
        vm.ingresar()
        esperar()

        coVerify(exactly = 1) { repo.iniciarSesion(any(), any()) }
    }

    @Test
    fun `ingresar con credenciales incorrectas muestra el mensaje y borra la clave escrita`() {
        coEvery { repo.iniciarSesion(any(), any()) } returns
            Result.failure(ErrorServidor(401, "Correo o clave incorrectos"))
        val vm = crearVm()
        vm.onCorreoLoginChange("alumno@em.cl")
        vm.onClaveLoginChange("mala")

        vm.ingresar()
        esperar()

        assertNull(vm.usuarioActual.value)
        assertEquals("Correo o clave incorrectos", vm.login.value.errorGeneral)
        assertEquals("", vm.login.value.clave)
        assertFalse(vm.login.value.cargando)
    }

    @Test
    fun `escribir en el login borra los errores anteriores`() {
        val vm = crearVm()
        vm.ingresar()

        vm.onCorreoLoginChange("a")
        vm.onClaveLoginChange("b")

        assertNull(vm.login.value.errorCorreo)
        assertNull(vm.login.value.errorClave)
    }

    @Test
    fun `ingresar con la clave desactiva la huella si estaba activada para otra cuenta`() {
        every { huella.correoGuardado() } returns "otro@em.cl"

        val vm = vmConSesion()

        assertNull(vm.correoHuella.value)
        verify(exactly = 1) { huella.borrar() }
    }

    // ---------- Cerrar sesión ----------
    @Test
    fun `cerrarSesion sin huella pide al repository invalidar la sesion`() {
        val vm = vmConSesion()

        vm.cerrarSesion()
        esperar()

        assertNull(vm.usuarioActual.value)
        coVerify(exactly = 1) { repo.cerrarSesion(conservarParaHuella = false) }
    }

    @Test
    fun `cerrarSesion con la huella activada conserva la sesion guardada`() {
        val vm = vmConSesion()
        vm.activarHuella()

        vm.cerrarSesion()
        esperar()

        coVerify(exactly = 1) { repo.cerrarSesion(conservarParaHuella = true) }
    }

    @Test
    fun `cerrarSesion sin usuario conectado no hace nada`() {
        val vm = crearVm()

        vm.cerrarSesion()
        esperar()

        coVerify(exactly = 0) { repo.cerrarSesion(any()) }
    }

    // ---------- Registro ----------
    @Test
    fun `registrar con datos invalidos muestra un error por campo`() {
        val vm = crearVm()
        vm.onNombreChange("ab")
        vm.onCorreoRegistroChange("sin-arroba")
        vm.onClaveRegistroChange("123")
        vm.onPalabraRegistroChange("")

        vm.registrar()
        esperar()

        val estado = vm.registro.value
        assertNotNull(estado.errorNombre)
        assertNotNull(estado.errorCorreo)
        assertNotNull(estado.errorClave)
        assertNotNull(estado.errorPalabra)
        coVerify(exactly = 0) { repo.registrar(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `registrar envia los datos limpios y con el rol elegido`() {
        coEvery { repo.registrar("Ana Soto", "ana@em.cl", "Clave123", "escuela", Rol.EXTERNO) } returns
            Result.success(Unit)
        val vm = crearVm()
        vm.onNombreChange("  Ana Soto ")
        vm.onCorreoRegistroChange(" ana@em.cl ")
        vm.onClaveRegistroChange("Clave123")
        vm.onPalabraRegistroChange(" escuela ")
        vm.onRolChange(Rol.EXTERNO)

        vm.registrar()
        assertTrue(vm.registro.value.cargando)
        esperar()

        assertTrue(vm.registro.value.registrado)
        assertFalse(vm.registro.value.cargando)
        assertEquals("", vm.registro.value.clave)
    }

    @Test
    fun `registrar con correo repetido muestra el error en el campo correo`() {
        coEvery { repo.registrar(any(), any(), any(), any(), any()) } returns
            Result.failure(ErrorServidor(409, "Este correo ya está registrado"))
        val vm = crearVm()
        vm.onNombreChange("Ana Soto")
        vm.onCorreoRegistroChange("alumno@em.cl")
        vm.onClaveRegistroChange("Clave123")
        vm.onPalabraRegistroChange("escuela")

        vm.registrar()
        esperar()

        assertEquals("Este correo ya está registrado", vm.registro.value.errorCorreo)
        assertFalse(vm.registro.value.registrado)
    }

    @Test
    fun `registrar sin conexion muestra el error general`() {
        coEvery { repo.registrar(any(), any(), any(), any(), any()) } returns
            Result.failure(Exception("No se pudo conectar con el servidor"))
        val vm = crearVm()
        vm.onNombreChange("Ana Soto")
        vm.onCorreoRegistroChange("ana@em.cl")
        vm.onClaveRegistroChange("Clave123")
        vm.onPalabraRegistroChange("escuela")

        vm.registrar()
        esperar()

        assertEquals("No se pudo conectar con el servidor", vm.registro.value.errorGeneral)
    }

    @Test
    fun `limpiarRegistro deja el formulario vacio`() {
        val vm = crearVm()
        vm.onNombreChange("Ana")

        vm.limpiarRegistro()

        assertEquals(RegistroState(), vm.registro.value)
    }

    // ---------- Recuperar clave ----------
    @Test
    fun `recuperarClave valida el formulario antes de llamar al backend`() {
        val vm = crearVm()
        vm.onCorreoRecuperarChange("malo")
        vm.onNuevaClaveRecuperarChange("Nueva123")
        vm.onConfirmacionRecuperarChange("Otra1234")

        vm.recuperarClave()
        esperar()

        val estado = vm.recuperar.value
        assertEquals("Correo no válido", estado.errorCorreo)
        assertEquals("Ingresa tu palabra secreta", estado.errorPalabra)
        assertEquals("Las claves no coinciden", estado.errorConfirmacion)
        coVerify(exactly = 0) { repo.recuperarClave(any(), any(), any()) }
    }

    @Test
    fun `recuperarClave correcta deja el estado listo y borra las claves del formulario`() {
        coEvery { repo.recuperarClave("alumno@em.cl", "escuela", "Nueva123") } returns Result.success(Unit)
        val vm = crearVm()
        vm.onCorreoRecuperarChange("alumno@em.cl")
        vm.onPalabraRecuperarChange("escuela")
        vm.onNuevaClaveRecuperarChange("Nueva123")
        vm.onConfirmacionRecuperarChange("Nueva123")

        vm.recuperarClave()
        esperar()

        assertTrue(vm.recuperar.value.listo)
        assertEquals("", vm.recuperar.value.nuevaClave)
        assertEquals("", vm.recuperar.value.palabraSecreta)
    }

    @Test
    fun `recuperarClave muestra el mensaje del backend cuando la palabra no coincide`() {
        coEvery { repo.recuperarClave(any(), any(), any()) } returns
            Result.failure(ErrorServidor(400, "El correo o la palabra secreta no coinciden"))
        val vm = crearVm()
        vm.onCorreoRecuperarChange("alumno@em.cl")
        vm.onPalabraRecuperarChange("otra")
        vm.onNuevaClaveRecuperarChange("Nueva123")
        vm.onConfirmacionRecuperarChange("Nueva123")

        vm.recuperarClave()
        esperar()

        assertEquals("El correo o la palabra secreta no coinciden", vm.recuperar.value.errorGeneral)
        assertFalse(vm.recuperar.value.listo)
    }

    @Test
    fun `limpiarRecuperar deja el formulario vacio`() {
        val vm = crearVm()
        vm.onCorreoRecuperarChange("a@b.cl")

        vm.limpiarRecuperar()

        assertEquals(RecuperarState(), vm.recuperar.value)
    }

    // ---------- Editar perfil ----------
    @Test
    fun `cargarEdicion parte con el nombre del usuario conectado`() {
        val vm = vmConSesion()

        vm.cargarEdicion()

        assertEquals("Alumno de Prueba", vm.editar.value.nombre)
    }

    @Test
    fun `guardarPerfil sin sesion no hace nada`() {
        val vm = crearVm()

        vm.guardarPerfil()
        esperar()

        coVerify(exactly = 0) { repo.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `guardarPerfil solo con nombre no envia claves`() {
        val actualizado = alumno.copy(nombre = "Nuevo Nombre")
        coEvery { repo.actualizarPerfil(alumno, "Nuevo Nombre", null, null) } returns Result.success(actualizado)
        val vm = vmConSesion()
        vm.cargarEdicion()
        vm.onNombreEditarChange(" Nuevo Nombre ")

        vm.guardarPerfil()
        esperar()

        assertTrue(vm.editar.value.guardado)
        assertEquals("Nuevo Nombre", vm.usuarioActual.value?.nombre)
    }

    @Test
    fun `guardarPerfil exige la clave actual y valida la nueva`() {
        val vm = vmConSesion()
        vm.cargarEdicion()
        vm.onNuevaClaveEditarChange("123")

        vm.guardarPerfil()
        esperar()

        assertEquals("Ingresa tu clave actual", vm.editar.value.errorClaveActual)
        assertNotNull(vm.editar.value.errorNuevaClave)
        coVerify(exactly = 0) { repo.actualizarPerfil(any(), any(), any(), any()) }
    }

    @Test
    fun `guardarPerfil muestra bajo la clave actual el rechazo del backend`() {
        coEvery { repo.actualizarPerfil(any(), any(), "Mala1234", "Nueva123") } returns
            Result.failure(ErrorServidor(400, "La clave actual no es correcta"))
        val vm = vmConSesion()
        vm.cargarEdicion()
        vm.onClaveActualChange("Mala1234")
        vm.onNuevaClaveEditarChange("Nueva123")

        vm.guardarPerfil()
        esperar()

        assertEquals("La clave actual no es correcta", vm.editar.value.errorClaveActual)
        assertFalse(vm.editar.value.guardado)
    }

    @Test
    fun `guardarPerfil sin conexion muestra el error general`() {
        coEvery { repo.actualizarPerfil(any(), any(), any(), any()) } returns
            Result.failure(Exception("No se pudo conectar con el servidor"))
        val vm = vmConSesion()
        vm.cargarEdicion()

        vm.guardarPerfil()
        esperar()

        assertEquals("No se pudo conectar con el servidor", vm.editar.value.errorGeneral)
    }

    // ---------- Huella ----------
    @Test
    fun `activarHuella recuerda el correo y desactivarHuella lo olvida`() {
        val vm = vmConSesion()

        vm.activarHuella()
        assertEquals("alumno@em.cl", vm.correoHuella.value)
        verify(exactly = 1) { huella.guardar("alumno@em.cl") }

        vm.desactivarHuella()
        assertNull(vm.correoHuella.value)
        verify(exactly = 1) { huella.borrar() }
    }

    @Test
    fun `ingresarConHuella sin huella activada no hace nada`() {
        val vm = crearVm()

        vm.ingresarConHuella()
        esperar()

        coVerify(exactly = 0) { repo.restaurarSesion(any()) }
    }

    @Test
    fun `ingresarConHuella reabre la sesion guardada`() {
        every { huella.correoGuardado() } returns "alumno@em.cl"
        coEvery { repo.restaurarSesion("alumno@em.cl") } returns Result.success(alumno)
        val vm = crearVm()

        vm.ingresarConHuella()
        esperar()

        assertEquals(alumno, vm.usuarioActual.value)
    }

    @Test
    fun `ingresarConHuella con la sesion vencida olvida la huella y pide la clave`() {
        every { huella.correoGuardado() } returns "alumno@em.cl"
        coEvery { repo.restaurarSesion("alumno@em.cl") } returns
            Result.failure(ErrorServidor(401, AuthRepository.MENSAJE_SESION_VENCIDA))
        val vm = crearVm()

        vm.ingresarConHuella()
        esperar()

        assertNull(vm.usuarioActual.value)
        assertNull(vm.correoHuella.value)
        assertEquals(AuthRepository.MENSAJE_SESION_VENCIDA, vm.login.value.errorGeneral)
    }

    @Test
    fun `ingresarConHuella sin conexion mantiene la huella activada`() {
        every { huella.correoGuardado() } returns "alumno@em.cl"
        coEvery { repo.restaurarSesion(any()) } returns
            Result.failure(Exception("No se pudo conectar con el servidor"))
        val vm = crearVm()

        vm.ingresarConHuella()
        esperar()

        assertEquals("alumno@em.cl", vm.correoHuella.value)
        assertEquals("No se pudo conectar con el servidor", vm.login.value.errorGeneral)
    }

    @Test
    fun `mostrarErrorHuella deja el mensaje en el login`() {
        val vm = crearVm()

        vm.mostrarErrorHuella("Demasiados intentos")

        assertEquals("Demasiados intentos", vm.login.value.errorGeneral)
    }

    // ---------- Foto ----------
    @Test
    fun `actualizarFoto guarda la ruta en el usuario conectado`() {
        val conFoto = alumno.copy(fotoPath = "/fotos/perfil.jpg")
        coEvery { repo.actualizarFoto(alumno, "/fotos/perfil.jpg") } returns Result.success(conFoto)
        val vm = vmConSesion()

        vm.actualizarFoto("/fotos/perfil.jpg")
        esperar()

        assertEquals("/fotos/perfil.jpg", vm.usuarioActual.value?.fotoPath)
    }

    @Test
    fun `actualizarFoto mantiene la foto anterior si falla la base local`() {
        coEvery { repo.actualizarFoto(any(), any()) } returns Result.failure(Exception("fallo"))
        val vm = vmConSesion()

        vm.actualizarFoto("/fotos/nueva.jpg")
        esperar()

        assertNull(vm.usuarioActual.value?.fotoPath)
    }

    @Test
    fun `quitarFoto deja al usuario conectado sin foto`() {
        val conFoto = alumno.copy(fotoPath = "/fotos/perfil.jpg")
        coEvery { repo.actualizarFoto(alumno, "/fotos/perfil.jpg") } returns Result.success(conFoto)
        coEvery { repo.actualizarFoto(conFoto, null) } returns Result.success(alumno)
        val vm = vmConSesion()
        vm.actualizarFoto("/fotos/perfil.jpg")
        esperar()

        vm.quitarFoto()
        esperar()

        assertNull(vm.usuarioActual.value?.fotoPath)
    }

    @Test
    fun `quitarFoto mantiene la foto si falla la base local`() {
        val conFoto = alumno.copy(fotoPath = "/fotos/perfil.jpg")
        coEvery { repo.actualizarFoto(alumno, "/fotos/perfil.jpg") } returns Result.success(conFoto)
        coEvery { repo.actualizarFoto(conFoto, null) } returns Result.failure(Exception("fallo"))
        val vm = vmConSesion()
        vm.actualizarFoto("/fotos/perfil.jpg")
        esperar()

        vm.quitarFoto()
        esperar()

        assertEquals("/fotos/perfil.jpg", vm.usuarioActual.value?.fotoPath)
    }

    @Test
    fun `quitarFoto sin foto no llama al repositorio`() {
        val vm = vmConSesion()

        vm.quitarFoto()
        esperar()

        coVerify(exactly = 0) { repo.actualizarFoto(any(), any()) }
    }
}
