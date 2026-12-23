package li.auna.librewellbeing.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import li.auna.librewellbeing.domain.model.AppPreferences
import li.auna.librewellbeing.domain.model.RecapSchedule
import li.auna.librewellbeing.domain.model.ThemeMode
import li.auna.librewellbeing.domain.repository.PreferencesRepository

val Context.settingsStore by preferencesDataStore("settings")

class DataStorePreferences(private val store: DataStore<Preferences>) : PreferencesRepository {
    override val preferences: Flow<AppPreferences> =
        store.data.map { stored ->
            val defaults = AppPreferences()
            AppPreferences(
                theme = ThemeMode.entries.find { it.name == stored[THEME] } ?: defaults.theme,
                dynamicColor = stored[DYNAMIC_COLOR] ?: defaults.dynamicColor,
                recap =
                    RecapSchedule(
                        enabled = stored[RECAP_ENABLED] ?: defaults.recap.enabled,
                        time =
                            LocalTime.of(
                                stored[RECAP_HOUR] ?: defaults.recap.time.hour,
                                stored[RECAP_MINUTE] ?: defaults.recap.time.minute,
                            ),
                    ),
            )
        }

    override suspend fun setTheme(theme: ThemeMode) {
        store.edit { it[THEME] = theme.name }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        store.edit { it[DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setRecap(recap: RecapSchedule) {
        store.edit {
            it[RECAP_ENABLED] = recap.enabled
            it[RECAP_HOUR] = recap.time.hour
            it[RECAP_MINUTE] = recap.time.minute
        }
    }

    private companion object {
        val THEME = stringPreferencesKey("theme")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val RECAP_ENABLED = booleanPreferencesKey("recap_enabled")
        val RECAP_HOUR = intPreferencesKey("recap_hour")
        val RECAP_MINUTE = intPreferencesKey("recap_minute")
    }
}
