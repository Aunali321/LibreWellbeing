package li.auna.librewellbeing.ui.exclusions

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.ui.components.AppIcon
import li.auna.librewellbeing.ui.components.DetailPage
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupSwitch
import li.auna.librewellbeing.ui.components.GroupedList
import li.auna.librewellbeing.ui.components.Loading
import li.auna.librewellbeing.ui.components.Message
import org.koin.androidx.compose.koinViewModel

@Composable
fun ExclusionsRoute(onBack: () -> Unit, viewModel: ExclusionsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ExclusionsScreen(state, onBack, viewModel::search, viewModel::setExcluded)
}

@Composable
fun ExclusionsScreen(
    state: ExclusionsState,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onExcluded: (packageName: String, excluded: Boolean) -> Unit,
) {
    DetailPage(stringResource(R.string.excluded_apps), onBack = onBack) { padding ->
        GroupedList(contentPadding = padding) {
            item("explanation") {
                Text(
                    stringResource(R.string.excluded_apps_text),
                    Modifier.padding(start = 4.dp, end = 4.dp, bottom = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            item("search") { SearchField(state.query, onSearch) }
            when {
                state.apps == null -> item("loading") { Loading() }
                state.apps.isEmpty() -> item("empty") { NothingFound() }
                else -> appItems(state.apps, state.excluded, onExcluded)
            }
        }
    }
}

private fun LazyListScope.appItems(
    apps: List<AppInfo>,
    excluded: Set<String>,
    onExcluded: (packageName: String, excluded: Boolean) -> Unit,
) {
    itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
        GroupSwitch(
            title = app.label,
            edges = GroupEdges.of(index, apps.size),
            checked = app.packageName in excluded,
            onCheckedChange = { onExcluded(app.packageName, it) },
            modifier = Modifier.animateItem(),
            leading = { AppIcon(app.packageName) },
        )
    }
}

@Composable
private fun SearchField(query: String, onSearch: (String) -> Unit) {
    TextField(
        value = query,
        onValueChange = onSearch,
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        placeholder = { Text(stringResource(R.string.search_apps)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty())
                IconButton(onClick = { onSearch("") }) {
                    Icon(painterResource(R.drawable.ic_close), stringResource(R.string.clear))
                }
        },
        singleLine = true,
        shape = CircleShape,
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceBright,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
    )
}

@Composable
private fun NothingFound() {
    Message(
        icon = R.drawable.ic_search,
        title = stringResource(R.string.no_apps_found),
        text = stringResource(R.string.no_apps_found_text),
    )
}
