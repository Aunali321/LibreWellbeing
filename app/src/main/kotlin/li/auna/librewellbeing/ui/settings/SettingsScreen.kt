package li.auna.librewellbeing.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.RecapSchedule
import li.auna.librewellbeing.domain.model.ThemeMode
import li.auna.librewellbeing.ui.components.GroupedList
import li.auna.librewellbeing.ui.components.RootPage
import li.auna.librewellbeing.ui.components.SectionHeader
import li.auna.librewellbeing.ui.theme.Dimens
import org.koin.androidx.compose.koinViewModel

@Composable
fun SettingsRoute(
    onExclusions: () -> Unit,
    onExport: () -> Unit,
    onPrivacy: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onExclusions = onExclusions,
        onExport = onExport,
        onPrivacy = onPrivacy,
        onTracking = viewModel::setTracking,
        onPauseDuringCalls = viewModel::setPauseDuringCalls,
        onRecap = viewModel::setRecap,
        onTheme = viewModel::setTheme,
        onDynamicColor = viewModel::setDynamicColor,
        onDeleteHistory = viewModel::deleteHistory,
    )
}

@Composable
fun SettingsScreen(
    state: SettingsState?,
    onExclusions: () -> Unit,
    onExport: () -> Unit,
    onPrivacy: () -> Unit,
    onTracking: (Boolean) -> Unit,
    onPauseDuringCalls: (Boolean) -> Unit,
    onRecap: (RecapSchedule) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onDynamicColor: (Boolean) -> Unit,
    onDeleteHistory: () -> Unit,
) {
    RootPage(stringResource(R.string.settings)) { padding ->
        if (state == null) return@RootPage
        GroupedList(contentPadding = padding) {
            item("tracking") {
                SettingsGroup {
                    StatusPanel(state.status, state.rules, onTracking)
                    TrackingItems(
                        rules = state.rules,
                        permissions = state.permissions,
                        onPauseDuringCalls = onPauseDuringCalls,
                        onOpenExclusions = onExclusions,
                    )
                }
            }
            item("recap") {
                SettingsGroup(stringResource(R.string.daily_recap)) {
                    RecapItems(state.preferences.recap, state.permissions, onRecap)
                }
            }
            item("appearance") {
                SettingsGroup(stringResource(R.string.appearance)) {
                    AppearanceItems(state.preferences, onTheme, onDynamicColor)
                }
            }
            item("data") {
                SettingsGroup(stringResource(R.string.your_data)) {
                    DataItems(onExport, onPrivacy, onDeleteHistory)
                }
            }
        }
    }
}

@Composable
private fun SettingsGroup(title: String? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.groupGap)) {
        title?.let { SectionHeader(it) }
        content()
    }
}
