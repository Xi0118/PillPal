package com.pillpal.domain

import com.pillpal.domain.model.ExpiryCategory
import java.time.LocalDate

/**
 * 过期分类器（FR11）。
 */
object ExpiryClassifier {

    const val DEFAULT_EXPIRING_SOON_DAYS = 30L

    /**
     * 分类规则：
     * - EXPIRED：早于 today
     * - EXPIRING_SOON：today ~ today + expiringSoonDays（含两端）
     * - IN_DATE：晚于 today + expiringSoonDays
     */
    fun classify(
        expiryDate: LocalDate,
        today: LocalDate = LocalDate.now(),
        expiringSoonDays: Long = DEFAULT_EXPIRING_SOON_DAYS
    ): ExpiryCategory = when {
        expiryDate.isBefore(today) -> ExpiryCategory.EXPIRED
        !expiryDate.isAfter(today.plusDays(expiringSoonDays)) -> ExpiryCategory.EXPIRING_SOON
        else -> ExpiryCategory.IN_DATE
    }
}
