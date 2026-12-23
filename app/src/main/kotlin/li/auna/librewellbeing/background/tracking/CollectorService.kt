package li.auna.librewellbeing.background.tracking

import android.annotation.SuppressLint
import android.app.ForegroundServiceStartNotAllowedException
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import li.auna.librewellbeing.background.Notifications
import li.auna.librewellbeing.data.android.DeviceAccess
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.domain.tracking.RuleChange
import org.koin.android.ext.android.inject

class CollectorService : Service() {
    private val collector: UsageCollector by inject()
    private val tracking: TrackingRepository by inject()
    private val access: DeviceAccess by inject()
    private val notifications: Notifications by inject()
    private val status: CollectorStatus by inject()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        status.isRunning.value = true
        scope.launch { screenStates().collectLatest(::collectWhile) }
        scope.launch { observeCalls() }
        scope.launch { stopWhenPaused() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        enterForeground()
        if (intent?.action == ACTION_PAUSE) scope.launch { tracking.setEnabled(false) }
        return START_STICKY
    }

    override fun onDestroy() {
        status.isRunning.value = false
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    /** Android restarts a killed service from the background, where this may be forbidden. */
    private fun enterForeground() {
        val type =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            else ServiceInfo.FOREGROUND_SERVICE_TYPE_MANIFEST
        try {
            ServiceCompat.startForeground(
                this,
                Notifications.COLLECTION_ID,
                notifications.collection(pauseAction()),
                type,
            )
        } catch (_: ForegroundServiceStartNotAllowedException) {
            stopSelf()
        }
    }

    private fun pauseAction(): PendingIntent =
        PendingIntent.getService(
            this,
            0,
            intent(this).setAction(ACTION_PAUSE),
            PendingIntent.FLAG_IMMUTABLE,
        )

    private suspend fun collectWhile(screenOn: Boolean) {
        if (!screenOn) {
            delay(SETTLE_DELAY)
            collector.collect()
        }
        while (screenOn) {
            collector.collect()
            delay(POLL_INTERVAL)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun observeCalls() =
        combine(tracking.rules, access.permissions) { rules, permissions ->
                rules.pauseDuringCalls && permissions.phoneState
            }
            .distinctUntilChanged()
            .collectLatest { observes ->
                if (observes)
                    callStates().collect { call ->
                        collector.changeRule(
                            if (call.inCall) RuleChange.CALL_STARTED else RuleChange.CALL_ENDED,
                            at = call.at,
                        )
                    }
            }

    private suspend fun stopWhenPaused() {
        tracking.rules.first { !it.enabled }
        stopSelf()
    }

    companion object {
        private const val ACTION_PAUSE = "li.auna.librewellbeing.PAUSE"
        private val POLL_INTERVAL = 15.seconds

        /** Android reports the last activities a moment after the screen went dark. */
        private val SETTLE_DELAY = 2.seconds

        fun intent(context: Context) = Intent(context, CollectorService::class.java)
    }
}
