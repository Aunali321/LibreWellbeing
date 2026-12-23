package li.auna.librewellbeing.ui

import li.auna.librewellbeing.ui.app.AppViewModel
import li.auna.librewellbeing.ui.appdetails.AppDetailsViewModel
import li.auna.librewellbeing.ui.components.AppIcons
import li.auna.librewellbeing.ui.exclusions.ExclusionsViewModel
import li.auna.librewellbeing.ui.export.ExportViewModel
import li.auna.librewellbeing.ui.settings.SettingsViewModel
import li.auna.librewellbeing.ui.statistics.StatisticsViewModel
import li.auna.librewellbeing.ui.timeline.TimelineViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule = module {
    singleOf(::AppIcons)
    viewModelOf(::AppViewModel)
    viewModelOf(::TimelineViewModel)
    viewModelOf(::StatisticsViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::AppDetailsViewModel)
    viewModelOf(::ExclusionsViewModel)
    viewModelOf(::ExportViewModel)
}
