package com.innovarx.pastiya.feature_medications.domain.model

/**
 * Patrón de días cuando `schedule_type = IRREGULAR` (004-database-design.md, sección 5.3).
 * `EVERY_DAY` es el implícito de `FIXED`; `null` en `schedule.day_pattern` cuando `schedule_type = PRN`.
 */
enum class DayPattern {
    EVERY_DAY,
    ALTERNATE_DAYS,
    WEEKDAYS,
    SPECIFIC_DAYS,
}
