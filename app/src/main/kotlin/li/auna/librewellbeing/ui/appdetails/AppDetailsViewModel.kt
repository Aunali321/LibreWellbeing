package li.auna.librewellbeing.ui.appdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.model.AppUsageReport
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.repository.AppCatalog
import li.auna.librewellbeing.domain.repository.HistoryRepository
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.domain.repository.UsageReports
import li.auna.librewellbeing.ui.components.period.periodContaining
import li.auna.librewellbeing.ui.state.LoadState
import li.auna.librewellbeing.ui.state.asLoadState
import li.auna.librewellbeing.ui.state.currentDay
import li.auna.librewellbeing.ui.state.stateIn

data class AppDetailsState(
    val today: LocalDate,
    val period: ReportPeriod,
    val app: AppInfo? = null,
    val excluded: Boolean = false,
    val report: LoadState<AppUsageReport> = LoadState.Loading,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AppDetailsViewModel(
    private val packageName: String,
    lastDay: LocalDate,
    length: PeriodLength,
    private val reports: UsageReports,
    private val tracking: TrackingRepository,
    private val history: HistoryRepository,
    catalog: AppCatalog,
) : ViewModel() {
    private data class Request(val date: LocalDate, val length: PeriodLength, val attempt: Int = 0)

    private val request = MutableStateFlow(Request(lastDay, length))

    private val page =
        combine(currentDay(), request) { today, request -> page(today, request) }
            .flatMapLatest { page ->
                reports.observeApp(packageName, page.period).asLoadState().map {
                    page.copy(report = it)
                }
            }

    val state =
        combine(
                page,
                flow { emit(catalog.info(packageName)) },
                tracking.rules.map { packageName in it.excludedPackages },
            ) { page, app, excluded ->
                page.copy(app = app, excluded = excluded)
            }
            .stateIn(this, page(LocalDate.now(), request.value))

    fun select(length: PeriodLength) = request.update { it.copy(length = length) }

    fun show(date: LocalDate) = request.update { it.copy(date = date) }

    fun retry() = request.update { it.copy(attempt = it.attempt + 1) }

    fun setExcluded(excluded: Boolean) {
        viewModelScope.launch { tracking.setExcluded(packageName, excluded) }
    }

    fun deleteHistory() {
        viewModelScope.launch { history.deleteApp(packageName) }
    }

    private fun page(today: LocalDate, request: Request) =
        AppDetailsState(today, periodContaining(request.date, request.length, today))
}
