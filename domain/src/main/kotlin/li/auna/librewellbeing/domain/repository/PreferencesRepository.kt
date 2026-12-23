package li.auna.librewellbeing.domain.repository

import kotlinx.coroutines.flow.Flow
import li.auna.librewellbeing.domain.model.AppPreferences
import li.auna.librewellbeing.domain.model.RecapSchedule
import li.auna.librewellbeing.domain.model.ThemeMode

interface PreferencesRepository {
    val preferences: Flow<AppPreferences>

    suspend fun setTheme(theme: ThemeMode)

    suspend fun setDynamicColor(enabled: Boolean)

    suspend fun setRecap(recap: RecapSchedule)
}
