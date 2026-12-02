package com.pillpal.domain

import com.pillpal.domain.model.RecurrenceType
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

class ReminderPlannerTest {

    private val zone: ZoneId = ZoneId.of("UTC")
    private val time: LocalTime = LocalTime.of(8, 0)

    @Test
    fun `once later today returns today time`() {
        val after = Instant.parse("2026-11-27T07:00:00Z")
        assertEquals(
            Instant.parse("2026-11-27T08:00:00Z"),
            ReminderPlanner.nextOccurrence(time, RecurrenceType.ONCE, after, zone)
        )
    }

    @Test
    fun `once passed today returns tomorrow time`() {
        val after = Instant.parse("2026-11-27T10:00:00Z")
        assertEquals(
            Instant.parse("2026-11-28T08:00:00Z"),
            ReminderPlanner.nextOccurrence(time, RecurrenceType.ONCE, after, zone)
        )
    }

    @Test
    fun `daily returns next day at time`() {
        val after = Instant.parse("2026-11-27T10:00:00Z")
        assertEquals(
            Instant.parse("2026-11-28T08:00:00Z"),
            ReminderPlanner.nextOccurrence(time, RecurrenceType.DAILY, after, zone)
        )
    }

    @Test
    fun `weekly returns seven days later`() {
        val after = Instant.parse("2026-11-27T10:00:00Z")
        assertEquals(
            Instant.parse("2026-12-04T08:00:00Z"),
            ReminderPlanner.nextOccurrence(time, RecurrenceType.WEEKLY, after, zone)
        )
    }

    @Test
    fun `monthly clamps month end overflow`() {
        val after = Instant.parse("2026-01-31T16:00:00Z")
        val monthlyTime = LocalTime.of(15, 0)
        assertEquals(
            Instant.parse("2026-02-28T15:00:00Z"),
            ReminderPlanner.nextOccurrence(monthlyTime, RecurrenceType.MONTHLY, after, zone)
        )
    }
}
