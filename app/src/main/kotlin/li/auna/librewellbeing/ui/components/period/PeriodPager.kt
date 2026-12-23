package li.auna.librewellbeing.ui.components.period

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import java.time.LocalDate
import kotlinx.coroutines.flow.drop
import li.auna.librewellbeing.domain.model.ReportPeriod

private const val PAGES = 2_000

@Composable
internal fun PeriodPager(
    period: ReportPeriod,
    today: LocalDate,
    onShown: (ReportPeriod) -> Unit,
    onSettled: (ReportPeriod) -> Unit,
    page: @Composable (ReportPeriod) -> Unit,
) {
    fun periodAt(page: Int) = periodBack(PAGES - 1 - page, period.length, today)

    val requested = PAGES - 1 - periodsBack(period.lastDay, period.length, today)
    val pager = rememberPagerState(initialPage = requested) { PAGES }
    val currentOnShown by rememberUpdatedState(onShown)
    val currentOnSettled by rememberUpdatedState(onSettled)

    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.drop(1).collect { currentOnShown(periodAt(it)) }
    }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.drop(1).collect { currentOnSettled(periodAt(it)) }
    }
    LaunchedEffect(requested) { if (requested != pager.settledPage) pager.scrollToPage(requested) }
    HorizontalPager(pager, Modifier.fillMaxSize(), key = { it }) { page(periodAt(it)) }
}
