package com.innovarx.pastiya.feature_settings.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.innovarx.pastiya.feature_profile.data.local.UserProfileEntity
import com.innovarx.pastiya.feature_settings.domain.model.AppLanguage
import com.innovarx.pastiya.feature_settings.domain.model.FontSizeLevel

/**
 * Fila única (`id = 1` fijo) con las preferencias de 006-settings-ui.md.
 * 004-database-design.md, sección 5.8. Tabla puramente local, sin campos de sincronización.
 */
@Entity(
    tableName = "app_settings",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["active_profile_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index(value = ["active_profile_id"])],
)
data class AppSettingsEntity(
    @PrimaryKey
    val id: Long = SINGLETON_ID,
    @ColumnInfo(name = "font_size_level", defaultValue = "NORMAL")
    val fontSizeLevel: FontSizeLevel = FontSizeLevel.NORMAL,
    @ColumnInfo(name = "high_contrast_enabled", defaultValue = "0")
    val highContrastEnabled: Boolean = false,
    @ColumnInfo(name = "voice_readout_enabled", defaultValue = "0")
    val voiceReadoutEnabled: Boolean = false,
    /** Sección 3.4: `SYSTEM` sigue el idioma del dispositivo; `ES`/`EN` son elección manual. */
    @ColumnInfo(name = "app_language", defaultValue = "SYSTEM")
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    @ColumnInfo(name = "notification_sound_uri")
    val notificationSoundUri: String? = null,
    @ColumnInfo(name = "vibration_enabled", defaultValue = "1")
    val vibrationEnabled: Boolean = true,
    @ColumnInfo(name = "reminder_repeat_minutes", defaultValue = "5")
    val reminderRepeatMinutes: Int = 5,
    @ColumnInfo(name = "default_snooze_minutes", defaultValue = "15")
    val defaultSnoozeMinutes: Int = 15,
    @ColumnInfo(name = "active_profile_id")
    val activeProfileId: Long? = null,
    @ColumnInfo(name = "onboarding_completed", defaultValue = "0")
    val onboardingCompleted: Boolean = false,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
) {
    companion object {
        const val SINGLETON_ID: Long = 1
    }
}
