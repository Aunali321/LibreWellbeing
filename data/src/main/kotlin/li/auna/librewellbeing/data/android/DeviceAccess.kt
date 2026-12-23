package li.auna.librewellbeing.data.android

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import android.os.UserManager
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import li.auna.librewellbeing.domain.model.DevicePermissions

class DeviceAccess(private val context: Context) {
    private val appOps = context.getSystemService(AppOpsManager::class.java)
    private val users = context.getSystemService(UserManager::class.java)

    private val mutablePermissions = MutableStateFlow(readPermissions())

    val permissions: StateFlow<DevicePermissions> = mutablePermissions.asStateFlow()

    fun refresh() {
        mutablePermissions.value = readPermissions()
    }

    private fun readPermissions() =
        DevicePermissions(
            usageAccess = hasUsageAccess(),
            notifications = NotificationManagerCompat.from(context).areNotificationsEnabled(),
            phoneState = isGranted(Manifest.permission.READ_PHONE_STATE),
        )

    /** Android answers usage queries only after the first unlock since boot. */
    fun canReadUsage() = hasUsageAccess() && users.isUserUnlocked

    private fun hasUsageAccess() =
        when (
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        ) {
            AppOpsManager.MODE_ALLOWED -> true
            AppOpsManager.MODE_DEFAULT -> isGranted(Manifest.permission.PACKAGE_USAGE_STATS)
            else -> false
        }

    private fun isGranted(permission: String) =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED
}
