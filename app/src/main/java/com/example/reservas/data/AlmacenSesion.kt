// RESPONSABLE: Luis Romero
// Almacenamiento SEGURO del token de sesión en el teléfono.
// La clave del usuario nunca se guarda en el dispositivo. Lo único que se conserva es el token que entrega
// el backend al iniciar sesión, y se guarda cifrado con AES-GCM usando una llave del Android Keystore:
// esa llave vive en el hardware/sistema del teléfono y no se puede extraer ni copiar a otro equipo.
package com.example.reservas.data

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// Contrato del almacén. AuthRepository solo conoce esta interfaz, así en las pruebas se usa uno falso.
interface AlmacenSesion {
    fun leerToken(): String?
    fun guardarToken(token: String)
    fun borrarToken()
}

class AlmacenSesionCifrado(
    private val prefs: SharedPreferences,
    // En la app la llave sale del Android Keystore; en las pruebas unitarias se entrega una llave AES normal
    private val obtenerLlave: () -> SecretKey = ::llaveDelKeystore
) : AlmacenSesion {

    constructor(contexto: Context) : this(
        contexto.applicationContext.getSharedPreferences(ARCHIVO_PREFS, Context.MODE_PRIVATE)
    )

    override fun guardarToken(token: String) {
        try {
            val cifrador = Cipher.getInstance(TRANSFORMACION)
            cifrador.init(Cipher.ENCRYPT_MODE, obtenerLlave())
            val cifrado = cifrador.doFinal(token.toByteArray(Charsets.UTF_8))
            val base64 = Base64.getEncoder()
            // Se guarda el vector de inicialización (no es secreto) junto al texto cifrado
            val valor = base64.encodeToString(cifrador.iv) + SEPARADOR + base64.encodeToString(cifrado)
            prefs.edit().putString(CLAVE_TOKEN, valor).apply()
        } catch (e: GeneralSecurityException) {
            // Si el teléfono no puede cifrar, NO se guarda el token en claro: simplemente no se recuerda la sesión
            borrarToken()
        } catch (e: IOException) {
            borrarToken()
        }
    }

    override fun leerToken(): String? {
        val valor = prefs.getString(CLAVE_TOKEN, null) ?: return null
        val partes = valor.split(SEPARADOR)
        if (partes.size != 2) return null
        return try {
            val iv = Base64.getDecoder().decode(partes[0])
            val cifrado = Base64.getDecoder().decode(partes[1])
            // Un valor válido trae un vector de 12 bytes y, como mínimo, los 16 bytes de la etiqueta GCM.
            // Si no calza, el dato está dañado: se descarta sin intentar descifrarlo.
            if (iv.size != BYTES_IV || cifrado.size < BITS_ETIQUETA / 8) return null
            val cifrador = Cipher.getInstance(TRANSFORMACION)
            cifrador.init(Cipher.DECRYPT_MODE, obtenerLlave(), GCMParameterSpec(BITS_ETIQUETA, iv))
            String(cifrador.doFinal(cifrado), Charsets.UTF_8)
        } catch (e: GeneralSecurityException) {
            // Llave cambiada o datos alterados: el token ya no sirve
            null
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            // Base64 dañado
            null
        } catch (e: ProviderException) {
            // Algunas versiones de Java lanzan este error (y no GeneralSecurityException) con datos dañados
            null
        }
    }

    override fun borrarToken() {
        prefs.edit().remove(CLAVE_TOKEN).apply()
    }

    private companion object {
        const val ARCHIVO_PREFS = "sesion_prefs"
        const val CLAVE_TOKEN = "token_cifrado"
        const val TRANSFORMACION = "AES/GCM/NoPadding"
        const val SEPARADOR = ":"
        const val BITS_ETIQUETA = 128
        const val BYTES_IV = 12
    }
}

private const val ALMACEN_ANDROID = "AndroidKeyStore"
private const val ALIAS_LLAVE = "reservas_sesion"

// Busca la llave AES de la app en el Android Keystore; si todavía no existe, la crea.
// Lanza GeneralSecurityException o IOException si el Keystore del teléfono no está disponible.
private fun llaveDelKeystore(): SecretKey {
    val almacen = KeyStore.getInstance(ALMACEN_ANDROID).apply { load(null) }
    (almacen.getKey(ALIAS_LLAVE, null) as? SecretKey)?.let { return it }

    val generador = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ALMACEN_ANDROID)
    generador.init(
        KeyGenParameterSpec.Builder(
            ALIAS_LLAVE,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
    )
    return generador.generateKey()
}