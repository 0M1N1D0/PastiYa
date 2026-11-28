package com.innovarx.pastiya.feature_profile.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.innovarx.pastiya.core.database.SyncStatus

/**
 * Dueño de la cuenta (`is_primary = true`) y, en Fase 2, pacientes vinculados en modo cuidador.
 * 004-database-design.md, sección 5.1.
 */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "display_name")
    val displayName: String,
    val age: Int? = null,
    @ColumnInfo(name = "avatar_uri")
    val avatarUri: String? = null,
    @ColumnInfo(name = "is_primary", defaultValue = "1")
    val isPrimary: Boolean = true,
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
