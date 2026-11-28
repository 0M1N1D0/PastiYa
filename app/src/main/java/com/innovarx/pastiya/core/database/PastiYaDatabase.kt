package com.innovarx.pastiya.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.innovarx.pastiya.feature_medications.data.local.MedicationDao
import com.innovarx.pastiya.feature_medications.data.local.MedicationEntity
import com.innovarx.pastiya.feature_medications.data.local.ScheduleDao
import com.innovarx.pastiya.feature_medications.data.local.ScheduleDayOfWeekEntity
import com.innovarx.pastiya.feature_medications.data.local.ScheduleEntity
import com.innovarx.pastiya.feature_medications.data.local.ScheduleTimeEntity
import com.innovarx.pastiya.feature_profile.data.local.UserProfileDao
import com.innovarx.pastiya.feature_profile.data.local.UserProfileEntity
import com.innovarx.pastiya.feature_reminders.data.local.DoseEventDao
import com.innovarx.pastiya.feature_reminders.data.local.DoseEventEntity
import com.innovarx.pastiya.feature_reminders.data.local.ReminderAlarmDao
import com.innovarx.pastiya.feature_reminders.data.local.ReminderAlarmEntity
import com.innovarx.pastiya.feature_settings.data.local.AppSettingsDao
import com.innovarx.pastiya.feature_settings.data.local.AppSettingsEntity

/**
 * Instancia única de Room para todo el MVP (002-arquitectura.md, sección 7.3): una `RoomDatabase`
 * en `core/database`, con un `@Entity`/DAO por feature en `feature_x/data/local/`.
 *
 * Solo entidades del MVP (004-database-design.md, sección 5). Las entidades Premium/Fase 2
 * (sección 6: `caregiver_link`, inventario, interacciones, `subscription`) se agregan cuando esas
 * funciones se implementen, no antes — así el esquema crece agregando tablas, sin reestructurar
 * las existentes (sección 1).
 *
 * `exportSchema = true`: los JSON de esquema quedan versionados en `app/schemas/`
 * (004-database-design.md, sección 9). Cualquier cambio posterior a la versión 1 requiere una
 * `Migration` explícita — nunca `fallbackToDestructiveMigration()` en producción.
 */
@Database(
    entities = [
        UserProfileEntity::class,
        MedicationEntity::class,
        ScheduleEntity::class,
        ScheduleTimeEntity::class,
        ScheduleDayOfWeekEntity::class,
        DoseEventEntity::class,
        ReminderAlarmEntity::class,
        AppSettingsEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class PastiYaDatabase : RoomDatabase() {

    abstract fun userProfileDao(): UserProfileDao
    abstract fun medicationDao(): MedicationDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun doseEventDao(): DoseEventDao
    abstract fun reminderAlarmDao(): ReminderAlarmDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        const val DATABASE_NAME = "pastiya.db"
    }
}
