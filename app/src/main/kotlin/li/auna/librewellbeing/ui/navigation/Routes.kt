package li.auna.librewellbeing.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.PeriodLength

@Serializable
sealed interface Route : NavKey {
    @Serializable data object Timeline : Route

    @Serializable data object Statistics : Route

    @Serializable data object Settings : Route

    @Serializable
    data class AppDetails(val packageName: String, val lastDay: Long, val length: PeriodLength) :
        Route

    @Serializable data object Exclusions : Route

    @Serializable data object Export : Route

    @Serializable data object Privacy : Route
}

enum class Destination(
    val route: Route,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @DrawableRes val selectedIcon: Int,
) {
    TIMELINE(
        Route.Timeline,
        R.string.timeline,
        R.drawable.ic_timeline,
        R.drawable.ic_timeline_filled,
    ),
    STATISTICS(
        Route.Statistics,
        R.string.statistics,
        R.drawable.ic_statistics,
        R.drawable.ic_statistics_filled,
    ),
    SETTINGS(
        Route.Settings,
        R.string.settings,
        R.drawable.ic_settings,
        R.drawable.ic_settings_filled,
    ),
}
