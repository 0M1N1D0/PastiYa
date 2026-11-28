package com.innovarx.pastiya.feature_reminders.domain

/**
 * 004-database-design.md, sección 3.6: `MISSED` lo escribe el sistema al vencer una `PENDING`/
 * `SNOOZED` sin respuesta; sigue siendo actuable después (puede pasar a `TAKEN` más tarde).
 */
enum class DoseStatus {
    PENDING,
    TAKEN,
    SKIPPED,
    SNOOZED,
    MISSED,
}
