package li.auna.librewellbeing.data.tracking

import kotlin.time.Duration.Companion.days
import li.auna.librewellbeing.data.database.CheckpointEntity
import li.auna.librewellbeing.data.database.UsageDatabase
import li.auna.librewellbeing.data.database.toDomain
import li.auna.librewellbeing.data.database.toEntity
import li.auna.librewellbeing.domain.tracking.RuleJournal
import li.auna.librewellbeing.domain.tracking.TrackerState
import li.auna.librewellbeing.domain.tracking.TrackingEvent
import li.auna.librewellbeing.domain.tracking.UsageTracker

class UsageReplayer(database: UsageDatabase) {
    private val evidence = database.evidenceDao()
    private val usage = database.usageDao()

    suspend fun replay(from: Long, until: Long) {
        usage.deleteCheckpointsAfter(from)
        val restart = usage.latestCheckpoint()?.at ?: Long.MIN_VALUE
        usage.deleteIntervalsFrom(restart)
        usage.deleteMomentsFrom(restart)
        usage.deleteGapsFrom(restart)
        advance(until)
    }

    suspend fun advance(until: Long) {
        val rules = RuleJournal(evidence.ruleChanges().map { it.toDomain() }).events
        val checkpoint = usage.latestCheckpoint()
        var start = checkpoint?.at ?: firstEvidenceAt(rules) ?: until
        var state = checkpoint?.state ?: TrackerState()
        while (start < until) {
            val end = minOf(start + STEP, until)
            state = track(state, eventsBetween(start, end, rules), end)
            start = end
        }
        usage.saveCheckpoint(CheckpointEntity(until, state))
        usage.pruneCheckpoints(oldest = until - CHECKPOINT_AGE)
    }

    private suspend fun firstEvidenceAt(rules: List<TrackingEvent>) =
        listOfNotNull(evidence.firstEventAt(), rules.firstOrNull()?.at).minOrNull()

    private suspend fun eventsBetween(from: Long, until: Long, rules: List<TrackingEvent>) =
        (rules.filter { it.at in from until until } +
                evidence.events(from, until).map { it.toDomain() })
            .sortedBy { it.at }

    private suspend fun track(
        state: TrackerState,
        events: List<TrackingEvent>,
        until: Long,
    ): TrackerState {
        val result = UsageTracker(state).apply { events.forEach(::accept) }.result(until)
        usage.saveIntervals(result.intervals.map { it.toEntity() })
        usage.saveMoments(result.moments.map { it.toEntity() })
        usage.saveGaps(result.gaps.map { it.toEntity() })
        return result.state
    }

    private companion object {
        val STEP = 7.days.inWholeMilliseconds
        val CHECKPOINT_AGE = 2.days.inWholeMilliseconds
    }
}
