package li.auna.librewellbeing.ui.privacy

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import li.auna.librewellbeing.R
import li.auna.librewellbeing.ui.components.DetailPage
import li.auna.librewellbeing.ui.components.GroupEdges
import li.auna.librewellbeing.ui.components.GroupItem
import li.auna.librewellbeing.ui.components.GroupedList
import li.auna.librewellbeing.ui.components.SectionHeader
import li.auna.librewellbeing.ui.components.ShapedIcon

private data class Fact(
    @DrawableRes val icon: Int,
    @StringRes val title: Int,
    @StringRes val text: Int,
)

private val Storage =
    listOf(
        Fact(R.drawable.ic_wifi_off, R.string.fact_offline, R.string.fact_offline_text),
        Fact(R.drawable.ic_pause_circle, R.string.fact_pause, R.string.fact_pause_text),
        Fact(R.drawable.ic_visibility_off, R.string.fact_exclude, R.string.fact_exclude_text),
        Fact(R.drawable.ic_download, R.string.fact_export, R.string.fact_export_text),
        Fact(R.drawable.ic_delete, R.string.fact_delete, R.string.fact_delete_text),
    )

private val Definitions =
    listOf(
        Fact(R.drawable.ic_timelapse, R.string.screen_time, R.string.define_screen_time),
        Fact(R.drawable.ic_apps, R.string.define_app_time_title, R.string.define_app_time),
        Fact(R.drawable.ic_touch_app, R.string.app_opens, R.string.define_opens),
        Fact(R.drawable.ic_lock_open, R.string.unlocks, R.string.define_unlocks),
        Fact(R.drawable.ic_compare_arrows, R.string.define_change_title, R.string.define_change),
        Fact(R.drawable.ic_history, R.string.define_gaps_title, R.string.define_gaps),
    )

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    DetailPage(stringResource(R.string.privacy), onBack = onBack) { padding ->
        GroupedList(contentPadding = padding) {
            facts(Storage)
            item { SectionHeader(stringResource(R.string.definitions)) }
            facts(Definitions)
        }
    }
}

private fun LazyListScope.facts(facts: List<Fact>) {
    itemsIndexed(facts) { index, fact ->
        GroupItem(
            title = stringResource(fact.title),
            edges = GroupEdges.of(index, facts.size),
            leading = { ShapedIcon(fact.icon) },
            supporting = { Text(stringResource(fact.text)) },
        )
    }
}
