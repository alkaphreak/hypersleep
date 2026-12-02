# Hypersleep

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=alkaphreak_hypersleep&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=alkaphreak_hypersleep)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=alkaphreak_hypersleep&metric=coverage)](https://sonarcloud.io/summary/new_code?id=alkaphreak_hypersleep)

Kotlin extensions for `java.time.LocalDate` that skip the days nobody works, like a crew in
hypersleep: working days with custom days off and public holidays, and month or week slicing of
a date range.

## Usage

All ranges include both ends. An end before the start gives `0` or an empty sequence.

```kotlin
import fr.marstech.hypersleep.*
import java.time.DayOfWeek
import java.time.LocalDate

val start = LocalDate.parse("2026-11-01")
val end = LocalDate.parse("2026-11-30")

start.workingDaysBetween(end)                                              // 21
start.workingDaysBetween(end, publicHolidays = listOf(LocalDate.parse("2026-11-11"))) // 20
start.workingDaysBetween(end, daysOff = setOf(DayOfWeek.SUNDAY))           // 25

start.monthsBetween(LocalDate.parse("2027-01-10")).toList() // Nov, Dec, Jan 1-10 as DateSlice
start.weeksBetween(end, firstDayOfWeek = DayOfWeek.MONDAY)  // lazy Sequence<DateSlice>
```

`workingDaysBetween` runs in constant time in the range length: whole weeks are counted at
once, only the remaining days and the holidays are checked one by one.

## Not included, the JDK already does it

| Need                         | JDK / Kotlin stdlib                                         |
|------------------------------|-------------------------------------------------------------|
| Earlier or later of two dates| `minOf(a, b)`, `maxOf(a, b)`                                |
| Every date of a range        | `start.datesUntil(end.plusDays(1))` (a `Stream`)            |
| Date to `Instant`            | `date.atStartOfDay(ZoneOffset.UTC).toInstant()`             |

## Build

Java 25 and Maven (`sdk env` reads `.sdkmanrc`).

```bash
mvn -B verify
```

## License

MIT, see `LICENSE`.
