package li.auna.librewellbeing.ui.timeline

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.UsageReport
import li.auna.librewellbeing.domain.repository.CollectionController
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.domain.repository.UsageReports
import li.auna.librewellbeing.ui.state.PeriodLoader
import li.auna.librewellbeing.ui.state.PeriodPages
import li.auna.librewellbeing.ui.state.stateIn
import li.auna.librewellbeing.ui.system.CollectionProblem
import li.auna.librewellbeing.ui.system.problem

data class TimelineState(
    val pages: PeriodPages<UsageReport>,
    val problem: CollectionProblem? = null,
)

class TimelineViewModel(
    reports: UsageReports,
    private val tracking: TrackingRepository,
    collection: CollectionController,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val loader = PeriodLoader(PeriodLength.DAY, savedState, reports::observe)

    val state =
        combine(loader.pages, collection.status.map { it.problem() }.distinctUntilChanged()) {
                pages,
                problem ->
                TimelineState(pages, problem.takeIf { it != CollectionProblem.RESTRICTED })
            }
            .stateIn(this, TimelineState(loader.initial))

    fun show(date: LocalDate) = loader.show(date)

    fun retry() = loader.retry()

    fun resumeTracking() {
        viewModelScope.launch { tracking.setEnabled(true) }
    }
}
