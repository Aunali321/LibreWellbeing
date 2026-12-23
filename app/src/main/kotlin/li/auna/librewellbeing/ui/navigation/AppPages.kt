package li.auna.librewellbeing.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.metadata
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import java.time.LocalDate
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.ui.appdetails.AppDetailsRoute
import li.auna.librewellbeing.ui.exclusions.ExclusionsRoute
import li.auna.librewellbeing.ui.export.ExportRoute
import li.auna.librewellbeing.ui.privacy.PrivacyScreen
import li.auna.librewellbeing.ui.settings.SettingsRoute
import li.auna.librewellbeing.ui.statistics.StatisticsRoute
import li.auna.librewellbeing.ui.timeline.TimelineRoute

@Composable
fun AppPages(navigator: Navigator, twoPanes: Boolean, modifier: Modifier = Modifier) {
    val pages = remember(navigator) { entryProvider<NavKey> { pages(navigator) } }
    val entries =
        navigator.stacks.mapValues { (_, stack) ->
            rememberDecoratedNavEntries(
                backStack = stack,
                entryDecorators =
                    listOf(
                        rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                        rememberViewModelStoreNavEntryDecorator<NavKey>(),
                    ),
                entryProvider = pages,
            )
        }
    NavDisplay(
        entries = navigator.visible.flatMap(entries::getValue),
        modifier = modifier,
        sceneStrategies = listOf(TwoPaneStrategy(twoPanes)),
        transitionSpec = pageTransition(PageMotion.OPEN),
        popTransitionSpec = pageTransition(PageMotion.CLOSE),
        predictivePopTransitionSpec = { pageTransition<NavKey>(PageMotion.CLOSE)() },
        onBack = navigator::back,
    )
}

private val detail = metadata { put(DetailPane, Unit) }

private fun EntryProviderScope<NavKey>.pages(navigator: Navigator) {
    fun openApp(packageName: String, period: ReportPeriod) =
        navigator.open(Route.AppDetails(packageName, period.lastDay.toEpochDay(), period.length))

    entry<Route.Timeline> { TimelineRoute(::openApp) }
    entry<Route.Statistics> { StatisticsRoute(::openApp) }
    entry<Route.Settings> {
        SettingsRoute(
            onExclusions = { navigator.open(Route.Exclusions) },
            onExport = { navigator.open(Route.Export) },
            onPrivacy = { navigator.open(Route.Privacy) },
        )
    }
    entry<Route.AppDetails>(metadata = detail) { details ->
        AppDetailsRoute(
            packageName = details.packageName,
            lastDay = LocalDate.ofEpochDay(details.lastDay),
            length = details.length,
            onBack = navigator::back,
        )
    }
    entry<Route.Exclusions>(metadata = detail) { ExclusionsRoute(navigator::back) }
    entry<Route.Export>(metadata = detail) { ExportRoute(navigator::back) }
    entry<Route.Privacy>(metadata = detail) { PrivacyScreen(navigator::back) }
}
