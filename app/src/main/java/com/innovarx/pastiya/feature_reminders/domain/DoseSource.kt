package com.innovarx.pastiya.feature_reminders.domain

/**
 * 004-database-design.md, sección 3.7: una toma `PRN_MANUAL` nace `TAKEN`, nunca pasa por
 * `PENDING` y queda excluida de toda agregación diaria de estado/progreso.
 */
enum class DoseSource {
    SCHEDULED,
    PRN_MANUAL,
}
