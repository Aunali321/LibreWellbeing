package li.auna.librewellbeing.ui.components.period

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.ReportPeriod

fun periodBack(count: Int, length: PeriodLength, today: LocalDate): ReportPeriod {
    val lastDay = today.minusDays(count * length.days)
    return when (length) {
        PeriodLength.DAY -> ReportPeriod.day(lastDay)
        PeriodLength.WEEK -> ReportPeriod.weekEnding(lastDay)
    }
}

fun periodsBack(date: LocalDate, length: PeriodLength, today: LocalDate): Int =
    (ChronoUnit.DAYS.between(date, today) / length.days).toInt()

fun periodContaining(date: LocalDate, length: PeriodLength, today: LocalDate): ReportPeriod =
    periodBack(periodsBack(date, length, today), length, today)
