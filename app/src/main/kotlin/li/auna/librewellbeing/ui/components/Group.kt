package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import li.auna.librewellbeing.ui.theme.Dimens

data class GroupEdges(val top: Boolean = false, val bottom: Boolean = false) {
    fun shape(): Shape {
        val above = if (top) Dimens.groupCorner else Dimens.innerCorner
        val below = if (bottom) Dimens.groupCorner else Dimens.innerCorner
        return RoundedCornerShape(above, above, below, below)
    }

    companion object {
        val Middle = GroupEdges()
        val Top = GroupEdges(top = true)
        val Bottom = GroupEdges(bottom = true)
        val Single = GroupEdges(top = true, bottom = true)

        fun of(index: Int, count: Int) = GroupEdges(top = index == 0, bottom = index == count - 1)
    }
}

@Composable
fun GroupPanel(
    edges: GroupEdges,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceBright,
    contentPadding: PaddingValues = PaddingValues(Dimens.groupPadding),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = edges.shape(),
        color = color,
        contentColor = MaterialTheme.colorScheme.contentColorFor(color),
    ) {
        Column(Modifier.padding(contentPadding), content = content)
    }
}
