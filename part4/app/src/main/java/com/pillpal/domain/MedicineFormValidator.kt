package com.pillpal.domain

import com.pillpal.domain.model.MedicineFormField
import com.pillpal.domain.model.MedicineFormInput
import com.pillpal.domain.model.MedicineFormValidation
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * 药品表单校验器：必填、日期可解析、成员有效、过期警告。
 */
object MedicineFormValidator {

    private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun validate(
        input: MedicineFormInput,
        validProfileIds: Set<Long>,
        today: LocalDate = LocalDate.now()
    ): MedicineFormValidation {
        val errors = mutableMapOf<MedicineFormField, String>()
        val warnings = mutableMapOf<MedicineFormField, String>()

        // 1. 必填：药品名
        if (input.name.isBlank()) {
            errors[MedicineFormField.NAME] = "药品名不能为空"
        }

        // 2. 必填 + 可解析：过期日期
        val expiryDate = if (input.expiryDate.isBlank()) {
            errors[MedicineFormField.EXPIRY_DATE] = "过期日期不能为空"
            null
        } else {
            try {
                LocalDate.parse(input.expiryDate, DATE_FORMATTER)
            } catch (e: DateTimeParseException) {
                errors[MedicineFormField.EXPIRY_DATE] = "日期格式无效（应为 yyyy-MM-dd）"
                null
            }
        }

        // 3. 过期警告（不影响保存）
        if (expiryDate != null && expiryDate.isBefore(today)) {
            warnings[MedicineFormField.EXPIRY_DATE] = "该药品已过期"
        }

        // 4. 必填 + 有效：成员
        when {
            input.profileId == null -> errors[MedicineFormField.PROFILE_ID] = "请选择成员"
            input.profileId !in validProfileIds -> errors[MedicineFormField.PROFILE_ID] = "所选成员无效"
        }

        return MedicineFormValidation(errors = errors, warnings = warnings)
    }
}
