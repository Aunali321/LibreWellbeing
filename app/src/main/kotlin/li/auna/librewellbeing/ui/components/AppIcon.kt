package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.ui.theme.Dimens

@Composable
fun AppIcon(packageName: String, modifier: Modifier = Modifier, size: Dp = Dimens.appIcon) {
    val icons = LocalAppIcons.current
    val icon by
        produceState(icons.cached(packageName), packageName) { value = icons.load(packageName) }
    Box(modifier.size(size)) {
        icon?.let { Image(bitmap = it, contentDescription = null, modifier = Modifier.size(size)) }
    }
}

@Composable
fun AppIconStack(packageNames: List<String>, modifier: Modifier = Modifier) {
    val ring = MaterialTheme.colorScheme.surfaceBright
    Row(modifier, horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
        packageNames.forEach { packageName ->
            AppIcon(
                packageName,
                Modifier.clip(CircleShape).background(ring).border(2.dp, ring, CircleShape),
                size = 32.dp,
            )
        }
    }
}
