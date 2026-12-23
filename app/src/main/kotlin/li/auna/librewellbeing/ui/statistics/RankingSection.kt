package li.auna.librewellbeing.ui.statistics

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppUsage
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.ui.components.SectionHeader
import li.auna.librewellbeing.ui.components.foldedGroup
import li.auna.librewellbeing.ui.format.LocalFormats

private const val SHORT_LIST = 8

internal fun LazyListScope.rankingSection(
    report: UsageReport,
    metric: Metric,
    all: Boolean,
    onShowAll: () -> Unit,
    onOpenApp: (packageName: String) -> Unit,
) {
    val ranking = report.apps.ranked(metric)
    if (ranking.isEmpty()) return
    val highest = checkNotNull(ranking.first().amount(metric))
    item("apps") {
        SectionHeader(
            when (report.period.length) {
                PeriodLength.DAY ->
                    stringResource(
                        R.string.apps_on,
                        LocalFormats.current.date(report.period.firstDay),
                    )
                PeriodLength.WEEK -> stringResource(R.string.apps)
            }
        )
    }
    foldedGroup(
        items = ranking,
        key = { it.app.packageName },
        short = SHORT_LIST,
        unfolded = all,
        unfoldText = { pluralStringResource(R.plurals.all_apps, ranking.size, ranking.size) },
        onUnfold = onShowAll,
    ) { usage, edges ->
        AppRow(usage, metric, highest, edges, onClick = { onOpenApp(usage.app.packageName) })
    }
}

private fun List<AppUsage>.ranked(metric: Metric): List<AppUsage> =
    filter { (it.amount(metric) ?: 0) > 0 }.sortedByDescending { it.amount(metric) }
