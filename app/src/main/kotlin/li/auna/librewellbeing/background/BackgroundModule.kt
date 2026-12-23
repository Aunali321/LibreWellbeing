package li.auna.librewellbeing.background

import li.auna.librewellbeing.background.recap.RecapScheduler
import li.auna.librewellbeing.background.tracking.BackgroundLimits
import li.auna.librewellbeing.background.tracking.CollectionSupervisor
import li.auna.librewellbeing.background.tracking.CollectorStatus
import li.auna.librewellbeing.background.tracking.DeviceCollectionController
import li.auna.librewellbeing.domain.repository.CollectionController
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val backgroundModule = module {
    singleOf(::Notifications)
    singleOf(::CollectorStatus)
    singleOf(::CollectionSupervisor)
    singleOf(::BackgroundLimits)
    singleOf(::RecapScheduler)
    singleOf(::DependencyWorkerFactory)
    singleOf(::DeviceCollectionController) { bind<CollectionController>() }
}
