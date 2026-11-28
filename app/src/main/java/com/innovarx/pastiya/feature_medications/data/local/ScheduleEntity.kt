package com.innovarx.pastiya.feature_medications.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.innovarx.pastiya.core.database.SyncStatus
import com.innovarx.pastiya.feature_medications.domain.model.DayPattern
import com.innovarx.pastiya.feature_medications.domain.model.ScheduleType
import com.innovarx.pastiya.feature_medications.domain.model.TimeMode

/**
 * Relación 1:1 con `medication` — un medicamento tiene un único patrón de horario vigente a la
 * vez. `day_pattern`/`time_mode` quedan `null` cuando `schedule_type = PRN`.
 * 004-database-design.md, sección 5.3.
 */
@Entity(
    tableName = "schedule",
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medication_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["medication_id"], unique = true)],
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "medication_id")
    val medicationId: Long,
    @ColumnInfo(name = "schedule_type")
    val scheduleType: ScheduleType,
    @ColumnInfo(name = "day_pattern")
    val dayPattern: DayPattern? = null,
    @ColumnInfo(name = "time_mode")
    val timeMode: TimeMode? = null,
    @ColumnInfo(name = "interval_hours")
    val intervalHours: Int? = null,
    @ColumnInfo(name = "interval_start_minute")
    val intervalStartMinute: Int? = null,
    @ColumnInfo(name = "alternate_anchor_date")
    val alternateAnchorDate: String? = null,
    @ColumnInfo(name = "remote_id")
    val remoteId: String? = null,
    @ColumnInfo(name = "sync_status", defaultValue = "PENDING_SYNC")
    val syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
