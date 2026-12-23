package li.auna.librewellbeing.ui.exclusions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import li.auna.librewellbeing.domain.model.AppInfo
import li.auna.librewellbeing.domain.repository.AppCatalog
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.ui.state.stateIn

data class ExclusionsState(
    val query: String = "",
    val apps: List<AppInfo>? = null,
    val excluded: Set<String> = emptySet(),
)

class ExclusionsViewModel(
    private val catalog: AppCatalog,
    private val tracking: TrackingRepository,
) : ViewModel() {
    private val query = MutableStateFlow("")

    val state =
        combine(query, apps(), tracking.rules) { query, apps, rules ->
                ExclusionsState(
                    query = query,
                    apps = apps.filter { it.label.contains(query.trim(), ignoreCase = true) },
                    excluded = rules.excludedPackages,
                )
            }
            .stateIn(this, ExclusionsState())

    fun search(query: String) {
        this.query.value = query
    }

    fun setExcluded(packageName: String, excluded: Boolean) {
        viewModelScope.launch { tracking.setExcluded(packageName, excluded) }
    }

    private fun apps(): Flow<List<AppInfo>> = flow {
        val excluded = tracking.rules.first().excludedPackages
        val installed = catalog.installed()
        val removed = excluded - installed.map { it.packageName }.toSet()
        emit(
            (removed.map { catalog.info(it) } + installed).sortedByDescending {
                it.packageName in excluded
            }
        )
    }
}
