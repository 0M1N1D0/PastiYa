package com.innovarx.pastiya.feature_medications.domain.model

/** `null` en `schedule.time_mode` cuando `schedule_type = PRN` (004-database-design.md, sección 5.3). */
enum class TimeMode {
    INTERVAL,
    SPECIFIC_TIMES,
}
