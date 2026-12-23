package li.auna.librewellbeing.background.tracking

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import li.auna.librewellbeing.data.tracking.UsageCollector

class RecoveryWorker(
    context: Context,
    parameters: WorkerParameters,
    private val collector: UsageCollector,
    private val supervisor: CollectionSupervisor,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        collector.collect()
        supervisor.ensureRunning()
        return Result.success()
    }
}
