package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.R

@Composable
fun RootPage(title: String, content: @Composable (PaddingValues) -> Unit) {
    PageScaffold(TopAppBarDefaults.pinnedScrollBehavior(), content) { colors, scroll ->
        TopAppBar(
            title = { Text(title, style = MaterialTheme.typography.headlineMedium) },
            colors = colors,
            scrollBehavior = scroll,
            contentPadding = PaddingValues(horizontal = 4.dp),
        )
    }
}

@Composable
fun DetailPage(title: String, onBack: () -> Unit, content: @Composable (PaddingValues) -> Unit) {
    PageScaffold(TopAppBarDefaults.exitUntilCollapsedScrollBehavior(), content) { colors, scroll ->
        LargeFlexibleTopAppBar(
            title = { Text(title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
            navigationIcon = { BackButton(onBack) },
            colors = colors,
            scrollBehavior = scroll,
        )
    }
}

@Composable
private fun PageScaffold(
    scroll: TopAppBarScrollBehavior,
    content: @Composable (PaddingValues) -> Unit,
    bar: @Composable (TopAppBarColors, TopAppBarScrollBehavior) -> Unit,
) {
    val canvas = MaterialTheme.colorScheme.surfaceContainer
    Scaffold(
        modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
        containerColor = canvas,
        topBar = {
            bar(
                TopAppBarDefaults.topAppBarColors(
                    containerColor = canvas,
                    scrolledContainerColor = canvas,
                ),
                scroll,
            )
        },
        content = content,
    )
}

@Composable
fun BackButton(onBack: () -> Unit) {
    FilledTonalIconButton(onBack, shapes = IconButtonDefaults.shapes()) {
        Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.back))
    }
}
