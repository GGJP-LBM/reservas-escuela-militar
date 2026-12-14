// RESPONSABLE: Bastián Henríquez
// PRUEBAS UNITARIAS de la regla que agrega el token de sesión a las peticiones (lógica pura, sin red).
package com.example.reservas.network

import okhttp3.Request
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class RetrofitClientTest {

    private val hostBackend = "10.0.2.2"

    private fun peticion(url: String) = Request.Builder().url(url).build()

    @Test
    fun `agrega la cabecera Bearer a las peticiones al backend`() {
        val resultado = conTokenDeSesion(peticion("http://10.0.2.2:8080/api/reservas"), "token-abc", hostBackend)

        assertEquals("Bearer token-abc", resultado.header("Authorization"))
    }

    @Test
    fun `nunca envia el token a la API externa del clima`() {
        val original = peticion("https://api.open-meteo.com/v1/forecast?latitude=-33.4&longitude=-70.6")

        val resultado = conTokenDeSesion(original, "token-abc", hostBackend)

        assertNull(resultado.header("Authorization"))
        assertSame(original, resultado)
    }

    @Test
    fun `sin sesion abierta la peticion sale sin cabecera`() {
        val original = peticion("http://10.0.2.2:8080/api/recintos")

        assertNull(conTokenDeSesion(original, null, hostBackend).header("Authorization"))
        assertNull(conTokenDeSesion(original, "  ", hostBackend).header("Authorization"))
    }
}
