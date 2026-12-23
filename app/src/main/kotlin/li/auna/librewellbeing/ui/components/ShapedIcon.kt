@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package li.auna.librewellbeing.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon

@Composable
fun ShapedIcon(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    shape: RoundedPolygon = MaterialShapes.Circle,
    color: Color = MaterialTheme.colorScheme.secondaryContainer,
    size: Dp = 40.dp,
) {
    Surface(
        modifier = modifier.size(size),
        shape = shape.toShape(),
        color = color,
        contentColor = MaterialTheme.colorScheme.contentColorFor(color),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = null, Modifier.size(size * 0.55f))
        }
    }
}
