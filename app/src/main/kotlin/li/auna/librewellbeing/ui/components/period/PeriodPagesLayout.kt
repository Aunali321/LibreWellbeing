package li.auna.librewellbeing.ui.components.period

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import li.auna.librewellbeing.ui.components.LoadContent
import li.auna.librewellbeing.ui.state.LoadState
import li.auna.librewellbeing.ui.state.PeriodPages
import li.auna.librewellbeing.ui.theme.Dimens

@Composable
fun <T> PeriodPagesLayout(
    pages: PeriodPages<T>,
    onDate: (LocalDate) -> Unit,
    onRetry: () -> Unit,
    page: @Composable (T) -> Unit,
) {
    var shown by remember(pages.period) { mutableStateOf(pages.period) }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        PeriodHeader(
            shown,
            pages.today,
            onDate,
            Modifier.padding(horizontal = Dimens.screenPadding + 4.dp),
        )
        key(pages.today) {
            PeriodPager(
                period = pages.period,
                today = pages.today,
                onShown = { shown = it },
                onSettled = { onDate(it.lastDay) },
            ) { period ->
                LoadContent(pages.reports[period] ?: LoadState.Loading, onRetry, page)
            }
        }
    }
}
