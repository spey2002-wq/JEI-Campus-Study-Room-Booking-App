package com.jei.campusbooking.domain

import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

object BookingRules {
    const val MAX_MINUTES = 180L

    fun validate(
        date: LocalDate,
        start: LocalTime,
        end: LocalTime,
        purpose: String,
        today: LocalDate
    ): String? {
        if (purpose.isBlank()) return "Please choose a purpose."
        if (date.isBefore(today)) return "The date cannot be in the past."
        if (!end.isAfter(start)) return "End time must be after the start time."
        val minutes = Duration.between(start, end).toMinutes()
        if (minutes > MAX_MINUTES) return "A booking cannot be longer than 3 hours."
        return null
    }
}
