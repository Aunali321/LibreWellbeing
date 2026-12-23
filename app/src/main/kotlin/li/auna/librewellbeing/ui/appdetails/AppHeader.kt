package li.auna.librewellbeing.ui.appdetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.ui.components.AppIcon
import li.auna.librewellbeing.ui.components.BackButton
import li.auna.librewellbeing.ui.theme.Dimens

@Composable
internal fun AppHeader(app: AppInfo?, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .padding(start = 12.dp, end = Dimens.screenPadding + 4.dp, top = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackButton(onBack)
        app?.let {
            Text(
                it.label,
                Modifier.weight(1f).semantics { heading() },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.headlineLarge,
            )
            AppIcon(it.packageName, size = 64.dp)
        }
    }
}
