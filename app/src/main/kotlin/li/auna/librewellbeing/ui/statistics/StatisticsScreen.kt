package li.auna.librewellbeing.ui.statistics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.model.WeekReport
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.Message
import li.auna.librewellbeing.ui.components.SectionHeader
import li.auna.librewellbeing.ui.components.TwoPartList
import li.auna.librewellbeing.ui.components.period.PeriodPagesLayout
import li.auna.librewellbeing.ui.state.PeriodPages
import org.koin.androidx.compose.koinViewModel

@Composable
fun StatisticsRoute(
    onOpenApp: (packageName: String, period: ReportPeriod) -> Unit,
    viewModel: StatisticsViewModel = koinViewModel(),
) {
    val pages by viewModel.state.collectAsStateWithLifecycle()
    StatisticsScreen(pages, viewModel::show, onOpenApp, viewModel::retry)
}

@Composable
fun StatisticsScreen(
    pages: PeriodPages<WeekReport>,
    onDate: (LocalDate) -> Unit,
    onOpenApp: (packageName: String, period: ReportPeriod) -> Unit,
    onRetry: () -> Unit,
) {
    var metric by rememberSaveable { mutableStateOf(Metric.USAGE) }
    PeriodPagesLayout(pages, onDate, onRetry) { report ->
        if (report.total.apps.isEmpty()) NoStatistics()
        else StatisticsPage(report, metric, onMetric = { metric = it }, onOpenApp)
    }
}

@Composable
private fun StatisticsPage(
    report: WeekReport,
    metric: Metric,
    onMetric: (Metric) -> Unit,
    onOpenApp: (packageName: String, period: ReportPeriod) -> Unit,
) {
    var pickedDay by rememberSaveable { mutableStateOf<Int?>(null) }
    var allApps by rememberSaveable { mutableStateOf(false) }
    val shown = pickedDay?.let(report.days::get) ?: report.total
    val hasAverageDay = report.hourlyAverage.any { it > 0 }
    TwoPartList(
        main = {
            item("overview") {
                OverviewPanel(
                    report = report,
                    metric = metric,
                    pickedDay = pickedDay,
                    onMetric = onMetric,
                    onDay = { pickedDay = it.takeIf { day -> day != pickedDay } },
                )
            }
            rankingSection(shown, metric, allApps, onShowAll = { allApps = true }) {
                onOpenApp(it, shown.period)
            }
        },
        side = {
            item("patterns") { SectionHeader(stringResource(R.string.patterns)) }
            item("rhythm") {
                RhythmPanel(report.total, if (hasAverageDay) GroupEdges.Top else GroupEdges.Single)
            }
            if (hasAverageDay) item("hours") { AverageDayChart(report.hourlyAverage) }
            insightsSection(report.insights, report.total.zone)
        },
    )
}

@Composable
private fun NoStatistics() {
    Message(
        icon = R.drawable.ic_statistics,
        title = stringResource(R.string.no_statistics),
        text = stringResource(R.string.no_statistics_text),
    )
}
