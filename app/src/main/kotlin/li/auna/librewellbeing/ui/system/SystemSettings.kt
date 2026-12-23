package li.auna.librewellbeing.ui.system

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri

fun Context.openUsageAccessSettings() =
    startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, "package:$packageName".toUri()))

fun Context.openAppSettings() =
    startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:$packageName".toUri())
    )

fun Context.openBatterySettings() =
    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))

fun Context.openNotificationSettings() =
    startActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
    )

fun Context.fix(problem: CollectionProblem, resume: () -> Unit) =
    when (problem) {
        CollectionProblem.ACCESS_MISSING -> openUsageAccessSettings()
        CollectionProblem.STALLED -> openBatterySettings()
        CollectionProblem.RESTRICTED -> openAppSettings()
        CollectionProblem.PAUSED -> resume()
    }
