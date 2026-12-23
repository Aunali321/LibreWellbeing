package li.auna.librewellbeing.ui.statistics

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import java.time.format.TextStyle
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.domain.model.WeekReport
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.components.chart.Bar
import li.auna.librewellbeing.ui.components.chart.PickableChart
import li.auna.librewellbeing.ui.components.chart.bar
import li.auna.librewellbeing.ui.components.chart.usageBar
import li.auna.librewellbeing.ui.components.ribbon.RibbonPanel
import li.auna.librewellbeing.ui.format.LocalFormats

private const val LABEL_STEP = 6
private const val LARGE_TEXT = 1.5f

@Composable
internal fun dayBars(report: WeekReport, metric: Metric): List<Bar> {
    val formats = LocalFormats.current
    val resources = LocalResources.current
    val largeText = LocalDensity.current.fontScale > LARGE_TEXT
    val nameStyle = if (largeText) TextStyle.NARROW else TextStyle.SHORT
    return remember(report, metric, formats, resources, nameStyle) {
        report.days.map { day ->
            resources.bar(
                name = formats.date(day.period.firstDay),
                label = formats.weekday(day.period.firstDay, nameStyle),
                value = day.amount(metric).takeIf { day.isKnown() },
                text = { formats.amount(it, metric) },
                spoken = { formats.spokenAmount(it, metric) },
            )
        }
    }
}

private fun UsageReport.isKnown() = elapsed.duration > 0 && coverage.fraction > 0f

@Composable
internal fun RhythmPanel(week: UsageReport, edges: GroupEdges) {
    val entries = remember(week) { week.timeline.flatMap { it.entries } }
    GroupPanel(edges, color = MaterialTheme.colorScheme.primaryContainer) {
        RibbonPanel(week.period, week.zone, week.elapsed, entries, week.coverage.gaps) {
            Text(stringResource(R.string.rhythm), style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
internal fun AverageDayChart(hourlyAverage: List<Long>) {
    val formats = LocalFormats.current
    val resources = LocalResources.current
    val bars =
        remember(hourlyAverage, formats, resources) {
            hourlyAverage.mapIndexed { hour, average ->
                resources.usageBar(
                    name = formats.hourRange(hour),
                    label = formats.hour(hour).takeIf { hour % LABEL_STEP == 0 },
                    value = average,
                    formats = formats,
                )
            }
        }
    PickableChart(stringResource(R.string.average_day), bars, PeriodLength.DAY, GroupEdges.Bottom)
}
