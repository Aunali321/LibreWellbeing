package li.auna.librewellbeing.background

import android.content.BroadcastReceiver
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Android stops a receiver after ten seconds, so work ends before that. */
private val TIME_LIMIT = 8.seconds

fun BroadcastReceiver.launchWork(work: suspend () -> Unit) {
    val pending = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
        try {
            withTimeoutOrNull(TIME_LIMIT) { work() }
        } finally {
            pending.finish()
        }
    }
}
