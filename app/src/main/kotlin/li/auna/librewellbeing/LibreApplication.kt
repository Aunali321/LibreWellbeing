package li.auna.librewellbeing

import android.app.Application
import androidx.work.Configuration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import li.auna.librewellbeing.background.DependencyWorkerFactory
import li.auna.librewellbeing.background.Notifications
import li.auna.librewellbeing.background.backgroundModule
import li.auna.librewellbeing.background.recap.RecapScheduler
import li.auna.librewellbeing.background.tracking.CollectionSupervisor
import li.auna.librewellbeing.data.di.dataModule
import li.auna.librewellbeing.domain.di.domainModule
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.ui.uiModule
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LibreApplication : Application(), Configuration.Provider {
    private val workers: DependencyWorkerFactory by inject()
    private val notifications: Notifications by inject()
    private val recaps: RecapScheduler by inject()
    private val supervisor: CollectionSupervisor by inject()
    private val tracking: TrackingRepository by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workers).build()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LibreApplication)
            modules(domainModule, dataModule, backgroundModule, uiModule)
        }
        notifications.createChannels()
        scope.launch { recaps.followSettings() }
        scope.launch {
            tracking.rules
                .distinctUntilChangedBy { it.enabled }
                .collect { supervisor.ensureRunning() }
        }
    }
}
