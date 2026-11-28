package com.innovarx.pastiya.feature_reminders.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.innovarx.pastiya.core.database.SyncStatus
import com.innovarx.pastiya.feature_medications.data.local.MedicationEntity
import com.innovarx.pastiya.feature_profile.data.local.UserProfileEntity
import com.innovarx.pastiya.feature_reminders.domain.DoseSource
import com.innovarx.pastiya.feature_reminders.domain.DoseStatus

/**
 * Núcleo del historial de adherencia. Deliberadamente NO snapshotea nombre/forma/dosis del
 * medicamento — solo `medication_id`; eso se lee en vivo vía `JOIN` al renderizar
 * (004-database-design.md, secciones 3.1 y 3.2). `scheduled_at`/`status` sí son propios del
 * evento y no se recalculan al editar el medicamento.
 */
@Entity(
    tableName = "dose_event",
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medication_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["medication_id", "scheduled_at"], unique = true),
        Index(value = ["profile_id", "scheduled_date"]),
        Index(value = ["status", "scheduled_at"]),
    ],
)
data class DoseEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "medication_id")
    val medicationId: Long,
    /** Denormalizado desde `medication.profile_id` para filtrar por paciente sin `JOIN`. */
    @ColumnInfo(name = "profile_id")
    val profileId: Long,
    @ColumnInfo(name = "scheduled_at")
    val scheduledAt: Long,
    @ColumnInfo(name = "scheduled_date")
    val scheduledDate: String,
    @ColumnInfo(defaultValue = "PENDING")
    val status: DoseStatus = DoseStatus.PENDING,
    @ColumnInfo(name = "acted_at")
    val actedAt: Long? = null,
    @ColumnInfo(name = "snoozed_until")
    val snoozedUntil: Long? = null,
    @ColumnInfo(name = "snooze_count", defaultValue = "0")
    val snoozeCount: Int = 0,
    @ColumnInfo(defaultValue = "SCHEDULED")
    val source: DoseSource = DoseSource.SCHEDULED,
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
