package com.innovarx.pastiya.feature_medications.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.innovarx.pastiya.core.database.SyncStatus
import com.innovarx.pastiya.feature_medications.domain.model.DoseUnit
import com.innovarx.pastiya.feature_medications.domain.model.MedicationForm
import com.innovarx.pastiya.feature_medications.domain.model.MedicationStatus
import com.innovarx.pastiya.feature_profile.data.local.UserProfileEntity

/**
 * Todo campo es editable salvo `created_at`/`updated_at` (004-database-design.md, sección 3.3) y
 * `profile_id`, que es inmutable: un medicamento no cambia de perfil (sección 5.2), lo que mantiene
 * válida la copia denormalizada en `dose_event.profile_id`.
 * Archivar (`status = ARCHIVED`) conserva el historial; eliminar borra en cascada `dose_event`,
 * sin excepción (sección 3.5).
 */
@Entity(
    tableName = "medication",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["profile_id", "status"])],
)
data class MedicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "profile_id")
    val profileId: Long,
    val name: String,
    val form: MedicationForm,
    @ColumnInfo(name = "dose_amount")
    val doseAmount: Double,
    @ColumnInfo(name = "dose_unit")
    val doseUnit: DoseUnit,
    @ColumnInfo(name = "photo_uri")
    val photoUri: String? = null,
    val notes: String? = null,
    @ColumnInfo(name = "start_date")
    val startDate: String,
    @ColumnInfo(name = "end_date")
    val endDate: String? = null,
    @ColumnInfo(defaultValue = "ACTIVE")
    val status: MedicationStatus = MedicationStatus.ACTIVE,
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
