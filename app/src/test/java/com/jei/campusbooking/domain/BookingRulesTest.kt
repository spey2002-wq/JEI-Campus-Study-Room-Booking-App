package com.jei.campusbooking.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class BookingRulesTest {
    private val today = LocalDate.of(2026, 12, 14)

    @Test
    fun rejectsPastDate() {
        val message = BookingRules.validate(
            today.minusDays(1),
            LocalTime.of(14, 0),
            LocalTime.of(16, 0),
            "Group Study",
            today
        )
        assertEquals("The date cannot be in the past.", message)
    }

    @Test
    fun rejectsEndNotAfterStart() {
        val message = BookingRules.validate(
            today,
            LocalTime.of(16, 0),
            LocalTime.of(14, 0),
            "Group Study",
            today
        )
        assertEquals("End time must be after the start time.", message)
    }

    @Test
    fun rejectsLongerThanThreeHours() {
        val message = BookingRules.validate(
            today,
            LocalTime.of(9, 0),
            LocalTime.of(12, 30),
            "Self Study",
            today
        )
        assertEquals("A booking cannot be longer than 3 hours.", message)
    }

    @Test
    fun acceptsATwoHourSlot() {
        val message = BookingRules.validate(
            today.plusDays(1),
            LocalTime.of(14, 0),
            LocalTime.of(16, 0),
            "Group Study",
            today
        )
        assertNull(message)
    }
}
