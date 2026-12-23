package li.auna.librewellbeing.background.tracking

import android.app.ForegroundServiceStartNotAllowedException
import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first
import li.auna.librewellbeing.data.android.DeviceAccess
import li.auna.librewellbeing.domain.repository.TrackingRepository

class CollectionSupervisor(
    private val context: Context,
    private val tracking: TrackingRepository,
    private val access: DeviceAccess,
    private val status: CollectorStatus,
) {
    suspend fun ensureRunning() {
        scheduleRecovery()
        if (tracking.rules.first().enabled && access.canReadUsage() && !status.isRunning.value)
            startCollector()
    }

    /** From the background Android may refuse. The next recovery run then tries again. */
    private fun startCollector() {
        try {
            context.startForegroundService(CollectorService.intent(context))
        } catch (_: ForegroundServiceStartNotAllowedException) {
            return
        }
    }

    private fun scheduleRecovery() {
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                "usage-recovery",
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<RecoveryWorker>(RECOVERY_MINUTES, TimeUnit.MINUTES)
                    .build(),
            )
    }

    private companion object {
        const val RECOVERY_MINUTES = 30L
    }
}
