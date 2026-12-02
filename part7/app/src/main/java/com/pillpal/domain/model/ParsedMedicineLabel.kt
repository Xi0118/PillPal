package com.pillpal.domain.model

/**
 * OCR 解析出的药品标签字段（纯领域模型，无 Android 依赖）。
 * - name：药品名（尽力提取，可能不准确，需人工复核）
 * - expiryDate：归一化后的 yyyy-MM-dd 字符串
 * - dosage：剂量规格（如 "10mg"）
 */
data class ParsedMedicineLabel(
    val name: String? = null,
    val expiryDate: String? = null,
    val dosage: String? = null
) {
    val isEmpty: Boolean get() = name == null && expiryDate == null && dosage == null
}
