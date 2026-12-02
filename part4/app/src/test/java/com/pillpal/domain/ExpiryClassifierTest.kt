package com.pillpal.domain

import com.pillpal.domain.model.ExpiryCategory
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ExpiryClassifierTest {

    private val today = LocalDate.of(2026, 11, 27)

    @Test
    fun `expiry before today is EXPIRED`() {
        val result = ExpiryClassifier.classify(LocalDate.of(2026, 11, 26), today)
        assertEquals(ExpiryCategory.EXPIRED, result)
    }

    @Test
    fun `expiry today is EXPIRING_SOON`() {
        val result = ExpiryClassifier.classify(LocalDate.of(2026, 11, 27), today)
        assertEquals(ExpiryCategory.EXPIRING_SOON, result)
    }

    @Test
    fun `expiry exactly at window end is EXPIRING_SOON`() {
        val result = ExpiryClassifier.classify(LocalDate.of(2026, 12, 27), today)
        assertEquals(ExpiryCategory.EXPIRING_SOON, result)
    }

    @Test
    fun `expiry after window is IN_DATE`() {
        val result = ExpiryClassifier.classify(LocalDate.of(2026, 12, 28), today)
        assertEquals(ExpiryCategory.IN_DATE, result)
    }

    @Test
    fun `custom window is respected`() {
        val result = ExpiryClassifier.classify(
            LocalDate.of(2026, 11, 28),
            today,
            expiringSoonDays = 1
        )
        assertEquals(ExpiryCategory.IN_DATE, result)
    }
}
