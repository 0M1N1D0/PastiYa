package com.innovarx.pastiya.core.database

import androidx.room.TypeConverter
import com.innovarx.pastiya.feature_medications.domain.model.DayPattern
import com.innovarx.pastiya.feature_medications.domain.model.DoseUnit
import com.innovarx.pastiya.feature_medications.domain.model.MedicationForm
import com.innovarx.pastiya.feature_medications.domain.model.MedicationStatus
import com.innovarx.pastiya.feature_medications.domain.model.ScheduleType
import com.innovarx.pastiya.feature_medications.domain.model.TimeMode
import com.innovarx.pastiya.feature_reminders.domain.DoseSource
import com.innovarx.pastiya.feature_reminders.domain.DoseStatus
import com.innovarx.pastiya.feature_settings.domain.model.AppLanguage
import com.innovarx.pastiya.feature_settings.domain.model.FontSizeLevel

/**
 * Enums como TEXT, nunca como ordinal (004-database-design.md, sección 2). Room no admite un
 * converter genérico real para enums (`contradicciones.md`, sección D) — un converter por tipo,
 * agrupados en una sola clase, es la forma en que esa intención sí es expresable.
 */
class Converters {

    @TypeConverter
    fun fromMedicationForm(value: MedicationForm): String = value.name

    @TypeConverter
    fun toMedicationForm(value: String): MedicationForm = enumValueOf(value)

    @TypeConverter
    fun fromDoseUnit(value: DoseUnit): String = value.name

    @TypeConverter
    fun toDoseUnit(value: String): DoseUnit = enumValueOf(value)

    @TypeConverter
    fun fromMedicationStatus(value: MedicationStatus): String = value.name

    @TypeConverter
    fun toMedicationStatus(value: String): MedicationStatus = enumValueOf(value)

    @TypeConverter
    fun fromScheduleType(value: ScheduleType): String = value.name

    @TypeConverter
    fun toScheduleType(value: String): ScheduleType = enumValueOf(value)

    @TypeConverter
    fun fromDayPattern(value: DayPattern?): String? = value?.name

    @TypeConverter
    fun toDayPattern(value: String?): DayPattern? = value?.let { enumValueOf<DayPattern>(it) }

    @TypeConverter
    fun fromTimeMode(value: TimeMode?): String? = value?.name

    @TypeConverter
    fun toTimeMode(value: String?): TimeMode? = value?.let { enumValueOf<TimeMode>(it) }

    @TypeConverter
    fun fromDoseStatus(value: DoseStatus): String = value.name

    @TypeConverter
    fun toDoseStatus(value: String): DoseStatus = enumValueOf(value)

    @TypeConverter
    fun fromDoseSource(value: DoseSource): String = value.name

    @TypeConverter
    fun toDoseSource(value: String): DoseSource = enumValueOf(value)

    @TypeConverter
    fun fromFontSizeLevel(value: FontSizeLevel): String = value.name

    @TypeConverter
    fun toFontSizeLevel(value: String): FontSizeLevel = enumValueOf(value)

    @TypeConverter
    fun fromAppLanguage(value: AppLanguage): String = value.name

    @TypeConverter
    fun toAppLanguage(value: String): AppLanguage = enumValueOf(value)

    @TypeConverter
    fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    fun toSyncStatus(value: String): SyncStatus = enumValueOf(value)
}
