package li.auna.librewellbeing.domain.repository

import kotlinx.coroutines.flow.Flow
import li.auna.librewellbeing.domain.model.TrackingRules

interface TrackingRepository {
    val rules: Flow<TrackingRules>

    suspend fun setEnabled(enabled: Boolean)

    suspend fun setExcluded(packageName: String, excluded: Boolean)

    suspend fun setPauseDuringCalls(pause: Boolean)
}
