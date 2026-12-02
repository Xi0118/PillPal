package com.pillpal.domain

import com.pillpal.domain.model.MedicineFormField
import com.pillpal.domain.model.MedicineFormInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MedicineFormValidatorTest {

    private val today = LocalDate.of(2026, 11, 27)
    private val validIds = setOf(1L, 2L)

    private fun input(
        name: String = "阿司匹林",
        expiryDate: String = "2027-01-01",
        profileId: Long? = 1L
    ) = MedicineFormInput(name = name, expiryDate = expiryDate, profileId = profileId)

    @Test
    fun `valid input passes`() {
        val result = MedicineFormValidator.validate(input(), validIds, today)
        assertTrue(result.isValid)
        assertTrue(result.errors.isEmpty())
        assertTrue(result.warnings.isEmpty())
    }

    @Test
    fun `blank name is error`() {
        val result = MedicineFormValidator.validate(input(name = "  "), validIds, today)
        assertFalse(result.isValid)
        assertEquals("药品名不能为空", result.errors[MedicineFormField.NAME])
    }

    @Test
    fun `blank expiry date is error`() {
        val result = MedicineFormValidator.validate(input(expiryDate = ""), validIds, today)
        assertFalse(result.isValid)
        assertEquals("过期日期不能为空", result.errors[MedicineFormField.EXPIRY_DATE])
    }

    @Test
    fun `unparseable expiry date is error`() {
        val result = MedicineFormValidator.validate(input(expiryDate = "2027/01/01"), validIds, today)
        assertFalse(result.isValid)
        assertEquals("日期格式无效（应为 yyyy-MM-dd）", result.errors[MedicineFormField.EXPIRY_DATE])
    }

    @Test
    fun `null profile is error`() {
        val result = MedicineFormValidator.validate(input(profileId = null), validIds, today)
        assertFalse(result.isValid)
        assertEquals("请选择成员", result.errors[MedicineFormField.PROFILE_ID])
    }

    @Test
    fun `invalid profile id is error`() {
        val result = MedicineFormValidator.validate(input(profileId = 999L), validIds, today)
        assertFalse(result.isValid)
        assertEquals("所选成员无效", result.errors[MedicineFormField.PROFILE_ID])
    }

    @Test
    fun `expired date produces warning but stays valid`() {
        val result = MedicineFormValidator.validate(input(expiryDate = "2026-11-26"), validIds, today)
        assertTrue(result.isValid)
        assertEquals("该药品已过期", result.warnings[MedicineFormField.EXPIRY_DATE])
    }
}
