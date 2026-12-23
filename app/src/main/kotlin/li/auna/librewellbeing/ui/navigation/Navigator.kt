package li.auna.librewellbeing.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack

class Navigator(
    selected: MutableState<Destination>,
    val stacks: Map<Destination, NavBackStack<NavKey>>,
) {
    var selected by selected
        private set

    private val stack
        get() = stacks.getValue(selected)

    val atRoot: Boolean
        get() = stack.size == 1

    val visible: List<Destination>
        get() = listOf(Destination.TIMELINE, selected).distinct()

    fun select(destination: Destination) {
        if (destination == selected) stack.subList(1, stack.size).clear()
        else selected = destination
    }

    fun open(route: Route) {
        stack.subList(1, stack.size).clear()
        stack += route
    }

    fun back() {
        if (atRoot) selected = Destination.TIMELINE else stack.removeAt(stack.lastIndex)
    }
}

@Composable
fun rememberNavigator(): Navigator {
    val selected = rememberSaveable { mutableStateOf(Destination.TIMELINE) }
    val stacks = Destination.entries.associateWith { rememberNavBackStack(it.route) }
    return remember(selected) { Navigator(selected, stacks) }
}
