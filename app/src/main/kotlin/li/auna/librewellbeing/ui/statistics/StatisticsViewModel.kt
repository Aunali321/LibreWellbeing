package li.auna.librewellbeing.ui.statistics

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import java.time.LocalDate
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.repository.UsageReports
import li.auna.librewellbeing.ui.state.PeriodLoader
import li.auna.librewellbeing.ui.state.stateIn

class StatisticsViewModel(reports: UsageReports, savedState: SavedStateHandle) : ViewModel() {
    private val loader = PeriodLoader(PeriodLength.WEEK, savedState, reports::observeWeek)

    val state = loader.pages.stateIn(this, loader.initial)

    fun show(date: LocalDate) = loader.show(date)

    fun retry() = loader.retry()
}
