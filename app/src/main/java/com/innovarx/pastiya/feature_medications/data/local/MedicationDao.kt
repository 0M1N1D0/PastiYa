package com.innovarx.pastiya.feature_medications.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.innovarx.pastiya.feature_medications.data.local.relations.MedicationWithSchedule
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Insert
    suspend fun insert(medication: MedicationEntity): Long

    @Update
    suspend fun update(medication: MedicationEntity)

    /** Borrado total e irreversible: cascada hasta `dose_event`/`reminder_alarm` (sección 3.5). */
    @Delete
    suspend fun delete(medication: MedicationEntity)

    @Query("SELECT * FROM medication WHERE id = :id")
    fun observeById(id: Long): Flow<MedicationEntity?>

    @Transaction
    @Query("SELECT * FROM medication WHERE id = :id")
    fun observeWithSchedule(id: Long): Flow<MedicationWithSchedule?>

    /** "Medicamentos activos de este perfil" (índice `(profile_id, status)`, sección 5.2). */
    @Query("SELECT * FROM medication WHERE profile_id = :profileId AND status = 'ACTIVE' ORDER BY name ASC")
    fun observeActiveByProfile(profileId: Long): Flow<List<MedicationEntity>>

    /** Estado vacío (`005-empty-state-onboarding-ui.md`): ¿tiene algún medicamento activo? */
    @Query("SELECT COUNT(*) FROM medication WHERE profile_id = :profileId AND status = 'ACTIVE'")
    fun observeActiveCount(profileId: Long): Flow<Int>
}
