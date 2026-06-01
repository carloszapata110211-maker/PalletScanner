package com.despacho.palletscanner.data.models

/** Resultado de registrar un evento de tareo (respuesta del escritorio). */
data class TareoResult(
    val success: Boolean,
    val message: String
)

/** Un evento de tareo tal como lo devuelve el reporte del escritorio. */
data class TareoReporteItem(
    val codigo: String = "",
    val nombre: String? = null,
    val tipoEvento: String = "",
    val fechaHora: String = "",
    val duracionMinutos: Int? = null
)
