package li.auna.librewellbeing.data.tracking

import kotlin.math.abs
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import li.auna.librewellbeing.data.android.ClockReading
import li.auna.librewellbeing.data.android.DeviceClock
import li.auna.librewellbeing.data.android.UsageEventSource
import li.auna.librewellbeing.data.database.CollectionEntity
import li.auna.librewellbeing.domain.tracking.RuleChange
import li.auna.librewellbeing.domain.tracking.RuleEntry
import li.auna.librewellbeing.domain.tracking.TrackingEvent
import li.auna.librewellbeing.domain.tracking.UsageTracker

class UsageCollector(
    private val store: HistoryStore,
    private val source: UsageEventSource,
    private val clock: DeviceClock,
) {
    private val mutex = Mutex()
    private val mutableFailedAt = MutableStateFlow<Long?>(null)

    val failedAt: StateFlow<Long?> = mutableFailedAt.asStateFlow()

    val collectedUntil: Flow<Long?> = store.collectedUntil

    suspend fun collect(): Boolean = exclusively { collectNow() }

    suspend fun changeRule(change: RuleChange, packageName: String = "", at: Long? = null) =
        exclusively {
            collectNow()
            val entry = RuleEntry(at ?: clock.read().wall, change, packageName)
            if (store.journal().isChangedBy(entry)) {
                store.recordRule(entry)
                continueNewlyPermitted(entry.at)
            }
        }

    suspend fun deleteApp(packageName: String) = exclusively {
        collectNow()
        val at = clock.read().wall
        store.deleteApp(packageName, before = at)
        continueNewlyPermitted(at)
    }

    suspend fun deleteAll() = exclusively {
        collectNow()
        val now = clock.read()
        store.deleteAll(now)
        continueNewlyPermitted(now.wall)
    }

    private suspend fun <T> exclusively(action: suspend () -> T): T =
        withContext(Dispatchers.Default) { mutex.withLock { action() } }

    private suspend fun collectNow(): Boolean {
        val now = clock.read()
        val collection = store.collection()
        val collected = if (collection == null) start(now) else resume(collection, now)
        mutableFailedAt.value = if (collected) null else now.wall
        return collected
    }

    private suspend fun start(now: ClockReading): Boolean {
        val events = source.read(0, now.wall) ?: return false
        store.start(events.firstOrNull()?.at ?: now.wall, permitted(events), now)
        return true
    }

    private suspend fun resume(collection: CollectionEntity, now: ClockReading): Boolean {
        val clockBefore = clockBefore(collection, now)
        if (clockBefore != null) return followClock(collection, clockBefore, now)
        if (now.wall <= collection.collectedUntil) return true
        val rereadFrom = maxOf(collection.importFloor, collection.collectedUntil - OVERLAP)
        val events = source.read(rereadFrom, now.wall) ?: return false
        store.append(permitted(events) + findLosses(collection, events, now), now)
        return true
    }

    private suspend fun findLosses(
        collection: CollectionEntity,
        events: List<TrackingEvent>,
        now: ClockReading,
    ): List<TrackingEvent> {
        val collectedUntil = collection.collectedUntil
        val firstAt = events.firstOrNull()?.at ?: now.wall
        return when {
            now.wall - collectedUntil > SAFE_ABSENCE &&
                source.read(0, collectedUntil).isNullOrEmpty() -> lossOf(collectedUntil, firstAt)
            else -> powerLoss(collectedUntil, events)
        }
    }

    private fun clockBefore(collection: CollectionEntity, now: ClockReading): Long? {
        val expected =
            if (now.bootCount == collection.bootCount)
                collection.collectedUntil + now.elapsedRealtime - collection.elapsedRealtime
            else maxOf(collection.collectedUntil, now.wall)
        return expected.takeIf { abs(now.wall - it) > CLOCK_TOLERANCE }
    }

    /** Android moves its whole history along with the clock, so the unread rest is moved back. */
    private suspend fun followClock(
        collection: CollectionEntity,
        clockBefore: Long,
        now: ClockReading,
    ): Boolean {
        val shift = now.wall - clockBefore
        val unread = source.read(collection.collectedUntil + shift, now.wall)
        if (unread != null)
            store.append(
                permitted(unread.map { it.copy(at = it.at - shift) }),
                now.copy(wall = clockBefore),
            )
        store.changeClock(clockBefore, now)
        val filter = store.importFilter()
        continueUse(now.wall) { filter.permits(it, now.wall) }
        return unread != null
    }

    private suspend fun permitted(events: List<TrackingEvent>): List<TrackingEvent> {
        val filter = store.importFilter()
        return events.mapNotNull(filter::admit)
    }

    private suspend fun continueNewlyPermitted(at: Long) {
        val filter = store.importFilter()
        continueUse(at) { filter.permits(it, at) && !filter.permits(it, at - 1) }
    }

    /** Apps already open at [at] will not be resumed again, so their use is continued here. */
    private suspend fun continueUse(at: Long, counts: (String) -> Boolean) {
        val events = source.read(at - LONGEST_USE, at) ?: return
        val open =
            UsageTracker()
                .apply { events.forEach(::accept) }
                .result(at)
                .state
                .activities
                .filter { it.resumed > 0 && counts(it.packageName) }
        if (open.isNotEmpty()) store.append(open.flatMap { continuedUse(it, at) }, clock.read())
    }

    private companion object {
        val OVERLAP = 1.minutes.inWholeMilliseconds

        /** Android keeps its history at least this long. */
        val SAFE_ABSENCE = 1.days.inWholeMilliseconds
        val LONGEST_USE = 1.days.inWholeMilliseconds

        /** Android ignores smaller corrections in its own history too. */
        const val CLOCK_TOLERANCE = 2_000L
    }
}
