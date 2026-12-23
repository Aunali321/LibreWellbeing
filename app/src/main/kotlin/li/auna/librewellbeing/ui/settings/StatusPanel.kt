@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package li.auna.librewellbeing.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.time.ZoneId
import li.auna.librewellbeing.R
import li.auna.librewellbeing.domain.model.CollectionStatus
import li.auna.librewellbeing.domain.model.TrackingRules
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupPanel
import li.auna.librewellbeing.ui.components.ShapedIcon
import li.auna.librewellbeing.ui.format.LocalFormats
import li.auna.librewellbeing.ui.system.CollectionProblem
import li.auna.librewellbeing.ui.system.fix
import li.auna.librewellbeing.ui.system.problem

@Composable
fun StatusPanel(status: CollectionStatus, rules: TrackingRules, onTracking: (Boolean) -> Unit) {
    val problem = status.problem()
    val colors = MaterialTheme.colorScheme
    GroupPanel(
        GroupEdges.Top,
        color = if (problem == null) colors.primaryContainer else colors.tertiaryContainer,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ShapedIcon(
                problem.icon,
                shape = MaterialShapes.Cookie9Sided,
                color = if (problem == null) colors.primary else colors.tertiary,
                size = 48.dp,
            )
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(problem?.title ?: R.string.recording),
                    style = MaterialTheme.typography.titleLarge,
                )
                LastUpdate(status.lastCollected)
            }
            val label = stringResource(R.string.record_usage)
            Switch(
                checked = rules.enabled,
                onCheckedChange = onTracking,
                modifier = Modifier.semantics { contentDescription = label },
            )
        }
        problem?.let { Fix(it, onResume = { onTracking(true) }) }
    }
}

@Composable
private fun LastUpdate(lastCollected: Long?) {
    lastCollected?.let {
        Text(
            stringResource(
                R.string.last_update,
                LocalFormats.current.time(it, ZoneId.systemDefault()),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
private fun Fix(problem: CollectionProblem, onResume: () -> Unit) {
    val context = LocalContext.current
    Text(
        stringResource(problem.text),
        Modifier.padding(top = 16.dp),
        style = MaterialTheme.typography.bodyMedium,
    )
    Button(
        onClick = { context.fix(problem, onResume) },
        shapes = ButtonDefaults.shapes(),
        modifier = Modifier.padding(top = 12.dp).fillMaxWidth(),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
            ),
    ) {
        Text(stringResource(problem.fix))
    }
}

private val CollectionProblem?.icon: Int
    get() =
        when (this) {
            null -> R.drawable.ic_check
            CollectionProblem.PAUSED -> R.drawable.ic_pause_circle
            else -> R.drawable.ic_warning
        }
