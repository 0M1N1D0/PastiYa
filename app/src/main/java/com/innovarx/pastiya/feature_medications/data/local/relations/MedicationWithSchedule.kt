package com.innovarx.pastiya.feature_medications.data.local.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.innovarx.pastiya.feature_medications.data.local.MedicationEntity
import com.innovarx.pastiya.feature_medications.data.local.ScheduleEntity

/**
 * Medicamento + su horario (+ horas/días) armados en una sola consulta transaccional
 * (004-database-design.md, sección 9), para que el repositorio los mapee a un modelo de dominio.
 */
data class MedicationWithSchedule(
    @Embedded
    val medication: MedicationEntity,
    @Relation(
        entity = ScheduleEntity::class,
        parentColumn = "id",
        entityColumn = "medication_id",
    )
    val schedule: ScheduleWithTimesAndDays?,
)
