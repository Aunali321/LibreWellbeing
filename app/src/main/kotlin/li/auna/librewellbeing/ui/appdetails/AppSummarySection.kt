package li.auna.librewellbeing.ui.appdetails

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import java.text.NumberFormat
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppUsageReport
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.Stat
import li.auna.librewellbeing.ui.components.StatRow
import li.auna.librewellbeing.ui.components.chart.PickableChart
import li.auna.librewellbeing.ui.components.chart.chartTitle
import li.auna.librewellbeing.ui.components.chart.rememberUsageBars
import li.auna.librewellbeing.ui.components.usage.UsageHero
import li.auna.librewellbeing.ui.components.usage.UsageSummary
import li.auna.librewellbeing.ui.format.LocalFormats

internal fun LazyListScope.appSummarySection(report: AppUsageReport) {
    item("hero") { UsageHero(rememberSummary(report), GroupEdges.Top) }
    item("counts") {
        val numbers = remember { NumberFormat.getIntegerInstance() }
        StatRow(
            Stat(stringResource(R.string.app_opens), numbers.format(report.usage.opens)),
            Stat(
                stringResource(R.string.longest_session),
                LocalFormats.current.duration(report.usage.longestSession),
            ),
        )
    }
    item("chart") { UsageChart(report) }
}

@Composable
private fun rememberSummary(report: AppUsageReport) =
    remember(report) {
        UsageSummary(
            period = report.period,
            zone = report.zone,
            elapsed = report.elapsed,
            total = report.usage.screenTime,
            previousTotal = report.usage.previousScreenTime,
            entries = report.sessions,
            coverage = report.coverage,
        )
    }

@Composable
private fun UsageChart(report: AppUsageReport) {
    val bars =
        rememberUsageBars(
            buckets = report.buckets,
            length = report.period.length,
            elapsed = report.elapsed,
            gaps = report.coverage.gaps,
            zone = report.zone,
        )
    PickableChart(
        title = chartTitle(report.period.length),
        bars = bars,
        length = report.period.length,
        edges = GroupEdges.Bottom,
    )
}
