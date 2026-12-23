package li.auna.librewellbeing.data.tracking

import androidx.room3.withWriteTransaction
import kotlinx.coroutines.flow.Flow
import li.auna.librewellbeing.data.android.ClockReading
import li.auna.librewellbeing.data.database.CollectionEntity
import li.auna.librewellbeing.data.database.DeletionEntity
import li.auna.librewellbeing.data.database.EventEntity
import li.auna.librewellbeing.data.database.UsageDatabase
import li.auna.librewellbeing.data.database.toDomain
import li.auna.librewellbeing.data.database.toEntity
import li.auna.librewellbeing.domain.tracking.EventKind
import li.auna.librewellbeing.domain.tracking.ImportFilter
import li.auna.librewellbeing.domain.tracking.RuleEntry
import li.auna.librewellbeing.domain.tracking.RuleJournal
import li.auna.librewellbeing.domain.tracking.TrackingEvent

class HistoryStore(private val database: UsageDatabase, private val replayer: UsageReplayer) {
    private val evidence = database.evidenceDao()
    private val usage = database.usageDao()

    val collectedUntil: Flow<Long?> = usage.observeCollectedUntil()

    suspend fun collection() = usage.collection()

    suspend fun journal() = RuleJournal(evidence.ruleChanges().map { it.toDomain() })

    suspend fun importFilter() =
        ImportFilter(
            journal = journal(),
            importFloor = usage.collection()?.importFloor ?: Long.MIN_VALUE,
            deletedBefore = evidence.deletions().associate { it.packageName to it.before },
        )

    suspend fun start(trackedSince: Long, events: List<TrackingEvent>, now: ClockReading) =
        database.withWriteTransaction {
            evidence.saveEvents(events.map { it.toEntity() })
            replayer.advance(now.wall)
            saveCollection(trackedSince, importFloor = 0, now)
        }

    suspend fun append(events: List<TrackingEvent>, now: ClockReading) =
        database.withWriteTransaction {
            val collection = checkNotNull(usage.collection())
            val firstChange = saveChanged(events.map { it.toEntity() })
            if (firstChange != null && firstChange < collection.collectedUntil)
                replayer.replay(firstChange, now.wall)
            else replayer.advance(now.wall)
            saveCollection(collection.trackedSince, collection.importFloor, now)
        }

    suspend fun recordRule(entry: RuleEntry) = database.withWriteTransaction {
        evidence.insertRuleChange(entry.toEntity())
        if (!journal().current.tracking) anonymizeFrom(entry.at)
        usage
            .collection()
            ?.takeIf { entry.at < it.collectedUntil }
            ?.let { replayer.replay(entry.at, it.collectedUntil) }
    }

    suspend fun deleteApp(packageName: String, before: Long) = database.withWriteTransaction {
        evidence.saveDeletion(DeletionEntity(packageName, before))
        anonymize(listOf(packageName), from = Long.MIN_VALUE)
        usage.collection()?.let { replayer.replay(Long.MIN_VALUE, it.collectedUntil) }
    }

    suspend fun deleteAll(now: ClockReading) = database.withWriteTransaction {
        evidence.deleteEvents()
        replayer.replay(from = Long.MIN_VALUE, until = now.wall)
        saveCollection(trackedSince = now.wall, importFloor = now.wall, now)
    }

    /**
     * Continues at [now] after the clock jumped there from [before]. History that the clock will
     * pass again is dropped in favour of what happens then.
     */
    suspend fun changeClock(before: Long, now: ClockReading) = database.withWriteTransaction {
        val start = minOf(before, now.wall)
        evidence.deleteEventsFrom(start)
        evidence.clampRuleChanges(start)
        evidence.clampDeletions(start)
        evidence.saveEvents(
            listOf(
                boundary(EventKind.CLOCK_CHANGED, start).toEntity(),
                boundary(EventKind.CLOCK_SETTLED, maxOf(before, now.wall)).toEntity(),
            )
        )
        replayer.replay(start, now.wall)
        val trackedSince = checkNotNull(usage.collection()).trackedSince
        saveCollection(minOf(trackedSince, start), importFloor = now.wall, now)
    }

    /** Android may still add an event to an instant already read, which moves the ones after it. */
    private suspend fun saveChanged(events: List<EventEntity>): Long? {
        if (events.isEmpty()) return null
        val known = evidence.events(events.minOf { it.at }, events.maxOf { it.at } + 1).toSet()
        val changed = events.filter { it !in known }
        evidence.saveEvents(changed)
        return changed.minOfOrNull { it.at }
    }

    private suspend fun anonymizeFrom(at: Long) =
        anonymize(
            evidence
                .events(at, Long.MAX_VALUE)
                .map { it.packageName }
                .filter { it.isNotEmpty() }
                .distinct(),
            from = at,
        )

    private suspend fun anonymize(packageNames: List<String>, from: Long) {
        evidence.copyResumesAnonymously(from, packageNames)
        evidence.deleteAppEvents(from, packageNames)
    }

    private suspend fun saveCollection(trackedSince: Long, importFloor: Long, now: ClockReading) =
        usage.saveCollection(
            CollectionEntity(
                trackedSince = trackedSince,
                importFloor = importFloor,
                collectedUntil = now.wall,
                elapsedRealtime = now.elapsedRealtime,
                bootCount = now.bootCount,
            )
        )
}
