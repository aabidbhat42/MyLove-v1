package com.example.myloveapp.cycle

import com.example.myloveapp.data.entity.PeriodEntry
import java.time.LocalDate

sealed class PeriodAction {
    data object Started : PeriodAction()
    data class Ended(val inclusiveToday: Boolean) : PeriodAction()
    data object Updated : PeriodAction()
    data object Deleted : PeriodAction()
    data class Rejected(val message: String) : PeriodAction()
}

object CycleRules {
    fun start(entries: List<PeriodEntry>, date: LocalDate): PeriodAction {
        if (entries.any { it.endDate == null }) {
            return PeriodAction.Rejected("A period is already open. End it before starting another.")
        }
        if (entries.any { covers(it, date) }) {
            return PeriodAction.Rejected("That date is already inside a recorded period.")
        }
        return PeriodAction.Started
    }

    fun end(open: PeriodEntry?, date: LocalDate, today: LocalDate): PeriodAction {
        if (open == null || open.endDate != null) {
            return PeriodAction.Rejected("There is no open period to end.")
        }
        if (date.isBefore(open.startDate)) {
            return PeriodAction.Rejected("The end date cannot be before the start date.")
        }
        return PeriodAction.Ended(inclusiveToday = !today.isAfter(date) && !today.isBefore(open.startDate))
    }

    fun update(entries: List<PeriodEntry>, id: Long, start: LocalDate, end: LocalDate?): PeriodAction {
        if (end != null && end.isBefore(start)) {
            return PeriodAction.Rejected("The end date cannot be before the start date.")
        }
        val others = entries.filter { it.id != id }
        if (end == null && others.any { it.endDate == null }) {
            return PeriodAction.Rejected("A period is already open. End it before leaving another one open.")
        }
        if (others.any { overlaps(it, start, end) }) {
            return PeriodAction.Rejected("That range overlaps another recorded period.")
        }
        return PeriodAction.Updated
    }

    private fun overlaps(entry: PeriodEntry, start: LocalDate, end: LocalDate?): Boolean {
        val existingEnd = entry.endDate ?: LocalDate.MAX
        val newEnd = end ?: LocalDate.MAX
        return !start.isAfter(existingEnd) && !entry.startDate.isAfter(newEnd)
    }

    private fun covers(entry: PeriodEntry, date: LocalDate): Boolean {
        if (date.isBefore(entry.startDate)) return false
        val end = entry.endDate ?: return true
        return !date.isAfter(end)
    }
}
