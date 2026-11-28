package com.innovarx.pastiya.feature_reminders.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.innovarx.pastiya.core.database.relations.DoseEventWithMedication
import com.innovarx.pastiya.feature_reminders.domain.DoseEventConstants
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseEventDao {

    @Insert
    suspend fun insert(doseEvent: DoseEventEntity): Long

    /** Generación del horizonte (sección 11): el índice único `(medication_id, scheduled_at)` lo hace idempotente. */
    @Insert
    suspend fun insertAll(doseEvents: List<DoseEventEntity>)

    @Update
    suspend fun update(doseEvent: DoseEventEntity)

    @Query("SELECT * FROM dose_event WHERE id = :id")
    suspend fun getById(id: Long): DoseEventEntity?

    /**
     * Próxima toma vigente — Home, tarjeta de próxima toma (sección 8). No filtra solo por
     * `PENDING`: incluye `SNOOZED` cuyo `deadline` no haya vencido todavía (sección 3.6).
     */
    @Transaction
    @Query(
        """
        SELECT * FROM dose_event
        WHERE profile_id = :profileId AND deleted_at IS NULL
          AND status IN ('PENDING', 'SNOOZED')
          AND :now < COALESCE(snoozed_until, scheduled_at) + :graceMs
        ORDER BY COALESCE(snoozed_until, scheduled_at) ASC
        LIMIT 1
        """,
    )
    fun observeNextPendingDose(
        profileId: Long,
        now: Long,
        graceMs: Long = DoseEventConstants.GRACE_MS,
    ): Flow<DoseEventWithMedication?>

    /** Home — lista de tomas recientes con estado (sección 8). */
    @Transaction
    @Query("SELECT * FROM dose_event WHERE profile_id = :profileId AND deleted_at IS NULL ORDER BY scheduled_date DESC, scheduled_at ASC")
    fun observeRecentDoses(profileId: Long): Flow<List<DoseEventWithMedication>>

    /** Historial — detalle del día seleccionado (sección 8). */
    @Transaction
    @Query("SELECT * FROM dose_event WHERE profile_id = :profileId AND scheduled_date = :date AND deleted_at IS NULL ORDER BY scheduled_at ASC")
    fun observeByDate(profileId: Long, date: String): Flow<List<DoseEventWithMedication>>

    /**
     * Agregación por día para el calendario del Historial y el progreso del Home (sección 8).
     * Excluye `source = 'PRN_MANUAL'` (sección 3.7); `vigenteCount` usa el mismo `deadline` que
     * "próxima toma" para distinguir el día "En curso" (sección 3.6).
     */
    @Query(
        """
        SELECT scheduled_date AS scheduledDate,
               COUNT(*) AS total,
               SUM(CASE WHEN status = 'TAKEN' THEN 1 ELSE 0 END) AS takenCount,
               SUM(CASE WHEN status IN ('PENDING', 'SNOOZED')
                         AND :now < COALESCE(snoozed_until, scheduled_at) + :graceMs
                    THEN 1 ELSE 0 END) AS vigenteCount
        FROM dose_event
        WHERE profile_id = :profileId AND source != 'PRN_MANUAL' AND deleted_at IS NULL
          AND scheduled_date BETWEEN :startDate AND :endDate
        GROUP BY scheduled_date
        """,
    )
    fun observeDailyAggregatesByProfile(
        profileId: Long,
        startDate: String,
        endDate: String,
        now: Long,
        graceMs: Long = DoseEventConstants.GRACE_MS,
    ): Flow<List<DailyDoseAggregate>>

    /** Detalle de medicamento — adherencia reciente (sección 8), mismo patrón filtrado por medicamento. */
    @Query(
        """
        SELECT scheduled_date AS scheduledDate,
               COUNT(*) AS total,
               SUM(CASE WHEN status = 'TAKEN' THEN 1 ELSE 0 END) AS takenCount,
               SUM(CASE WHEN status IN ('PENDING', 'SNOOZED')
                         AND :now < COALESCE(snoozed_until, scheduled_at) + :graceMs
                    THEN 1 ELSE 0 END) AS vigenteCount
        FROM dose_event
        WHERE medication_id = :medicationId AND source != 'PRN_MANUAL' AND deleted_at IS NULL
          AND scheduled_date BETWEEN :startDate AND :endDate
        GROUP BY scheduled_date
        """,
    )
    fun observeDailyAggregatesByMedication(
        medicationId: Long,
        startDate: String,
        endDate: String,
        now: Long,
        graceMs: Long = DoseEventConstants.GRACE_MS,
    ): Flow<List<DailyDoseAggregate>>

    /**
     * Respaldo del vencimiento (sección 3.6): barrido periódico (WorkManager) y al abrir la app,
     * para lo que la alarma de `AlarmManager` haya perdido (dispositivo apagado, Doze, reinicio).
     * El mecanismo canónico es la propia alarma; este `UPDATE` es solo la red de seguridad.
     */
    @Query(
        """
        UPDATE dose_event SET status = 'MISSED', updated_at = :now
        WHERE status IN ('PENDING', 'SNOOZED')
          AND COALESCE(snoozed_until, scheduled_at) + :graceMs <= :now
          AND deleted_at IS NULL
        """,
    )
    suspend fun markExpiredAsMissed(now: Long, graceMs: Long = DoseEventConstants.GRACE_MS)
}
