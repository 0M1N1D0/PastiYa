package com.innovarx.pastiya.core.database.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.innovarx.pastiya.feature_medications.data.local.MedicationEntity
import com.innovarx.pastiya.feature_reminders.data.local.DoseEventEntity

/**
 * Toma + su medicamento, leído en vivo (sin snapshot, sección 3.2). Vive en `core` — a
 * diferencia de `MedicationWithSchedule` — porque une entidades de dos features distintos
 * (`feature_reminders` y `feature_medications`); ningún feature debe importar a otro
 * directamente (002-arquitectura.md, sección 7.3), así que esta unión es infraestructura
 * compartida, no de un feature en particular.
 */
data class DoseEventWithMedication(
    @Embedded
    val doseEvent: DoseEventEntity,
    @Relation(parentColumn = "medication_id", entityColumn = "id")
    val medication: MedicationEntity,
)
