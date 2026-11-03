package fr.marstech.hypersleep

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class LocalDateExtensionsTest {

    private fun date(text: String) = LocalDate.parse(text)

    private fun naiveWorkingDays(start: LocalDate, end: LocalDate, daysOff: Set<DayOfWeek>, holidays: Set<LocalDate>) =
        generateSequence(start) { it.plusDays(1) }.takeWhile { !it.isAfter(end) }
            .count { it.dayOfWeek !in daysOff && it !in holidays }.toLong()

    @Test
    fun `working days match a day-by-day count on random ranges`() {
        val random = Random(42)
        repeat(2_000) {
            val start = date("2020-01-01").plusDays(random.nextLong(0, 2_000))
            val end = start.plusDays(random.nextLong(-10, 400))
            val daysOff = DayOfWeek.entries.filter { random.nextInt(4) == 0 }.toSet()
            val holidays = List(5) { start.plusDays(random.nextLong(-30, 400)) }.toSet()
            assertEquals(
                naiveWorkingDays(start, end, daysOff, holidays),
                start.workingDaysBetween(end, daysOff, holidays),
                "$start..$end off=$daysOff holidays=$holidays",
            )
        }
    }

    @Test
    fun `working days in a known month with a holiday`() {
        // November 2026: 21 weekdays, Armistice day (Wednesday 11th) is off
        assertEquals(20, date("2026-11-01").workingDaysBetween(date("2026-11-30"), publicHolidays = listOf(date("2026-11-11"))))
    }

    @Test
    fun `end before start gives no working days and no slices`() {
        assertEquals(0, date("2026-11-03").workingDaysBetween(date("2026-11-02")))
        assertEquals(emptyList(), date("2026-11-03").monthsBetween(date("2026-11-02")).toList())
        assertEquals(emptyList(), date("2026-11-03").weeksBetween(date("2026-11-02")).toList())
    }

    @Test
    fun `months are cut at calendar boundaries`() {
        assertEquals(
            listOf(
                DateSlice(date("2026-01-15"), date("2026-01-31")),
                DateSlice(date("2026-02-01"), date("2026-02-28")),
                DateSlice(date("2026-03-01"), date("2026-03-10")),
            ),
            date("2026-01-15").monthsBetween(date("2026-03-10")).toList(),
        )
    }

    @Test
    fun `weeks start on the chosen day`() {
        // 2026-11-04 is a Wednesday
        assertEquals(
            listOf(
                DateSlice(date("2026-11-04"), date("2026-11-08")),
                DateSlice(date("2026-11-09"), date("2026-11-15")),
                DateSlice(date("2026-11-16"), date("2026-11-17")),
            ),
            date("2026-11-04").weeksBetween(date("2026-11-17")).toList(),
        )
        assertEquals(
            DateSlice(date("2026-11-04"), date("2026-11-07")),
            date("2026-11-04").weeksBetween(date("2026-11-17"), DayOfWeek.SUNDAY).first(),
        )
    }
}
