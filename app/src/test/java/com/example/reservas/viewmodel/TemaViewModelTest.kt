// PRUEBAS UNITARIAS de TemaViewModel. Las preferencias del teléfono se reemplazan por un mock (MockK).
package com.example.reservas.viewmodel

import android.app.Application
import com.example.reservas.model.ModoTema
import com.example.reservas.util.PreferenciasTema
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Test

class TemaViewModelTest {

    private val app = mockk<Application>(relaxed = true)
    private val prefs = mockk<PreferenciasTema>(relaxed = true)

    @Test
    fun `parte con el tema que quedo guardado en el telefono`() {
        every { prefs.modoGuardado() } returns ModoTema.OSCURO

        val vm = TemaViewModel(app, prefs)

        assertEquals(ModoTema.OSCURO, vm.modo.value)
    }

    @Test
    fun `elegir cambia el estado y lo guarda`() {
        every { prefs.modoGuardado() } returns ModoTema.AUTOMATICO
        val vm = TemaViewModel(app, prefs)

        vm.elegir(ModoTema.CLARO)

        assertEquals(ModoTema.CLARO, vm.modo.value)
        verify(exactly = 1) { prefs.guardar(ModoTema.CLARO) }
    }

    @Test
    fun `elegir varias veces deja el ultimo tema`() {
        every { prefs.modoGuardado() } returns ModoTema.AUTOMATICO
        val vm = TemaViewModel(app, prefs)

        vm.elegir(ModoTema.OSCURO)
        vm.elegir(ModoTema.AUTOMATICO)

        assertEquals(ModoTema.AUTOMATICO, vm.modo.value)
        verify(exactly = 1) { prefs.guardar(ModoTema.OSCURO) }
        verify(exactly = 1) { prefs.guardar(ModoTema.AUTOMATICO) }
    }
}
