package li.auna.librewellbeing.ui.components

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

val LocalAppIcons = staticCompositionLocalOf<AppIcons> { error("No AppIcons provided") }

class AppIcons(context: Context) {
    private val packages = context.packageManager
    private val pixels = (ICON_SIZE * context.resources.displayMetrics.density).roundToInt()
    private val icons = LruCache<String, ImageBitmap>(CAPACITY)

    fun cached(packageName: String): ImageBitmap? = icons[packageName]

    suspend fun load(packageName: String): ImageBitmap =
        cached(packageName)
            ?: withContext(Dispatchers.IO) {
                drawable(packageName).toBitmap(pixels, pixels).asImageBitmap().also {
                    it.prepareToDraw()
                    icons.put(packageName, it)
                }
            }

    private fun drawable(packageName: String): Drawable =
        try {
            packages.getApplicationIcon(packageName)
        } catch (_: PackageManager.NameNotFoundException) {
            packages.defaultActivityIcon
        }

    private companion object {
        const val ICON_SIZE = 72f
        const val CAPACITY = 160
    }
}
