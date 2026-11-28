package com.innovarx.pastiya.feature_reminders.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Enlace 1:1 con `dose_event` para la notificación persistente. Tabla puramente local, sin
 * campos de sincronización (004-database-design.md, sección 5.7).
 */
@Entity(
    tableName = "reminder_alarm",
    foreignKeys = [
        ForeignKey(
            entity = DoseEventEntity::class,
            parentColumns = ["id"],
            childColumns = ["dose_event_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["dose_event_id"], unique = true)],
)
data class ReminderAlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "dose_event_id")
    val doseEventId: Long,
    @ColumnInfo(name = "alarm_request_code")
    val alarmRequestCode: Int,
    @ColumnInfo(name = "trigger_at")
    val triggerAt: Long,
    /**
     * Copia de `app_settings.reminder_repeat_minutes` tomada al programar la alarma; `null` = sin
     * repetición. La repetición sigue después de `MISSED` (004-database-design.md, secciones 3.6 y
     * 5.7).
     */
    @ColumnInfo(name = "repeat_interval_minutes")
    val repeatIntervalMinutes: Int? = null,
    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
