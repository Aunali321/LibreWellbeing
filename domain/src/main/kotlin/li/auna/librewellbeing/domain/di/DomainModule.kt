package li.auna.librewellbeing.domain.di

import li.auna.librewellbeing.domain.reporting.ReportCalculator
import li.auna.librewellbeing.domain.reporting.WeekCalculator
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val domainModule = module {
    singleOf(::ReportCalculator)
    singleOf(::WeekCalculator)
}
