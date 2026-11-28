package com.innovarx.pastiya.feature_reminders.data.local

/**
 * Fila cruda de agregación por día (004-database-design.md, sección 8). La clasificación final
 * en Completo/Parcial/En curso/Omitido/Sin datos (003-adherence-history-ui.md, sección 4.2) es
 * lógica de dominio/presentación, no de esta capa: aquí solo se exponen los tres conteos que esa
 * clasificación necesita. Tomas PRN ya quedan excluidas en la consulta (sección 3.7).
 */
data class DailyDoseAggregate(
    val scheduledDate: String,
    val total: Int,
    val takenCount: Int,
    val vigenteCount: Int,
)
