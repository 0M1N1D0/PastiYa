package com.innovarx.pastiya.core.database

/**
 * Convención de sincronización compartida por `user_profile`, `medication`, `schedule`,
 * `schedule_time`, `schedule_day_of_week` y `dose_event` (004-database-design.md, sección 7).
 * Vive en `core` porque es infraestructura transversal, no un concepto de un feature particular.
 */
enum class SyncStatus {
    PENDING_SYNC,
    SYNCED,
    SYNC_ERROR,
}
