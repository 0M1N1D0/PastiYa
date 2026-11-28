package com.innovarx.pastiya.feature_medications.domain.model

/**
 * Unidad de la dosis (004-database-design.md, sección 5.2). La unidad válida depende de
 * [MedicationForm]; esa validación vive en la capa de dominio, no en la base de datos.
 */
enum class DoseUnit {
    TABLET,
    CAPSULE,
    ML,
    UNIT,
    DROP,
    MG,
    OTHER,
}
