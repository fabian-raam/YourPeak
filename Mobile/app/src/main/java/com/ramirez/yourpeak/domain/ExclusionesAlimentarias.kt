package com.ramirez.yourpeak.domain

import com.ramirez.yourpeak.data.model.ExclusionAlimentaria
import java.text.Normalizer
import java.util.Locale

/** Misma comparación que Spring: sin tildes ni mayúsculas y tolerando el plural simple. */
private fun palabras(texto: String?): String = Normalizer.normalize(texto.orEmpty(), Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "")
    .lowercase(Locale.ROOT)
    .replace(Regex("[^a-z0-9]+"), " ")
    .trim()

fun menciona(texto: String?, exclusion: String?): Boolean {
    val pajar = " ${palabras(texto)} "
    val termino = palabras(exclusion)
    if (termino.isEmpty()) return false
    val raiz = when {
        termino.endsWith("ces") -> termino.dropLast(3) + "z"
        termino.endsWith("es") && termino.length > 4 -> termino.dropLast(2)
        termino.endsWith("s") && termino.length > 3 -> termino.dropLast(1)
        else -> termino
    }
    return pajar.contains(" $termino") || pajar.contains(" $raiz") ||
        (raiz.endsWith("z") && pajar.contains(" ${raiz.dropLast(1)}ces"))
}

/** Primera exclusión que coincide con el alimento, con las alergias primero. */
fun exclusionPara(nombreAlimento: String?, exclusiones: List<ExclusionAlimentaria>): ExclusionAlimentaria? =
    exclusiones.sortedBy { if (it.esAlergia) 0 else 1 }.firstOrNull { menciona(nombreAlimento, it.nombre) }
