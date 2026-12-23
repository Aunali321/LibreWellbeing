@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package li.auna.librewellbeing.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import li.auna.librewellbeing.R

@Composable
fun Message(
    @DrawableRes icon: Int,
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    action: @Composable (() -> Unit)? = null,
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ShapedIcon(
            icon,
            Modifier.padding(bottom = 12.dp),
            shape = MaterialShapes.Cookie12Sided,
            size = 96.dp,
        )
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        action?.invoke()
    }
}

@Composable
fun FailedMessage(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Message(
        icon = R.drawable.ic_error,
        title = stringResource(R.string.failed_title),
        text = stringResource(R.string.failed_text),
        modifier = modifier,
    ) {
        Button(onRetry, shapes = ButtonDefaults.shapes(), Modifier.padding(top = 8.dp)) {
            Text(stringResource(R.string.try_again))
        }
    }
}

private const val INDICATOR_DELAY = 250L

@Composable
fun Loading(modifier: Modifier = Modifier) {
    var slow by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(INDICATOR_DELAY)
        slow = true
    }
    Box(modifier.fillMaxWidth().padding(64.dp), contentAlignment = Alignment.Center) {
        if (slow) LoadingIndicator()
    }
}
