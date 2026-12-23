package li.auna.librewellbeing.ui.app

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.combine
import li.auna.librewellbeing.domain.model.AppPreferences
import li.auna.librewellbeing.domain.model.CollectionState
import li.auna.librewellbeing.domain.model.CollectionStatus
import li.auna.librewellbeing.domain.repository.CollectionController
import li.auna.librewellbeing.domain.repository.PreferencesRepository
import li.auna.librewellbeing.ui.state.stateIn

data class AppState(
    val preferences: AppPreferences,
    val accessMissing: Boolean,
    val firstRun: Boolean,
)

class AppViewModel(preferences: PreferencesRepository, collection: CollectionController) :
    ViewModel() {
    val state =
        combine(preferences.preferences, collection.status, ::appState)
            .stateIn<AppState?>(this, null)
}

private fun appState(preferences: AppPreferences, status: CollectionStatus): AppState {
    val accessMissing = status.state == CollectionState.USAGE_ACCESS_MISSING
    return AppState(
        preferences = preferences,
        accessMissing = accessMissing,
        firstRun = accessMissing && status.lastCollected == null,
    )
}
