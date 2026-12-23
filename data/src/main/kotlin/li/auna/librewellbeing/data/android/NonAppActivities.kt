package li.auna.librewellbeing.data.android

import android.content.Intent
import android.content.pm.PackageManager

class NonAppActivities(private val packages: PackageManager) {
    private val homes =
        packages.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME),
            PackageManager.ResolveInfoFlags.of(0),
        )

    /** The boot screen of Settings also answers the home intent, at a negative priority. */
    private val launchers =
        homes.filter { it.priority >= 0 }.map { it.activityInfo.packageName }.toSet()

    private val homeActivities = homes.map { it.activityInfo.name }.toSet()

    fun contains(packageName: String, activity: String) =
        packageName == SYSTEM_UI || packageName in launchers || activity in homeActivities

    private companion object {
        const val SYSTEM_UI = "com.android.systemui"
    }
}
