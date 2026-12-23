package li.auna.librewellbeing.ui.appdetails

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.PeriodLength
import li.auna.librewellbeing.ui.components.DeleteDialog
import li.auna.librewellbeing.ui.components.FailedMessage
import li.auna.librewellbeing.ui.components.Loading
import li.auna.librewellbeing.ui.components.TwoPartList
import li.auna.librewellbeing.ui.components.period.LengthChoice
import li.auna.librewellbeing.ui.components.period.PeriodHeader
import li.auna.librewellbeing.ui.state.LoadState
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AppDetailsRoute(
    packageName: String,
    lastDay: LocalDate,
    length: PeriodLength,
    onBack: () -> Unit,
    viewModel: AppDetailsViewModel = koinViewModel { parametersOf(packageName, lastDay, length) },
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    AppDetailsScreen(
        state = state,
        onBack = onBack,
        onLength = viewModel::select,
        onDate = viewModel::show,
        onExcluded = viewModel::setExcluded,
        onDelete = viewModel::deleteHistory,
        onRetry = viewModel::retry,
    )
}

@Composable
fun AppDetailsScreen(
    state: AppDetailsState,
    onBack: () -> Unit,
    onLength: (PeriodLength) -> Unit,
    onDate: (LocalDate) -> Unit,
    onExcluded: (Boolean) -> Unit,
    onDelete: () -> Unit,
    onRetry: () -> Unit,
) {
    var allSessions by rememberSaveable { mutableStateOf(false) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.statusBarsPadding()) {
            AppHeader(state.app, onBack)
            TwoPartList(
                main = {
                    item("period") {
                        PeriodHeader(
                            state.period,
                            state.today,
                            onDate,
                            Modifier.padding(horizontal = 4.dp),
                        ) {
                            LengthChoice(state.period.length, onLength)
                        }
                    }
                    when (state.report) {
                        LoadState.Loading -> item("loading") { Loading() }
                        LoadState.Failed -> item("failed") { FailedMessage(onRetry) }
                        is LoadState.Loaded -> appSummarySection(state.report.value)
                    }
                },
                side = {
                    if (state.report is LoadState.Loaded)
                        appSessionsSection(
                            state.report.value,
                            allSessions,
                            onShowAll = { allSessions = true },
                        )
                    appControlsSection(state.excluded, onExcluded, onDelete = { deleting = true })
                },
            )
        }
    }
    if (deleting)
        DeleteDialog(
            title = stringResource(R.string.delete_app_title, state.app?.label.orEmpty()),
            text = stringResource(R.string.delete_app_text),
            onDismiss = { deleting = false },
            onDelete = onDelete,
        )
}
