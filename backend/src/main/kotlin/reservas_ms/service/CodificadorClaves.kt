package reservas_ms.service

import org.springframework.stereotype.Component
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// Convierte claves y palabras secretas en un hash que no se puede revertir.
// Usa PBKDF2 con HMAC-SHA256 (viene incluido en el JDK, no agrega dependencias) y una sal aleatoria
// distinta por cada clave, así dos usuarios con la misma clave tienen hashes diferentes.
// Formato guardado: pbkdf2$<iteraciones>$<sal en Base64>$<hash en Base64>
@Component
class CodificadorClaves {

    private val aleatorio = SecureRandom()

    fun codificar(texto: String): String {
        val sal = ByteArray(BYTES_SAL).also { aleatorio.nextBytes(it) }
        val hash = derivar(texto, sal, ITERACIONES)
        val base64 = Base64.getEncoder()
        return "$PREFIJO$$ITERACIONES$${base64.encodeToString(sal)}$${base64.encodeToString(hash)}"
    }

    // true si el texto ingresado corresponde al hash guardado. Si el hash está dañado devuelve false.
    fun coincide(texto: String, guardado: String): Boolean {
        val partes = guardado.split("$")
        if (partes.size != 4 || partes[0] != PREFIJO) return false
        return try {
            val iteraciones = partes[1].toInt()
            val sal = Base64.getDecoder().decode(partes[2])
            val esperado = Base64.getDecoder().decode(partes[3])
            val calculado = derivar(texto, sal, iteraciones)
            // Comparación en tiempo constante: no revela cuántos bytes coinciden
            MessageDigest.isEqual(esperado, calculado)
        } catch (e: IllegalArgumentException) {
            // Cubre un número de iteraciones no numérico o inválido y un Base64 mal formado
            false
        }
    }

    private fun derivar(texto: String, sal: ByteArray, iteraciones: Int): ByteArray {
        val especificacion = PBEKeySpec(texto.toCharArray(), sal, iteraciones, BITS_HASH)
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(especificacion).encoded
        } finally {
            especificacion.clearPassword()
        }
    }

    private companion object {
        const val PREFIJO = "pbkdf2"
        const val ALGORITMO = "PBKDF2WithHmacSHA256"
        const val ITERACIONES = 600_000
        const val BYTES_SAL = 16
        const val BITS_HASH = 256
    }
}
