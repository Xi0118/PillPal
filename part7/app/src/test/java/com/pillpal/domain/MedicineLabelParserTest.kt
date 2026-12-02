package com.pillpal.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicineLabelParserTest {

    @Test
    fun `parses expiry date after keyword`() {
        val parsed = MedicineLabelParser.parse("阿莫西林胶囊\n有效期至 2025.12.31\n10mg")
        assertEquals("2025-12-31", parsed.expiryDate)
        assertEquals("10mg", parsed.dosage)
        assertEquals("阿莫西林胶囊", parsed.name)
    }

    @Test
    fun `parses chinese date after keyword`() {
        val parsed = MedicineLabelParser.parse("失效期：2026年3月5日")
        assertEquals("2026-03-05", parsed.expiryDate)
    }

    @Test
    fun `parses first date when no keyword`() {
        val parsed = MedicineLabelParser.parse("布洛芬\n2024-08-15\n")
        assertEquals("2024-08-15", parsed.expiryDate)
        assertEquals("布洛芬", parsed.name)
    }

    @Test
    fun `parses slash date`() {
        val parsed = MedicineLabelParser.parse("有效期至 2025/12/31")
        assertEquals("2025-12-31", parsed.expiryDate)
    }

    @Test
    fun `returns empty for blank input`() {
        val parsed = MedicineLabelParser.parse("   \n  ")
        assertTrue(parsed.isEmpty)
        assertNull(parsed.expiryDate)
        assertNull(parsed.name)
    }

    @Test
    fun `ignores invalid date`() {
        val parsed = MedicineLabelParser.parse("有效期至 2025-13-40")
        assertNull(parsed.expiryDate)
    }
}
