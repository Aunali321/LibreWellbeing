package li.auna.librewellbeing.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Rows =
    listOf(
        listOf(3f, 1f, 2f, 4f, 3f, 2f),
        listOf(4f, 2f, 3f, 1f, 2f, 3f),
        listOf(2f, 3f, 1f, 2f, 4f, 4f),
        listOf(3f, 1f, 4f, 3f, 1f, 2f),
    )

@Composable
internal fun RibbonArt(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val accents = listOf(colors.primary, colors.tertiary, colors.primary, colors.secondary)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Rows.forEachIndexed { index, lengths ->
            ArtRow(lengths, accents[index], colors.surfaceBright)
        }
    }
}

@Composable
private fun ArtRow(lengths: List<Float>, use: Color, rest: Color) {
    Row(Modifier.fillMaxWidth().height(32.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        lengths.forEachIndexed { index, length ->
            Surface(
                Modifier.weight(length).fillMaxHeight(),
                shape = CircleShape,
                color = if (index % 2 == 0) rest else use,
            ) {
                Box {}
            }
        }
    }
}
