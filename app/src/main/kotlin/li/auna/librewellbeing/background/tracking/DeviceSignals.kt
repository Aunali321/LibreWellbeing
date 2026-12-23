package li.auna.librewellbeing.background.tracking

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.annotation.RequiresPermission
import androidx.core.content.ContextCompat
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChangedBy

fun Context.screenStates(): Flow<Boolean> = callbackFlow {
    val receiver =
        object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(intent.action == Intent.ACTION_SCREEN_ON)
            }
        }
    val filter = IntentFilter(Intent.ACTION_SCREEN_ON).apply { addAction(Intent.ACTION_SCREEN_OFF) }
    ContextCompat.registerReceiver(
        this@screenStates,
        receiver,
        filter,
        ContextCompat.RECEIVER_NOT_EXPORTED,
    )
    trySend(getSystemService(PowerManager::class.java).isInteractive)
    awaitClose { unregisterReceiver(receiver) }
}

data class CallState(val inCall: Boolean, val at: Long)

@RequiresPermission(Manifest.permission.READ_PHONE_STATE)
fun Context.callStates(): Flow<CallState> =
    callbackFlow {
            val telephony = getSystemService(TelephonyManager::class.java)
            val callback =
                object : TelephonyCallback(), TelephonyCallback.CallStateListener {
                    override fun onCallStateChanged(state: Int) {
                        val inCall = state != TelephonyManager.CALL_STATE_IDLE
                        trySend(CallState(inCall, System.currentTimeMillis()))
                    }
                }
            telephony.registerTelephonyCallback(mainExecutor, callback)
            awaitClose { telephony.unregisterTelephonyCallback(callback) }
        }
        .buffer(Channel.UNLIMITED)
        .distinctUntilChangedBy { it.inCall }
