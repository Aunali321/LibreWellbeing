package li.auna.librewellbeing.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import li.auna.librewellbeing.domain.model.AppPreferences
import li.auna.librewellbeing.domain.model.CollectionStatus
import li.auna.librewellbeing.domain.model.DevicePermissions
import li.auna.librewellbeing.domain.model.RecapSchedule
import li.auna.librewellbeing.domain.model.ThemeMode
import li.auna.librewellbeing.domain.model.TrackingRules
import li.auna.librewellbeing.domain.repository.CollectionController
import li.auna.librewellbeing.domain.repository.HistoryRepository
import li.auna.librewellbeing.domain.repository.PreferencesRepository
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.ui.state.stateIn

data class SettingsState(
    val rules: TrackingRules,
    val preferences: AppPreferences,
    val status: CollectionStatus,
    val permissions: DevicePermissions,
)

class SettingsViewModel(
    private val tracking: TrackingRepository,
    private val preferences: PreferencesRepository,
    private val history: HistoryRepository,
    collection: CollectionController,
) : ViewModel() {
    val state =
        combine(
                tracking.rules,
                preferences.preferences,
                collection.status,
                collection.permissions,
                ::SettingsState,
            )
            .stateIn<SettingsState?>(this, null)

    fun setTracking(enabled: Boolean) = launch { tracking.setEnabled(enabled) }

    fun setPauseDuringCalls(pause: Boolean) = launch { tracking.setPauseDuringCalls(pause) }

    fun setRecap(recap: RecapSchedule) = launch { preferences.setRecap(recap) }

    fun setTheme(theme: ThemeMode) = launch { preferences.setTheme(theme) }

    fun setDynamicColor(enabled: Boolean) = launch { preferences.setDynamicColor(enabled) }

    fun deleteHistory() = launch { history.deleteAll() }

    private fun launch(change: suspend () -> Unit) {
        viewModelScope.launch { change() }
    }
}
