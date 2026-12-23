package li.auna.librewellbeing.ui.components.period

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import java.time.LocalDate
import java.time.format.TextStyle
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
fun periodTitle(period: ReportPeriod, today: LocalDate): String =
    when (period) {
        ReportPeriod.day(today) -> stringResource(R.string.today)
        ReportPeriod.day(today.minusDays(1)) -> stringResource(R.string.yesterday)
        ReportPeriod.weekEnding(today) -> stringResource(R.string.last_seven_days)
        else -> pastTitle(period)
    }

@Composable
private fun pastTitle(period: ReportPeriod): String =
    when (period.length) {
        PeriodLength.DAY -> LocalFormats.current.weekday(period.firstDay, TextStyle.FULL)
        PeriodLength.WEEK -> stringResource(R.string.seven_days)
    }

@Composable
fun periodSubtitle(period: ReportPeriod, today: LocalDate): String {
    val recentDay = period.length == PeriodLength.DAY && period.firstDay >= today.minusDays(1)
    return with(LocalFormats.current) {
        if (recentDay) date(period.firstDay) else dateRange(period.firstDay, period.lastDay)
    }
}
