package li.auna.librewellbeing.data.di

import android.app.usage.UsageStatsManager
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import li.auna.librewellbeing.data.android.DeviceAccess
import li.auna.librewellbeing.data.android.DeviceClock
import li.auna.librewellbeing.data.android.PackageAppCatalog
import li.auna.librewellbeing.data.android.UsageEventSource
import li.auna.librewellbeing.data.database.UsageDatabase
import li.auna.librewellbeing.data.export.DocumentExporter
import li.auna.librewellbeing.data.preferences.DataStorePreferences
import li.auna.librewellbeing.data.preferences.settingsStore
import li.auna.librewellbeing.data.repository.CollectedHistoryRepository
import li.auna.librewellbeing.data.repository.RecapLog
import li.auna.librewellbeing.data.repository.RoomTrackingRepository
import li.auna.librewellbeing.data.repository.RoomUsageReports
import li.auna.librewellbeing.data.repository.UsageSliceReader
import li.auna.librewellbeing.data.tracking.HistoryStore
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.data.tracking.UsageReplayer
import li.auna.librewellbeing.domain.repository.AppCatalog
import li.auna.librewellbeing.domain.repository.HistoryExporter
import li.auna.librewellbeing.domain.repository.HistoryRepository
import li.auna.librewellbeing.domain.repository.PreferencesRepository
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.domain.repository.UsageReports
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dataModule = module {
    single { androidContext().packageManager }
    single { androidContext().contentResolver }
    single { androidContext().settingsStore }
    single { androidContext().getSystemService(UsageStatsManager::class.java) }
    single {
        Room.databaseBuilder(androidContext(), UsageDatabase::class.java, "usage.db")
            .setDriver(BundledSQLiteDriver())
            .build()
    }

    singleOf(::DeviceAccess)
    singleOf(::DeviceClock)
    singleOf(::UsageEventSource)
    singleOf(::UsageReplayer)
    singleOf(::HistoryStore)
    singleOf(::UsageCollector)
    singleOf(::UsageSliceReader)
    singleOf(::RecapLog)

    singleOf(::PackageAppCatalog) { bind<AppCatalog>() }
    singleOf(::DataStorePreferences) { bind<PreferencesRepository>() }
    singleOf(::RoomTrackingRepository) { bind<TrackingRepository>() }
    singleOf(::CollectedHistoryRepository) { bind<HistoryRepository>() }
    singleOf(::RoomUsageReports) { bind<UsageReports>() }
    singleOf(::DocumentExporter) { bind<HistoryExporter>() }
}
