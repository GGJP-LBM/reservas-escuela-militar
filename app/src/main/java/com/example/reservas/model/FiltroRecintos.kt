// Lógica del buscador y de los filtros por deporte de la pantalla de recintos.
// Está fuera de la pantalla (sin Compose) para poder probarla con pruebas unitarias.
package com.example.reservas.model

import java.text.Normalizer

object FiltroRecintos {

    // Deportes que se ofrecen como filtro: salen de los recintos que entregó el backend,
    // sin repetir y en el mismo orden. "Fútbol y atletismo" se agrupa con "Fútbol".
    fun categorias(recintos: List<Recinto>): List<String> =
        recintos.map { categoriaDe(it.tipo) }
            .filter { it.isNotEmpty() }
            .distinctBy { sinTildes(it) }

    // Devuelve los recintos del deporte elegido (null = todos) cuyo nombre o tipo contiene el texto buscado
    fun aplicar(recintos: List<Recinto>, categoria: String?, texto: String): List<Recinto> {
        val buscado = sinTildes(texto.trim())
        return recintos.filter { recinto ->
            val enCategoria = categoria == null || sinTildes(categoriaDe(recinto.tipo)) == sinTildes(categoria)
            val coincide = buscado.isEmpty() ||
                buscado in sinTildes(recinto.nombre) ||
                buscado in sinTildes(recinto.tipo)
            enCategoria && coincide
        }
    }

    // "Fútbol y atletismo" -> "Fútbol"
    internal fun categoriaDe(tipo: String): String = tipo.substringBefore(" y ").trim()

    // Minúsculas y sin tildes, para que "futbol" encuentre "Fútbol"
    internal fun sinTildes(texto: String): String =
        Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
}
