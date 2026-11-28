package com.innovarx.pastiya.feature_medications.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.innovarx.pastiya.core.database.SyncStatus

/**
 * Horas del día cuando `schedule.time_mode = SPECIFIC_TIMES` — una fila por hora.
 * 004-database-design.md, sección 5.4.
 */
@Entity(
    tableName = "schedule_time",
    foreignKeys = [
        ForeignKey(
            entity = ScheduleEntity::class,
            parentColumns = ["id"],
            childColumns = ["schedule_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["schedule_id", "minute_of_day"], unique = true)],
)
data class ScheduleTimeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "schedule_id")
    val scheduleId: Long,
    @ColumnInfo(name = "minute_of_day")
    val minuteOfDay: Int,
    @ColumnInfo(name = "remote_id")
    val remoteId: String? = null,
    @ColumnInfo(name = "sync_status", defaultValue = "PENDING_SYNC")
    val syncStatus: SyncStatus = SyncStatus.PENDING_SYNC,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null,
)
