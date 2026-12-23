package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

fun <T> LazyListScope.foldedGroup(
    items: List<T>,
    key: (T) -> String,
    short: Int,
    unfolded: Boolean,
    unfoldText: @Composable () -> String,
    onUnfold: () -> Unit,
    itemContent: @Composable (item: T, edges: GroupEdges) -> Unit,
) {
    val folded = !unfolded && items.size > short + 1
    val visible = if (folded) items.take(short) else items
    val rows = if (folded) short + 1 else items.size
    itemsIndexed(visible, key = { _, item -> key(item) }) { index, item ->
        itemContent(item, GroupEdges.of(index, rows))
    }
    if (folded) item { UnfoldItem(unfoldText(), onUnfold) }
}

@Composable
private fun UnfoldItem(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = GroupEdges.Bottom.shape(),
        color = MaterialTheme.colorScheme.surfaceBright,
        contentColor = MaterialTheme.colorScheme.primary,
    ) {
        Box(Modifier.heightIn(min = 52.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}
