package li.auna.librewellbeing.background.recap

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.LocalDate
import li.auna.librewellbeing.background.launchWork
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class RecapReceiver : BroadcastReceiver(), KoinComponent {
    private val scheduler: RecapScheduler by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val day = intent.getStringExtra(EXTRA_DAY)
        if (day != null)
            WorkManager.getInstance(context)
                .enqueueUniqueWork(
                    "recap:$day",
                    ExistingWorkPolicy.KEEP,
                    OneTimeWorkRequestBuilder<RecapWorker>()
                        .setInputData(RecapWorker.input(LocalDate.parse(day)))
                        .build(),
                )
        launchWork { scheduler.schedule() }
    }

    companion object {
        private const val EXTRA_DAY = "day"

        fun intent(context: Context, day: LocalDate): Intent =
            Intent(context, RecapReceiver::class.java).putExtra(EXTRA_DAY, day.toString())
    }
}
