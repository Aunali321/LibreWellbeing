package li.auna.librewellbeing.ui.timeline

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.ui.components.period.PeriodPagesLayout
import org.koin.androidx.compose.koinViewModel

@Composable
fun TimelineRoute(
    onOpenApp: (packageName: String, period: ReportPeriod) -> Unit,
    viewModel: TimelineViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    TimelineScreen(
        state = state,
        onDate = viewModel::show,
        onOpenApp = onOpenApp,
        onResume = viewModel::resumeTracking,
        onRetry = viewModel::retry,
    )
}

@Composable
fun TimelineScreen(
    state: TimelineState,
    onDate: (LocalDate) -> Unit,
    onOpenApp: (packageName: String, period: ReportPeriod) -> Unit,
    onResume: () -> Unit,
    onRetry: () -> Unit,
) {
    PeriodPagesLayout(state.pages, onDate, onRetry) { report ->
        val isToday = state.pages.today in report.period
        TimelinePage(
            report = report,
            isToday = isToday,
            problem = state.problem.takeIf { isToday },
            onOpenApp = { onOpenApp(it, report.period) },
            onResume = onResume,
        )
    }
}
