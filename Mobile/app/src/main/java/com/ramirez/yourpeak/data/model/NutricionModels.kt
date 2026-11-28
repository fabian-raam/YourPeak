package com.ramirez.yourpeak.data.model

import java.math.BigDecimal

/** Alimento y valores nutricionales por porción base del catálogo de Spring. */
data class AlimentoNutricionResponse(
    val idAlimento: Int?,
    val nombre: String?,
    val porcionBaseG: BigDecimal?,
    val kcal: BigDecimal?,
    val proteinaG: BigDecimal?,
    val carbohidratoG: BigDecimal?,
    val grasaG: BigDecimal?
)

/** Consumo registrado, con sus valores ya escalados a la cantidad consumida. */
data class IngestaNutricionResponse(
    val idIngesta: Long?,
    val idAlimento: Int?,
    val alimento: String?,
    val cantidadG: BigDecimal?,
    val fechaHora: String?,
    val kcal: BigDecimal?,
    val proteinaG: BigDecimal?,
    val carbohidratoG: BigDecimal?,
    val grasaG: BigDecimal?
)

/** Totales y detalle diario entregados por el backend. */
data class ResumenNutricionalResponse(
    val fecha: String?,
    val kcal: BigDecimal?,
    val proteinaG: BigDecimal?,
    val carbohidratoG: BigDecimal?,
    val grasaG: BigDecimal?,
    val ingestas: List<IngestaNutricionResponse>?,
    val meta: MetaNutricionalResponse? = null
)

/** Metas diarias calculadas por Spring a partir del perfil del cliente. */
data class MetaNutricionalResponse(
    val kcal: BigDecimal?,
    val proteinaG: BigDecimal?,
    val carbohidratoG: BigDecimal?,
    val grasaG: BigDecimal?
)

/** Datos que el backend necesita para crear o actualizar un consumo. */
data class RegistrarIngestaRequest(
    val idAlimento: Int,
    val cantidadG: BigDecimal
)

/** Alimento que el cliente evita: tipo ALERGIA o PREFERENCIA. */
data class ExclusionAlimentaria(
    val idExclusion: Long,
    val nombre: String,
    val tipo: String,
    val fechaRegistro: String? = null
) {
    val esAlergia get() = tipo == "ALERGIA"
}

data class ExclusionAlimentariaRequest(val nombre: String, val tipo: String)

data class SugerenciaComidaRequest(val momento: String?)

data class SugerenciaComidaResponse(
    val fuente: String?,
    val momento: String?,
    val mensaje: String?,
    val opciones: List<OpcionComida>? = null,
    val kcalRestantes: Int = 0,
    val proteinaRestanteG: Int = 0
)

data class OpcionComida(
    val titulo: String?,
    val descripcion: String?,
    val alimentos: List<String>? = null,
    val kcalAprox: Int? = null
)
