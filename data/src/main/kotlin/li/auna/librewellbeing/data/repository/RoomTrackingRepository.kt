package li.auna.librewellbeing.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import li.auna.librewellbeing.data.database.UsageDatabase
import li.auna.librewellbeing.data.database.toDomain
import li.auna.librewellbeing.data.tracking.UsageCollector
import li.auna.librewellbeing.domain.model.TrackingRules
import li.auna.librewellbeing.domain.repository.TrackingRepository
import li.auna.librewellbeing.domain.tracking.RuleChange
import li.auna.librewellbeing.domain.tracking.RuleJournal

class RoomTrackingRepository(database: UsageDatabase, private val collector: UsageCollector) :
    TrackingRepository {
    override val rules: Flow<TrackingRules> =
        database
            .evidenceDao()
            .observeRuleChanges()
            .map { changes -> RuleJournal(changes.map { it.toDomain() }).current.rules }
            .distinctUntilChanged()

    override suspend fun setEnabled(enabled: Boolean) =
        collector.changeRule(
            if (enabled) RuleChange.TRACKING_RESUMED else RuleChange.TRACKING_PAUSED
        )

    override suspend fun setExcluded(packageName: String, excluded: Boolean) =
        collector.changeRule(
            if (excluded) RuleChange.APP_EXCLUDED else RuleChange.APP_INCLUDED,
            packageName,
        )

    override suspend fun setPauseDuringCalls(pause: Boolean) =
        collector.changeRule(
            if (pause) RuleChange.CALL_PAUSE_ENABLED else RuleChange.CALL_PAUSE_DISABLED
        )
}
