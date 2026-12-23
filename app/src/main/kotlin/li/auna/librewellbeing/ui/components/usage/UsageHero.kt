package li.auna.librewellbeing.ui.components.usage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.Coverage
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.TimeRange
import li.auna.librewellbeing.domain.model.TimelineEntry
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.components.HeroDuration
import li.auna.librewellbeing.ui.components.HeroText
import li.auna.librewellbeing.ui.components.comparisonText
import li.auna.librewellbeing.ui.components.ribbon.RibbonPanel

data class UsageSummary(
    val period: ReportPeriod,
    val zone: ZoneId,
    val elapsed: TimeRange,
    val total: Long,
    val previousTotal: Long?,
    val entries: List<TimelineEntry>,
    val coverage: Coverage,
)

@Composable
fun UsageHero(
    summary: UsageSummary,
    edges: GroupEdges,
    onShowSession: ((TimelineEntry) -> Unit)? = null,
) {
    GroupPanel(edges, color = MaterialTheme.colorScheme.primaryContainer) {
        Text(stringResource(R.string.screen_time), style = MaterialTheme.typography.labelLarge)
        if (summary.coverage.fraction > 0f) HeroDuration(summary.total)
        else HeroText(AnnotatedString(stringResource(R.string.no_data)))
        RibbonPanel(
            period = summary.period,
            zone = summary.zone,
            elapsed = summary.elapsed,
            entries = summary.entries,
            gaps = summary.coverage.gaps,
            onShow = onShowSession,
        ) {
            HeroCaption(summary)
        }
    }
}

@Composable
private fun HeroCaption(summary: UsageSummary) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        summary.previousTotal?.let { previous ->
            Text(
                comparisonText(
                    current = summary.total,
                    previous = previous,
                    length = summary.period.length,
                    partial = summary.elapsed.end < summary.period.range(summary.zone).end,
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        if (!summary.coverage.complete) CoverageLine(summary.coverage, summary.zone)
    }
}
