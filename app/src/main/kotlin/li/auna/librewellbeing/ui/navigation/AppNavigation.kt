package li.auna.librewellbeing.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp

private val RailWidth = 600.dp
private val TwoPaneWidth = 760.dp

@Composable
fun AppNavigation() {
    val navigator = rememberNavigator()
    val width = LocalWindowInfo.current.containerDpSize.width
    if (width >= RailWidth)
        Row {
            DestinationRail(navigator.selected, navigator::select)
            AppPages(navigator, twoPanes = width >= TwoPaneWidth, Modifier.weight(1f))
        }
    else
        Box(Modifier.fillMaxSize()) {
            AppPages(navigator, twoPanes = false)
            DestinationToolbar(
                visible = navigator.atRoot,
                selected = navigator.selected,
                onSelect = navigator::select,
                modifier =
                    Modifier.align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 16.dp),
            )
        }
}
