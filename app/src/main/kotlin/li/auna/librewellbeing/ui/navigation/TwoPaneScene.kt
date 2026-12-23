package li.auna.librewellbeing.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.contains
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope

object DetailPane : NavMetadataKey<Unit>

data class TwoPaneScene<T : Any>(
    val list: NavEntry<T>,
    val detail: NavEntry<T>,
    override val previousEntries: List<NavEntry<T>>,
) : Scene<T> {
    override val key: Any = list.contentKey
    override val entries = listOf(list, detail)
    override val content: @Composable () -> Unit = {
        Row(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { list.Content() }
            Box(Modifier.weight(1f)) { detail.Content() }
        }
    }
}

class TwoPaneStrategy<T : Any>(private val wideEnough: Boolean) : SceneStrategy<T> {
    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val detail = entries.last()
        val list = entries.lastOrNull { DetailPane !in it.metadata }
        return if (wideEnough && list != null && list != detail)
            TwoPaneScene(list, detail, previousEntries = entries.dropLast(1))
        else null
    }
}
