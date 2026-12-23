package li.auna.librewellbeing.data.android

import android.content.Intent
import android.content.pm.PackageManager
import java.text.Collator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.repository.AppCatalog

class PackageAppCatalog(private val packages: PackageManager) : AppCatalog {
    override suspend fun installed(): List<AppInfo> =
        withContext(Dispatchers.IO) {
            packages
                .queryIntentActivities(
                    Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),
                    PackageManager.ResolveInfoFlags.of(0),
                )
                .distinctBy { it.activityInfo.packageName }
                .map { info(it.activityInfo.packageName) }
                .sortedWith(compareBy(Collator.getInstance()) { it.label })
        }

    override suspend fun info(packageName: String): AppInfo =
        withContext(Dispatchers.IO) {
            try {
                val info =
                    packages.getApplicationInfo(
                        packageName,
                        PackageManager.ApplicationInfoFlags.of(0),
                    )
                AppInfo(packageName, packages.getApplicationLabel(info).toString())
            } catch (_: PackageManager.NameNotFoundException) {
                AppInfo(packageName, label = packageName, installed = false)
            }
        }
}
