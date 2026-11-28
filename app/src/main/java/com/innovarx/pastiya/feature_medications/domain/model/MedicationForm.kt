package com.innovarx.pastiya.feature_medications.domain.model

/** Forma del medicamento (004-database-design.md, sección 5.2). */
enum class MedicationForm(
    /**
     * Unidades de dosis válidas para esta forma; la primera es la que se propone por defecto
     * (004-database-design.md, sección 5.2; 002-medication-registration-ui.md, sección 3).
     */
    val allowedDoseUnits: List<DoseUnit>,
) {
    PILL(listOf(DoseUnit.TABLET, DoseUnit.CAPSULE, DoseUnit.MG)),
    SYRUP(listOf(DoseUnit.ML)),
    INJECTION(listOf(DoseUnit.ML, DoseUnit.UNIT)),
    DROPS(listOf(DoseUnit.DROP, DoseUnit.ML)),
    OTHER(
        listOf(
            DoseUnit.OTHER,
            DoseUnit.TABLET,
            DoseUnit.CAPSULE,
            DoseUnit.ML,
            DoseUnit.UNIT,
            DoseUnit.DROP,
            DoseUnit.MG,
        ),
    ),
    ;

    val defaultDoseUnit: DoseUnit get() = allowedDoseUnits.first()

    fun allows(unit: DoseUnit): Boolean = unit in allowedDoseUnits
}
