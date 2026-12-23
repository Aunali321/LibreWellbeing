package li.auna.librewellbeing.background

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import li.auna.librewellbeing.background.recap.RecapWorker
import li.auna.librewellbeing.background.tracking.CollectionSupervisor
import li.auna.librewellbeing.background.tracking.RecoveryWorker
import li.auna.librewellbeing.data.repository.RecapLog
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.repository.PreferencesRepository
import li.auna.librewellbeing.domain.repository.UsageReports

class DependencyWorkerFactory(
    private val collector: UsageCollector,
    private val supervisor: CollectionSupervisor,
    private val reports: UsageReports,
    private val preferences: PreferencesRepository,
    private val recapLog: RecapLog,
    private val notifications: Notifications,
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? =
        when (workerClassName) {
            RecoveryWorker::class.java.name ->
                RecoveryWorker(appContext, workerParameters, collector, supervisor)
            RecapWorker::class.java.name ->
                RecapWorker(
                    appContext,
                    workerParameters,
                    collector,
                    reports,
                    preferences,
                    recapLog,
                    notifications,
                )
            else -> null
        }
}
