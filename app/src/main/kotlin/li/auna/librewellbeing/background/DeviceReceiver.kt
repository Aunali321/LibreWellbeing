package li.auna.librewellbeing.background

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import li.auna.librewellbeing.background.recap.RecapScheduler
import li.auna.librewellbeing.background.tracking.CollectionSupervisor
import li.auna.librewellbeing.data.tracking.UsageCollector
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DeviceReceiver : BroadcastReceiver(), KoinComponent {
    private val supervisor: CollectionSupervisor by inject()
    private val recaps: RecapScheduler by inject()
    private val collector: UsageCollector by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED) return
        launchWork {
            supervisor.ensureRunning()
            recaps.schedule()
            collector.collect()
        }
    }

    private companion object {
        val HANDLED =
            setOf(
                Intent.ACTION_BOOT_COMPLETED,
                Intent.ACTION_MY_PACKAGE_REPLACED,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED,
            )
    }
}
