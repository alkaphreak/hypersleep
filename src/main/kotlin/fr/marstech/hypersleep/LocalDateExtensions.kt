package fr.marstech.hypersleep

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

/** Saturday and Sunday, the default days off. */
val WEEKEND: Set<DayOfWeek> = setOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)

/** A slice of a date range, both ends inclusive. */
data class DateSlice(val start: LocalDate, val end: LocalDate)

/**
 * Working days from this date to [end], both inclusive: every day except [daysOff] and
 * [publicHolidays]. Zero when [end] is before this date.
 *
 * Constant time in the range length (whole weeks are counted at once), linear in the holidays.
 */
fun LocalDate.workingDaysBetween(
    end: LocalDate,
    daysOff: Set<DayOfWeek> = WEEKEND,
    publicHolidays: Collection<LocalDate> = emptyList(),
): Long {
    if (end.isBefore(this)) return 0
    val days = ChronoUnit.DAYS.between(this, end) + 1
    val fullWeeks = days / 7
    val tailStart = plusWeeks(fullWeeks)
    val tail = (0 until days % 7).count { tailStart.plusDays(it).dayOfWeek !in daysOff }
    val holidays = publicHolidays.toSet().count {
        !it.isBefore(this) && !it.isAfter(end) && it.dayOfWeek !in daysOff
    }
    return fullWeeks * (7 - daysOff.size) + tail - holidays
}

/** Splits this date to [end] into calendar months. Empty when [end] is before this date. */
fun LocalDate.monthsBetween(end: LocalDate): Sequence<DateSlice> =
    slices(end) { it.with(TemporalAdjusters.lastDayOfMonth()) }

/** Splits this date to [end] into weeks starting on [firstDayOfWeek]. Empty when [end] is before this date. */
fun LocalDate.weeksBetween(end: LocalDate, firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY): Sequence<DateSlice> =
    slices(end) { it.with(TemporalAdjusters.nextOrSame(firstDayOfWeek.minus(1))) }

private fun LocalDate.slices(end: LocalDate, sliceEnd: (LocalDate) -> LocalDate): Sequence<DateSlice> =
    generateSequence(takeUnless { it.isAfter(end) }) { start ->
        sliceEnd(start).plusDays(1).takeUnless { it.isAfter(end) }
    }.map { start -> DateSlice(start, sliceEnd(start).let { if (it.isAfter(end)) end else it }) }
