package li.auna.librewellbeing.ui.statistics

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.domain.model.WeekReport
import li.auna.librewellbeing.ui.components.ChoiceRow
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.components.HeroText
import li.auna.librewellbeing.ui.components.chart.BarChart
import li.auna.librewellbeing.ui.components.comparisonText
import li.auna.librewellbeing.ui.components.quietUnits
import li.auna.librewellbeing.ui.components.usage.CoverageLine
import li.auna.librewellbeing.ui.format.LocalFormats

@Composable
fun OverviewPanel(
    report: WeekReport,
    metric: Metric,
    pickedDay: Int?,
    onMetric: (Metric) -> Unit,
    onDay: (Int) -> Unit,
) {
    val formats = LocalFormats.current
    val shown = pickedDay?.let(report.days::get) ?: report.total
    GroupPanel(GroupEdges.Single) {
        ChoiceRow(
            options = Metric.entries,
            selected = metric,
            label = { stringResource(it.label) },
            onSelect = onMetric,
            modifier = Modifier.fillMaxWidth(),
            buttonModifier = { Modifier.weight(1f) },
        )
        Text(
            if (pickedDay == null) stringResource(R.string.whole_week)
            else formats.date(shown.period.firstDay),
            Modifier.padding(top = 20.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        val spoken = formats.spokenAmount(shown.amount(metric), metric)
        HeroText(
            quietUnits(formats.amount(shown.amount(metric), metric)),
            Modifier.semantics { contentDescription = spoken },
        )
        Column(Modifier.heightIn(min = 72.dp).padding(bottom = 12.dp)) {
            DailyAverage(report, metric)
            if (metric == Metric.USAGE) Change(shown)
            if (!shown.coverage.complete) CoverageLine(shown.coverage, shown.zone)
        }
        BarChart(dayBars(report, metric), metric.unit, selected = pickedDay, onSelect = onDay)
    }
}

@Composable
private fun DailyAverage(report: WeekReport, metric: Metric) {
    if (report.typicalDays.isEmpty()) return
    val average = report.typicalDays.sumOf { it.amount(metric) } / report.typicalDays.size
    Text(
        stringResource(R.string.a_day, LocalFormats.current.amount(average, metric)),
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun Change(report: UsageReport) {
    val previous = report.previousScreenTime ?: return
    Text(
        comparisonText(
            current = report.screenTime,
            previous = previous,
            length = report.period.length,
            partial = report.elapsed.end < report.period.range(report.zone).end,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
    )
}
