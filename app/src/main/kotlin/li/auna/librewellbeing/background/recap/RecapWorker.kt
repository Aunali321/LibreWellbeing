package li.auna.librewellbeing.background.recap

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import li.auna.librewellbeing.background.Notifications
import li.auna.librewellbeing.data.repository.RecapLog
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.model.ReportPeriod
import li.auna.librewellbeing.domain.repository.PreferencesRepository
import li.auna.librewellbeing.domain.repository.UsageReports

class RecapWorker(
    context: Context,
    parameters: WorkerParameters,
    private val collector: UsageCollector,
    private val reports: UsageReports,
    private val preferences: PreferencesRepository,
    private val log: RecapLog,
    private val notifications: Notifications,
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val day = LocalDate.parse(checkNotNull(inputData.getString(KEY_DAY)))
        if (isWanted(day)) deliver(day)
        return Result.success()
    }

    private suspend fun isWanted(day: LocalDate) =
        preferences.preferences.first().recap.enabled &&
            notifications.canShowRecap() &&
            !log.isDelivered(day)

    private suspend fun deliver(day: LocalDate) {
        collector.collect()
        val report = reports.observe(ReportPeriod.day(day)).first()
        if (report.coverage.fraction == 0f) return
        val text = RecapText(applicationContext.resources, report)
        notifications.showRecap(text.title(LocalDate.now()), text.body())
        log.recordDelivery(day)
    }

    companion object {
        private const val KEY_DAY = "day"

        fun input(day: LocalDate) = workDataOf(KEY_DAY to day.toString())
    }
}
