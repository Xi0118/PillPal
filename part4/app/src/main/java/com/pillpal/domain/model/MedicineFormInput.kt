package com.pillpal.domain.model

/**
 * 药品表单输入（纯领域模型，无 Android 依赖）。
 * expiryDate 为原始字符串，由校验器负责解析。
 */
data class MedicineFormInput(
    val name: String = "",
    val expiryDate: String = "",
    val profileId: Long? = null,
    val dosage: String? = null,
    val storageLocation: String? = null,
    val notes: String? = null
)
