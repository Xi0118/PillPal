package com.pillpal.domain

import com.pillpal.domain.model.OccurrenceStatus
import com.pillpal.domain.model.ReminderActionResult
import com.pillpal.domain.model.ResponseAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.temporal.ChronoUnit

class ReminderStateMachineTest {

    private val now = Instant.parse("2026-11-27T12:00:00Z")

    @Test
    fun `pending taken transitions to taken`() {
        val result = ReminderStateMachine.apply(OccurrenceStatus.PENDING, ResponseAction.TAKEN, now)
        assertTrue(result is ReminderActionResult.Success)
        val success = result as ReminderActionResult.Success
        assertEquals(OccurrenceStatus.TAKEN, success.newStatus)
        assertEquals(null, success.snoozedUntil)
    }

    @Test
    fun `pending snoozed transitions to snoozed with plus 10 minutes`() {
        val result = ReminderStateMachine.apply(OccurrenceStatus.PENDING, ResponseAction.SNOOZED, now)
        assertTrue(result is ReminderActionResult.Success)
        val success = result as ReminderActionResult.Success
        assertEquals(OccurrenceStatus.SNOOZED, success.newStatus)
        assertEquals(now.plus(10, ChronoUnit.MINUTES), success.snoozedUntil)
    }

    @Test
    fun `non-pending status is rejected`() {
        listOf(OccurrenceStatus.TAKEN, OccurrenceStatus.SNOOZED, OccurrenceStatus.MISSED).forEach { status ->
            val taken = ReminderStateMachine.apply(status, ResponseAction.TAKEN, now)
            val snoozed = ReminderStateMachine.apply(status, ResponseAction.SNOOZED, now)
            assertEquals(ReminderActionResult.Rejected, taken)
            assertEquals(ReminderActionResult.Rejected, snoozed)
        }
    }

    @Test
    fun `snoozeTime adds exactly ten minutes`() {
        assertEquals(now.plus(10, ChronoUnit.MINUTES), ReminderStateMachine.snoozeTime(now))
    }
}
