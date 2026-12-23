package li.auna.librewellbeing.ui.system

import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

@Composable
fun ReturnWhenUsageAccessGranted() {
    val activity = checkNotNull(LocalActivity.current)
    DisposableEffect(activity) {
        val appOps = activity.getSystemService(AppOpsManager::class.java)
        val listener = AppOpsManager.OnOpChangedListener { _, _ ->
            if (appOps.allowsUsageAccess(activity)) activity.returnToFront()
        }
        appOps.startWatchingMode(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            activity.packageName,
            listener,
        )
        onDispose { appOps.stopWatchingMode(listener) }
    }
}

private fun AppOpsManager.allowsUsageAccess(context: Context): Boolean =
    checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName) ==
        AppOpsManager.MODE_ALLOWED

private fun Activity.returnToFront() =
    startActivity(
        Intent(this, javaClass)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    )
