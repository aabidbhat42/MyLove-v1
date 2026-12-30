package com.example.myloveapp.memories

import java.time.DateTimeException
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

object SpecialDateRules {
    val reminderChoices = listOf(0, 1, 7)
    private val reminderTime = LocalTime.of(9, 0)

    fun isAnnual(recurrence: String?): Boolean = recurrence == "annual"

    fun nextOccurrence(date: LocalDate, annual: Boolean, today: LocalDate): LocalDate? {
        if (!annual) return if (!date.isBefore(today)) date else null
        val thisYear = onYear(date.monthValue, date.dayOfMonth, today.year)
        return if (!thisYear.isBefore(today)) thisYear else onYear(date.monthValue, date.dayOfMonth, today.year + 1)
    }

    fun daysUntil(next: LocalDate?, today: LocalDate): Int? {
        if (next == null || next.isBefore(today)) return null
        return ChronoUnit.DAYS.between(today, next).toInt()
    }

    fun reminderAt(eventDate: LocalDate, daysBefore: Int, zone: ZoneId, now: ZonedDateTime): ZonedDateTime? {
        if (daysBefore !in reminderChoices) return null
        val at = ZonedDateTime.of(eventDate.minusDays(daysBefore.toLong()), reminderTime, zone)
        return if (at.isAfter(now)) at else null
    }

    private fun onYear(month: Int, day: Int, year: Int): LocalDate {
        val safeDay = if (month == 2 && day == 29 && !isLeap(year)) 28 else day
        return try {
            LocalDate.of(year, month, safeDay)
        } catch (invalid: DateTimeException) {
            LocalDate.of(year, month, 1)
        }
    }

    private fun isLeap(year: Int): Boolean = java.time.Year.of(year).isLeap
}
