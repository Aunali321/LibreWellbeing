package li.auna.librewellbeing.ui.state

import androidx.lifecycle.SavedStateHandle
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.runningFold
import kotlinx.coroutines.flow.update
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.ui.components.period.periodContaining

data class PeriodPages<T>(
    val today: LocalDate,
    val period: ReportPeriod,
    val reports: Map<ReportPeriod, LoadState<T>> = emptyMap(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class PeriodLoader<T>(
    private val length: PeriodLength,
    savedState: SavedStateHandle,
    private val observe: (ReportPeriod) -> Flow<T>,
) {
    private val epochDay = savedState.getMutableStateFlow<Long?>("day", null)
    private val attempts = MutableStateFlow(0)
    private val selection = combine(currentDay(), epochDay, ::select)

    val initial = select(LocalDate.now(), epochDay.value)

    /** The empty start is dropped, so coming back never replaces known reports with nothing. */
    private val reports =
        combine(selection, attempts) { selection, _ -> selection }
            .flatMapLatest(::observeAround)
            .runningFold(initial.reports) { known, update ->
                (known + update).filterKeys { it.isNear(update.keys.single()) }
            }
            .drop(1)

    val pages =
        combine(selection, reports) { selection, reports -> selection.copy(reports = reports) }

    fun show(date: LocalDate) {
        epochDay.value = date.takeIf { it < LocalDate.now() }?.toEpochDay()
    }

    fun retry() = attempts.update { it + 1 }

    private fun select(today: LocalDate, epochDay: Long?): PeriodPages<T> {
        val date = epochDay?.let(LocalDate::ofEpochDay) ?: today
        return PeriodPages(today, periodContaining(date, length, today))
    }

    private fun observeAround(selection: PeriodPages<T>): Flow<Map<ReportPeriod, LoadState<T>>> =
        with(selection.period) { listOf(this, previous, next) }
            .filter { it.firstDay <= selection.today }
            .map { near -> observe(near).asLoadState().map { mapOf(near to it) } }
            .merge()

    private fun ReportPeriod.isNear(other: ReportPeriod): Boolean =
        abs(ChronoUnit.DAYS.between(firstDay, other.firstDay)) <= 2 * length.days
}
