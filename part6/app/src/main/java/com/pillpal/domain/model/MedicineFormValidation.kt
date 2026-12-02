package com.pillpal.domain.model

/**
 * 药品表单字段标识。
 */
enum class MedicineFormField {
    NAME,
    EXPIRY_DATE,
    PROFILE_ID
}

/**
 * 药品表单校验结果。
 * - errors：硬错误，任一项非空则整体无效（isValid = false）。
 * - warnings：警告（如过期），不影响保存，仅提示。
 */
data class MedicineFormValidation(
    val errors: Map<MedicineFormField, String> = emptyMap(),
    val warnings: Map<MedicineFormField, String> = emptyMap()
) {
    val isValid: Boolean get() = errors.isEmpty()
}
