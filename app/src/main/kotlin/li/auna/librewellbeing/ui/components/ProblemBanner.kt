package li.auna.librewellbeing.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.system.CollectionProblem
import li.auna.librewellbeing.ui.system.fix

@Composable
fun ProblemBanner(problem: CollectionProblem, onResume: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    GroupPanel(
        edges = GroupEdges.Single,
        modifier = modifier,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentPadding = PaddingValues(start = 20.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(
                    if (problem == CollectionProblem.PAUSED) R.drawable.ic_pause_circle
                    else R.drawable.ic_warning
                ),
                contentDescription = null,
            )
            Text(
                stringResource(problem.title),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall,
            )
            Button(
                onClick = { context.fix(problem, onResume) },
                shapes = ButtonDefaults.shapes(),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
            ) {
                Text(stringResource(problem.fix))
            }
        }
    }
}
