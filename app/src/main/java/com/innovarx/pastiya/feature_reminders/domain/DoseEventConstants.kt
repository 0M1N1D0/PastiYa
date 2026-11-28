package com.innovarx.pastiya.feature_reminders.domain

/**
 * Constantes de dominio del ciclo de vida de una toma (004-database-design.md, sección 3.6).
 * Deliberadamente NO son columnas de `app_settings` ni opciones de Ajustes: cambiarlas es una
 * línea de código, no una migración de base de datos.
 */
object DoseEventConstants {
    /** Minutos de gracia tras `scheduled_at`/`snoozed_until` antes de vencer a `MISSED`. */
    const val DOSE_GRACE_MINUTES: Long = 1
    const val GRACE_MS: Long = DOSE_GRACE_MINUTES * 60_000

    /** Tope de posposiciones por toma; al alcanzarlo, "Pospuesto" deja de ofrecerse. */
    const val MAX_SNOOZE_COUNT: Int = 3
}
