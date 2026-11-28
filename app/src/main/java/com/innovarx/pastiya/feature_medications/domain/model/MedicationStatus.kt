package com.innovarx.pastiya.feature_medications.domain.model

/**
 * 004-medication-detail-edit-ui.md, sección 7: archivar preserva el historial (sigue existiendo
 * la fila en `medication`); eliminar es una operación distinta y totalmente destructiva.
 */
enum class MedicationStatus {
    ACTIVE,
    ARCHIVED,
}
