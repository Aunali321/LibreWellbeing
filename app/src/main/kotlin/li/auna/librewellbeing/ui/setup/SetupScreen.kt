package li.auna.librewellbeing.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.ShapedIcon
import li.auna.librewellbeing.ui.system.openUsageAccessSettings
import li.auna.librewellbeing.ui.theme.Dimens

@Composable
fun SetupScreen() {
    val context = LocalContext.current
    val height = ButtonDefaults.MediumContainerHeight
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            Modifier.safeDrawingPadding()
                .wrapContentWidth()
                .widthIn(max = Dimens.readableWidth)
                .fillMaxHeight()
                .padding(horizontal = Dimens.screenPadding)
        ) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
            ) {
                Introduction()
            }
            Button(
                onClick = context::openUsageAccessSettings,
                shapes = ButtonDefaults.shapesFor(height),
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).heightIn(min = height),
                contentPadding = ButtonDefaults.contentPaddingFor(height),
            ) {
                Text(
                    stringResource(R.string.allow_usage_access),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun Introduction() {
    RibbonArt(Modifier.padding(top = 32.dp, bottom = 40.dp))
    Text(
        stringResource(R.string.setup_title),
        Modifier.padding(horizontal = 4.dp),
        style = MaterialTheme.typography.displaySmall,
    )
    Text(
        stringResource(R.string.setup_text),
        Modifier.padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 28.dp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyLarge,
    )
    Column(verticalArrangement = Arrangement.spacedBy(Dimens.groupGap)) {
        GroupItem(
            title = stringResource(R.string.setup_reads),
            edges = GroupEdges.Top,
            leading = { ShapedIcon(R.drawable.ic_schedule) },
            supporting = { Text(stringResource(R.string.setup_reads_text)) },
        )
        GroupItem(
            title = stringResource(R.string.fact_offline),
            edges = GroupEdges.Bottom,
            leading = { ShapedIcon(R.drawable.ic_wifi_off) },
            supporting = { Text(stringResource(R.string.setup_offline_text)) },
        )
    }
}
